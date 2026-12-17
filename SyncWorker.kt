package com.ista.safipropre

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters

// Synchronise la carte des signalements (simulé) — exécuté périodiquement
class SyncWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        Log.d("SyncWorker", "Synchronisation de la carte des signalements…")
        Thread.sleep(2000)

        val prefs = applicationContext.getSharedPreferences("safipropre", Context.MODE_PRIVATE)
        val count = prefs.getInt("sync_count", 0) + 1
        prefs.edit().putInt("sync_count", count).apply()
        Log.d("SyncWorker", "Synchronisation n°$count terminée")

        return Result.success()
    }
}