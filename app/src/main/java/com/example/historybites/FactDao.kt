package com.example.historybites
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FactDao {

    @Insert
    suspend fun insertFact(fact: HistoryFact)

    @Query("SELECT * FROM history_facts ORDER BY id DESC")
    fun getAllFacts(): Flow<List<HistoryFact>>
}