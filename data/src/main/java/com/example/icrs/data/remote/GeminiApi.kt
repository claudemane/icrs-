package com.example.icrs.data.remote

import com.example.icrs.data.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiApi @Inject constructor() {

    private val apiKey = BuildConfig.GROQ_KEY // Note: Currently using GROQ_KEY as placeholder

    suspend fun generateExplanation(prompt: String): String = withContext(Dispatchers.IO) {
        try {
            // This is currently a placeholder implementation using Groq's API structure
            val url = URL("https://api.groq.com/openai/v1/chat/completions")
            val body = JSONObject().apply {
                put("model", "llama-3.1-8b-instant")
                put("max_tokens", 120)
                put("messages", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                })
            }.toString()

            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput      = true
                connectTimeout = 10_000
                readTimeout    = 15_000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $apiKey")
            }
            conn.outputStream.use { it.write(body.toByteArray()) }

            val response = conn.inputStream.bufferedReader().readText()
            JSONObject(response)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        } catch (e: Exception) {
            "This course aligns with your career path based on your academic profile."
        }
    }
}
