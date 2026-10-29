package com.gurthuchey.design.icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs

class SymbolTest {
    @get:Rule val rule = createComposeRule()

    /** The glyph's visible ink is centred in a 40dp circle (within 1dp on both axes). */
    @Test fun symbolIsCentredInCircle() {
        val glyphs = listOf(SymbolGlyph.MEDICATION, SymbolGlyph.CHECK, SymbolGlyph.ALARM, SymbolGlyph.NOTIFICATIONS)
        rule.setContent {
            // Blue everywhere except the red glyph, so red ink alone marks the glyph's bounds.
            Row(Modifier.background(Color.Blue)) {
                glyphs.forEach { glyph ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(40.dp).background(Color.Blue, CircleShape).testTag("circle-${glyph.name}"),
                    ) { Symbol(glyph, size = 24.dp, tint = Color.Red) }
                }
            }
        }
        val dp = rule.density.density
        val failures = mutableListOf<String>()
        for (glyph in glyphs) {
            val pixels = rule.onNodeWithTag("circle-${glyph.name}").captureToImage().toPixelMap()
            var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
            for (y in 0 until pixels.height) for (x in 0 until pixels.width) {
                val c = pixels[x, y]
                if (c.red > 0.5f && c.blue < 0.5f) {
                    if (x < left) left = x; if (x > right) right = x
                    if (y < top) top = y; if (y > bottom) bottom = y
                }
            }
            assertTrue("${glyph.name}: no glyph pixels drawn", right >= 0)
            val dx = ((left + right + 1) / 2f - pixels.width / 2f) / dp
            val dy = ((top + bottom + 1) / 2f - pixels.height / 2f) / dp
            if (abs(dx) > 1f || abs(dy) > 1f) failures += "${glyph.name} off-centre by (%.2fdp, %.2fdp)".format(dx, dy)
        }
        assertTrue(failures.joinToString(), failures.isEmpty())
    }
}
