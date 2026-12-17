package com.hauwarh.studyspace.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hauwarh.studyspace.R
import com.hauwarh.studyspace.timer.SessionAlert
import com.hauwarh.studyspace.timer.TimerStore
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.LinearProgressIndicator
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import kotlinx.coroutines.delay

enum class TimerMode(val label: String) {
    FOCUS("Focus"),
    SHORT_BREAK("Short break"),
    LONG_BREAK("Long break"),
}

/**
 * Pomodoro focus timer: counts down, switches between focus and break sessions, beeps/vibrates
 * and shows a banner when a session ends, lets you change the durations, tracks today's
 * sessions, and shows a study tip from assets/study_tips.txt.
 */
@Composable
fun FocusTimerPanel() {
    val context = LocalContext.current
    val store = remember { TimerStore(context) }
    val tips = remember { StudyContent.studyTips(context).shuffled() }
    val doneFocusText = stringResource(R.string.timer_done_focus)
    val doneBreakText = stringResource(R.string.timer_done_break)

    var focusMinutes by remember { mutableIntStateOf(store.focusMinutes) }
    var shortMinutes by remember { mutableIntStateOf(store.shortBreakMinutes) }
    var longMinutes by remember { mutableIntStateOf(store.longBreakMinutes) }
    var alertsOn by remember { mutableStateOf(store.soundAndVibration) }

    fun minutesFor(m: TimerMode) = when (m) {
        TimerMode.FOCUS -> focusMinutes
        TimerMode.SHORT_BREAK -> shortMinutes
        TimerMode.LONG_BREAK -> longMinutes
    }

    var mode by remember { mutableStateOf(TimerMode.FOCUS) }
    var remaining by remember { mutableIntStateOf(focusMinutes * 60) }
    var running by remember { mutableStateOf(false) }
    var sessionsToday by remember { mutableIntStateOf(store.sessionsToday) }
    var minutesToday by remember { mutableIntStateOf(store.focusMinutesToday) }
    var banner by remember { mutableStateOf<String?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var tipIndex by remember { mutableIntStateOf(0) }

    fun selectMode(newMode: TimerMode) {
        mode = newMode
        remaining = minutesFor(newMode) * 60
        running = false
    }

    LaunchedEffect(running, mode) {
        while (running && remaining > 0) {
            delay(1000)
            remaining -= 1
        }
        if (running && remaining == 0) {
            running = false
            if (alertsOn) SessionAlert.play(context)
            if (mode == TimerMode.FOCUS) {
                store.recordFocusSession(focusMinutes)
                sessionsToday = store.sessionsToday
                minutesToday = store.focusMinutesToday
                banner = doneFocusText
                tipIndex += 1
                val longBreak = store.totalSessions % store.sessionsBeforeLongBreak == 0
                selectMode(if (longBreak) TimerMode.LONG_BREAK else TimerMode.SHORT_BREAK)
            } else {
                banner = doneBreakText
                selectMode(TimerMode.FOCUS)
            }
        }
    }

    val total = (minutesFor(mode) * 60).coerceAtLeast(1)
    val minutes = remaining / 60
    val seconds = remaining % 60

    PanelFrame(
        title = stringResource(R.string.timer_title),
        subtitle = mode.label,
        size = TimerPanelSize,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimerMode.entries.forEach { m ->
                Button(onClick = { selectMode(m); banner = null }, enabled = m != mode) {
                    Text(m.label)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "%02d:%02d".format(minutes, seconds),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = PicoTheme.colorScheme.labelPrimary,
            style = PicoTheme.typography.titleLarge.copy(fontSize = 88.sp),
        )
        LinearProgressIndicator(
            progress = { 1f - remaining.toFloat() / total },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        ) {
            Button(onClick = { running = !running; banner = null }) {
                Text(if (running) "Pause" else "Start")
            }
            Button(onClick = { selectMode(mode) }) {
                Text("Reset")
            }
            Button(onClick = { showSettings = !showSettings }) {
                Text(if (showSettings) "Done" else "Settings")
            }
        }
        Spacer(Modifier.height(12.dp))

        // Visual alert when a session ends.
        banner?.let { message ->
            Text(
                text = message,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudyColors.success.copy(alpha = 0.22f))
                    .padding(12.dp),
                textAlign = TextAlign.Center,
                color = StudyColors.success,
                style = PicoTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(10.dp))
        }

        // Today's stats
        Text(
            text = "Today: $sessionsToday / ${store.dailyGoal} sessions  ·  $minutesToday min focused",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = if (sessionsToday >= store.dailyGoal) StudyColors.success else PicoTheme.colorScheme.labelPrimary,
            style = PicoTheme.typography.bodyLarge,
        )
        LinearProgressIndicator(
            progress = { (sessionsToday.toFloat() / store.dailyGoal).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        )
        Spacer(Modifier.height(14.dp))

        if (showSettings) {
            DurationRow("Focus", focusMinutes, TimerStore.FOCUS_RANGE) {
                focusMinutes = it; store.focusMinutes = it
                if (mode == TimerMode.FOCUS && !running) remaining = it * 60
            }
            DurationRow("Short break", shortMinutes, TimerStore.SHORT_RANGE) {
                shortMinutes = it; store.shortBreakMinutes = it
                if (mode == TimerMode.SHORT_BREAK && !running) remaining = it * 60
            }
            DurationRow("Long break", longMinutes, TimerStore.LONG_RANGE) {
                longMinutes = it; store.longBreakMinutes = it
                if (mode == TimerMode.LONG_BREAK && !running) remaining = it * 60
            }
            Button(onClick = { alertsOn = !alertsOn; store.soundAndVibration = alertsOn }) {
                Text(if (alertsOn) "Alert: sound + vibration" else "Alert: banner only")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StudyColors.accent.copy(alpha = 0.12f))
                    .padding(14.dp),
            ) {
                Text(
                    text = stringResource(R.string.tip_heading),
                    color = StudyColors.accent,
                    style = PicoTheme.typography.bodyLarge,
                )
                Text(
                    text = tips[tipIndex % tips.size],
                    color = PicoTheme.colorScheme.labelPrimary,
                    style = PicoTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(6.dp))
                Button(onClick = { tipIndex += 1 }) { Text("Next tip") }
            }
        }
    }
}

/** One "Label   [-]  25 min  [+]" row in the timer settings. */
@Composable
private fun DurationRow(label: String, minutes: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = PicoTheme.colorScheme.labelPrimary,
            style = PicoTheme.typography.bodyLarge,
        )
        Button(onClick = { onChange((minutes - 1).coerceIn(range)) }, enabled = minutes > range.first) { Text("-") }
        Text(
            text = "$minutes min",
            modifier = Modifier.width(90.dp),
            textAlign = TextAlign.Center,
            color = PicoTheme.colorScheme.labelPrimary,
            style = PicoTheme.typography.bodyLarge,
        )
        Button(onClick = { onChange((minutes + 1).coerceIn(range)) }, enabled = minutes < range.last) { Text("+") }
    }
}
