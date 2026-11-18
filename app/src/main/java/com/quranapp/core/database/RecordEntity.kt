package com.quranapp.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "records")
data class RecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val originalFileName: String,
    val description: String? = null,
    val audioUri: String? = null,
    val audioAvailability: AudioAvailability = AudioAvailability.UNKNOWN,
    val isFavorite: Boolean = false,
    val lastPositionMs: Long = 0,
    val durationMs: Long? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val lastPlayedAt: Long? = null,
    val deletedAt: Long? = null,
    val isDeleted: Boolean = false
)


