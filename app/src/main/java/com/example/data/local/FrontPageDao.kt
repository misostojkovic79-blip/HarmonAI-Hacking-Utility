package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FrontPageDao {
    @Query("SELECT * FROM front_pages ORDER BY updatedAt DESC")
    fun getAllFrontPages(): Flow<List<FrontPageEntity>>

    @Query("SELECT * FROM front_pages WHERE id = :id LIMIT 1")
    suspend fun getFrontPageById(id: Long): FrontPageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFrontPage(entity: FrontPageEntity): Long

    @Query("DELETE FROM front_pages WHERE id = :id")
    suspend fun deleteFrontPageById(id: Long)
}
