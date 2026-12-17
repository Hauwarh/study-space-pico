package com.hauwarh.studyspace.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.SpatialView
import kotlin.math.roundToInt

private const val NOTES_ID = "notes_panel"
private const val TIMER_ID = "timer_panel"
private const val TUTOR_ID = "tutor_panel"

/**
 * The study room: a Mixed Stage (passthrough) with three floating panels arranged in an arc
 * around the user. Stage coordinates use a floor origin with +Y up, so eye level is about 1.4 m.
 * Positions are a starting point and may need tuning on the PICO emulator or device.
 */
@Composable
fun StudyRoomStage() {
    val density = LocalDensity.current
    fun DpSize.toPx(): IntSize = with(density) {
        IntSize(width.toPx().roundToInt(), height.toPx().roundToInt())
    }

    SpatialView(
        initial = { content, attachments ->
            fun place(id: String, position: Vector3, yawDegrees: Float) {
                attachments.entity(id = id)?.apply {
                    components[TransformComponent::class.java]?.apply {
                        setPosition(position)
                        setEulerAngles(EulerAngles(0f, yawDegrees, 0f))
                    }
                    content.addEntity(this)
                }
            }
            // Notes on the left, timer straight ahead and slightly lower, tutor on the right.
            place(NOTES_ID, Vector3(-0.85f, 1.40f, -1.45f), 28f)
            place(TIMER_ID, Vector3(0f, 1.30f, -1.70f), 0f)
            place(TUTOR_ID, Vector3(0.85f, 1.40f, -1.45f), -28f)
        },
        attachments = {
            AttachmentPanel(id = NOTES_ID, size = NotesPanelSize.toPx()) { NotesPanel() }
            AttachmentPanel(id = TIMER_ID, size = TimerPanelSize.toPx()) { FocusTimerPanel() }
            AttachmentPanel(id = TUTOR_ID, size = TutorPanelSize.toPx()) { TutorPanel() }
        },
    )
}
