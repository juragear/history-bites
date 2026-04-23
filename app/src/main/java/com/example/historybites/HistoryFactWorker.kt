package com.example.historybites

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

private const val MAX_ATTEMPTS = 4

class HistoryFactWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val repo = FactRepository(db)

        return try {
            val fact = repo.fetchAndSave()
            NotificationHelper.showNotification(applicationContext, fact)
            Result.success()
        } catch (e: GeminiFetchException) {
            Log.w("HistoryFactWorker", "fetch failed (permanent=${e.permanent}): ${e.message}")
            when {
                e.permanent -> Result.failure()
                runAttemptCount >= MAX_ATTEMPTS -> Result.failure()
                else -> Result.retry()
            }
        } catch (e: Exception) {
            Log.e("HistoryFactWorker", "unexpected error", e)
            Result.failure()
        }
    }
}
