package com.gurthuchey.design.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderDraftTest {
    private val question = QuestionDraft("Did you take it?", listOf(AnswerDraft("Yes", "Great")))

    private fun draft(
        title: String = "Metformin",
        category: Category = Category.MEDICINE,
        days: Int = 0b1111111,
        questions: List<QuestionDraft> = listOf(question),
        isNew: Boolean = true,
    ) = ReminderDraft("r1", title, category, 8, 0, days, Mode.CALL, 0, questions, isNew)

    @Test fun emptyTitleIsInvalid() {
        assertEquals(setOf(DraftError.TITLE_EMPTY), draft(title = "   ").validate())
    }

    @Test fun noDaysIsInvalid() {
        assertEquals(setOf(DraftError.NO_DAYS), draft(days = 0).validate())
    }

    @Test fun customWithoutQuestionIsInvalid() {
        assertTrue(DraftError.NO_QUESTIONS in draft(category = Category.CUSTOM, questions = emptyList(), isNew = false).validate())
    }

    @Test fun newCustomWithoutQuestionIsInvalid() {
        assertTrue(DraftError.NO_QUESTIONS in draft(category = Category.CUSTOM, questions = emptyList(), isNew = true).validate())
    }

    @Test fun validMedicineDraftHasNoErrors() {
        assertTrue(draft().validate().isEmpty())
        assertTrue(draft(questions = emptyList(), isNew = false).validate().isEmpty())
    }

    @Test fun titleLimitMatchesCurrentEditor() {
        assertEquals(80, DraftLimits.TITLE_MAX)
        assertTrue(draft(title = "a".repeat(80)).validate().isEmpty())
        assertEquals(setOf(DraftError.TITLE_TOO_LONG), draft(title = "a".repeat(81)).validate())
    }

    @Test fun emptyQuestionAndAnswerAreFlagged() {
        val bad = listOf(QuestionDraft(" ", listOf(AnswerDraft("", "x"))))
        assertEquals(setOf(DraftError.QUESTION_EMPTY, DraftError.ANSWER_EMPTY), draft(questions = bad).validate())
    }
}
