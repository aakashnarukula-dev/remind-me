package com.gurthuchey.design.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.icons.Symbol
import com.gurthuchey.design.icons.SymbolGlyph
import com.gurthuchey.design.model.SkipDays
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private fun utcDate(ms: Long): LocalDate = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()

/** Dates from [today] to today+59 only, so any chosen range is at most 60 days. */
@OptIn(ExperimentalMaterial3Api::class)
internal fun skipSelectableDates(today: LocalDate): SelectableDates = object : SelectableDates {
    private val last = today.plusDays(59)
    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        val d = utcDate(utcTimeMillis)
        return !d.isBefore(today) && !d.isAfter(last)
    }
    override fun isSelectableYear(year: Int): Boolean = year in today.year..last.year
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkipSheet(
    active: SkipDays?,
    today: LocalDate,
    onSkipToday: () -> Unit,
    onChooseDays: (LocalDate, LocalDate) -> Unit,
    onResume: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    var picking by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.navigationBarsPadding()) {
            Text(
                strings.get("Skip reminders"),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            sheetRow(SymbolGlyph.PAUSE_CIRCLE, strings.get("Skip today"), onSkipToday)
            sheetRow(SymbolGlyph.CALENDAR_MONTH, strings.get("Choose days")) { picking = true }
            if (active != null) sheetRow(SymbolGlyph.PLAY_CIRCLE, strings.get("Resume reminders"), onResume)
        }
    }
    if (picking) {
        val state = rememberDateRangePickerState(selectableDates = skipSelectableDates(today))
        val start = state.selectedStartDateMillis
        val end = state.selectedEndDateMillis
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton(
                    enabled = start != null && end != null,
                    onClick = {
                        if (start != null && end != null) {
                            picking = false
                            onChooseDays(utcDate(start), utcDate(end))
                        }
                    },
                ) { Text(strings.get("Skip reminders")) }
            },
            dismissButton = { TextButton(onClick = { picking = false }) { Text(strings.get("Cancel")) } },
        ) {
            DateRangePicker(state = state, title = { Text(strings.get("Choose days"), Modifier.padding(start = 24.dp, top = 16.dp)) })
        }
    }
}

@Composable
private fun sheetRow(glyph: SymbolGlyph, label: String, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { Symbol(glyph) },
        headlineContent = { Text(label) },
    )
}
