package com.example.mobile_dev_project.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.mobile_dev_project.data.model.Metadata

@Dao
interface MetadataDao {
    @Insert
    suspend fun insertMetadata(metadata: Metadata)

    @Insert
    suspend fun insertAllMetadata(metadata: List<Metadata>)

    @Query("SELECT * FROM metadatas WHERE bookId = :bookId")
    suspend fun findMetadata(bookId: Int): List<Metadata>
}