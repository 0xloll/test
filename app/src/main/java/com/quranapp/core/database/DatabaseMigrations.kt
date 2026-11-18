package com.quranapp.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE records ADD COLUMN deletedAt INTEGER")
        database.execSQL("ALTER TABLE records ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
    }
}

