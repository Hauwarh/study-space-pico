package com.hauwarh.studyspace.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.hauwarh.studyspace.R

/**
 * Study Space colours. The actual values live in res/values/study_colors.xml so they can be
 * changed without touching Kotlin code.
 */
object StudyColors {
    val accent: Color @Composable get() = colorResource(R.color.study_accent)
    val accentSoft: Color @Composable get() = colorResource(R.color.study_accent_soft)
    val success: Color @Composable get() = colorResource(R.color.study_success)
    val warning: Color @Composable get() = colorResource(R.color.study_warning)
    val error: Color @Composable get() = colorResource(R.color.study_error)
    val userMessage: Color @Composable get() = colorResource(R.color.study_user_message)
    val tutorMessage: Color @Composable get() = colorResource(R.color.study_tutor_message)
}
