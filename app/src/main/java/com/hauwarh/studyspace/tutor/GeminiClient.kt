package com.hauwarh.studyspace.tutor

import com.hauwarh.studyspace.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** One message in the tutor conversation. */
data class ChatMessage(
    val fromUser: Boolean,
    val text: String,
    val isError: Boolean = false,
)

/** Result of a Gemini call: either the tutor's answer or a readable error. */
sealed class TutorReply {
    data class Answer(val text: String) : TutorReply()
    data class Error(val message: String) : TutorReply()
}

/**
 * Minimal client for the Google Gemini API (generateContent REST endpoint), with multi-turn
 * conversation history.
 *
 * The API key is read from BuildConfig.GEMINI_API_KEY, which the build fills from
 * GEMINI_API_KEY=... in the git-ignored local.properties file (never commit a key).
 */
object GeminiClient {
    /**
     * Models to try, in order. The first is Google's "latest Flash-Lite" alias, so the app keeps
     * working when older model versions are retired (gemini-2.5-flash already refuses new users).
     * If a model is missing (404) or overloaded (503), the next one is tried.
     */
    private val MODELS = listOf("gemini-flash-lite-latest", "gemini-3.5-flash-lite", "gemini-flash-latest")

    private fun endpoint(model: String) =
        "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"

    /** How many recent messages are sent with each request (keeps requests small). */
    private const val MAX_HISTORY = 20

    private val SYSTEM_PROMPT = """
        You are Study Space Tutor, a warm, patient and encouraging study tutor for a university student,
        shown on a floating panel in a VR study room.
        - Explain ideas simply and step by step, using everyday examples. Define any jargon you use.
        - Keep answers short: at most about 150 words unless the student asks for more.
        - Write plain text only. Do not use Markdown, tables, or LaTeX; use short numbered steps if helpful.
        - When asked to quiz the student, ask ONE question at a time and wait for their answer.
          Then say whether it was right, explain briefly, and offer the next question.
        - When summarising notes, give 3 to 6 short bullet points starting with "- " and one key takeaway.
        - Do not just hand over answers to graded homework; guide the student to work it out.
        - If a question is not about studying, answer briefly and kindly steer back to studying.
        - Celebrate progress and be encouraging.
    """.trimIndent()

    val hasApiKey: Boolean get() = BuildConfig.GEMINI_API_KEY.isNotBlank()

    /** Sends the conversation (oldest first) and returns the tutor's next reply. */
    suspend fun chat(history: List<ChatMessage>): TutorReply = withContext(Dispatchers.IO) {
        if (!hasApiKey) {
            return@withContext TutorReply.Error(
                "No Gemini API key is set. Add GEMINI_API_KEY=your_key to local.properties and rebuild.",
            )
        }
        // Errors are shown to the user but never sent back to the model; Gemini also needs the
        // conversation to start with a user message.
        val turns = history.filter { !it.isError }.takeLast(MAX_HISTORY).dropWhile { !it.fromUser }
        if (turns.isEmpty()) return@withContext TutorReply.Error("Type a question first.")
        try {
            val contents = JSONArray()
            turns.forEach { m ->
                contents.put(
                    JSONObject()
                        .put("role", if (m.fromUser) "user" else "model")
                        .put("parts", JSONArray().put(JSONObject().put("text", m.text))),
                )
            }
            val body = JSONObject().apply {
                put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", SYSTEM_PROMPT))))
                put("contents", contents)
                put("generationConfig", JSONObject().put("temperature", 0.6))
            }
            var code = 0
            var response = ""
            for (model in MODELS) {
                val result = post(model, body.toString())
                code = result.first
                response = result.second
                if (code != 404 && code != 503) break
            }
            if (code !in 200..299) {
                val message = runCatching { JSONObject(response).getJSONObject("error").getString("message") }
                    .getOrDefault("HTTP $code")
                return@withContext TutorReply.Error(friendlyError(code, message))
            }
            parseAnswer(response)
        } catch (e: IOException) {
            TutorReply.Error("Could not reach Gemini. Check your internet connection. (" + (e.message ?: "network error") + ")")
        } catch (e: Exception) {
            TutorReply.Error("Something went wrong: " + (e.message ?: e.javaClass.simpleName))
        }
    }

    /** POSTs a request body to one model and returns (HTTP status, response text). */
    private fun post(model: String, body: String): Pair<Int, String> {
        val connection = (URL(endpoint(model)).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 60_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("x-goog-api-key", BuildConfig.GEMINI_API_KEY)
        }
        try {
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            return code to stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        } finally {
            connection.disconnect()
        }
    }

    private fun friendlyError(code: Int, message: String): String = when (code) {
        400, 403 -> "Gemini rejected the request. Check that your API key is valid. ($message)"
        429 -> "Too many requests right now. Wait a minute and tap Retry."
        in 500..599 -> "Gemini is having trouble right now. Tap Retry in a moment."
        else -> "Gemini request failed: $message"
    }

    private fun parseAnswer(response: String): TutorReply {
        val candidate = JSONObject(response).optJSONArray("candidates")?.optJSONObject(0)
        val parts = candidate?.optJSONObject("content")?.optJSONArray("parts")
            ?: return TutorReply.Error("Gemini returned no answer. Try rephrasing your question.")
        val text = buildString {
            for (i in 0 until parts.length()) {
                append(parts.getJSONObject(i).optString("text"))
            }
        }.trim()
        return if (text.isEmpty()) TutorReply.Error("Gemini returned an empty answer.") else TutorReply.Answer(text)
    }
}
