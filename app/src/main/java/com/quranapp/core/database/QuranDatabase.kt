package com.quranapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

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
}


