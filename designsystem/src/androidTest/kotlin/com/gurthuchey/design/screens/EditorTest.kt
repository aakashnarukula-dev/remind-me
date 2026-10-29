package com.gurthuchey.design.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.gurthuchey.design.model.AnswerDraft
import com.gurthuchey.design.model.Category
import com.gurthuchey.design.model.Mode
import com.gurthuchey.design.model.QuestionDraft
import com.gurthuchey.design.model.ReminderDraft
import com.gurthuchey.design.theme.RemindMeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalMaterial3Api::class)
class EditorTest {
    @get:Rule val rule = createComposeRule()

    private val q = QuestionDraft("Did you take it?", listOf(AnswerDraft("Yes", "")))
    private var draft by mutableStateOf(
        ReminderDraft("r1", "", Category.MEDICINE, 8, 0, 0b0000001, Mode.CALL, 0, listOf(q), true),
    )

    private fun show() = rule.setContent {
        RemindMeTheme(dynamic = false) {
            ReminderEditor(draft, onChange = { draft = it }, onSave = {}, onDelete = null, onOpenQuestions = {}, onDismiss = {})
        }
    }

    @Test fun saveDisabledWhileTitleEmpty() {
        show()
        rule.onNodeWithTag("editorSave").assertIsNotEnabled()
        rule.onNodeWithTag("editorTitle").performTextInput("Metformin")
        rule.onNodeWithTag("editorSave").assertIsEnabled()
    }

    @Test fun pickingEveryDaySetsAllSevenBits() {
        show()
        rule.onNodeWithTag("everyDay").performClick()
        assertEquals(0b1111111, draft.days)
    }

    @Test fun switchingToReminderModeUpdatesDraft() {
        show()
        rule.onNodeWithTag("modeText").performClick()
        assertEquals(Mode.TEXT, draft.mode)
        rule.onNodeWithTag("modeCall").performClick()
        assertEquals(Mode.CALL, draft.mode)
    }

    @Test fun dayToggleFlipsOneBit() {
        show()
        rule.onNodeWithTag("day-toggle-2").performClick()
        assertEquals(0b0000101, draft.days)
    }

    @Test fun questionsReorderWithArrowsAndShowLockedChip() {
        var list by mutableStateOf(listOf(QuestionDraft("A?", emptyList()), QuestionDraft("B?", emptyList())))
        rule.setContent { RemindMeTheme(dynamic = false) { QuestionsEditor(list, onChange = { list = it }, onBack = {}) } }
        rule.onAllNodesWithTag("lockedRemindLater").assertCountEquals(2)
        rule.onNodeWithTag("q-down-0").performClick()
        assertEquals(listOf("B?", "A?"), list.map { it.prompt })
    }

    @Test fun noDaysShowsInlineError() {
        show()
        rule.onNodeWithTag("day-toggle-0").performClick()
        assertEquals(0, draft.days)
        rule.onNodeWithText("Choose at least one day").assertIsDisplayed()
        rule.onNodeWithTag("editorSave").assertIsNotEnabled()
    }

    @Test fun titleErrorAppearsAfterEditing() {
        show()
        rule.onNodeWithText("Enter reminder title").assertDoesNotExist()
        rule.onNodeWithTag("editorTitle").performTextInput("a")
        rule.onNodeWithTag("editorTitle").performTextClearance()
        rule.onNodeWithText("Enter reminder title").assertIsDisplayed()
    }

    @Test fun questionSheetTextSurvivesRestoration() {
        val tester = StateRestorationTester(rule)
        tester.setContent {
            RemindMeTheme(dynamic = false) {
                var list by androidx.compose.runtime.remember { mutableStateOf(listOf<QuestionDraft>()) }
                QuestionsEditor(list, onChange = { list = it }, onBack = {})
            }
        }
        rule.onNodeWithTag("addQuestion").performClick()
        rule.onNodeWithTag("questionPrompt").performTextInput("Half finished")
        rule.onNodeWithTag("saveQuestion").assertIsEnabled()
        tester.emulateSavedInstanceStateRestore()
        rule.onNodeWithTag("questionPrompt").assertTextContains("Half finished")
    }

    @Test fun shortEditorSheetIsNotFullScreen() {
        draft = ReminderDraft("r1", "Vitamin D", Category.MEDICINE, 8, 0, 0b1111111, Mode.CALL, 0, emptyList(), false)
        show()
        rule.waitForIdle()
        val sheet = rule.onNodeWithTag("editorSheet").getUnclippedBoundsInRoot()
        val metrics = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics
        val screenDp = metrics.heightPixels / metrics.density
        val sheetDp = (sheet.bottom - sheet.top).value
        assertTrue("editor sheet $sheetDp dp of $screenDp dp screen", sheetDp < screenDp - 48f)
        rule.onNodeWithTag("editorSave").assertIsDisplayed()
    }
}
