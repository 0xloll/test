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

    suspend fun delete(recordId: Long) = recordDao.deleteById(recordId)
}


