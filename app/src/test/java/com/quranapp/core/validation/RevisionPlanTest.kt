package com.quranapp.core.validation

import com.quranapp.core.database.SegmentEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class RevisionPlanTest {
    @Test fun ordersSegmentsByTimelineNotSelectionOrder() {
        val late = SegmentEntity(2, 1, 9_000, 12_000, createdAt = 1, updatedAt = 1)
        val early = SegmentEntity(1, 1, 1_000, 4_000, createdAt = 1, updatedAt = 1)
        assertEquals(listOf(early, late), RevisionPlan.orderedSegments(listOf(late, early)))
    }

    @Test fun repeatCountNeverReturnsZero() {
        assertEquals(1, RevisionPlan.repeatCount(0))
        assertEquals(3, RevisionPlan.repeatCount(3))
    }
}

