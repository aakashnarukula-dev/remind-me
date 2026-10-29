package com.gurthuchey.design.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.model.ReminderStatus
import com.gurthuchey.design.model.ReminderUi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusSheet(
    reminder: ReminderUi,
    onPending: () -> Unit,
    onDone: () -> Unit,
    onSkipToday: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.navigationBarsPadding()) {
            Text(
                strings.get("Today's status"),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Text(
                reminder.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )
            val current = reminder.status
            option(strings.get("Pending"), strings.get("Keep this on today's list"),
                current != ReminderStatus.COMPLETED && current != ReminderStatus.SKIPPED, onPending)
            option(strings.get("Done"), strings.get("Mark today's reminder done"),
                current == ReminderStatus.COMPLETED, onDone)
            option(strings.get("Skip for today"), strings.get("Resume on the next scheduled day"),
                current == ReminderStatus.SKIPPED, onSkipToday)
        }
    }
}

@Composable
private fun option(title: String, summary: String, selected: Boolean, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { RadioButton(selected = selected, onClick = null) },
        headlineContent = { Text(title) },
        supportingContent = { Text(summary) },
    )
}
