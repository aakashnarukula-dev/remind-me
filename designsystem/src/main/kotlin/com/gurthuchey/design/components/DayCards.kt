package com.gurthuchey.design.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.Strings
import com.gurthuchey.design.format
import com.gurthuchey.design.icons.Symbol
import com.gurthuchey.design.icons.SymbolGlyph
import com.gurthuchey.design.model.DayCard
import com.gurthuchey.design.model.SkipDays
import com.gurthuchey.design.theme.Motion
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Animated host: cross-fades between card types (NextUp / AllDone / Skipped / none). */
@Composable
fun DayCards(
    card: DayCard,
    done: Int,
    total: Int,
    onDone: () -> Unit,
    onSkipToday: () -> Unit,
    onResume: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    AnimatedContent(
        targetState = card,
        modifier = modifier.animateContentSize(Motion.spatial()),
        contentKey = { it::class },
        transitionSpec = { fadeIn(Motion.effects()) togetherWith fadeOut(Motion.effects()) },
        label = "dayCard",
    ) { c ->
        when (c) {
            is DayCard.NextUp -> NextUpCard(c, done, total, onDone, onSkipToday)
            DayCard.AllDone -> AllDoneCard()
            is DayCard.Skipped -> SkippedDayCard(c.skip, onResume, today)
            DayCard.None -> Spacer(Modifier.size(0.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NextUpCard(
    card: DayCard.NextUp,
    done: Int,
    total: Int,
    onDone: () -> Unit,
    onSkipToday: () -> Unit,
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val heading = if (card.minutesAway <= 0) strings.get("Next up · now")
    else strings.format("Next up · in %d min", card.minutesAway.toInt())
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).testTag("nextUpCard"),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = scheme.primaryContainer, contentColor = scheme.onPrimaryContainer),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f },
                        modifier = Modifier.fillMaxSize(),
                        color = scheme.primary,
                        trackColor = scheme.onPrimaryContainer.copy(alpha = 0.15f),
                    )
                    Text("$done/$total", style = MaterialTheme.typography.labelMedium)
                }
                Column(Modifier.weight(1f)) {
                    Text(heading, style = MaterialTheme.typography.labelLarge)
                    Text(
                        card.reminder.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        formatTime(card.reminder.hour, card.reminder.minute),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onDone, modifier = Modifier.testTag("nextUpDone"), contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
                    Symbol(SymbolGlyph.CHECK, size = ButtonDefaults.IconSize)
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(strings.get("Done"))
                }
                FilledTonalButton(onClick = onSkipToday, modifier = Modifier.testTag("nextUpSkip"), contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
                    Symbol(SymbolGlyph.PAUSE_CIRCLE, size = ButtonDefaults.IconSize)
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(strings.get("Skip for today"))
                }
            }
        }
    }
}

@Composable
fun AllDoneCard() {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = scheme.secondaryContainer, contentColor = scheme.onSecondaryContainer),
    ) {
        Row(
            Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Symbol(SymbolGlyph.CHECK, size = 32.dp, filled = true)
            Text(LocalStrings.current.get("All done for today"), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkippedDayCard(skip: SkipDays, onResume: () -> Unit, today: LocalDate = LocalDate.now()) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = scheme.errorContainer, contentColor = scheme.onErrorContainer),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text(strings.get("All reminders skipped"), style = MaterialTheme.typography.titleLarge)
                Text(
                    skipRangeText(skip, today, strings),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            FlowRow {
                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = scheme.error, contentColor = scheme.onError),
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                ) {
                    Symbol(SymbolGlyph.PLAY_CIRCLE, size = ButtonDefaults.IconSize)
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(strings.get("Resume reminders"))
                }
            }
        }
    }
}

/**
 * The skipped-day card's range line: "Today only · back tomorrow" for a skip of just today,
 * "14 Oct · back on 15 Oct" for any other single day, else "14 Oct – 16 Oct · back on 17 Oct".
 */
internal fun skipRangeText(skip: SkipDays, today: LocalDate, strings: Strings, locale: Locale = Locale.getDefault()): String {
    val fmt = DateTimeFormatter.ofPattern("d MMM", locale)
    return when {
        skip.from == skip.until && skip.from == today -> strings.get("Today only · back tomorrow")
        skip.from == skip.until -> strings.format("%s · back on %s", fmt.format(skip.from), fmt.format(skip.resumeOn))
        else -> strings.format("%s – %s · back on %s", fmt.format(skip.from), fmt.format(skip.until), fmt.format(skip.resumeOn))
    }
}
