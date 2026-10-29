package com.gurthuchey.remindercall

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.icons.Symbol
import com.gurthuchey.design.icons.SymbolGlyph
import com.gurthuchey.design.theme.RemindMeTheme
import kotlinx.coroutines.delay

private val AnswerGreen = Color(0xFF1E8E3E)
private val DeclineRed = Color(0xFFD93025)

/** What the call screen shows, read from CallService's session preferences. */
data class CallUiState(
    val answered: Boolean = false,
    val caller: String = "Chitti",
    val title: String = "Reminder call",
    val connectedAt: Long = 0L,
    val speakerOn: Boolean = true,
    val step: Int = 0,
    val question: String = "",
    val answers: List<String> = emptyList(),
    val remindLaterLabel: String = "Remind me later",
    val showRemindLater: Boolean = false,
    val showDelayOptions: Boolean = false,
    val showContinue: Boolean = false,
    val submitting: Boolean = false,
)

/** Hosts the Material 3 call screen inside CallActivity (lite build). */
class CallScreenHost(context: Context, private val actions: Actions) {
    interface Actions {
        fun answer()
        fun decline()
        fun hangUp()
        fun toggleSpeaker()
        fun option(index: Int, step: Int)
        fun delay(index: Int, step: Int)
        fun chooseTime(step: Int)
        fun skipToday()
        fun continueText(step: Int)
    }

    private var state by mutableStateOf(CallUiState())

    val view: ComposeView = ComposeView(context).apply {
        setContent { RemindMeTheme(dynamic = true) { CallScreen(state, actions, ::markSubmitting) } }
    }

    fun update(next: CallUiState) {
        state = next
    }

    private fun markSubmitting() {
        state = state.copy(submitting = true)
    }
}

@Composable
private fun CallScreen(state: CallUiState, actions: CallScreenHost.Actions, submitting: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainerLowest) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (state.answered) Ongoing(state, actions, submitting) else Incoming(state, actions)
        }
    }
}

@Composable
private fun CallerAvatar(size: Dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size).background(colorResource(R.color.launcher_sky), CircleShape),
    ) {
        Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = null, modifier = Modifier.size(size * 1.5f))
    }
}

@Composable
private fun androidx.compose.foundation.layout.ColumnScope.Incoming(state: CallUiState, actions: CallScreenHost.Actions) {
    Spacer(Modifier.height(32.dp))
    Text(
        "Incoming reminder call",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(40.dp))
    CallerAvatar(120.dp)
    Spacer(Modifier.height(24.dp))
    Text(state.caller, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
    Spacer(Modifier.height(8.dp))
    Text(
        state.title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.weight(1f))
    Row(
        Modifier.fillMaxWidth().padding(bottom = 32.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        SwipeCallButton(SymbolGlyph.CALL_END, "Swipe to decline", DeclineRed, actions::decline)
        SwipeCallButton(SymbolGlyph.CALL, "Swipe to answer", AnswerGreen, actions::answer)
    }
}

/** Incoming-call button that acts only when dragged past [SWIPE_THRESHOLD] in any direction. */
@Composable
private fun SwipeCallButton(glyph: SymbolGlyph, label: String, color: Color, onSwiped: () -> Unit) {
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var done by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val maximum = with(density) { 72.dp.toPx() }
    val threshold = with(density) { SWIPE_THRESHOLD.toPx() }
    val haptics = LocalHapticFeedback.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset { IntOffset(offset.value.x.roundToInt(), offset.value.y.roundToInt()) }
                .size(96.dp)
                .background(color, CircleShape)
                .semantics(mergeDescendants = true) {
                    contentDescription = label
                    onClick(label) { if (!done) { done = true; onSwiped() }; true }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            if (offset.value.getDistance() >= threshold && !done) {
                                done = true
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSwiped()
                            } else {
                                scope.launch { offset.animateTo(Offset.Zero, spring()) }
                            }
                        },
                        onDragCancel = { scope.launch { offset.animateTo(Offset.Zero, spring()) } },
                    ) { change, drag ->
                        change.consume()
                        val next = offset.value + drag
                        val distance = next.getDistance()
                        val limited = if (distance > maximum) next * (maximum / distance) else next
                        scope.launch { offset.snapTo(limited) }
                    }
                },
        ) { Symbol(glyph, size = 40.dp, filled = true, tint = Color.White) }
        Spacer(Modifier.height(12.dp))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

