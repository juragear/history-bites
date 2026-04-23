package com.example.historybites

class FactRepository(
    private val db: AppDatabase,
    private val gemini: GeminiRepository = GeminiRepository(),
) {

    suspend fun fetchAndSave(): HistoryFact {
        val fact = gemini.fetchFact()
        db.factDao().insertFact(fact)
        return fact
    }

    fun getAllFacts() = db.factDao().getAllFacts()
}
