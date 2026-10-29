package com.gurthuchey.design.components

import androidx.compose.foundation.layout.Column
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.Strings
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.compose.material3.ExperimentalMaterial3Api
import com.gurthuchey.design.model.Category
import com.gurthuchey.design.model.DayCard
import com.gurthuchey.design.model.Mode
import com.gurthuchey.design.model.ReminderStatus
import com.gurthuchey.design.model.ReminderUi
import com.gurthuchey.design.model.SkipDays
import com.gurthuchey.design.theme.RemindMeTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalMaterial3Api::class)
class ComponentsTest {
    @get:Rule val rule = createComposeRule()

    private fun reminder(title: String = "Vitamin D", status: ReminderStatus = ReminderStatus.PENDING) = ReminderUi(
        id = "r1", title = title, category = Category.MEDICINE, hour = 19, minute = 0, days = 127,
        mode = Mode.CALL, enabled = true, preMinutes = 0, questionCount = 0, status = status,
    )

    @Test fun weekStripMarksSkippedDays() {
        val week = (11..17).map { LocalDate.of(2026, 10, it) }
        rule.setContent {
            RemindMeTheme {
                WeekStrip(
                    week = week, selected = LocalDate.of(2026, 10, 14), today = LocalDate.of(2026, 10, 14),
                    skip = SkipDays(LocalDate.of(2026, 10, 16), LocalDate.of(2026, 10, 17)),
                    onSelect = {}, onSwipeWeek = {},
                )
            }
        }
        rule.onNodeWithTag("skipDot-2026-10-16", useUnmergedTree = true).assertExists()
        rule.onNodeWithTag("skipDot-2026-10-17", useUnmergedTree = true).assertExists()
        rule.onAllNodesWithTag("skipDot-2026-10-15", useUnmergedTree = true).assertCountEquals(0)
    }

    @Test fun nextUpButtonsFireCallbacks() {
        var done by mutableIntStateOf(0)
        var skip by mutableIntStateOf(0)
        rule.setContent {
            RemindMeTheme {
                NextUpCard(DayCard.NextUp(reminder(), 5), 1, 3, onDone = { done++ }, onSkipToday = { skip++ })
            }
        }
        rule.onNodeWithTag("nextUpDone").performClick()
        rule.onNodeWithTag("nextUpSkip").performClick()
        assertEquals(1, done)
        assertEquals(1, skip)
    }

    @Test fun notTodayBadgeIsNotClickable() {
        var clicks = 0
        rule.setContent {
            RemindMeTheme {
                ReminderRow(reminder(status = ReminderStatus.NOT_TODAY), faded = true, onClick = {}, onStatusClick = { clicks++ })
            }
        }
        rule.onNodeWithTag("badge-r1").assertIsNotEnabled()
        rule.onNodeWithTag("badge-r1").performClick()
        assertEquals(0, clicks)
    }

    @Test fun skipSheetLimitsRangeToSixtyDays() {
        val today = LocalDate.of(2026, 10, 12)
        val s = skipSelectableDates(today)
        fun ms(d: LocalDate) = d.atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
        assertTrue(s.isSelectableDate(ms(today)))
        assertTrue(s.isSelectableDate(ms(today.plusDays(59))))
        assertFalse(s.isSelectableDate(ms(today.plusDays(60))))
        assertFalse(s.isSelectableDate(ms(today.minusDays(1))))
    }

    @Test fun rowAndCardsSurviveLargeTeluguText() {
        val telugu = Strings {
            when (it) {
                "Done" -> "అయింది"; "Skip for today" -> "ఈ రోజుకు వద్దు"
                "Next up · in %d min" -> "తదుపరి · %d నిమిషాల్లో"; "Upcoming" -> "రాబోతోంది"
                else -> it
            }
        }
        rule.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(
                LocalStrings provides telugu,
                LocalDensity provides Density(base.density, fontScale = 1.3f),
            ) {
                RemindMeTheme {
                    Column {
                        ReminderRow(
                            reminder("విటమిన్ డి టాబ్లెట్ రాత్రి భోజనం తర్వాత", ReminderStatus.COMPLETED),
                            faded = false, onClick = {}, onStatusClick = {}, modifier = Modifier.testTag("row"),
                        )
                        NextUpCard(
                            DayCard.NextUp(reminder("విటమిన్ డి టాబ్లెట్ రాత్రి భోజనం తర్వాత"), 5), 1, 3,
                            onDone = {}, onSkipToday = {},
                        )
                    }
                }
            }
        }
        rule.onNodeWithTag("badge-r1").assertIsDisplayed()
        rule.onNodeWithText("తదుపరి · 5 నిమిషాల్లో").assertIsDisplayed()
        rule.onNodeWithTag("nextUpDone").assertIsDisplayed()
        rule.onNodeWithTag("nextUpSkip").assertIsDisplayed()
        val row = rule.onNodeWithTag("row").getUnclippedBoundsInRoot()
        val badge = rule.onNodeWithTag("badge-r1").getUnclippedBoundsInRoot()
        val card = rule.onNodeWithTag("nextUpCard").getUnclippedBoundsInRoot()
        fun inside(i: androidx.compose.ui.unit.DpRect, o: androidx.compose.ui.unit.DpRect) =
            i.left >= o.left && i.right <= o.right && i.top >= o.top && i.bottom <= o.bottom
        assertTrue(inside(badge, row))
        assertTrue(inside(rule.onNodeWithTag("nextUpDone").getUnclippedBoundsInRoot(), card))
        assertTrue(inside(rule.onNodeWithTag("nextUpSkip").getUnclippedBoundsInRoot(), card))
    }

    @Test fun badgeHas48dpTouchTargetAnd24dpPillWithLabel() {
        rule.setContent {
            RemindMeTheme {
                ReminderRow(reminder(status = ReminderStatus.SKIPPED), faded = false, onClick = {}, onStatusClick = {})
            }
        }
        rule.onNodeWithTag("badge-r1").assertTouchHeightIsEqualTo(48.dp)
        val visual = rule.onNodeWithTag("statusBadgeVisual", useUnmergedTree = true)
        visual.assertHeightIsEqualTo(24.dp)
        // Width wraps icon + label, so it is wider than a 24dp circle.
        val bounds = visual.getUnclippedBoundsInRoot()
        assertTrue("pill width ${bounds.width}", bounds.width > 40.dp)
        rule.onNodeWithText("Skipped", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test fun everyStatusShowsItsLabel() {
        val labels = mapOf(
            ReminderStatus.UPCOMING to "Upcoming", ReminderStatus.CALLING to "Calling", ReminderStatus.COMPLETED to "Done",
            ReminderStatus.SKIPPED to "Skipped", ReminderStatus.MISSED to "Missed", ReminderStatus.PENDING to "Pending",
            ReminderStatus.NOT_TODAY to "Not today",
        )
        rule.setContent {
            RemindMeTheme {
                Column { labels.keys.forEach { StatusBadge(it, 0L, onClick = null) } }
            }
        }
        labels.values.forEach { rule.onNodeWithText(it, useUnmergedTree = true).assertIsDisplayed() }
    }
}
