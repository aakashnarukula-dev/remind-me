package com.gurthuchey.design.screens

import com.gurthuchey.design.Strings
import com.gurthuchey.design.model.Category
import com.gurthuchey.design.model.Mode
import com.gurthuchey.design.model.ReminderStatus
import com.gurthuchey.design.model.ReminderUi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class ScreenHelpersTest {
    private fun r(hour: Int, status: ReminderStatus) = ReminderUi(
        id = "x", title = "x", category = Category.MEDICINE, hour = hour, minute = 0, days = 0b1111111,
        mode = Mode.CALL, enabled = true, preMinutes = 0, questionCount = 1, status = status,
    )

    private val today = LocalDate.of(2026, 10, 12)
    private val now = LocalDateTime.of(2026, 10, 12, 12, 0)

    @Test fun dayLettersComeFromTranslatedNames() {
        assertEquals(listOf("M", "T", "W", "T", "F", "S", "S"),
            listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday").map(::firstGrapheme))
        assertEquals("సో", firstGrapheme("సోమవారం"))
        assertEquals("मं", firstGrapheme("मंगलवार"))
        assertEquals("", firstGrapheme(""))
    }

    @Test fun pastItemsFade() {
        assertTrue(isFaded(r(8, ReminderStatus.COMPLETED), today, today, now))
        assertFalse(isFaded(r(8, ReminderStatus.RETRY), today, today, now))
        assertFalse(isFaded(r(8, ReminderStatus.PENDING), today, today, now))
        assertFalse(isFaded(r(18, ReminderStatus.UPCOMING), today, today, now))
        assertTrue(isFaded(r(18, ReminderStatus.UNKNOWN), today.minusDays(1), today, now))
        assertFalse(isFaded(r(6, ReminderStatus.UNKNOWN), today.plusDays(1), today, now))
    }

    @Test fun titleIsTodayOrWeekday() {
        assertEquals("Today", dayTitleKey(today, today))
        assertEquals("Tuesday", dayTitleKey(today.plusDays(1), today))
    }

    @Test fun daysTextIsMondayFirst() {
        val s = Strings { it }
        assertEquals("Every day", daysText(0b1111111, s))
        assertEquals("Mon, Wed, Sun", daysText(0b1000101, s))
        assertEquals("No days", daysText(0, s))
    }
}
