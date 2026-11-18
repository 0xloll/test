package com.quranapp.core.backup

import android.content.Context
import android.net.Uri
import com.quranapp.core.database.AudioAvailability
import com.quranapp.core.database.BookmarkEntity
import com.quranapp.core.database.QuranDatabase
import com.quranapp.core.database.RecordEntity
import com.quranapp.core.database.SegmentEntity
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.flow.first

object BackupManager {
    private const val CURRENT_VERSION = 1
    private const val MAX_BACKUP_BYTES = 10 * 1024 * 1024

    suspend fun exportSnapshot(context: Context, uri: Uri, database: QuranDatabase): Result<Unit> = runCatching {
        val records = database.recordDao().observeAll().first()
        val bookmarks = records.flatMap { database.bookmarkDao().observeForRecord(it.id).first() }
        val segments = records.flatMap { database.segmentDao().observeForRecord(it.id).first() }
        val payload = JSONObject().apply {
            put("schemaVersion", CURRENT_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("records", JSONArray(records.map { recordToJson(it) }))
            put("bookmarks", JSONArray(bookmarks.map { bookmarkToJson(it) }))
            put("segments", JSONArray(segments.map { segmentToJson(it) }))
        }
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(payload.toString(2).toByteArray(Charsets.UTF_8))
        } ?: error("Unable to open backup destination")
    }

    suspend fun restore(context: Context, uri: Uri, database: QuranDatabase): Result<Unit> = runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes().also { require(it.size <= MAX_BACKUP_BYTES) { "Backup is too large" } }
        } ?: error("Unable to open backup")
        val root = JSONObject(String(bytes, Charsets.UTF_8))
        require(root.optInt("schemaVersion", -1) == CURRENT_VERSION) { "Unsupported backup version" }
        val recordArray = root.optJSONArray("records") ?: error("Records are missing")
        val bookmarkArray = root.optJSONArray("bookmarks") ?: error("Bookmarks are missing")
        val segmentArray = root.optJSONArray("segments") ?: error("Segments are missing")
        val records = (0 until recordArray.length()).map { recordFromJson(recordArray.getJSONObject(it)) }
        val recordIds = records.map { it.id }.toSet()
        val bookmarks = (0 until bookmarkArray.length()).map { bookmarkFromJson(bookmarkArray.getJSONObject(it)) }
        val segments = (0 until segmentArray.length()).map { segmentFromJson(segmentArray.getJSONObject(it)) }
        require(bookmarks.all { it.recordId in recordIds }) { "Bookmark record reference is invalid" }
        require(segments.all { it.recordId in recordIds && it.endMs > it.startMs }) { "Segment data is invalid" }
        database.replaceAll(records, bookmarks, segments)
    }

    private fun recordToJson(record: RecordEntity) = JSONObject().apply {
        put("id", record.id); put("title", record.title); put("originalFileName", record.originalFileName)
        put("description", record.description); put("isFavorite", record.isFavorite)
        put("lastPositionMs", record.lastPositionMs); put("durationMs", record.durationMs)
        put("createdAt", record.createdAt); put("updatedAt", record.updatedAt); put("lastPlayedAt", record.lastPlayedAt)
    }

    private fun recordFromJson(json: JSONObject) = RecordEntity(
        id = json.getLong("id"), title = json.getString("title"), originalFileName = json.getString("originalFileName"),
        description = json.optString("description").ifBlank { null }, audioUri = null,
        audioAvailability = AudioAvailability.MISSING, isFavorite = json.optBoolean("isFavorite"),
        lastPositionMs = json.optLong("lastPositionMs"), durationMs = json.optLong("durationMs").takeIf { json.has("durationMs") && !json.isNull("durationMs") },
        createdAt = json.getLong("createdAt"), updatedAt = json.getLong("updatedAt"),
        lastPlayedAt = json.optLong("lastPlayedAt").takeIf { json.has("lastPlayedAt") && !json.isNull("lastPlayedAt") },
        deletedAt = null, isDeleted = false
    )

    private fun bookmarkToJson(item: BookmarkEntity) = JSONObject().apply { put("id", item.id); put("recordId", item.recordId); put("positionMs", item.positionMs); put("name", item.name); put("createdAt", item.createdAt) }
    private fun bookmarkFromJson(json: JSONObject) = BookmarkEntity(json.getLong("id"), json.getLong("recordId"), json.getLong("positionMs"), json.getString("name"), json.getLong("createdAt"))
    private fun segmentToJson(item: SegmentEntity) = JSONObject().apply { put("id", item.id); put("recordId", item.recordId); put("startMs", item.startMs); put("endMs", item.endMs); put("name", item.name); put("description", item.description); put("createdAt", item.createdAt); put("updatedAt", item.updatedAt) }
    private fun segmentFromJson(json: JSONObject) = SegmentEntity(json.getLong("id"), json.getLong("recordId"), json.getLong("startMs"), json.getLong("endMs"), json.optString("name").ifBlank { null }, json.optString("description").ifBlank { null }, json.getLong("createdAt"), json.getLong("updatedAt"))
}

