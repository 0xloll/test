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

    @Query("DELETE FROM segments WHERE id = :segmentId")
    suspend fun deleteById(segmentId: Long)
}

