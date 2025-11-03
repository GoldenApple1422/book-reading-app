package com.example.mobile_dev_project.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mobile_dev_project.data.model.Chapter
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Insert
    suspend fun insertChapter(chapter: Chapter)

    @Insert
    suspend fun insertChapters(chapters: List<Chapter>)

    @Update
    suspend fun updateChapter(chapter: Chapter)

    @Query("SELECT * FROM chapters WHERE bookId = :bookId")
    fun findChapters(bookId: Int): Flow<List<Chapter>>

    @Query("SELECT COUNT(*) FROM chapters WHERE bookId = :bookId ")
    suspend fun getChaptersSize(bookId: Int): Int
}