package com.hauwarh.studyspace.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hauwarh.studyspace.R
import com.hauwarh.studyspace.notes.NotesRepository
import com.hauwarh.studyspace.tutor.ChatMessage
import com.hauwarh.studyspace.tutor.GeminiClient
import com.hauwarh.studyspace.tutor.TutorReply
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextField
import kotlinx.coroutines.launch

private const val MAX_NOTE_CHARS = 6_000

/**
 * AI Tutor panel: a multi-turn chat with Google Gemini, quick-action buttons (Explain simply,
 * Quiz me, Summarise my notes), loading and error states with Retry, and an offline mode that
 * still offers practice questions from assets/quiz_questions.txt when no API key is set.
 */
@Composable
fun TutorPanel() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()
    val quiz = remember { StudyContent.quizQuestions(context).shuffled() }
    val welcome = stringResource(R.string.tutor_welcome)
    val thinkingText = stringResource(R.string.tutor_thinking)

    val messages = remember { mutableStateListOf<ChatMessage>() }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var quizIndex by remember { mutableStateOf(0) }
    var pendingAnswer by remember { mutableStateOf<String?>(null) }
    val hasKey = GeminiClient.hasApiKey

    LaunchedEffect(messages.size, loading) { scroll.animateScrollTo(scroll.maxValue) }

    fun requestReply() {
        if (loading) return
        loading = true
        scope.launch {
            when (val reply = GeminiClient.chat(messages.toList())) {
                is TutorReply.Answer -> messages.add(ChatMessage(fromUser = false, text = reply.text))
                is TutorReply.Error -> messages.add(ChatMessage(fromUser = false, text = reply.message, isError = true))
            }
            loading = false
        }
    }

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || loading) return
        pendingAnswer = null
        messages.add(ChatMessage(fromUser = true, text = trimmed))
        if (hasKey) {
            requestReply()
        } else {
            messages.add(
                ChatMessage(
                    fromUser = false,
                    text = "I need a Gemini API key to answer questions. Ask whoever built the app to add " +
                        "GEMINI_API_KEY to local.properties. Meanwhile, tap Quiz me for practice questions.",
                    isError = true,
                ),
            )
        }
    }

    fun retry() {
        // Remove trailing error messages, then ask again with the same history.
        while (messages.isNotEmpty() && messages.last().isError) messages.removeAt(messages.lastIndex)
        if (messages.lastOrNull()?.fromUser == true) requestReply()
    }

    fun explainSimply() {
        val topic = input.trim()
        when {
            topic.isNotEmpty() -> {
                send("Explain this simply, as if I am new to it, with an everyday example: $topic")
                input = ""
            }
            messages.any { !it.fromUser && !it.isError } ->
                send("Please explain your last answer more simply, with an everyday example.")
            else -> messages.add(ChatMessage(false, "Type a topic in the box first, then tap Explain simply."))
        }
    }

    fun quizMe() {
        if (hasKey) {
            val topic = input.trim()
            val note = NotesRepository.selected
            val prompt = when {
                topic.isNotEmpty() -> "Quiz me on: $topic"
                note != null && note.body.isNotBlank() ->
                    "Quiz me on my notes titled \"${note.title}\":\n${note.body.take(MAX_NOTE_CHARS)}"
                messages.isNotEmpty() -> "Quiz me on what we have been discussing."
                else -> "Quiz me with a general study-skills question."
            }
            input = ""
            send(prompt)
        } else if (quiz.isNotEmpty()) {
            val q = quiz[quizIndex % quiz.size]
            quizIndex += 1
            messages.add(ChatMessage(fromUser = false, text = "Practice question: ${q.question}"))
            pendingAnswer = q.answer
        } else {
            messages.add(ChatMessage(false, "No practice questions found in quiz_questions.txt.", isError = true))
        }
    }

    fun summariseNotes() {
        val note = NotesRepository.selected
        if (note == null || note.body.isBlank()) {
            messages.add(ChatMessage(false, "Your current note is empty. Write something in the Notes panel first."))
            return
        }
        if (hasKey) {
            send("Summarise my notes titled \"${note.title}\":\n${note.body.take(MAX_NOTE_CHARS)}")
        } else {
            // Offline fallback: first few sentences plus a word count.
            val sentences = note.body.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
            val words = note.body.split(Regex("\\s+")).count { it.isNotBlank() }
            messages.add(
                ChatMessage(
                    fromUser = false,
                    text = "Offline summary of \"${note.title}\" ($words words):\n" +
                        sentences.take(3).joinToString("\n") { "- " + it.trim() },
                ),
            )
        }
    }

    PanelFrame(
        title = stringResource(R.string.tutor_title),
        subtitle = stringResource(R.string.tutor_subtitle),
        size = TutorPanelSize,
    ) {
        if (!hasKey) {
            Text(
                text = "Offline mode: no Gemini API key set. Quiz me and Summarise still work.",
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudyColors.warning.copy(alpha = 0.18f))
                    .padding(10.dp),
                color = StudyColors.warning,
                style = PicoTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(8.dp))
        }

        // Conversation
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (hasKey) 380.dp else 330.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(PicoTheme.colorScheme.fillTertiary)
                .verticalScroll(scroll)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ChatBubble(ChatMessage(fromUser = false, text = welcome))
            messages.forEach { ChatBubble(it) }
            if (loading) {
                Text(text = thinkingText, color = StudyColors.accentSoft, style = PicoTheme.typography.bodyLarge)
            }
        }
        Spacer(Modifier.height(10.dp))

        // Retry / show answer / clear row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!loading && messages.lastOrNull()?.isError == true && hasKey) {
                Button(onClick = { retry() }) { Text("Retry") }
            }
            pendingAnswer?.let { answer ->
                Button(onClick = {
                    messages.add(ChatMessage(fromUser = false, text = "Answer: $answer"))
                    pendingAnswer = null
                }) { Text("Show answer") }
            }
            if (messages.isNotEmpty() && !loading) {
                Button(onClick = { messages.clear(); pendingAnswer = null }) { Text("Clear chat") }
            }
        }
        Spacer(Modifier.height(8.dp))

        // Quick actions
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { explainSimply() }, enabled = !loading) { Text("Explain simply") }
            Button(onClick = { quizMe() }, enabled = !loading) { Text("Quiz me") }
            Button(onClick = { summariseNotes() }, enabled = !loading) { Text("Summarise my notes") }
        }
        Spacer(Modifier.height(10.dp))

        // Input
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = {
                    Text(text = stringResource(R.string.tutor_input_placeholder), color = PicoTheme.colorScheme.labelTertiary)
                },
            )
            Button(
                onClick = { send(input); input = "" },
                enabled = !loading && input.isNotBlank(),
            ) { Text("Send") }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val color = when {
        message.isError -> StudyColors.error
        message.fromUser -> StudyColors.userMessage
        else -> StudyColors.tutorMessage
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (message.fromUser) StudyColors.accent.copy(alpha = 0.20f) else PicoTheme.colorScheme.fillSecondary)
            .padding(10.dp),
    ) {
        Text(
            text = if (message.fromUser) "You" else "Tutor",
            color = if (message.fromUser) StudyColors.accentSoft else StudyColors.accent,
            style = PicoTheme.typography.bodyLarge,
        )
        Text(text = message.text, color = color, style = PicoTheme.typography.bodyLarge)
    }
}
