package com.gurthuchey.design.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.Strings
import com.gurthuchey.design.components.formatTime
import com.gurthuchey.design.icons.Symbol
import com.gurthuchey.design.model.DraftLimits
import com.gurthuchey.design.model.Mode
import com.gurthuchey.design.model.ReminderUi

private val ShortDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

/** "Every day", or the chosen days in Monday-first order ("Mon, Wed, Fri"), translated. */
internal fun daysText(days: Int, s: Strings): String = when (days and DraftLimits.EVERY_DAY) {
    DraftLimits.EVERY_DAY -> s.get("Every day")
    0 -> s.get("No days")
    else -> (0..6).filter { days and (1 shl it) != 0 }.joinToString(", ") { s.get(ShortDays[it]) }
}

/** Every reminder as a Clock-style card: large time, name, repeat days and mode, and an on/off switch. */
@Composable
fun RemindersScreen(
    reminders: List<ReminderUi>,
    onOpen: (String) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(),
) {
    val s = LocalStrings.current
    val sorted = reminders.sortedWith(compareBy({ it.hour }, { it.minute }, { it.title }))
    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        verticalArrangement = ListGap,
        modifier = modifier.fillMaxSize().testTag("remindersList"),
    ) {
        item(key = "title") {
            Text(
                s.get("Reminders"),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            )
        }
        if (sorted.isEmpty()) {
            item(key = "empty") {
                Text(
                    s.get("No reminders yet. Tap + to create one."),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp),
                )
            }
        }
        items(sorted, key = { it.id }) { r ->
            ReminderCard(r, s, onOpen, onToggle, Modifier.animateItem())
        }
        item(key = "fabSpace") { Spacer(Modifier.height(88.dp)) }
    }
}

@Composable
private fun ReminderCard(
    r: ReminderUi,
    s: Strings,
    onOpen: (String) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Card(
        onClick = { onOpen(r.id) },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainer),
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("card-${r.id}"),
    ) {
        Row(
            Modifier.padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).alpha(if (r.enabled) 1f else 0.6f)) {
                Text(formatTime(r.hour, r.minute), style = MaterialTheme.typography.displaySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Symbol(r.category.glyph, size = 18.dp, tint = scheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        r.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    "${daysText(r.days, s)} · ${s.get(if (r.mode == Mode.CALL) "Call" else "Reminder")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            val description = s.get(if (r.enabled) "Turn off reminder" else "Turn on reminder")
            Switch(
                checked = r.enabled,
                onCheckedChange = { onToggle(r.id, it) },
                modifier = Modifier.testTag("switch-${r.id}").semantics { contentDescription = description },
            )
        }
    }
}
