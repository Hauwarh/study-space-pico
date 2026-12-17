package com.hauwarh.studyspace.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.hauwarh.studyspace.R

// Placeholder; replaced by the full panel in a later commit.
@Composable
fun TutorPanel() {
    PanelFrame(
        title = stringResource(R.string.tutor_title),
        subtitle = stringResource(R.string.tutor_subtitle),
        size = TutorPanelSize,
    ) {}
}
