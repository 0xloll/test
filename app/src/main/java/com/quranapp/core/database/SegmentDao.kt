package com.quranapp.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SegmentDao {
    @Query("SELECT * FROM segments WHERE recordId = :recordId ORDER BY startMs ASC")
    fun observeForRecord(recordId: Long): Flow<List<SegmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(segment: SegmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(segments: List<SegmentEntity>)

    @Query("DELETE FROM segments")
    suspend fun deleteAll()

    @Query("UPDATE segments SET name = :name, description = :description, startMs = :startMs, endMs = :endMs, updatedAt = :updatedAt WHERE id = :segmentId")
    suspend fun update(segmentId: Long, name: String?, description: String?, startMs: Long, endMs: Long, updatedAt: Long)

    @Query("DELETE FROM segments WHERE id = :segmentId")
    suspend fun deleteById(segmentId: Long)

    @Query("DELETE FROM segments WHERE id IN (:segmentIds)")
    suspend fun deleteByIds(segmentIds: List<Long>)
}


