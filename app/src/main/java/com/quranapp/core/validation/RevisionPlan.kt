package com.quranapp.core.validation

import com.quranapp.core.database.SegmentEntity

object RevisionPlan {
    fun orderedSegments(segments: List<SegmentEntity>): List<SegmentEntity> = segments.sortedWith(compareBy({ it.startMs }, { it.endMs }, { it.id }))

    fun repeatCount(value: Int): Int = value.coerceAtLeast(1)
}

