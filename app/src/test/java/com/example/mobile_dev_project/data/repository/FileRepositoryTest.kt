package com.example.mobile_dev_project.data.repository

import android.content.Context
import android.os.Environment
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.io.File
import java.io.IOException
import kotlin.io.path.createTempDirectory

class FileRepositoryTest {

    private lateinit var context: Context
    private lateinit var tempDir: File
    private lateinit var repo: FileRepository

    @Before
    fun setUp() {
        tempDir = createTempDirectory("filerepo_test_").toFile()
        context = mock()

        // Override context.getExternalFilesDir with mockito
        whenever(context.getExternalFilesDir(anyOrNull())).thenAnswer { invocation ->
            val arg = invocation.arguments.firstOrNull() as? String
            File(tempDir, arg ?: "")
        }

        repo = FileRepository(context)
    }

    @After
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun getDownloadFolderPath_returnsCorrectPath() {
        val result = repo.getDownloadFolderPath("file.zip")
        assertTrue(result.endsWith("file.zip"))
        assertTrue(File(result).parentFile!!.exists())
    }

    @Test
    fun createFile_createsInDownloads() {
        val file = repo.createFile("dirA", "test.txt")
        assertTrue(file.parentFile!!.exists())
    }

    @Test
    fun listDirectoryContents_returnsNames() = runTest {
        val downloadRoot = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)!!
        val dir = File(downloadRoot, "testDir")
        dir.mkdirs()
        File(dir, "a.txt").writeText("A")
        File(dir, "b.txt").writeText("B")

        val result = repo.listDirectoryContents("testDir")
        assertEquals(setOf("a.txt", "b.txt"), result.toSet())
    }

    @Test
    fun deleteDirectoryContents_removesAllFiles() = runTest {
        val downloadRoot = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)!!
        val dir = File(downloadRoot, "deleteDir")
        dir.mkdirs()
        val f1 = File(dir, "x.txt").apply { writeText("x") }

        repo.deleteDirectoryContents("deleteDir")
        assertFalse(f1.exists())
    }

    @Test
    fun getBooksRoot_createsBooksDir() {
        val booksDir = repo.getBooksRoot()
        assertTrue(booksDir.exists())
        assertEquals("books", booksDir.name)
    }

    @Test
    fun createWorkDir_createsUniqueDir() {
        val work = repo.createWorkDir()
        assertTrue(work.exists())
        assertTrue(work.name.startsWith("work-"))
    }

    @Test
    fun finalizeWorkDir_movesAndRenamesSuccessfully() {
        val work = repo.createWorkDir()
        File(work, "dummy.txt").writeText("abc")

        val finalDir = repo.finalizeWorkDir(work, "finalBook")
        assertTrue(finalDir.exists())
        assertEquals("finalBook", finalDir.name)
        assertTrue(File(finalDir, "dummy.txt").exists())
    }

    @Test
    fun copyInto_copiesFileCorrectly() {
        val src = File(tempDir, "src.txt").apply { writeText("abc") }
        val destDir = File(tempDir, "destDir")

        val dest = repo.copyInto(src, destDir)
        assertTrue(dest.exists())
        assertEquals("abc", dest.readText())
    }

    @Test(expected = IllegalArgumentException::class)
    fun copyInto_throwsIfSrcMissing() {
        val missing = File(tempDir, "missing.txt")
        repo.copyInto(missing, File(tempDir, "dest"))
    }

    @Test
    fun writeTextToFile_createsParentsAndWrites() {
        val nestedFile = File(tempDir, "nested/path/file.txt")
        repo.writeTextToFile(nestedFile, "content")
        assertEquals("content", nestedFile.readText())
    }

    @Test
    fun createSafeFileName_sanitizesProperly() {
        assertEquals("hello-world", repo.createSafeFileName("Hello World!!"))
        assertEquals("untitled", repo.createSafeFileName("   "))
    }

    @Test
    fun createShortId_hasTimestampFormat() {
        val id = repo.createShortId()
        assertTrue(id.matches(Regex("\\d{8}-\\d{6}")))
    }

    @Test
    fun cleanupWorkDirs_removesWorkDirectories() {
        val root = repo.getBooksRoot()
        File(root, "work-1").mkdirs()
        File(root, "work-2").mkdirs()
        val removed = repo.cleanupWorkDirs()
        assertEquals(2, removed)
    }

    @Test
    fun downloadFile_invalidUrl_returnsFalse() = runTest {
        val file = File(tempDir, "fake.zip")
        val result = repo.downloadFile("https://invalid.invalid/", file)
        // Should fail gracefully and not crash
        assertFalse(result)
    }
}
