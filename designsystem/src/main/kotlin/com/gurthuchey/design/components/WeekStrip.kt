package com.gurthuchey.design.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.model.SkipDays
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun WeekStrip(
    week: List<LocalDate>,
    selected: LocalDate,
    today: LocalDate,
    skip: SkipDays?,
    onSelect: (LocalDate) -> Unit,
    onSwipeWeek: (Int) -> Unit,
) {
    val swipe by rememberUpdatedState(onSwipeWeek)
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .pointerInput(Unit) {
                var total = 0f
                detectHorizontalDragGestures(
                    onDragStart = { total = 0f },
                    onDragEnd = {
                        if (total < -80f) swipe(1) else if (total > 80f) swipe(-1)
                    },
                    onHorizontalDrag = { _, dx -> total += dx },
                )
            },
    ) {
        week.forEach { d ->
            val isSelected = d == selected
            val scheme = MaterialTheme.colorScheme
            Surface(
                onClick = { onSelect(d) },
                shape = CircleShape,
                color = if (isSelected) scheme.primary else scheme.surfaceContainerLow,
                contentColor = if (isSelected) scheme.onPrimary else scheme.onSurface,
                border = if (d == today && !isSelected) BorderStroke(1.dp, scheme.primary) else null,
                modifier = Modifier.weight(1f).heightIn(min = 56.dp).testTag("day-$d"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            d.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            d.dayOfMonth.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (skip?.covers(d) == true) {
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 4.dp)
                                .size(4.dp)
                                .background(scheme.error, CircleShape)
                                .testTag("skipDot-$d"),
                        )
                    }
                }
            }
        }
    }
}
