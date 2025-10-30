package com.example.mobile_dev_project.ui.data
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert
    suspend fun insertBook(book: Book)

    @Query("SELECT * FROM books WHERE title = :title")
    fun findBook(title: String): Flow<List<Book>>

    @Query("DELETE FROM books WHERE title = :title")
    suspend fun deleteBook(title: String)

    @Query("SELECT * FROM books")
    fun getAllBook():  Flow<List<Book>>
}