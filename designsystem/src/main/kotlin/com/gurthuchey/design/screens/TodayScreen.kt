package com.gurthuchey.design.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.components.DayCards
import com.gurthuchey.design.components.ReminderRow
import com.gurthuchey.design.components.SectionHeader
import com.gurthuchey.design.components.WeekStrip
import com.gurthuchey.design.model.DayCard
import com.gurthuchey.design.model.DayView
import com.gurthuchey.design.model.ReminderStatus
import com.gurthuchey.design.model.ReminderUi
import com.gurthuchey.design.model.SkipDays
import com.gurthuchey.design.model.TodayModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Everything the Today screen draws. [day] comes from [TodayModel.build] for [selected]. */
data class DayViewState(
    val today: LocalDate,
    val selected: LocalDate,
    val now: LocalDateTime,
    val skip: SkipDays?,
    val day: DayView,
)

private val stillActive = setOf(ReminderStatus.CALLING, ReminderStatus.RETRY, ReminderStatus.PENDING)

/** Past days fade, and on today a reminder fades once its time has passed and it needs nothing more. */
internal fun isFaded(r: ReminderUi, date: LocalDate, today: LocalDate, now: LocalDateTime): Boolean = when {
    date.isBefore(today) -> true
    date.isAfter(today) -> false
    else -> date.atTime(r.hour, r.minute).isBefore(now) && r.status !in stillActive
}

internal fun dayTitleKey(date: LocalDate, today: LocalDate): String =
    if (date == today) "Today" else when (date.dayOfWeek!!) {
        DayOfWeek.MONDAY -> "Monday"
        DayOfWeek.TUESDAY -> "Tuesday"
        DayOfWeek.WEDNESDAY -> "Wednesday"
        DayOfWeek.THURSDAY -> "Thursday"
        DayOfWeek.FRIDAY -> "Friday"
        DayOfWeek.SATURDAY -> "Saturday"
        DayOfWeek.SUNDAY -> "Sunday"
    }

/**
 * Shared Today screen. [onStatus] null makes status badges read-only (they are only interactive
 * on today). [header] sits under the title (Admin: member chips and status line); [banner] sits
 * under the week strip (member: missing-permission card). [showNextUp] false hides the Next up /
 * All done card but keeps the skipped-day card.
 */
@Composable
fun TodayScreen(
    state: DayViewState,
    onSelectDate: (LocalDate) -> Unit,
    onOpen: (String) -> Unit,
    onStatus: ((String) -> Unit)?,
    onDone: (String) -> Unit,
    onSkipToday: (String) -> Unit,
    onResume: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(),
    showNextUp: Boolean = true,
    header: @Composable () -> Unit = {},
    banner: @Composable () -> Unit = {},
) {
    val s = LocalStrings.current
    val day = state.day
    val isToday = state.selected == state.today
    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        modifier = modifier.fillMaxSize().testTag("todayList"),
    ) {
        item(key = "title") {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)) {
                Text(
                    s.get(dayTitleKey(state.selected, state.today)),
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).format(state.selected),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item(key = "header") { header() }
        item(key = "week") {
            WeekStrip(
                week = TodayModel.weekOf(state.selected),
                selected = state.selected,
                today = state.today,
                skip = state.skip,
                onSelect = onSelectDate,
                onSwipeWeek = { onSelectDate(state.selected.plusWeeks(it.toLong())) },
            )
        }
        item(key = "banner") { banner() }
        val card = day.card
        if (card is DayCard.Skipped || (showNextUp && card != DayCard.None)) {
            item(key = "card") {
                DayCards(
                    card = card,
                    done = day.done,
                    total = day.total,
                    onDone = { (card as? DayCard.NextUp)?.let { onDone(it.reminder.id) } },
                    onSkipToday = { (card as? DayCard.NextUp)?.let { onSkipToday(it.reminder.id) } },
                    onResume = onResume,
                    today = state.today,
                )
            }
        }
        if (day.empty) {
            item(key = "empty") {
                Text(
                    s.get(if (isToday) "No reminders scheduled today." else "No reminders on this day."),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp),
                )
            }
        }
        day.sections.forEach { (part, reminders) ->
            item(key = "part-${part.name}") {
                Column(Modifier.animateItem()) { SectionHeader(part) }
            }
            reminders.forEach { r ->
                item(key = "r-${r.id}") {
                    ReminderRow(
                        reminder = r,
                        faded = isFaded(r, state.selected, state.today, state.now),
                        onClick = { onOpen(r.id) },
                        onStatusClick = if (isToday && onStatus != null) ({ onStatus(r.id) }) else null,
                        modifier = Modifier.animateItem().testTag("row-${r.id}"),
                    )
                }
            }
        }
        // Room for the extended FAB so the last row can scroll above it.
        item(key = "fabSpace") { Spacer(Modifier.height(88.dp)) }
    }
}

/** Arrangement shared by the list screens. */
internal val ListGap = Arrangement.spacedBy(8.dp)
