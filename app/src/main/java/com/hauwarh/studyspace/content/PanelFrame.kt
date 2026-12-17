package com.hauwarh.studyspace.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.material.backgroundMaterial
import com.pico.spatial.ui.platform.Material

/**
 * Shared look for every floating panel: rounded glass background, an accent bar, a title in the
 * accent colour and an optional subtitle. Colours come from res/values/study_colors.xml.
 */
@Composable
fun PanelFrame(
    title: String,
    subtitle: String? = null,
    size: DpSize,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
                .backgroundMaterial(true, Material.Regular)
                .padding(28.dp),
    ) {
        Spacer(
            Modifier
                .width(56.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(StudyColors.accent),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            color = StudyColors.accent,
            style = PicoTheme.typography.titleLarge.copy(fontSize = 34.sp),
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                color = PicoTheme.colorScheme.labelSecondary,
                style = PicoTheme.typography.bodyLarge,
            )
        }
        Spacer(Modifier.height(16.dp))
        content()
    }
}

// Panel sizes in dp (used by StudyRoomStage to size the attachment panels).
val NotesPanelSize = DpSize(600.dp, 760.dp)
val TimerPanelSize = DpSize(560.dp, 720.dp)
val TutorPanelSize = DpSize(600.dp, 760.dp)
