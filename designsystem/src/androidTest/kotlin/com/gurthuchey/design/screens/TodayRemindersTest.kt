package com.gurthuchey.design.screens

import android.graphics.Bitmap
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasNoClickAction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.Strings
import com.gurthuchey.design.model.Category
import com.gurthuchey.design.model.Mode
import com.gurthuchey.design.model.ReminderStatus
import com.gurthuchey.design.model.ReminderUi
import com.gurthuchey.design.model.TodayModel
import com.gurthuchey.design.theme.RemindMeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime

class TodayRemindersTest {
    @get:Rule val rule = createComposeRule()

    private val today = LocalDate.of(2026, 10, 12)
    private val now = LocalDateTime.of(2026, 10, 12, 12, 20)

    private fun r(id: String, title: String, hour: Int, status: ReminderStatus, cat: Category = Category.MEDICINE, enabled: Boolean = true) =
        ReminderUi(
            id = id, title = title, category = cat, hour = hour, minute = 0, days = 0b1111111,
            mode = if (cat == Category.MEDICINE) Mode.CALL else Mode.TEXT, enabled = enabled,
            preMinutes = 0, questionCount = 1, status = status,
        )

    private val reminders = listOf(
        r("a", "Metformin", 8, ReminderStatus.COMPLETED),
        r("b", "Lunch", 13, ReminderStatus.UPCOMING, Category.MEAL),
        r("c", "Evening walk", 18, ReminderStatus.UPCOMING, Category.EXERCISE),
        r("d", "Vitamin D", 21, ReminderStatus.UPCOMING),
        r("e", "Old reminder", 10, ReminderStatus.UNKNOWN, Category.TASK, enabled = false),
    )

    private fun state(date: LocalDate) = DayViewState(
        today = today, selected = date, now = now, skip = null,
        day = TodayModel.build(reminders, date, now, null, true),
    )

    @Composable
    private fun Host(content: @Composable () -> Unit) {
        RemindMeTheme(dynamic = false) {
            CompositionLocalProvider(LocalStrings provides Strings { it }) { Surface { content() } }
        }
    }

    private fun save(name: String) {
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        val dir = InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null) ?: return
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun todayShowsNextUpAndSectionsAndSendsEvents() {
        val done = mutableListOf<String>()
        val status = mutableListOf<String>()
        rule.setContent {
            Host {
                TodayScreen(
                    state = state(today), onSelectDate = {}, onOpen = {}, onStatus = { status += it },
                    onDone = { done += it }, onSkipToday = {}, onResume = {},
                )
            }
        }
        rule.onNodeWithText("Today").assertIsDisplayed()
        rule.onNodeWithText("Next up · in 40 min").assertIsDisplayed()
        rule.onNodeWithText("Morning").assertIsDisplayed()
        save("t6-today-light")
        rule.onNodeWithTag("nextUpDone").performClick()
        assertEquals(listOf("b"), done)
        rule.onNodeWithTag("badge-b").performClick()
        assertEquals(listOf("b"), status)
    }

    @Test fun otherDayHasNoNextUpAndReadOnlyBadges() {
        val status = mutableListOf<String>()
        rule.setContent {
            Host {
                TodayScreen(
                    state = state(today.plusDays(2)), onSelectDate = {}, onOpen = {}, onStatus = { status += it },
                    onDone = {}, onSkipToday = {}, onResume = {},
                )
            }
        }
        rule.onNodeWithText("Wednesday").assertIsDisplayed()
        rule.onNodeWithTag("nextUpCard").assertDoesNotExist()
        rule.onNodeWithTag("badge-b", useUnmergedTree = true).assert(hasNoClickAction())
        assertEquals(emptyList<String>(), status)
    }

    @Test fun remindersTabListsDisabledAndToggles() {
        val toggled = mutableListOf<Pair<String, Boolean>>()
        val opened = mutableListOf<String>()
        rule.setContent {
            Host { RemindersScreen(reminders, onOpen = { opened += it }, onToggle = { id, on -> toggled += id to on }) }
        }
        rule.onNodeWithText("Old reminder").assertIsDisplayed()
        save("t6-reminders-light")
        rule.onNodeWithTag("switch-e").performClick()
        assertEquals(listOf("e" to true), toggled)
        rule.onNodeWithTag("card-a").performClick()
        assertEquals(listOf("a"), opened)
    }
}
