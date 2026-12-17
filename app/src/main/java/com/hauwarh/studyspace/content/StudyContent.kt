package com.hauwarh.studyspace.content

import android.content.Context

/** A practice question read from assets/quiz_questions.txt. */
data class QuizQuestion(val question: String, val answer: String)

/**
 * Loads the plain-text content files in app/src/main/assets. They are deliberately simple
 * (one item per line, # for comments) so they can be edited safely from the GitHub website.
 */
object StudyContent {
    /** Trims lines and drops empty lines and # comments. */
    fun cleanLines(lines: List<String>): List<String> =
        lines.map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }

    /** Parses "question | answer"; returns null for a line that is not in that format. */
    fun parseQuizLine(line: String): QuizQuestion? {
        val parts = line.split("|", limit = 2)
        return if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
            QuizQuestion(parts[0].trim(), parts[1].trim())
        } else {
            null
        }
    }

    private fun readLines(context: Context, fileName: String): List<String> =
        runCatching {
            context.assets.open(fileName).bufferedReader().use { cleanLines(it.readLines()) }
        }.getOrDefault(emptyList())

    fun studyTips(context: Context): List<String> =
        readLines(context, "study_tips.txt").ifEmpty { listOf("Take a deep breath and start with one small step.") }

    fun quizQuestions(context: Context): List<QuizQuestion> =
        readLines(context, "quiz_questions.txt").mapNotNull { parseQuizLine(it) }
}
