package com.hauwarh.studyspace.content

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.hauwarh.studyspace.R
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextArea

private const val PREFS = "study_space_notes"
private const val KEY_NOTES = "notes"

/** Notes panel: a multi-line text area whose content is saved on the device as you type. */
@Composable
fun NotesPanel() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var notes by remember { mutableStateOf(prefs.getString(KEY_NOTES, "") ?: "") }

    PanelFrame(
        title = stringResource(R.string.notes_title),
        subtitle = stringResource(R.string.notes_subtitle),
        size = NotesPanelSize,
    ) {
        TextArea(
            value = notes,
            onValueChange = { newValue ->
                notes = newValue
                prefs.edit().putString(KEY_NOTES, newValue).apply()
            },
            modifier = Modifier.fillMaxWidth().height(480.dp),
            placeholder = {
                Text(
                    text = stringResource(R.string.notes_placeholder),
                    color = PicoTheme.colorScheme.labelPrimary,
                )
            },
        )
        Text(
            text = "${notes.length} characters",
            color = PicoTheme.colorScheme.labelPrimary,
            style = PicoTheme.typography.bodyLarge,
        )
    }
}
