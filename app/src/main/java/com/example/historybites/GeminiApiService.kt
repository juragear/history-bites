package com.example.historybites

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface GeminiApiService {
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun getFact(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}
