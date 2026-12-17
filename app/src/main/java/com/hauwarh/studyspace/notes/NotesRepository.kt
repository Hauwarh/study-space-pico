package com.hauwarh.studyspace.notes

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

/** One study note. */
data class Note(
    val id: Long,
    val title: String,
    val body: String,
    val updatedAt: Long,
)

/**
 * Keeps all notes in memory (as Compose state, so every panel sees changes) and saves them to
 * SharedPreferences as JSON on the device. Shared by the Notes panel and the AI Tutor panel
 * ("Summarise my notes").
 */
object NotesRepository {
    private const val PREFS = "study_space_notes"
    private const val KEY_NOTES_JSON = "notes_v2"
    private const val KEY_SELECTED = "selected_note_id"
    private const val KEY_LEGACY_SINGLE_NOTE = "notes" // used by the first version of the app

    private var prefs: SharedPreferences? = null

    val notes = mutableStateListOf<Note>()

    var selectedId by mutableStateOf<Long?>(null)
        private set

    val selected: Note? get() = notes.firstOrNull { it.id == selectedId }

    fun init(context: Context, defaultTitle: String) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        notes.clear()
        notes.addAll(parse(p.getString(KEY_NOTES_JSON, null)))
        if (notes.isEmpty()) {
            // Migrate the single note from the first app version, if there is one.
            val legacy = p.getString(KEY_LEGACY_SINGLE_NOTE, null)
            if (!legacy.isNullOrBlank()) {
                notes.add(Note(newId(), "My notes", legacy, System.currentTimeMillis()))
            }
        }
        if (notes.isEmpty()) {
            notes.add(Note(newId(), defaultTitle, "", System.currentTimeMillis()))
        }
        val savedSelected = p.getLong(KEY_SELECTED, -1L)
        selectedId = notes.firstOrNull { it.id == savedSelected }?.id ?: notes.first().id
        save()
    }

    fun create(title: String): Note {
        val note = Note(newId(), title, "", System.currentTimeMillis())
        notes.add(0, note)
        selectedId = note.id
        save()
        return note
    }

    fun select(id: Long) {
        if (notes.any { it.id == id }) {
            selectedId = id
            save()
        }
    }

    fun update(id: Long, title: String? = null, body: String? = null) {
        val index = notes.indexOfFirst { it.id == id }
        if (index < 0) return
        val old = notes[index]
        notes[index] = old.copy(
            title = title ?: old.title,
            body = body ?: old.body,
            updatedAt = System.currentTimeMillis(),
        )
        save()
    }

    /** Deletes a note. There is always at least one note, so deleting the last one creates a new empty note. */
    fun delete(id: Long, defaultTitle: String) {
        val index = notes.indexOfFirst { it.id == id }
        if (index < 0) return
        notes.removeAt(index)
        if (notes.isEmpty()) {
            notes.add(Note(newId(), defaultTitle, "", System.currentTimeMillis()))
        }
        if (selectedId == id) {
            selectedId = notes[index.coerceAtMost(notes.lastIndex)].id
        }
        save()
    }

    private fun newId(): Long {
        var id = System.currentTimeMillis()
        while (notes.any { it.id == id }) id++
        return id
    }

    private fun save() {
        val array = JSONArray()
        notes.forEach { n ->
            array.put(
                JSONObject()
                    .put("id", n.id)
                    .put("title", n.title)
                    .put("body", n.body)
                    .put("updatedAt", n.updatedAt),
            )
        }
        prefs?.edit()
            ?.putString(KEY_NOTES_JSON, array.toString())
            ?.putLong(KEY_SELECTED, selectedId ?: -1L)
            ?.apply()
    }

    private fun parse(json: String?): List<Note> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                Note(
                    id = o.getLong("id"),
                    title = o.optString("title"),
                    body = o.optString("body"),
                    updatedAt = o.optLong("updatedAt"),
                )
            }
        }.getOrDefault(emptyList())
    }
}
