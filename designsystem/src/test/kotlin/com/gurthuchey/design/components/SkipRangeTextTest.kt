package com.gurthuchey.design.components

import com.gurthuchey.design.Strings
import com.gurthuchey.design.model.SkipDays
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class SkipRangeTextTest {
    private val english = Strings { it }
    private val today = LocalDate.of(2026, 10, 12)

    @Test fun todayOnlySkipSaysBackTomorrow() {
        assertEquals("Today only · back tomorrow", skipRangeText(SkipDays(today, today), today, english, Locale.UK))
    }

    @Test fun otherSingleDayShowsTheDateOnce() {
        val day = LocalDate.of(2026, 10, 14)
        assertEquals("14 Oct · back on 15 Oct", skipRangeText(SkipDays(day, day), today, english, Locale.UK))
    }

    @Test fun rangeShowsBothEnds() {
        assertEquals(
            "12 Oct – 16 Oct · back on 17 Oct",
            skipRangeText(SkipDays(today, LocalDate.of(2026, 10, 16)), today, english, Locale.UK),
        )
    }

    @Test fun translatedKeysAreUsed() {
        val te = Strings { if (it == "%s · back on %s") "%s · %s న మళ్లీ" else it }
        val day = LocalDate.of(2026, 10, 14)
        assertEquals("14 Oct · 15 Oct న మళ్లీ", skipRangeText(SkipDays(day, day), today, te, Locale.UK))
    }
}
