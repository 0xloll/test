package com.quranapp.core.storage

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

data class ImportedAudio(val uri: Uri, val displayName: String)

object AudioImporter {
    private val supportedExtensions = setOf("mp3", "m4a")

    fun import(context: Context, uri: Uri): ImportedAudio? {
        val resolver = context.contentResolver
        return try {
            resolver.openFileDescriptor(uri, "r")?.use { } ?: return null

            val displayName = resolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')
                ?: "recording"

            val extension = displayName.substringAfterLast('.', "").lowercase()
            if (extension !in supportedExtensions) return null

            try {
                resolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Some providers allow reading but do not support persisted permissions.
            }

            ImportedAudio(uri, displayName)
        } catch (_: Exception) {
            null
        }
    }
}

