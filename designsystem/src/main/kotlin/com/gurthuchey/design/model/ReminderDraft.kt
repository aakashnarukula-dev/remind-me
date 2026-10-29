package com.gurthuchey.design.model

/**
 * Limits copied from the current editors. simplecall and admin MainActivity agree on all of them:
 * name LengthFilter(80) (showScheduleDialog), question/response 300 and answer label 40
 * (scriptInput calls in showQuestionEditor), at most 10 questions and 4 answers (validConversation).
 */
object DraftLimits {
    const val TITLE_MAX = 80
    const val QUESTION_MAX = 300
    const val ANSWER_LABEL_MAX = 40
    const val RESPONSE_MAX = 300
    const val MAX_QUESTIONS = 10
    const val MAX_ANSWERS = 4
    const val EVERY_DAY = 0b1111111
    val PRE_MINUTES_CHOICES = listOf(0, 15, 30, 45, 60)
}

data class AnswerDraft(val label: String, val response: String)

data class QuestionDraft(val prompt: String, val answers: List<AnswerDraft>)

/** [days]: Monday = bit 0 ... Sunday = bit 6. */
data class ReminderDraft(
    val id: String,
    val title: String,
    val category: Category,
    val hour: Int,
    val minute: Int,
    val days: Int,
    val mode: Mode,
    val preMinutes: Int,
    val questions: List<QuestionDraft>,
    val isNew: Boolean,
)

enum class DraftError { TITLE_EMPTY, TITLE_TOO_LONG, NO_DAYS, NO_QUESTIONS, QUESTION_EMPTY, ANSWER_EMPTY }

/** The old editors only skip the question requirement for an existing medicine reminder with no questions. */
fun ReminderDraft.validate(): Set<DraftError> {
    val errors = mutableSetOf<DraftError>()
    val name = title.trim()
    if (name.isEmpty()) errors += DraftError.TITLE_EMPTY
    if (title.length > DraftLimits.TITLE_MAX) errors += DraftError.TITLE_TOO_LONG
    if (days and DraftLimits.EVERY_DAY == 0) errors += DraftError.NO_DAYS
    val needsQuestions = isNew || category != Category.MEDICINE || questions.isNotEmpty()
    if (needsQuestions && (questions.isEmpty() || questions.size > DraftLimits.MAX_QUESTIONS)) errors += DraftError.NO_QUESTIONS
    for (q in questions) {
        if (q.prompt.isBlank()) errors += DraftError.QUESTION_EMPTY
        if (q.answers.any { it.label.isBlank() }) errors += DraftError.ANSWER_EMPTY
    }
    return errors
}
