package com.example.historybites

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GeminiFetchException(
    message: String,
    val permanent: Boolean,
    cause: Throwable? = null,
) : Exception(message, cause)

private object GeminiApi {
    val service: GeminiApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }
}

class GeminiRepository(
    private val api: GeminiApiService = GeminiApi.service,
) {

    suspend fun fetchFact(): HistoryFact {
        val prompt = """
            You are an API backend for a daily historical fact notification app. Provide one highly obscure, fascinating, and random historical fact sourced from Wikipedia. It can be from any era, culture, or country.
            Your response must be:

            Written in a fun, playful, and engaging tone that sparks curiosity.
            Strictly under 50 words.
            Respond in JSON with exactly these fields:
            {
              "fact": "...",
              "source": "...",
              "searchQuery": "..."
            }
            No markdown, no backticks, just raw JSON.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt))))
        )

        val response = try {
            api.getFact(apiKey = BuildConfig.GEMINI_API_KEY, request = request)
        } catch (e: HttpException) {
            // 4xx (except 408/429) are caller errors — bad key, bad prompt. Don't retry.
            val code = e.code()
            val permanent = code in 400..499 && code != 408 && code != 429
            throw GeminiFetchException("HTTP $code", permanent, e)
        } catch (e: IOException) {
            throw GeminiFetchException("network error: ${e.message}", permanent = false, cause = e)
        }

        val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw GeminiFetchException("empty Gemini response", permanent = false)

        val cleaned = rawText.trim()
            .removePrefix("```json").removePrefix("```")
            .removeSuffix("```").trim()

        val parsed = try {
            Gson().fromJson(cleaned, HistoryFact::class.java)
        } catch (e: JsonSyntaxException) {
            throw GeminiFetchException("JSON parse error", permanent = false, cause = e)
        } ?: throw GeminiFetchException("null parsed fact", permanent = false)

        if (parsed.fact.isBlank()) {
            throw GeminiFetchException("blank fact from model", permanent = false)
        }

        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            .format(java.util.Date())
        return parsed.copy(dateReceived = today)
    }
}
