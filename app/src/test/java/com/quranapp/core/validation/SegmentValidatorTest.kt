package com.quranapp.core.validation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SegmentValidatorTest {
    @Test fun acceptsPositiveRangeWithinDuration() {
        assertTrue(SegmentValidator.isValid(1_000, 5_000, 10_000))
    }

    @Test fun rejectsReversedNegativeAndOutOfBoundsRanges() {
        assertFalse(SegmentValidator.isValid(-1, 5_000))
        assertFalse(SegmentValidator.isValid(5_000, 5_000))
        assertFalse(SegmentValidator.isValid(1_000, 12_000, 10_000))
    }
}

