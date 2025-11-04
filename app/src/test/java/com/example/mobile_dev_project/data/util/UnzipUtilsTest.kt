package com.example.mobile_dev_project.data.util

import org.junit.After
import org.junit.Before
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
}
