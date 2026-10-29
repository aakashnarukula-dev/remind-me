package com.gurthuchey.design.model

import com.gurthuchey.design.icons.SymbolGlyph
import java.time.LocalDate

/** Keys equal the strings stored in Schedule.category (RemoteStore / Models). */
enum class Category(val key: String, val glyph: SymbolGlyph) {
    MEDICINE("medicine", SymbolGlyph.MEDICATION),
    SUPPLEMENT("supplement", SymbolGlyph.PILL),
    MEAL("meal", SymbolGlyph.RESTAURANT),
    DRINK("drink", SymbolGlyph.WATER_FULL),
    EXERCISE("exercise", SymbolGlyph.FITNESS_CENTER),
    APPOINTMENT("appointment", SymbolGlyph.EVENT),
    PAYMENT("payment", SymbolGlyph.PAYMENTS),
    TASK("task", SymbolGlyph.TASK_ALT),
    WAKE_UP("wake_up", SymbolGlyph.ALARM),
    CUSTOM("custom", SymbolGlyph.NOTIFICATIONS);

    companion object {
        fun fromKey(key: String?): Category {
            val k = key?.trim()?.lowercase() ?: return CUSTOM
            values().firstOrNull { it.key == k }?.let { return it }
            return when (k) {
                "bill", "bill_payment", "bills" -> PAYMENT
                "wakeup", "wake-up", "wake up" -> WAKE_UP
                else -> CUSTOM
            }
        }
    }
}

enum class Mode { CALL, TEXT }

enum class ReminderStatus { UPCOMING, PENDING, CALLING, RETRY, COMPLETED, MISSED, SKIPPED, NOT_TODAY, UNKNOWN }

/** [days]: Monday = bit 0 ... Sunday = bit 6. */
data class ReminderUi(
    val id: String,
    val title: String,
    val category: Category,
    val hour: Int,
    val minute: Int,
    val days: Int,
    val mode: Mode,
    val enabled: Boolean,
    val preMinutes: Int,
    val questionCount: Int,
    val status: ReminderStatus = ReminderStatus.UNKNOWN,
    val retryAt: Long = 0L,
)

data class SkipDays(val from: LocalDate, val until: LocalDate) {
    fun covers(d: LocalDate): Boolean = !d.isBefore(from) && !d.isAfter(until)
    val resumeOn: LocalDate get() = until.plusDays(1)
}
