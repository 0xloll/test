package com.quranapp.core.library

import com.quranapp.core.database.SegmentDao
import com.quranapp.core.database.SegmentEntity
import kotlinx.coroutines.flow.Flow
import com.quranapp.core.validation.SegmentValidator

class SegmentRepository(private val segmentDao: SegmentDao) {
    fun observeForRecord(recordId: Long): Flow<List<SegmentEntity>> = segmentDao.observeForRecord(recordId)

    suspend fun add(recordId: Long, startMs: Long, endMs: Long, name: String?): Long {
        require(SegmentValidator.isValid(startMs, endMs)) { "Segment range is invalid" }
        return segmentDao.insert(SegmentEntity(
            recordId = recordId,
            startMs = startMs,
            endMs = endMs,
            name = name?.ifBlank { null },
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        ))
    }

    suspend fun delete(segment: SegmentEntity) = segmentDao.deleteById(segment.id)

    suspend fun update(segment: SegmentEntity, name: String?, description: String?, startMs: Long, endMs: Long) {
        require(SegmentValidator.isValid(startMs, endMs)) { "Segment range is invalid" }
        segmentDao.update(segment.id, name?.ifBlank { null }, description?.ifBlank { null }, startMs, endMs, System.currentTimeMillis())
    }

    suspend fun duplicate(segment: SegmentEntity): Long = segmentDao.insert(
        segment.copy(id = 0, name = segment.name?.let { "$it (نسخة)" }, createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
    )

    suspend fun deleteAll(segments: List<SegmentEntity>) = segmentDao.deleteByIds(segments.map { it.id })
}

