package com.example.mobile_dev_project.data.util

import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.createTempDirectory

class UnzipUtilsTest {

    private lateinit var tempDir: File
    private lateinit var zipFile: File

    @Before
    fun setUp() {
        // Create temporary test directory
        tempDir = createTempDirectory("unzip_test_").toFile()
        zipFile = File(tempDir, "test.zip")

        // Setup zip with file and nested folder
        ZipOutputStream(FileOutputStream(zipFile)).use { zip ->
            // Root file
            zip.putNextEntry(ZipEntry("hello.txt"))
            zip.write("Hello world!".toByteArray())
            zip.closeEntry()

            // Directory
            zip.putNextEntry(ZipEntry("nested/"))
            zip.closeEntry()

            // File inside nested folder
            zip.putNextEntry(ZipEntry("nested/data.txt"))
            zip.write("Nested data".toByteArray())
            zip.closeEntry()
        }
    }

    @After
    fun tearDown() {
        tempDir.deleteRecursively()
    }

    @Test
    fun testUnzipExtractsAllFiles() = runBlocking {
        val destDir = File(tempDir, "output").absolutePath

        UnzipUtils.unzip(zipFile, destDir)

        val extractedHello = File(destDir, "hello.txt")
        val extractedNested = File(destDir, "nested/data.txt")

        assertTrue("hello.txt should be extracted", extractedHello.exists())
        assertTrue("nested/data.txt should be extracted", extractedNested.exists())

        assertEquals("Hello world!", extractedHello.readText())
        assertEquals("Nested data", extractedNested.readText())
    }

    @Test
    fun testUnzipCreatesDirectories() = runBlocking {
        val destDir = File(tempDir, "output2").absolutePath
        UnzipUtils.unzip(zipFile, destDir)

        val nestedDir = File(destDir, "nested")

        assertTrue("Nested directory should exist", nestedDir.exists())
        assertTrue("Nested directory should be a directory", nestedDir.isDirectory)
    }

    @Test
    fun testUnzipEmptyZipDoesNotCrash() = runBlocking {
        val emptyZip = File(tempDir, "empty.zip")
        ZipOutputStream(FileOutputStream(emptyZip)).close()

        val destDir = File(tempDir, "empty_output").absolutePath
        UnzipUtils.unzip(emptyZip, destDir)

        val outputDir = File(destDir)
        assertTrue("Output directory should exist", outputDir.exists())
        assertTrue("Output directory should be empty", outputDir.listFiles().isNullOrEmpty())
    }
}
