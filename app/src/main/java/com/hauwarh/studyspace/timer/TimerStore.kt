package com.hauwarh.studyspace.timer

import android.content.Context
import android.content.SharedPreferences
import com.hauwarh.studyspace.R
import java.time.LocalDate

/**
 * Saves the timer settings (durations, alert on/off) and today's study stats on the device.
 * Default durations come from res/values/timer_settings.xml.
 */
class TimerStore(context: Context) {
    private val res = context.resources
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("study_space_timer", Context.MODE_PRIVATE)

    val sessionsBeforeLongBreak: Int = res.getInteger(R.integer.sessions_before_long_break).coerceIn(2, 8)
    val dailyGoal: Int = res.getInteger(R.integer.daily_session_goal).coerceIn(1, 20)

    var focusMinutes: Int
        get() = prefs.getInt("focus_minutes", res.getInteger(R.integer.default_focus_minutes)).coerceIn(FOCUS_RANGE)
        set(value) = prefs.edit().putInt("focus_minutes", value.coerceIn(FOCUS_RANGE)).apply()

    var shortBreakMinutes: Int
        get() = prefs.getInt("short_break_minutes", res.getInteger(R.integer.default_short_break_minutes)).coerceIn(SHORT_RANGE)
        set(value) = prefs.edit().putInt("short_break_minutes", value.coerceIn(SHORT_RANGE)).apply()

    var longBreakMinutes: Int
        get() = prefs.getInt("long_break_minutes", res.getInteger(R.integer.default_long_break_minutes)).coerceIn(LONG_RANGE)
        set(value) = prefs.edit().putInt("long_break_minutes", value.coerceIn(LONG_RANGE)).apply()

    var soundAndVibration: Boolean
        get() = prefs.getBoolean("sound_and_vibration", true)
        set(value) = prefs.edit().putBoolean("sound_and_vibration", value).apply()

    /** Focus sessions finished today (resets automatically on a new day). */
    val sessionsToday: Int
        get() = if (isToday()) prefs.getInt("sessions_today", 0) else 0

    /** Minutes of focus finished today. */
    val focusMinutesToday: Int
        get() = if (isToday()) prefs.getInt("focus_minutes_today", 0) else 0

    /** Focus sessions finished since the app was installed. */
    val totalSessions: Int
        get() = prefs.getInt("total_sessions", 0)

    fun recordFocusSession(minutes: Int) {
        val sessions = sessionsToday + 1
        val focused = focusMinutesToday + minutes
        prefs.edit()
            .putString("stats_date", today())
            .putInt("sessions_today", sessions)
            .putInt("focus_minutes_today", focused)
            .putInt("total_sessions", totalSessions + 1)
            .apply()
    }

    private fun today(): String = LocalDate.now().toString()

    private fun isToday(): Boolean = prefs.getString("stats_date", null) == today()

    companion object {
        val FOCUS_RANGE = 5..90
        val SHORT_RANGE = 1..30
        val LONG_RANGE = 5..60
    }
}
