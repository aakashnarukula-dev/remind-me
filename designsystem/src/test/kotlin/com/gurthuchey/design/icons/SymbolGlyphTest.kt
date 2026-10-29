package com.gurthuchey.design.icons

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class SymbolGlyphTest {
    private val official: Map<String, Int> = javaClass.classLoader!!
        .getResourceAsStream("MaterialSymbolsRounded.codepoints")!!
        .bufferedReader()
        .readLines()
        .filter { it.isNotBlank() }
        .associate { line ->
            val (name, hex) = line.trim().split(" ")
            name to hex.toInt(16)
        }

    @Test
    fun everyGlyphMatchesOfficialCodepoint() {
        SymbolGlyph.values().forEach { glyph ->
            val name = glyph.name.lowercase()
            val expected = official[name]
            assertNotNull("No official codepoint for $name", expected)
            assertEquals("Codepoint mismatch for $name", expected, glyph.codepoint)
        }
    }

    @Test
    fun everyCategoryHasAGlyph() {
        com.gurthuchey.design.model.Category.values().forEach { c ->
            assertNotNull("No glyph for ${c.name}", c.glyph)
        }
    }
}
