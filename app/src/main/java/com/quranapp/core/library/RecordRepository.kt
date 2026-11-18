package com.quranapp.core.library

import com.quranapp.core.database.RecordDao
import com.quranapp.core.database.RecordEntity
import com.quranapp.core.database.AudioAvailability
import com.quranapp.core.storage.ImportedAudio
import kotlinx.coroutines.flow.Flow

class RecordRepository(private val recordDao: RecordDao) {
    fun observeRecords(): Flow<List<RecordEntity>> = recordDao.observeAll()

    suspend fun add(record: RecordEntity): Long = recordDao.insert(record)

    suspend fun addImportedAudio(audio: ImportedAudio, now: Long = System.currentTimeMillis()): Long {
        val title = audio.displayName.substringBeforeLast('.', audio.displayName)
            .ifBlank { audio.displayName }
        return add(
            RecordEntity(
                title = title,
                originalFileName = audio.displayName,
                audioUri = audio.uri.toString(),
                audioAvailability = AudioAvailability.AVAILABLE,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateMetadata(record: RecordEntity, title: String, description: String?) {
        recordDao.updateMetadata(record.id, title, description?.ifBlank { null }, System.currentTimeMillis())
    }

    suspend fun setFavorite(record: RecordEntity, isFavorite: Boolean) {
        recordDao.updateFavorite(record.id, isFavorite, System.currentTimeMillis())
    }

    suspend fun relinkAudio(record: RecordEntity, audio: ImportedAudio) {
        recordDao.updateAudio(
            recordId = record.id,
            originalFileName = audio.displayName,
            audioUri = audio.uri.toString(),
            audioAvailability = AudioAvailability.AVAILABLE,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun updateAvailability(record: RecordEntity, availability: AudioAvailability) {
        if (record.audioAvailability != availability) {
            recordDao.updateAvailability(record.id, availability, System.currentTimeMillis())
        }
    }

    suspend fun updatePlayback(recordId: Long, positionMs: Long, durationMs: Long?) {
        val now = System.currentTimeMillis()
        recordDao.updatePlayback(recordId, positionMs, durationMs, now, now)
    }

    fun observeDeleted(): Flow<List<RecordEntity>> = recordDao.observeDeleted()

    suspend fun softDelete(record: RecordEntity) = recordDao.softDelete(record.id, System.currentTimeMillis())

    suspend fun restore(record: RecordEntity) = recordDao.restore(record.id, System.currentTimeMillis())

    suspend fun delete(recordId: Long) = recordDao.deleteById(recordId)
}


