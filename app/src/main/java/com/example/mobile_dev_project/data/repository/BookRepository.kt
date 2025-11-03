package com.example.mobile_dev_project.data.repository

import androidx.room.withTransaction
import com.example.mobile_dev_project.data.local.BookDao
import com.example.mobile_dev_project.data.local.BookRoomDatabase
import com.example.mobile_dev_project.data.local.ChapterDao
import com.example.mobile_dev_project.data.local.MetadataDao
import com.example.mobile_dev_project.data.model.Book
import com.example.mobile_dev_project.data.model.Chapter
import com.example.mobile_dev_project.data.model.Metadata
import com.example.mobile_dev_project.data.util.ParsedBook
import com.example.mobile_dev_project.data.util.ParsedChapter
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import javax.inject.Inject

class BookRepository @Inject constructor(
    private val db: BookRoomDatabase,
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao,
    private val metadataDao: MetadataDao
) {
    val allBooks: Flow<List<Book>> = bookDao.getAllBook()


    fun findBookByTitle(title: String): Flow<List<Book>> {
        return bookDao.findBookByTitle(title)
    }

    fun findBookByUrl(sourceUrl: String): Flow<Book?> {
        return bookDao.findBookByUrl(sourceUrl)
    }

    fun findBookById(bookId: Int): Flow<Book?> {
        return bookDao.findBookById(bookId)
    }

    suspend fun updateBook(book: Book) {
        bookDao.updateBook(book)
    }

    suspend fun insertBook(newBook: Book) {
        bookDao.insertBook(newBook)
    }

    suspend fun deleteBook(title: String) {
        bookDao.deleteBook(title)
    }

    suspend fun getChaptersSize(bookId: Int): Int {
        return chapterDao.getChaptersSize(bookId)
    }

    fun findChapters(bookId: Int): Flow<List<Chapter>> {
        return chapterDao.findChapters(bookId)
    }

    suspend fun insertChapter(newChapter: Chapter) {
        return chapterDao.insertChapter(newChapter)
    }

    suspend fun insertChapters(chapters: List<Chapter>) {
        chapterDao.insertChapters(chapters)
    }

    suspend fun updateChapter(chapter: Chapter) {
        chapterDao.updateChapter(chapter)
    }

    suspend fun findMetadata(bookId: Int): List<Metadata> {
        return metadataDao.findMetadata(bookId)
    }

    suspend fun insertAllMetadata(metadata: List<Metadata>) {
        metadataDao.insertAllMetadata(metadata)
    }

    suspend fun insertMetadata(newMetadata: Metadata) {
        return metadataDao.insertMetadata(newMetadata)
    }

    /**
     * Save a parsed book with its chapters and metadata atomically.
     * Returns the resolved bookId.
     *
     * db.withTransaction allows atomicity.
     * https://developer.android.com/reference/androidx/room/RoomDatabaseKt?hl=en
     */
    suspend fun saveParsedBook(
        parsed: ParsedBook,
        chapters: List<ParsedChapter>
    ): Int = db.withTransaction {
        // Insert Book
        val existingId = bookDao.getBookIdBySource(parsed.sourceUrl)
        val bookId = if (existingId != null) {
            existingId
        } else {
            val rowId = bookDao.insertBook(
                Book(
                    title = parsed.title,
                    author = parsed.author,
                    sourceUrl = parsed.sourceUrl,
                    filePath = parsed.filePath,
                    coverImagePath = parsed.coverImagePath,
                    dateAdded = LocalDateTime.parse(parsed.dateAdded),
                    lastAccessed = null,
                    language = parsed.language,
                    isDownloaded = true,
                    description = parsed.description
                )
            )
            if (rowId <= 0L) {
                bookDao.getBookIdBySource(parsed.sourceUrl) ?: error("Could not resolve bookId")
            } else rowId.toInt()
        }

        // Insert Chapters
        val chapterEntities = chapters.map {
            Chapter(
                bookId = bookId,
                chapterNumber = it.chapterNumber,
                title = it.title,
                htmlPath = it.htmlPath!!,
                contentPreview = it.contentPreview,
                wordCount = it.wordCount,
                lastReadPos = null
            )
        }
        chapterDao.insertChapters(chapterEntities)

        // Insert Metadata
        val metadataEntities = parsed.metadataList.map {
            Metadata(bookId = bookId, key = it.key, value = it.value)
        }
        metadataDao.insertAllMetadata(metadataEntities)

        bookId
    }
}