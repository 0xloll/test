package com.quranapp.core.database

import androidx.room.TypeConverter

class DatabaseConverters {
    @TypeConverter
    fun fromAudioAvailability(value: AudioAvailability): String = value.name

    @TypeConverter
    fun toAudioAvailability(value: String): AudioAvailability =
        runCatching { AudioAvailability.valueOf(value) }.getOrDefault(AudioAvailability.UNKNOWN)
}

