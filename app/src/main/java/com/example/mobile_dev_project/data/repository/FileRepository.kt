package com.example.mobile_dev_project.data.repository

import android.content.Context
import android.os.Environment
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

private const val TAG = "FileRepo"

// Taken from Week 11 code example
// https://gitlab.com/crdavis/networkandfileio/-/blob/master/app/src/main/java/com/example/networkandfileio/data/repository/FileRepository.kt?ref_type=heads

/**
 * The FileRepository class that is used to handle file operations.
 * @param context The context used to access the file system.
 */
open class FileRepository @Inject constructor(
    // https://developer.android.com/training/dependency-injection/hilt-android#predefined-qualifiers
    @ApplicationContext private val context: Context,
    private val client: OkHttpClient
) {

    /**
     * Returns the path to the download folder with the file name appended.
     * @param fileName The name of the file.
     * @return The path to the download folder.
     */
    fun getDownloadFolderPath(fileName: String): String {
        // https://stackoverflow.com/questions/5971964/when-should-i-use-file-separator-and-when-file-pathseparator
        return context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            .toString() + File.separator + fileName
    }

    /**
     * Creates a file in the download folder.
     * @param directoryName The name of the directory.
     * @param fileName The name of the file.
     * @return The file.
     */
    fun createFile(directoryName: String, fileName: String): File {
        val downloadFolder =
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), directoryName)
        if (!downloadFolder.exists()) downloadFolder.mkdirs()
        return File(downloadFolder, fileName)
    }

    /**
     * Lists the contents of a directory.
     * @param directoryName The name of the directory.
     * @return The list of files in the directory.
     */
    suspend fun listDirectoryContents(directoryName: String): List<String> {
        val downloadFolder =
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), directoryName)
        return downloadFolder.listFiles()?.map { it.name } ?: emptyList()
    }

    /**
     * Downloads a file from a URL.
     * @param url The URL of the file.
     * @param file The file to download.
     * @return True if the file was downloaded successfully, false otherwise.
     */
    open suspend fun downloadFile(url: String, file: File): Boolean {
        return try {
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

    /**
     * Copies a stream to a file.
     * @param input The input stream.
     * @param output The output stream.
     */
    private fun copyStream(input: InputStream, output: FileOutputStream) {
        val buffer = ByteArray(1024)
        var length: Int
        while (input.read(buffer).also { length = it } > 0) {
            output.write(buffer, 0, length)
        }
    }

    /**
     * Deletes the contents of a directory.
     * @param directoryName The name of the directory.
     */
    suspend fun deleteDirectoryContents(directoryName: String) {
        val downloadFolder =
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), directoryName)
        downloadFolder.listFiles()?.forEach { it.delete() }
    }

    /**
     * Gets the root directory for all books.
     * Creates the directory if it doesn't exist yet.
     * @return The 'books' root directory.
     */
    open fun getBooksRoot(): File {
        val root = File(context.getExternalFilesDir(null), "books")
        if (!root.exists()) root.mkdirs()
        return root
    }

    /**
     * Creates a work directory with random UUID for uniqueness.
     * @return The created work directory.
     * @throws IOException if unable to create work directory.
     */
    open fun createWorkDir(): File {
        val work = File(getBooksRoot(), "work-${UUID.randomUUID()}")
        if (!work.mkdirs()) {
            throw IOException("Failed to create work dir: ${work.absolutePath}")
        }
        return work
    }

    /**
     * Finalize a work directory to books/<name>.
     * If target exists, it is removed first.
     * @param work The work directory to finalize.
     * @param name The name of the finalized directory.
     * @return The finalized directory.
     * @throws IOException if work directory doesn't exist or renaming fails.
     */
    open fun finalizeWorkDir(work: File, name: String): File {
        require(work.exists() && work.isDirectory) { "Work directory does not exist: ${work.absolutePath}" }

        // Create finalized directory, delete if already exists
        val finalDir = File(getBooksRoot(), name)
        if (finalDir.exists()) {
            finalDir.deleteRecursively()
        }

        // Rename the work directory to our final directory name
        val success = work.renameTo(finalDir)
        if (!success) {
            throw IOException("Failed to rename ${work.absolutePath} to ${finalDir.absolutePath}")
        }
        return finalDir
    }

    /**
     * Copy a file into a destination directory. Returns the destination file.
     * Creates the destination if it does not exist.
     * @param src The source directory/file we are copying.
     * @param destDir The destination directory/file we are copying to.
     * @return ]The destination file.
     * @throws IOException if source directory/file does not exist.
     */
    open fun copyInto(src: File, destDir: File): File {
        require(src.exists() && src.isFile) { "Source does not exist: ${src.absolutePath}" }
        if (!destDir.exists()) destDir.mkdirs()
        val dest = File(destDir, src.name)
        src.inputStream().use { input ->
            FileOutputStream(dest).use { output ->
                copyStream(input, output)
            }
        }
        return dest
    }

    /**
     * Write text to a file, creating parent directories if needed.
     * @param file The file to save the text to.
     * @param text The text to save to [file].
     */
    fun writeTextToFile(file: File, text: String) {
        file.parentFile?.let { if (!it.exists()) it.mkdirs() }
        file.writeText(text, Charsets.UTF_8)
    }

    /**
     * Makes a safe file name: lowercase, dashes, no leading/trailing '-'.
     * @param input The input string to convert into safe file name.
     * @return The safe file name, or "untitled" if empty.
     */
    fun createSafeFileName(input: String): String {
        return input
            .lowercase(Locale.CANADA)
            .replace("[^a-z0-9]+".toRegex(), "-")
            .trim('-')
            .ifEmpty { "untitled" }
    }

    /**
     * Creates a short, sortable timestamp ID. Example: 20251031-174500
     * @return The short timestamp ID created.
     */
    fun createShortId(): String {
        val fmt = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.CANADA)
        return fmt.format(Date())
    }

    /**
     * Utility to clean up any lingering work-* directories.
     * @return The count of removed directories.
     */
    open fun cleanupWorkDirs(): Int {
        val root = getBooksRoot()
        val workDirs =
            root.listFiles { f -> f.isDirectory && f.name.startsWith("work-") } ?: emptyArray()
        var removed = 0
        workDirs.forEach { if (it.deleteRecursively()) removed++ }
        return removed
    }
}