private val SWIPE_THRESHOLD = 48.dp

@Composable
private fun RoundCallButton(glyph: SymbolGlyph, label: String, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        LargeFloatingActionButton(
            onClick = onClick,
            shape = CircleShape,
            containerColor = color,
            contentColor = Color.White,
        ) { Symbol(glyph, size = 36.dp, filled = true, contentDescription = label) }
        Spacer(Modifier.height(10.dp))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun androidx.compose.foundation.layout.ColumnScope.Ongoing(
    state: CallUiState,
    actions: CallScreenHost.Actions,
    submitting: () -> Unit,
) {
    Spacer(Modifier.height(8.dp))
    CallerAvatar(64.dp)
    Spacer(Modifier.height(12.dp))
    Text(state.caller, style = MaterialTheme.typography.headlineMedium)
    CallTimer(state.connectedAt)
    Spacer(Modifier.height(20.dp))

    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.TopCenter) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(state.question, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            val enabled = !state.submitting
            if (state.showContinue) {
                Button(
                    onClick = { submitting(); actions.continueText(state.step) },
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                ) { Text("Okay", style = MaterialTheme.typography.titleMedium) }
            }
            if (state.showDelayOptions) {
                DelayOptions(state, actions, submitting, direct = false)
            } else {
                state.answers.forEachIndexed { index, label ->
                    val click = { submitting(); actions.option(index, state.step) }
                    val modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    if (index == 0) {
                        Button(onClick = click, enabled = enabled, modifier = modifier) {
                            Text(label, style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        FilledTonalButton(onClick = click, enabled = enabled, modifier = modifier) {
                            Text(label, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                if (state.showRemindLater) {
                    Text(
                        state.remindLaterLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    DelayOptions(state, actions, submitting, direct = true)
                }
            }
        }
    }
    }

    Spacer(Modifier.height(24.dp))
    Row(
        Modifier.fillMaxWidth().padding(bottom = 24.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FilledIconToggleButton(
                checked = state.speakerOn,
                onCheckedChange = { actions.toggleSpeaker() },
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconToggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                ),
            ) {
                Symbol(
                    SymbolGlyph.VOLUME_UP,
                    size = 30.dp,
                    filled = state.speakerOn,
                    contentDescription = if (state.speakerOn) "Turn speaker off" else "Turn speaker on",
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("Speaker", style = MaterialTheme.typography.labelLarge)
        }
        RoundCallButton(SymbolGlyph.CALL_END, "End call", DeclineRed, actions::hangUp)
    }
}

@Composable
private fun DelayOptions(
    state: CallUiState,
    actions: CallScreenHost.Actions,
    submitting: () -> Unit,
    direct: Boolean,
) {
    val enabled = !state.submitting
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CallService.DELAY_MINUTES.forEachIndexed { index, minutes ->
            OutlinedButton(
                onClick = {
                    submitting()
                    if (direct) actions.delay(index, state.step) else actions.option(index, state.step)
                },
                enabled = enabled,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp),
            ) { Text("$minutes min", maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelLarge) }
        }
    }
    OutlinedButton(
        onClick = { actions.chooseTime(state.step) },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) {
        Symbol(SymbolGlyph.SCHEDULE, size = ButtonDefaults.IconSize)
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text("Choose time")
    }
    TextButton(
        onClick = { submitting(); actions.skipToday() },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
    ) { Text("Skip for today") }
}

@Composable
private fun CallTimer(connectedAt: Long) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(connectedAt) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000L - now % 1_000L)
        }
    }
    val seconds = if (connectedAt > 0L) ((now - connectedAt) / 1_000L).coerceAtLeast(0L) else 0L
    Text(
        "%d:%02d".format(seconds / 60, seconds % 60),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
