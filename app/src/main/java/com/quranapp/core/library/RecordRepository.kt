package com.quranapp.core.library

import com.quranapp.core.database.RecordDao
import com.quranapp.core.database.RecordEntity
import kotlinx.coroutines.flow.Flow

class RecordRepository(private val recordDao: RecordDao) {
    fun observeRecords(): Flow<List<RecordEntity>> = recordDao.observeAll()

    suspend fun add(record: RecordEntity): Long = recordDao.insert(record)

    suspend fun delete(recordId: Long) = recordDao.deleteById(recordId)
}

