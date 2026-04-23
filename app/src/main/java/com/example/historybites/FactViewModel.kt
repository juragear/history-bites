package com.example.historybites

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FactViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repo = FactRepository(db)

    val facts: StateFlow<List<HistoryFact>> = repo.getAllFacts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _errors = Channel<String>(capacity = Channel.BUFFERED)
    val errors: Flow<String> = _errors.receiveAsFlow()

    fun fetchAndSave() {
        viewModelScope.launch {
            try {
                repo.fetchAndSave()
            } catch (e: GeminiFetchException) {
                Log.w("FactViewModel", "fetch failed: ${e.message}")
                _errors.trySend(
                    if (e.permanent) "Couldn't fetch a fact — check your API key or prompt."
                    else "Couldn't reach the fact service. Try again in a moment."
                )
            } catch (e: Exception) {
                Log.e("FactViewModel", "unexpected error", e)
                _errors.trySend("Something went wrong. Please try again.")
            }
        }
    }
}
