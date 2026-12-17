package com.hauwarh.studyspace.tutor

import com.hauwarh.studyspace.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Minimal client for the Google Gemini API (generateContent REST endpoint).
 *
 * The API key is read from BuildConfig.GEMINI_API_KEY, which the build fills from
 * GEMINI_API_KEY=... in the git-ignored local.properties file. If no key is set,
 * the tutor falls back to a placeholder answer so the app still works.
 */
object GeminiClient {
    private const val MODEL = "gemini-2.5-flash"
    private const val ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    private const val SYSTEM_PROMPT =
        "You are a friendly study tutor in a VR study room. Explain things clearly and simply, " +
            "step by step, in at most 120 words. If the question is not about studying, gently steer back to studying."

    val hasApiKey: Boolean get() = BuildConfig.GEMINI_API_KEY.isNotBlank()

    suspend fun ask(question: String): String = withContext(Dispatchers.IO) {
        if (!hasApiKey) {
            return@withContext placeholderAnswer(question)
        }
        try {
            val body = JSONObject().apply {
                put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", SYSTEM_PROMPT))))
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put("role", "user")
                            .put("parts", JSONArray().put(JSONObject().put("text", question)))
                    ),
                )
            }
            val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 60_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("x-goog-api-key", BuildConfig.GEMINI_API_KEY)
            }
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            connection.disconnect()
            if (code !in 200..299) {
                val message = runCatching { JSONObject(response).getJSONObject("error").getString("message") }
                    .getOrDefault("HTTP $code")
                return@withContext "Gemini request failed: $message"
            }
            parseAnswer(response)
        } catch (e: IOException) {
            "Could not reach Gemini: " + (e.message ?: "network error")
        }
    }

    private fun parseAnswer(response: String): String {
        val parts = JSONObject(response)
            .optJSONArray("candidates")
            ?.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts")
            ?: return "Gemini returned no answer. Try rephrasing your question."
        return buildString {
            for (i in 0 until parts.length()) {
                append(parts.getJSONObject(i).optString("text"))
            }
        }.trim().ifEmpty { "Gemini returned an empty answer." }
    }

    private fun placeholderAnswer(question: String): String =
        "(Placeholder tutor) You asked: \"" + question + "\".\n\n" +
            "No Gemini API key is set yet. Add GEMINI_API_KEY=your_key to local.properties and rebuild " +
            "to get real answers from Google Gemini."
}
