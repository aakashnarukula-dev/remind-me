package com.gurthuchey.design.screens

import android.text.format.DateFormat
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.components.ConfirmDialog
import com.gurthuchey.design.components.SettingsRow
import com.gurthuchey.design.icons.Symbol
import com.gurthuchey.design.icons.SymbolGlyph
import com.gurthuchey.design.model.Category
import com.gurthuchey.design.model.DraftError
import com.gurthuchey.design.model.DraftLimits
import com.gurthuchey.design.model.Mode
import com.gurthuchey.design.model.ReminderDraft
import com.gurthuchey.design.model.validate

private val DayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

private fun categoryLabel(c: Category) = when (c) {
    Category.MEDICINE -> "Medicine"
    Category.SUPPLEMENT -> "Supplement"
    Category.MEAL -> "Meal"
    Category.DRINK -> "Drink"
    Category.EXERCISE -> "Exercise"
    Category.APPOINTMENT -> "Appointment"
    Category.PAYMENT -> "Payment"
    Category.TASK -> "Task"
    Category.WAKE_UP -> "Wake up"
    Category.CUSTOM -> "Custom"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderEditor(
    draft: ReminderDraft,
    onChange: (ReminderDraft) -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)?,
    onOpenQuestions: () -> Unit,
    onDismiss: () -> Unit,
) {
    val s = LocalStrings.current
    val errors = remember(draft) { draft.validate() }
    var titleTouched by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var leadMenu by rememberSaveable { mutableStateOf(false) }
    val saveEnabled = errors.isEmpty()
    val titleError = titleTouched && (DraftError.TITLE_EMPTY in errors)
    val tooLong = DraftError.TITLE_TOO_LONG in errors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Only as tall as its content, opened fully to that height; the fields scroll only when
        // they do not fit. The sheet's default content insets include the IME, so the keyboard
        // pushes the content up instead of covering the title field.
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(Modifier.fillMaxWidth().testTag("editorSheet")) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDismiss) { Symbol(SymbolGlyph.CLOSE, contentDescription = s.get("Close")) }
                Text(
                    s.get(if (draft.isNew) "New reminder" else "Edit reminder"),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                if (onDelete != null) {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Symbol(SymbolGlyph.MORE_VERT, contentDescription = s.get("More options"))
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(s.get("Delete")) },
                                leadingIcon = { Symbol(SymbolGlyph.DELETE) },
                                onClick = { showMenu = false; confirmDelete = true },
                            )
                        }
                    }
                }
                Button(
                    onClick = onSave,
                    enabled = saveEnabled,
                    modifier = Modifier.testTag("editorSave"),
                ) { Text(s.get("Save")) }
            }
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                OutlinedTextField(
                    value = draft.title,
                    onValueChange = { titleTouched = true; onChange(draft.copy(title = it.take(DraftLimits.TITLE_MAX))) },
                    modifier = Modifier.fillMaxWidth().testTag("editorTitle"),
                    label = {
                        Text(s.get(if (draft.category == Category.MEDICINE) "Medicine name" else "Reminder title"))
                    },
                    singleLine = true,
                    isError = titleError || tooLong,
                    supportingText = {
                        when {
                            tooLong -> Text(s.get("Too long"))
                            titleError -> Text(s.get("Enter reminder title"))
                        }
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )

                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Category.values().forEach { c ->
                        FilterChip(
                            selected = draft.category == c,
                            onClick = {
                                onChange(
                                    draft.copy(
                                        category = c,
                                        preMinutes = if (c == Category.MEDICINE) draft.preMinutes else 0,
                                    ),
                                )
                            },
                            label = { Text(s.get(categoryLabel(c))) },
                            leadingIcon = { Symbol(c.glyph, size = 18.dp, filled = draft.category == c) },
                            modifier = Modifier.testTag("category-${c.key}"),
                        )
                    }
                }

                val context = LocalContext.current
                val is24 = DateFormat.is24HourFormat(context)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = { showTime = true },
                        label = { Text(timeText(draft.hour, draft.minute, is24), style = MaterialTheme.typography.titleMedium) },
                        leadingIcon = { Symbol(SymbolGlyph.SCHEDULE, size = 18.dp) },
                        modifier = Modifier.testTag("editorTime"),
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(s.get("Repeat"), style = MaterialTheme.typography.titleSmall)
                    val all = draft.days == DraftLimits.EVERY_DAY
                    FilterChip(
                        selected = all,
                        onClick = { onChange(draft.copy(days = if (all) 0 else DraftLimits.EVERY_DAY)) },
                        label = { Text(s.get("Every day")) },
                        leadingIcon = if (all) ({ Symbol(SymbolGlyph.CHECK, size = 18.dp) }) else null,
                        modifier = Modifier.testTag("everyDay"),
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (i in 0..6) {
                        val on = draft.days and (1 shl i) != 0
                        val name = s.get(DayNames[i])
                        FilledIconToggleButton(
                            checked = on,
                            onCheckedChange = { onChange(draft.copy(days = draft.days xor (1 shl i))) },
                            modifier = Modifier.size(40.dp).testTag("day-toggle-$i").semantics { contentDescription = name },
                            colors = IconButtonDefaults.filledIconToggleButtonColors(),
                        ) { Text(firstGrapheme(name), style = MaterialTheme.typography.labelLarge) }
                    }
                }
                if (DraftError.NO_DAYS in errors) {
                    Text(s.get("Choose at least one day"), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = draft.mode == Mode.CALL,
                        onClick = { onChange(draft.copy(mode = Mode.CALL)) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        icon = { SegmentedButtonDefaults.Icon(draft.mode == Mode.CALL) { Symbol(SymbolGlyph.CALL, size = SegmentedButtonDefaults.IconSize) } },
                        modifier = Modifier.testTag("modeCall"),
                    ) { Text(s.get("Call")) }
                    SegmentedButton(
                        selected = draft.mode == Mode.TEXT,
                        onClick = { onChange(draft.copy(mode = Mode.TEXT)) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        icon = { SegmentedButtonDefaults.Icon(draft.mode == Mode.TEXT) { Symbol(SymbolGlyph.NOTIFICATIONS, size = SegmentedButtonDefaults.IconSize) } },
                        modifier = Modifier.testTag("modeText"),
                    ) { Text(s.get("Reminder")) }
                }

                if (draft.category == Category.MEDICINE) {
                    Box {
                        SettingsRow(
                            glyph = SymbolGlyph.RESTAURANT,
                            title = s.get("Meal reminder"),
                            summary = leadText(draft.preMinutes, s::get),
                            onClick = { leadMenu = true },
                            trailing = { Symbol(SymbolGlyph.CHEVRON_RIGHT) },
                        )
                        DropdownMenu(expanded = leadMenu, onDismissRequest = { leadMenu = false }) {
                            DraftLimits.PRE_MINUTES_CHOICES.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(leadText(m, s::get)) },
                                    onClick = { leadMenu = false; onChange(draft.copy(preMinutes = m)) },
                                    modifier = Modifier.testTag("lead-$m"),
                                )
                            }
                        }
                    }
                }
                SettingsRow(
                    glyph = SymbolGlyph.LIST_ALT,
                    title = s.get("Questions & answers"),
                    summary = if (DraftError.NO_QUESTIONS in errors) s.get("Add at least one question")
                    else questionSummary(draft.questions.size, s::get),
                    onClick = onOpenQuestions,
                    trailing = { Symbol(SymbolGlyph.CHEVRON_RIGHT) },
                )
            }
        }
    }

    if (showTime) {
        val is24 = DateFormat.is24HourFormat(LocalContext.current)
        val state = rememberTimePickerState(draft.hour, draft.minute, is24)
        AlertDialog(
            onDismissRequest = { showTime = false },
            text = { TimePicker(state) },
            confirmButton = {
                TextButton(onClick = {
                    onChange(draft.copy(hour = state.hour, minute = state.minute))
                    showTime = false
                }) { Text(s.get("OK")) }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text(s.get("Cancel")) } },
        )
    }
    if (confirmDelete && onDelete != null) {
        ConfirmDialog(
            title = s.get("Delete reminder?"),
            text = s.get("This reminder will be removed."),
            confirm = s.get("Delete"),
            destructive = true,
            onConfirm = { confirmDelete = false; onDelete() },
            onDismiss = { confirmDelete = false },
        )
    }
}

private fun leadText(minutes: Int, get: (String) -> String) =
    if (minutes == 0) get("Off") else "$minutes ${get("min before")}"

private fun questionSummary(n: Int, get: (String) -> String) =
    if (n == 0) get("No questions") else if (n == 1) "1 ${get("question")}" else "$n ${get("questions")}"

/**
 * One-letter day label taken from the translated day name ("Monday" -> "M", "సోమవారం" -> "సో"),
 * so single letters never need their own (ambiguous: T/T, S/S) translation keys.
 */
internal fun firstGrapheme(text: String): String {
    if (text.isEmpty()) return text
    val it = java.text.BreakIterator.getCharacterInstance()
    it.setText(text)
    val end = it.next()
    return if (end == java.text.BreakIterator.DONE) text else text.substring(0, end)
}

internal fun timeText(hour: Int, minute: Int, is24: Boolean): String =
    if (is24) "%02d:%02d".format(hour, minute)
    else "%d:%02d %s".format(if (hour % 12 == 0) 12 else hour % 12, minute, if (hour < 12) "AM" else "PM")
