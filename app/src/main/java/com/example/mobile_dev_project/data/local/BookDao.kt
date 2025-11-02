package com.example.mobile_dev_project.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mobile_dev_project.data.model.Book
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    // How to get the id of the new row
    // https://stackoverflow.com/questions/44364240/android-room-get-the-id-of-new-inserted-row-with-auto-generate
    @Insert
    suspend fun insertBook(book: Book): Long

    @Query("SELECT * FROM books WHERE title = :title")
    fun findBookByTitle(title: String): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE sourceUrl = :sourceUrl")
    fun findBookByUrl(sourceUrl: String): Flow<Book?>

    @Query("SELECT * FROM books WHERE bookId = :bookId")
    fun findBookById(bookId: Int): Flow<Book?>

    @Query("SELECT bookId FROM books WHERE sourceUrl = :sourceUrl LIMIT 1")
    suspend fun getBookIdBySource(sourceUrl: String): Int?

    @Query("DELETE FROM books WHERE title = :title")
    suspend fun deleteBook(title: String)

    @Query("SELECT * FROM books")
    fun getAllBook(): Flow<List<Book>>

    @Update
    suspend fun updateBook(book: Book)
}