package com.quranapp.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {
    @Query("SELECT * FROM records WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun observeDeleted(): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE id = :recordId LIMIT 1")
    fun observeById(recordId: Long): Flow<RecordEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: RecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<RecordEntity>)

    @Query("DELETE FROM records")
    suspend fun deleteAll()

    @Query("UPDATE records SET title = :title, description = :description, updatedAt = :updatedAt WHERE id = :recordId")
    suspend fun updateMetadata(recordId: Long, title: String, description: String?, updatedAt: Long)

    @Query("UPDATE records SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :recordId")
    suspend fun updateFavorite(recordId: Long, isFavorite: Boolean, updatedAt: Long)

    @Query("UPDATE records SET originalFileName = :originalFileName, audioUri = :audioUri, audioAvailability = :audioAvailability, updatedAt = :updatedAt WHERE id = :recordId")
    suspend fun updateAudio(recordId: Long, originalFileName: String, audioUri: String, audioAvailability: AudioAvailability, updatedAt: Long)

    @Query("UPDATE records SET audioAvailability = :audioAvailability, updatedAt = :updatedAt WHERE id = :recordId")
    suspend fun updateAvailability(recordId: Long, audioAvailability: AudioAvailability, updatedAt: Long)

    @Query("UPDATE records SET lastPositionMs = :positionMs, durationMs = :durationMs, lastPlayedAt = :lastPlayedAt, updatedAt = :updatedAt WHERE id = :recordId")
    suspend fun updatePlayback(recordId: Long, positionMs: Long, durationMs: Long?, lastPlayedAt: Long, updatedAt: Long)

    @Query("UPDATE records SET isDeleted = 1, deletedAt = :deletedAt, updatedAt = :deletedAt WHERE id = :recordId")
    suspend fun softDelete(recordId: Long, deletedAt: Long)

    @Query("UPDATE records SET isDeleted = 0, deletedAt = NULL, updatedAt = :updatedAt WHERE id = :recordId")
    suspend fun restore(recordId: Long, updatedAt: Long)

    @Query("DELETE FROM records WHERE id = :recordId")
    suspend fun deleteById(recordId: Long)
}


