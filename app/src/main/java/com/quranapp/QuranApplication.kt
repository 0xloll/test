package com.quranapp

import android.app.Application
import androidx.room.Room
import com.quranapp.core.database.QuranDatabase
import com.quranapp.core.library.RecordRepository

class QuranApplication : Application() {
    val database: QuranDatabase by lazy {
        Room.databaseBuilder(this, QuranDatabase::class.java, "quranapp.db").build()
    }

    val recordRepository: RecordRepository by lazy {
        RecordRepository(database.recordDao())
    }
}

