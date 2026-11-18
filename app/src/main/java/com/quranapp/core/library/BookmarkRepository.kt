package com.quranapp.core.library

import com.quranapp.core.database.BookmarkDao
import com.quranapp.core.database.BookmarkEntity
import kotlinx.coroutines.flow.Flow

class BookmarkRepository(private val bookmarkDao: BookmarkDao) {
    fun observeForRecord(recordId: Long): Flow<List<BookmarkEntity>> = bookmarkDao.observeForRecord(recordId)

    suspend fun add(recordId: Long, positionMs: Long, name: String? = null): Long = bookmarkDao.insert(
        BookmarkEntity(
            recordId = recordId,
            positionMs = positionMs,
            name = name ?: "Bookmark ${bookmarkDao.countForRecord(recordId) + 1}",
            createdAt = System.currentTimeMillis()
        )
    )

    suspend fun rename(bookmark: BookmarkEntity, name: String) = bookmarkDao.updateName(bookmark.id, name)

    suspend fun delete(bookmark: BookmarkEntity) = bookmarkDao.deleteById(bookmark.id)

    suspend fun deleteAll(bookmarks: List<BookmarkEntity>) = bookmarkDao.deleteByIds(bookmarks.map { it.id })
}

