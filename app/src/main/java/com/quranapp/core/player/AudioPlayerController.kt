package com.quranapp.core.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.quranapp.core.database.RecordEntity
import com.quranapp.core.database.SegmentEntity

class AudioPlayerController(context: Context) {
    private val player = ExoPlayer.Builder(context).build()

    val isPlaying: Boolean get() = player.isPlaying
    val positionMs: Long get() = player.currentPosition.coerceAtLeast(0)
    val durationMs: Long get() = player.duration.takeIf { it > 0 } ?: 0

    fun play(record: RecordEntity): Boolean {
        val uri = record.audioUri ?: return false
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        if (record.lastPositionMs > 0) player.seekTo(record.lastPositionMs)
        player.play()
        return true
    }

    fun playSegment(record: RecordEntity, segment: SegmentEntity): Boolean {
        val uri = record.audioUri ?: return false
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.seekTo(segment.startMs)
        player.play()
        return true
    }

    fun toggle() {
        if (player.isPlaying) player.pause() else player.play()
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs.coerceAtLeast(0))
    }

    fun skipBy(deltaMs: Long) {
        seekTo(positionMs + deltaMs)
    }

    fun release() = player.release()
}

