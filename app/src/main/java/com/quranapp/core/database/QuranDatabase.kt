package com.quranapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.Transaction

@Database(
    entities = [RecordEntity::class, BookmarkEntity::class, SegmentEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(DatabaseConverters::class)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun segmentDao(): SegmentDao

    @Transaction
    suspend fun replaceAll(records: List<RecordEntity>, bookmarks: List<BookmarkEntity>, segments: List<SegmentEntity>) {
        bookmarkDao().deleteAll()
        segmentDao().deleteAll()
        recordDao().deleteAll()
        recordDao().insertAll(records)
        bookmarkDao().insertAll(bookmarks)
        segmentDao().insertAll(segments)
    }
}


