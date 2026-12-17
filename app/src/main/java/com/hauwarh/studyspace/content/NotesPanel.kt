package com.hauwarh.studyspace.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hauwarh.studyspace.R
import com.hauwarh.studyspace.notes.NotesRepository
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextArea
import com.pico.spatial.ui.design.TextField
import java.text.DateFormat
import java.util.Date

/**
 * Notes panel: a list of notes (create, select, delete) and an editor for the selected note.
 * Everything is saved on the device as you type (see NotesRepository).
 */
@Composable
fun NotesPanel() {
    val context = LocalContext.current
    val defaultTitle = stringResource(R.string.notes_new_title)
    remember { NotesRepository.init(context, defaultTitle) }

    val notes = NotesRepository.notes
    val selected = NotesRepository.selected
    var confirmDelete by remember { mutableStateOf(false) }

    // Cancel a pending "tap again to delete" when another note is selected.
    LaunchedEffect(NotesRepository.selectedId) { confirmDelete = false }

    PanelFrame(
        title = stringResource(R.string.notes_title),
        subtitle = stringResource(R.string.notes_subtitle),
        size = NotesPanelSize,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${notes.size} " + if (notes.size == 1) "note" else "notes",
                color = PicoTheme.colorScheme.labelSecondary,
                style = PicoTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Button(onClick = { NotesRepository.create(defaultTitle) }) {
                Text("+ New")
            }
            Button(
                onClick = {
                    val id = selected?.id ?: return@Button
                    if (confirmDelete) {
                        NotesRepository.delete(id, defaultTitle)
                        confirmDelete = false
                    } else {
                        confirmDelete = true
                    }
                },
                enabled = selected != null,
            ) {
                Text(if (confirmDelete) "Tap again to delete" else "Delete")
            }
        }
        Spacer(Modifier.height(10.dp))

        // Note list
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            notes.forEach { note ->
                val isSelected = note.id == selected?.id
                Text(
                    text = note.title.ifBlank { defaultTitle },
                    color = if (isSelected) StudyColors.accent else PicoTheme.colorScheme.labelPrimary,
                    style = PicoTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) StudyColors.accent.copy(alpha = 0.18f) else Color.Transparent)
                        .clickable { NotesRepository.select(note.id) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        if (selected != null) {
            TextField(
                value = selected.title,
                onValueChange = { NotesRepository.update(selected.id, title = it) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(10.dp))
            TextArea(
                value = selected.body,
                onValueChange = { NotesRepository.update(selected.id, body = it) },
                modifier = Modifier.fillMaxWidth().height(290.dp),
                placeholder = {
                    Text(
                        text = stringResource(R.string.notes_placeholder),
                        color = PicoTheme.colorScheme.labelTertiary,
                    )
                },
            )
            Spacer(Modifier.height(8.dp))
            val edited = remember(selected.updatedAt) {
                DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(selected.updatedAt))
            }
            Text(
                text = "${selected.body.length} characters  ·  edited $edited",
                color = PicoTheme.colorScheme.labelSecondary,
                style = PicoTheme.typography.bodyLarge,
            )
        }
    }
}
