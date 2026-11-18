package com.quranapp.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks WHERE recordId = :recordId ORDER BY positionMs ASC")
    fun observeForRecord(recordId: Long): Flow<List<BookmarkEntity>>

    @Query("SELECT COUNT(*) FROM bookmarks WHERE recordId = :recordId")
    suspend fun countForRecord(recordId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bookmarks: List<BookmarkEntity>)

    @Query("DELETE FROM bookmarks")
    suspend fun deleteAll()

    @Query("UPDATE bookmarks SET name = :name WHERE id = :bookmarkId")
    suspend fun updateName(bookmarkId: Long, name: String)

    @Query("DELETE FROM bookmarks WHERE id IN (:bookmarkIds)")
    suspend fun deleteByIds(bookmarkIds: List<Long>)

    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun deleteById(bookmarkId: Long)
}


