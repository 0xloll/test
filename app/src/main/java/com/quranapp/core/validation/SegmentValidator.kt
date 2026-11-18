package com.quranapp.core.validation

object SegmentValidator {
    fun isValid(startMs: Long, endMs: Long, durationMs: Long? = null): Boolean {
        if (startMs < 0 || endMs <= startMs) return false
        return durationMs == null || durationMs <= 0 || endMs <= durationMs
    }
}

