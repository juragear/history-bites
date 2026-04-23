package com.example.historybites

import androidx.room.Entity
import androidx.room.PrimaryKey

data class GeminiRequest(
    val contents: List<Content>
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String
)

data class GeminiResponse(
    val candidates: List<Candidate>?
)

data class Candidate(
    val content: Content?
)

// This is YOUR fact object — fill in the fields
@Entity(tableName = "history_facts")
data class HistoryFact(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val dateReceived: String = "",
    val fact: String = "",
    val source: String = "",
    val searchQuery: String = ""
)
