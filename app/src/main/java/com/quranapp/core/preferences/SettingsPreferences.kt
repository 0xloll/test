package com.quranapp.core.preferences

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.quranSettingsDataStore by preferencesDataStore(name = "quran_settings")

object SettingsKeys {
    val themeMode = stringPreferencesKey("theme_mode")
}

