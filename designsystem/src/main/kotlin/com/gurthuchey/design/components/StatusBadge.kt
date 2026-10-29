package com.gurthuchey.design.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.format
import com.gurthuchey.design.icons.Symbol
import com.gurthuchey.design.icons.SymbolGlyph
import com.gurthuchey.design.model.ReminderStatus
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

internal fun formatTime(hour: Int, minute: Int): String =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59)))

/** 24dp tonal status pill (icon + short label). [onClick] null (or NOT_TODAY) makes it non-interactive. */
@Composable
fun StatusBadge(
    status: ReminderStatus,
    retryAt: Long,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val dark = isSystemInDarkTheme()
    val greenContainer = if (dark) Color(0xFF1F5130) else Color(0xFFC8F0CC)
    val greenContent = if (dark) Color(0xFFB3F0BB) else Color(0xFF0B3B16)
    val glyph: SymbolGlyph
    val container: Color
    val content: Color
    when (status) {
        ReminderStatus.COMPLETED -> { glyph = SymbolGlyph.CHECK; container = greenContainer; content = greenContent }
        ReminderStatus.SKIPPED -> { glyph = SymbolGlyph.CLOSE; container = scheme.errorContainer; content = scheme.onErrorContainer }
        ReminderStatus.MISSED -> { glyph = SymbolGlyph.WARNING; container = scheme.errorContainer; content = scheme.onErrorContainer }
        ReminderStatus.CALLING -> { glyph = SymbolGlyph.CALL; container = scheme.primaryContainer; content = scheme.onPrimaryContainer }
        ReminderStatus.RETRY -> { glyph = SymbolGlyph.SNOOZE; container = scheme.tertiaryContainer; content = scheme.onTertiaryContainer }
        ReminderStatus.PENDING -> { glyph = SymbolGlyph.NOTIFICATIONS; container = scheme.secondaryContainer; content = scheme.onSecondaryContainer }
        ReminderStatus.NOT_TODAY -> { glyph = SymbolGlyph.PAUSE_CIRCLE; container = scheme.surfaceVariant; content = scheme.onSurfaceVariant }
        ReminderStatus.UPCOMING, ReminderStatus.UNKNOWN -> { glyph = SymbolGlyph.SCHEDULE; container = scheme.surfaceVariant; content = scheme.onSurfaceVariant }
    }
    val description = when (status) {
        ReminderStatus.COMPLETED -> strings.get("Done")
        ReminderStatus.SKIPPED -> strings.get("Skipped")
        ReminderStatus.MISSED -> strings.get("Missed")
        ReminderStatus.CALLING -> strings.get("Calling")
        ReminderStatus.RETRY -> strings.format(
            "Retry %s",
            DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
                .format(Instant.ofEpochMilli(retryAt).atZone(ZoneId.systemDefault())),
        )
        ReminderStatus.PENDING -> strings.get("Pending")
        ReminderStatus.NOT_TODAY -> strings.get("Not today")
        ReminderStatus.UPCOMING, ReminderStatus.UNKNOWN -> strings.get("Upcoming")
    }
    val visual: @Composable () -> Unit = {
        // 24dp tonal pill: 16dp icon, 4dp gap, short label. It only grows taller when the user's
        // font size needs it, so large text is never clipped.
        Surface(
            modifier = Modifier.heightIn(min = 24.dp).testTag("statusBadgeVisual"),
            shape = CircleShape, color = container, contentColor = content,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.heightIn(min = 24.dp).padding(start = 6.dp, end = 8.dp),
            ) {
                Symbol(glyph, size = 16.dp, filled = status == ReminderStatus.COMPLETED, tint = content)
                Spacer(Modifier.width(4.dp))
                Text(
                    description,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 140.dp),
                )
            }
        }
    }
    if (onClick != null) {
        // 24dp visual badge inside a 48dp minimum touch target.
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .minimumInteractiveComponentSize()
                .clickable(enabled = status != ReminderStatus.NOT_TODAY, role = Role.Button, onClick = onClick),
        ) { visual() }
    } else {
        // The visible label is the badge's accessible text.
        Box(modifier = modifier.semantics(mergeDescendants = true) {}) { visual() }
    }
}
