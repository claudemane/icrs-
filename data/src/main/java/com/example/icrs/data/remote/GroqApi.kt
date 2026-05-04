package com.example.icrs.data.remote

import android.util.Log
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
class GroqApi @Inject constructor() {

    private val apiKey = BuildConfig.GROQ_KEY.trim().removeSurrounding("\"")

    suspend fun generateExplanation(prompt: String): String = withContext(Dispatchers.IO) {
        // Safe logging: only show length and prefix/suffix
        val maskedKey = if (apiKey.length > 8) {
            "${apiKey.take(4)}...${apiKey.takeLast(4)} (Length: ${apiKey.length})"
        } else {
            "Too short/Empty (Length: ${apiKey.length})"
        }
        Log.d("GROQ_SAFE_DEBUG", "Using Key: $maskedKey")
        
        if (apiKey.isBlank()) {
            return@withContext "AI Error: GROQ_KEY is missing in local.properties"
        }

        try {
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

            val responseCode = conn.responseCode
            val stream = if (responseCode in 200..299) conn.inputStream else conn.errorStream
            val responseText = stream?.bufferedReader()?.use { it.readText() } ?: ""

            Log.d("GROQ_SAFE_DEBUG", "Response Code: $responseCode")
            if (responseCode !in 200..299) {
                Log.d("GROQ_SAFE_DEBUG", "Error Body: $responseText")
            }

            if (responseCode !in 200..299) {
                val errorMsg = try {
                    JSONObject(responseText).getJSONObject("error").getString("message")
                } catch (e: Exception) {
                    "HTTP $responseCode: $responseText"
                }
                return@withContext "AI Error: $errorMsg"
            }

            JSONObject(responseText)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        } catch (e: Exception) {
            Log.e("GROQ_SAFE_DEBUG", "Network Error", e)
            "Connection Error: ${e.localizedMessage ?: "Please check your internet connection."}"
        }
    }
}