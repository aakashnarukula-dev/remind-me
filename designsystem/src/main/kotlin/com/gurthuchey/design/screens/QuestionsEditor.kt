package com.gurthuchey.design.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.gurthuchey.design.LocalStrings
import com.gurthuchey.design.icons.Symbol
import com.gurthuchey.design.icons.SymbolGlyph
import com.gurthuchey.design.model.AnswerDraft
import com.gurthuchey.design.model.DraftLimits
import com.gurthuchey.design.model.QuestionDraft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionsEditor(
    questions: List<QuestionDraft>,
    onChange: (List<QuestionDraft>) -> Unit,
    onBack: () -> Unit,
) {
    val s = LocalStrings.current
    // -1 = closed, questions.size = adding, else editing that index
    var editing by rememberSaveable { mutableStateOf(-1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(s.get("Questions & answers")) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Symbol(SymbolGlyph.CLOSE, contentDescription = s.get("Back")) }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(questions) { index, q ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${s.get("Question")} ${index + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = { onChange(questions.move(index, index - 1)) },
                                    enabled = index > 0,
                                    modifier = Modifier.testTag("q-up-$index"),
                                ) { Symbol(SymbolGlyph.KEYBOARD_ARROW_UP, contentDescription = s.get("Move up")) }
                                IconButton(
                                    onClick = { onChange(questions.move(index, index + 1)) },
                                    enabled = index < questions.lastIndex,
                                    modifier = Modifier.testTag("q-down-$index"),
                                ) {
                                    Symbol(
                                        SymbolGlyph.KEYBOARD_ARROW_UP,
                                        modifier = Modifier.rotate(180f),
                                        contentDescription = s.get("Move down"),
                                    )
                                }
                                IconButton(onClick = { editing = index }, modifier = Modifier.testTag("q-edit-$index")) {
                                    Symbol(SymbolGlyph.EDIT, contentDescription = s.get("Edit question"))
                                }
                            }
                            Text(q.prompt, style = MaterialTheme.typography.bodyLarge, maxLines = 3)
                            Row(
                                Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                q.answers.forEach { a -> AssistChip(onClick = { editing = index }, label = { Text(a.label) }) }
                                AssistChip(
                                    onClick = {},
                                    enabled = false,
                                    label = { Text(s.get("Remind me later")) },
                                    leadingIcon = { Symbol(SymbolGlyph.LOCK, size = 18.dp) },
                                    modifier = Modifier.testTag("lockedRemindLater"),
                                )
                            }
                        }
                    }
                }
            }
            Button(
                onClick = { editing = questions.size },
                enabled = questions.size < DraftLimits.MAX_QUESTIONS,
                modifier = Modifier.fillMaxWidth().padding(16.dp).testTag("addQuestion"),
            ) {
                Symbol(SymbolGlyph.ADD, size = ButtonDefaults.IconSize)
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(s.get("Add question"))
            }
        }
    }

    if (editing >= 0) {
        val existing = questions.getOrNull(editing)
        QuestionSheet(
            initial = existing ?: QuestionDraft("", emptyList()),
            isNew = existing == null,
            onSave = { q ->
                onChange(if (existing == null) questions + q else questions.toMutableList().also { it[editing] = q })
                editing = -1
            },
            onDelete = if (existing == null) null else {
                { onChange(questions.toMutableList().also { it.removeAt(editing) }); editing = -1 }
            },
            onDismiss = { editing = -1 },
        )
    }
}

private fun <T> List<T>.move(from: Int, to: Int): List<T> =
    toMutableList().also { val item = it.removeAt(from); it.add(to, item) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionSheet(
    initial: QuestionDraft,
    isNew: Boolean,
    onSave: (QuestionDraft) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val s = LocalStrings.current
    var prompt by rememberSaveable { mutableStateOf(initial.prompt) }
    val labels = rememberSaveable(saver = StringListSaver) { mutableStateListOfStrings(initial.answers.map { it.label }) }
    val responses = rememberSaveable(saver = StringListSaver) { mutableStateListOfStrings(initial.answers.map { it.response }) }
    var promptTouched by rememberSaveable { mutableStateOf(false) }
    val promptError = promptTouched && prompt.isBlank()
    val answerBad = (0 until DraftLimits.MAX_ANSWERS).any { labels[it].isBlank() && responses[it].isNotBlank() }
    val canSave = prompt.isNotBlank() && !answerBad

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(s.get(if (isNew) "Add question" else "Edit question"), style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = prompt,
                onValueChange = { promptTouched = true; prompt = it.take(DraftLimits.QUESTION_MAX) },
                label = { Text(s.get("Question")) },
                isError = promptError,
                supportingText = { if (promptError) Text(s.get("Enter question")) },
                modifier = Modifier.fillMaxWidth().testTag("questionPrompt"),
                minLines = 2,
            )
            Text(
                s.get("Answer buttons (optional)"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            for (i in 0 until DraftLimits.MAX_ANSWERS) {
                val labelError = labels[i].isBlank() && responses[i].isNotBlank()
                OutlinedTextField(
                    value = labels[i],
                    onValueChange = { labels[i] = it.take(DraftLimits.ANSWER_LABEL_MAX) },
                    label = { Text("${s.get("Answer")} ${i + 1}") },
                    singleLine = true,
                    isError = labelError,
                    supportingText = { if (labelError) Text(s.get("Enter button text")) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = responses[i],
                    onValueChange = { responses[i] = it.take(DraftLimits.RESPONSE_MAX) },
                    label = { Text(s.get("Response after this answer (optional)")) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
            }
            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) { Text(s.get("Delete")) }
                }
                Button(
                    onClick = {
                        if (canSave) {
                            onSave(
                                QuestionDraft(
                                    prompt.trim(),
                                    (0 until DraftLimits.MAX_ANSWERS).filter { labels[it].isNotBlank() }
                                        .map { AnswerDraft(labels[it].trim(), responses[it].trim()) },
                                ),
                            )
                        }
                    },
                    enabled = canSave,
                    modifier = Modifier.testTag("saveQuestion"),
                ) { Text(s.get("Save question")) }
            }
        }
    }
}

private val StringListSaver = androidx.compose.runtime.saveable.listSaver<androidx.compose.runtime.snapshots.SnapshotStateList<String>, String>(
    save = { it.toList() },
    restore = { saved -> androidx.compose.runtime.mutableStateListOf<String>().also { it.addAll(saved) } },
)

private fun mutableStateListOfStrings(initial: List<String>) =
    androidx.compose.runtime.mutableStateListOf<String>().also { l ->
        repeat(DraftLimits.MAX_ANSWERS) { l.add(initial.getOrNull(it) ?: "") }
    }
