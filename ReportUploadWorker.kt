package com.ista.safipropre

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf

// Envoie un signalement au serveur de la commune (simulé)
class ReportUploadWorker(context: Context, params: WorkerParameters) :
    Worker(context, params) {

    override fun doWork(): Result {
        // 1. Lire les données d'entrée
        val description = inputData.getString(KEY_DESCRIPTION) ?: return Result.failure()
        val quartier = inputData.getString(KEY_QUARTIER) ?: return Result.failure()

        // 2. Faire le travail long (ici simulé : 3 secondes)
        Log.d(TAG, "Envoi du signalement : $description ($quartier)")
        Thread.sleep(3000)

        if (SIMULER_ECHEC && (0..1).random() == 0) {
            Log.d(TAG, "Échec simulé, nouvelle tentative (essai n°${runAttemptCount + 1})")
            return Result.retry()
        }

        val ticket = "SP-" + (1000..9999).random()

        // 3. Garder une trace sur le téléphone
        applicationContext.getSharedPreferences("safipropre", Context.MODE_PRIVATE)
            .edit()
            .putString("last_ticket", "$ticket — $quartier")
            .apply()
        Log.d(TAG, "Signalement enregistré : $ticket")

        // 4. Renvoyer le numéro de ticket
        return Result.success(workDataOf(KEY_TICKET to ticket))
    }

    companion object {
        const val TAG = "ReportUpload"
        const val KEY_DESCRIPTION = "description"
        const val KEY_QUARTIER = "quartier"
        const val KEY_TICKET = "ticket"
        const val SIMULER_ECHEC = false
    }
}