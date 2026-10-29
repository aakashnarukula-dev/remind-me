package com.gurthuchey.design.model

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

enum class DayPart { MORNING, AFTERNOON, EVENING, NIGHT }

/**
 * Same boundaries as AppLanguage.timePeriod: morning 05:00-11:59, afternoon 12:00-15:59,
 * evening 16:00-19:00 (inclusive), night otherwise. Pass [minute] to resolve the 19:xx edge.
 */
fun dayPartOf(hour: Int, minute: Int = 0): DayPart {
    val m = hour.coerceIn(0, 23) * 60 + minute.coerceIn(0, 59)
    return when {
        m in 5 * 60 until 12 * 60 -> DayPart.MORNING
        m in 12 * 60 until 16 * 60 -> DayPart.AFTERNOON
        m in 16 * 60..19 * 60 -> DayPart.EVENING
        else -> DayPart.NIGHT
    }
}

sealed interface DayCard {
    data class NextUp(val reminder: ReminderUi, val minutesAway: Long) : DayCard
    object AllDone : DayCard
    data class Skipped(val skip: SkipDays) : DayCard
    object None : DayCard
}

data class DayView(
    val date: LocalDate,
    val sections: List<Pair<DayPart, List<ReminderUi>>>,
    val card: DayCard,
    val done: Int,
    val total: Int,
    val empty: Boolean,
)

object TodayModel {
    private val active = setOf(
        ReminderStatus.UPCOMING, ReminderStatus.PENDING, ReminderStatus.CALLING, ReminderStatus.RETRY,
    )

    fun build(
        reminders: List<ReminderUi>,
        date: LocalDate,
        now: LocalDateTime,
        skip: SkipDays?,
        showNextUp: Boolean,
    ): DayView {
        val bit = 1 shl (date.dayOfWeek.value - 1)
        val shown = reminders
            .filter { it.enabled && (it.days and bit) != 0 }
            .sortedWith(compareBy({ it.hour }, { it.minute }))
        val sections = DayPart.values()
            .map { part -> part to shown.filter { dayPartOf(it.hour, it.minute) == part } }
            .filter { it.second.isNotEmpty() }
        val card: DayCard = when {
            skip?.covers(date) == true -> DayCard.Skipped(skip)
            !showNextUp || date != now.toLocalDate() -> DayCard.None
            else -> {
                val next = shown.firstOrNull {
                    it.status in active && (it.status == ReminderStatus.CALLING ||
                        it.status == ReminderStatus.RETRY || !at(date, it).isBefore(now))
                }
                when {
                    next != null -> {
                        val mins = Duration.between(now.truncatedTo(ChronoUnit.MINUTES), at(date, next)).toMinutes()
                        DayCard.NextUp(next, maxOf(0L, mins))
                    }
                    shown.isNotEmpty() -> DayCard.AllDone
                    else -> DayCard.None
                }
            }
        }
        return DayView(
            date = date,
            sections = sections,
            card = card,
            done = shown.count { it.status == ReminderStatus.COMPLETED },
            total = shown.count { it.status != ReminderStatus.SKIPPED },
            empty = shown.isEmpty(),
        )
    }

    private fun at(date: LocalDate, r: ReminderUi): LocalDateTime = date.atTime(r.hour, r.minute)

    /** Sunday .. Saturday of the week containing [date]. */
    fun weekOf(date: LocalDate): List<LocalDate> {
        val sunday = date.minusDays((date.dayOfWeek.value % 7).toLong())
        return (0..6).map { sunday.plusDays(it.toLong()) }
    }
}
