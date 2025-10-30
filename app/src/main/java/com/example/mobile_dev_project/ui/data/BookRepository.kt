package com.example.mobile_dev_project.ui.data
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao,
    private val metadataDao: MetadataDao
) {
    val allBooks: Flow<List<Book>> = bookDao.getAllBook()


    fun findBook(title: String): Flow<List<Book>> {
        return bookDao.findBook(title)
    }

    suspend fun insertBook(newBook: Book) {
        bookDao.insertBook(newBook)
    }

    suspend fun deleteBook(title: String) {
        bookDao.deleteBook(title)
    }

    fun findChapters(bookId: Int): Flow<List<Chapter>>{
        return chapterDao.findChapters(bookId)
    }
    suspend fun insertChapter(newChapter: Chapter){
        return chapterDao.insertChapter(newChapter)
    }
    fun findMetadata(bookId: Int): Flow<List<Metadata>>{
        return metadataDao.findMetadata(bookId)
    }
    suspend fun insertMetadata(newMetadata: Metadata){
        return metadataDao.insertMetadata(newMetadata)
    }

}