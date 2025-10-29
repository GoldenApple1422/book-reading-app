package com.example.mobile_dev_project.data

import android.content.Context
import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

private const val TAG = "FileRepo"

// Taken from Week 11 code example
// https://gitlab.com/crdavis/networkandfileio/-/blob/master/app/src/main/java/com/example/networkandfileio/data/repository/FileRepository.kt?ref_type=heads
class FileRepository(private val context: Context) {

    fun getDownloadFolderPath(fileName: String) : String {
        // https://stackoverflow.com/questions/5971964/when-should-i-use-file-separator-and-when-file-pathseparator
        return context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS).toString() + File.separator + fileName
    }

    fun createFile(directoryName: String, fileName: String): File {
        val downloadFolder = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), directoryName)
        if (!downloadFolder.exists()) downloadFolder.mkdirs()
        return File(downloadFolder, fileName)
    }

    fun listDirectoryContents(directoryName: String): List<String> {
        val downloadFolder = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), directoryName)
        return downloadFolder.listFiles()?.map { it.name } ?: emptyList()
    }

    fun downloadFile(url: String, file: File): Boolean {
        return try {
            val client = OkHttpClient()
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            Log.d(TAG, "response " + response.code)

            if (!response.isSuccessful || response.body == null) {
                Log.e(TAG, "response failed" + response.message)
                return false
            }

            response.body!!.byteStream().use { inputStream ->
                FileOutputStream(file).use { outputStream ->
                    copyStream(inputStream, outputStream)
                }
            }
            true
        } catch (e: IOException) {
            Log.e(TAG, "error downloading file")
            e.printStackTrace()
            false
        }
    }

    private fun copyStream(input: InputStream, output: FileOutputStream) {
        val buffer = ByteArray(1024)
        var length: Int
        while (input.read(buffer).also { length = it } > 0) {
            output.write(buffer, 0, length)
        }
    }

    fun deleteDirectoryContents(directoryName: String) {
        val downloadFolder = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), directoryName)
        downloadFolder.listFiles()?.forEach { it.delete() }
    }
}
