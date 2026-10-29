package com.gurthuchey.design.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.model.DayPart

@Composable
fun SectionHeader(part: DayPart) {
    val label = LocalStrings.current.get(
        when (part) {
            DayPart.MORNING -> "Morning"
            DayPart.AFTERNOON -> "Afternoon"
            DayPart.EVENING -> "Evening"
            DayPart.NIGHT -> "Night"
        },
    )
    Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp).semantics { heading() },
    )
}
