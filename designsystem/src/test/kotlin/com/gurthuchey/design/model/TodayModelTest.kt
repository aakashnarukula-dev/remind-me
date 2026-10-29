package com.gurthuchey.design.model

import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayModelTest {
    private val d = LocalDate.of(2026, 10, 12) // Monday
    private fun now(h: Int, m: Int, date: LocalDate = d) = date.atTime(h, m)

    private fun r(
        id: String, h: Int, m: Int = 0, status: ReminderStatus = ReminderStatus.UPCOMING,
        days: Int = 0b1111111, enabled: Boolean = true,
    ) = ReminderUi(id, id, Category.MEDICINE, h, m, days, Mode.CALL, enabled, 0, 0, status)

    private fun build(rs: List<ReminderUi>, now: LocalDateTime, date: LocalDate = d, skip: SkipDays? = null, next: Boolean = true) =
        TodayModel.build(rs, date, now, skip, next)

    @Test fun nextUpIsFirstUpcomingAfterNow() {
        val v = build(listOf(r("a", 13, status = ReminderStatus.COMPLETED), r("b", 18), r("c", 19)), now(17, 20))
        val c = v.card as DayCard.NextUp
        assertEquals("b", c.reminder.id)
        assertEquals(40L, c.minutesAway)
    }

    @Test fun retryBeatsLaterUpcoming() {
        val v = build(listOf(r("a", 17, status = ReminderStatus.RETRY), r("b", 18)), now(17, 20))
        val c = v.card as DayCard.NextUp
        assertEquals("a", c.reminder.id)
        assertEquals(0L, c.minutesAway)
    }

    @Test fun allDoneShowsAllDoneCard() {
        val v = build(listOf(r("a", 8, status = ReminderStatus.COMPLETED), r("b", 9, status = ReminderStatus.MISSED)), now(20, 0))
        assertEquals(DayCard.AllDone, v.card)
    }

    @Test fun noRemindersGivesEmptyState() {
        val v = build(emptyList(), now(10, 0))
        assertEquals(DayCard.None, v.card)
        assertTrue(v.empty)
    }

    @Test fun skippedDayShowsSkippedCard() {
        val skip = SkipDays(LocalDate.of(2026, 10, 16), LocalDate.of(2026, 10, 17))
        val date = LocalDate.of(2026, 10, 16)
        val v = build(listOf(r("a", 9)), now(8, 0, date), date, skip)
        assertEquals(DayCard.Skipped(skip), v.card)
        assertEquals(LocalDate.of(2026, 10, 18), skip.resumeOn)
    }

    @Test fun otherDayHasNoNextUp() {
        val v = build(listOf(r("a", 9)), now(8, 0), d.plusDays(1))
        assertEquals(DayCard.None, v.card)
    }

    @Test fun adminNeverShowsNextUp() {
        assertEquals(DayCard.None, build(listOf(r("a", 9)), now(8, 0), next = false).card)
    }

    @Test fun progressCountsDoneOverNonSkipped() {
        val rs = (0 until 13).map {
            val s = when {
                it < 4 -> ReminderStatus.COMPLETED
                it < 6 -> ReminderStatus.SKIPPED
                else -> ReminderStatus.UPCOMING
            }
            r("r$it", 6 + it, status = s)
        }
        val v = build(rs, now(5, 0))
        assertEquals(4, v.done)
        assertEquals(11, v.total)
        assertFalse(v.empty)
    }

    @Test fun sectionsGroupByDayPartInOrder() {
        val v = build(listOf(r("n", 22), r("m", 7), r("e", 17), r("a", 13)), now(5, 0))
        assertEquals(listOf(DayPart.MORNING, DayPart.AFTERNOON, DayPart.EVENING, DayPart.NIGHT), v.sections.map { it.first })
        assertEquals(DayPart.EVENING, dayPartOf(19, 0))
        assertEquals(DayPart.NIGHT, dayPartOf(19, 1))
        assertEquals(DayPart.NIGHT, dayPartOf(4, 59))
        assertEquals(DayPart.MORNING, dayPartOf(5))
    }

    @Test fun disabledAndOffDayRemindersAreHidden() {
        val mondayOnly = 0b0000001
        val tuesdayOnly = 0b0000010
        val v = build(
            listOf(r("on", 9, days = mondayOnly), r("off", 10, enabled = false), r("tue", 11, days = tuesdayOnly)),
            now(5, 0),
        )
        assertEquals(listOf("on"), v.sections.flatMap { it.second }.map { it.id })
        assertEquals(1, v.total)
    }

    @Test fun rollsToNextDayAtMidnight() {
        val rs = listOf(r("a", 6), r("b", 23, 55))
        val before = build(rs, now(23, 59))
        val d2 = d.plusDays(1)
        val after = build(rs, now(0, 1, d2), d2)
        assertEquals(d, before.date)
        assertEquals(d2, after.date)
        assertEquals(DayCard.AllDone, before.card)
        assertEquals("a", (after.card as DayCard.NextUp).reminder.id)
    }

    @Test fun carriedRetryIsNotNextUpForNewDay() {
        val d2 = d.plusDays(1)
        val rs = listOf(r("a", 6), r("b", 23, 55))
        val c = build(rs, now(0, 1, d2), d2).card as DayCard.NextUp
        assertEquals("a", c.reminder.id)
        assertEquals(ReminderStatus.UPCOMING, c.reminder.status)
        assertEquals(359L, c.minutesAway)
    }

    @Test fun unknownCategoryFallsBackToCustom() {
        assertEquals(Category.CUSTOM, Category.fromKey("garden"))
        assertEquals(Category.CUSTOM, Category.fromKey(null))
        assertEquals(Category.PAYMENT, Category.fromKey("Bill"))
        assertEquals(Category.WAKE_UP, Category.fromKey("wake_up"))
        assertEquals(Category.WAKE_UP, Category.fromKey("wakeup"))
    }

    @Test fun weekStartsOnSunday() {
        val w = TodayModel.weekOf(LocalDate.of(2026, 10, 14))
        assertEquals(LocalDate.of(2026, 10, 11), w.first())
        assertEquals(LocalDate.of(2026, 10, 17), w.last())
        assertEquals(7, w.size)
        assertEquals(LocalDate.of(2026, 10, 11), TodayModel.weekOf(LocalDate.of(2026, 10, 11)).first())
    }
}
