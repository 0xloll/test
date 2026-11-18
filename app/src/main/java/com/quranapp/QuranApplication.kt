package com.quranapp

import android.app.Application
import androidx.room.Room
import com.quranapp.core.database.QuranDatabase
import com.quranapp.core.database.MIGRATION_1_2
import com.quranapp.core.library.RecordRepository
import com.quranapp.core.library.BookmarkRepository
import com.quranapp.core.library.SegmentRepository

class QuranApplication : Application() {
    val database: QuranDatabase by lazy {
        Room.databaseBuilder(this, QuranDatabase::class.java, "quranapp.db")
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    val recordRepository: RecordRepository by lazy {
        RecordRepository(database.recordDao())
    }

    val bookmarkRepository: BookmarkRepository by lazy {
        BookmarkRepository(database.bookmarkDao())
    }

    val segmentRepository: SegmentRepository by lazy {
        SegmentRepository(database.segmentDao())
    }
}


