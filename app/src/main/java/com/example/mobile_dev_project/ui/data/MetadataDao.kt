package com.example.mobile_dev_project.ui.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao
interface MetadataDao {
    @Insert
    suspend fun insertMetadata(metadata: Metadata)

    @Insert
    suspend fun insertAllMetadata(metadata: List<Metadata>)

    @Query("SELECT * FROM metadatas WHERE bookId = :bookId")
    fun findMetadata(bookId: Int): Flow<List<Metadata>>
}