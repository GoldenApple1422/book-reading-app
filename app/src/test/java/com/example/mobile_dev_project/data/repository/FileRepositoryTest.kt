package com.example.mobile_dev_project.data.repository

import android.content.Context
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.io.File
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
}
