package com.quranapp.core.player

import android.content.Context
import android.content.ComponentName
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import androidx.media3.common.MediaItem
import com.quranapp.core.database.RecordEntity
import com.quranapp.core.database.SegmentEntity

class AudioPlayerController(context: Context) {
    private val controllerFuture: ListenableFuture<MediaController> = MediaController.Builder(
        context,
        SessionToken(context, ComponentName(context, PlaybackService::class.java))
    ).buildAsync()
    private var controller: MediaController? = null

    init {
        controllerFuture.addListener({ controller = controllerFuture.get() }, context.mainExecutor)
    }

    val isPlaying: Boolean get() = controller?.isPlaying == true
    val positionMs: Long get() = controller?.currentPosition?.coerceAtLeast(0) ?: 0
    val durationMs: Long get() = controller?.duration?.takeIf { it > 0 } ?: 0

    private fun setMedia(uri: String, positionMs: Long = 0) {
        controller?.setMediaItem(MediaItem.fromUri(uri), positionMs)
        controller?.prepare()
        controller?.play()
    }

    fun play(record: RecordEntity): Boolean {
        val uri = record.audioUri ?: return false
        setMedia(uri, record.lastPositionMs)
        return true
    }

    fun playSegment(record: RecordEntity, segment: SegmentEntity): Boolean {
        val uri = record.audioUri ?: return false
        setMedia(uri, segment.startMs)
        return true
    }

    fun toggle() {
        controller?.let { if (it.isPlaying) it.pause() else it.play() }
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0))
    }

    fun skipBy(deltaMs: Long) {
        seekTo(positionMs + deltaMs)
    }

    fun setSpeed(speed: Float) {
        controller?.setPlaybackSpeed(speed)
    }

    fun setRepeatOne(enabled: Boolean) {
        controller?.repeatMode = if (enabled) androidx.media3.common.Player.REPEAT_MODE_ONE else androidx.media3.common.Player.REPEAT_MODE_OFF
    }

    fun stop() {
        controller?.stop()
    }

    fun release() {
        controller?.release()
        MediaController.releaseFuture(controllerFuture)
    }
}

