package com.hauwarh.studyspace

import com.hauwarh.studyspace.content.QuizQuestion
import com.hauwarh.studyspace.content.StudyContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Checks the simple text formats used by assets/study_tips.txt and assets/quiz_questions.txt. */
class StudyContentTest {
    @Test
    fun cleanLines_dropsCommentsAndBlankLines() {
        val lines = listOf("# comment", "", "  Tip one  ", "   ", "Tip two")
        assertEquals(listOf("Tip one", "Tip two"), StudyContent.cleanLines(lines))
    }

    @Test
    fun parseQuizLine_splitsQuestionAndAnswer() {
        assertEquals(
            QuizQuestion("What is 2 + 2?", "4"),
            StudyContent.parseQuizLine("What is 2 + 2? | 4"),
        )
    }

    @Test
    fun parseQuizLine_keepsExtraBarsInAnswer() {
        assertEquals(QuizQuestion("Q", "a | b"), StudyContent.parseQuizLine("Q | a | b"))
    }

    @Test
    fun parseQuizLine_rejectsBadLines() {
        assertNull(StudyContent.parseQuizLine("No separator here"))
        assertNull(StudyContent.parseQuizLine(" | answer only"))
        assertNull(StudyContent.parseQuizLine("question only | "))
    }
}
