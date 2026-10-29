package com.gurthuchey.design.icons

import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.R

/**
 * Glyphs bundled in the subset Material Symbols Rounded font. Codepoints come from the official
 * `.codepoints` file; scripts/subset-symbols.py reads this enum to build the font subset.
 */
enum class SymbolGlyph(val codepoint: Int) {
    MEDICATION(0xF033),
    PILL(0xE11F),
    RESTAURANT(0xE56C),
    WATER_FULL(0xF6D6),
    FITNESS_CENTER(0xEB43),
    EVENT(0xE878),
    PAYMENTS(0xEF63),
    TASK_ALT(0xE2E6),
    ALARM(0xE855),
    NOTIFICATIONS(0xE7F5),
    ADD(0xE145),
    CHECK(0xE668),
    CLOSE(0xE5CD),
    CANCEL(0xE888),
    MORE_VERT(0xE5D4),
    MORE_HORIZ(0xE5D3),
    CHEVRON_RIGHT(0xE5CC),
    TODAY(0xE8DF),
    LIST_ALT(0xE0EE),
    GROUP(0xEA21),
    SETTINGS(0xE8B8),
    SEARCH(0xEF7A),
    CALL(0xF0D4),
    CALL_END(0xF0BC),
    SNOOZE(0xE046),
    KEYBOARD_ARROW_UP(0xE316),
    PHONE_ANDROID(0xF2DB),
    PAUSE_CIRCLE(0xE1A2),
    PLAY_CIRCLE(0xE1C4),
    LANGUAGE(0xEA07),
    LOGOUT(0xE9BA),
    INFO(0xE88E),
    DELETE(0xE92E),
    EDIT(0xF097),
    DRAG_HANDLE(0xE25D),
    LOCK(0xE899),
    WIFI_OFF(0xE648),
    VOLUME_UP(0xE050),
    PERSON_ADD(0xEA4D),
    SCHEDULE(0xEFD6),
    CALENDAR_MONTH(0xEBCC),
    WARNING(0xF083);
}

/** Renders a Material Symbols Rounded glyph: outlined by default, filled (FILL=1) when [filled]. */
@OptIn(ExperimentalTextApi::class)
@Composable
fun Symbol(
    glyph: SymbolGlyph,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    filled: Boolean = false,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null,
) {
    val family = remember(filled, size) {
        FontFamily(
            Font(
                resId = R.font.material_symbols_rounded,
                variationSettings = FontVariation.Settings(
                    FontVariation.Setting("FILL", if (filled) 1f else 0f),
                    FontVariation.weight(400),
                    FontVariation.Setting("opsz", size.value),
                ),
            ),
        )
    }
    val textSize = with(LocalDensity.current) { size.toSp() }
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }
    // Material Symbols are drawn in the em square sitting on the baseline (em = font size = [size]),
    // and the font's line box (ascent 1056 + descent 96 on a 960 em) is taller than that square, so
    // plain Text puts the glyph ~10% low. Instead the glyph is laid out unconstrained and placed so
    // its baseline is the bottom edge of the size x size box: the em square then fills the box
    // exactly and every glyph is optically centred, whatever the line-height handling.
    Layout(
        content = {
            Text(
                text = String(Character.toChars(glyph.codepoint)),
                color = tint,
                style = TextStyle(
                    fontFamily = family,
                    fontSize = textSize,
                    textAlign = TextAlign.Center,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                maxLines = 1,
                softWrap = false,
            )
        },
        modifier = modifier.size(size).then(semanticsModifier),
    ) { measurables, constraints ->
        val box = size.roundToPx()
        val text = measurables.first().measure(Constraints())
        val baseline = text[FirstBaseline].takeIf { it != AlignmentLine.Unspecified } ?: text.height
        val width = constraints.constrainWidth(box)
        val height = constraints.constrainHeight(box)
        layout(width, height) {
            // Baseline on the bottom edge of the (centred) em box.
            text.place((width - text.width) / 2, (height - box) / 2 + box - baseline)
        }
    }
}
