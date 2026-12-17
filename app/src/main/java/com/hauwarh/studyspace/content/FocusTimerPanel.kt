package com.hauwarh.studyspace.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.hauwarh.studyspace.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.LinearProgressIndicator
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import kotlinx.coroutines.delay

enum class TimerMode(val label: String, val minutes: Int) {
    FOCUS("Focus", 25),
    SHORT_BREAK("Short break", 5),
    LONG_BREAK("Long break", 15),
}

/** Pomodoro focus timer: counts down, switches between focus and break sessions. */
@Composable
fun FocusTimerPanel() {
    var mode by remember { mutableStateOf(TimerMode.FOCUS) }
    var remaining by remember { mutableIntStateOf(TimerMode.FOCUS.minutes * 60) }
    var running by remember { mutableStateOf(false) }
    var completedFocusSessions by remember { mutableIntStateOf(0) }

    fun selectMode(newMode: TimerMode) {
        mode = newMode
        remaining = newMode.minutes * 60
        running = false
    }

    LaunchedEffect(running, mode) {
        while (running && remaining > 0) {
            delay(1000)
            remaining -= 1
        }
        if (running && remaining == 0) {
            running = false
            if (mode == TimerMode.FOCUS) {
                completedFocusSessions += 1
                // Every 4th focus session earns a long break.
                selectMode(if (completedFocusSessions % 4 == 0) TimerMode.LONG_BREAK else TimerMode.SHORT_BREAK)
            } else {
                selectMode(TimerMode.FOCUS)
            }
        }
    }

    val total = mode.minutes * 60
    val minutes = remaining / 60
    val seconds = remaining % 60

    PanelFrame(
        title = stringResource(R.string.timer_title),
        subtitle = mode.label,
        size = TimerPanelSize,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimerMode.entries.forEach { m ->
                Button(onClick = { selectMode(m) }, enabled = m != mode) {
                    Text(m.label)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "%02d:%02d".format(minutes, seconds),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = PicoTheme.colorScheme.labelPrimary,
            style = PicoTheme.typography.titleLarge.copy(fontSize = 96.sp),
        )
        LinearProgressIndicator(
            progress = { 1f - remaining.toFloat() / total },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        ) {
            Button(onClick = { running = !running }) {
                Text(if (running) "Pause" else "Start")
            }
            Button(onClick = { selectMode(mode) }) {
                Text("Reset")
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Focus sessions completed: $completedFocusSessions",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = PicoTheme.colorScheme.labelPrimary,
            style = PicoTheme.typography.bodyLarge,
        )
    }
}
