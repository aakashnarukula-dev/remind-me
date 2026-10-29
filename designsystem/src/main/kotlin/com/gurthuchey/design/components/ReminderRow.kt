package com.gurthuchey.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.icons.Symbol
import com.gurthuchey.design.model.Mode
import com.gurthuchey.design.model.ReminderUi

@Composable
fun ReminderRow(
    reminder: ReminderUi,
    faded: Boolean,
    onClick: () -> Unit,
    onStatusClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val kind = strings.get(if (reminder.mode == Mode.CALL) "Call" else "Reminder")
    ListItem(
        modifier = modifier.alpha(if (faded) 0.6f else 1f).clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            ) {
                Symbol(reminder.category.glyph, size = 24.dp, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        },
        headlineContent = { Text(reminder.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = { Text("${formatTime(reminder.hour, reminder.minute)} · $kind", maxLines = 1, overflow = TextOverflow.Ellipsis) },
        trailingContent = {
            StatusBadge(reminder.status, reminder.retryAt, onStatusClick, Modifier.testTag("badge-${reminder.id}"))
        },
    )
}
