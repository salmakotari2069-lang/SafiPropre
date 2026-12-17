package com.ista.safipropre

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.UUID
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var etDescription: EditText
    private lateinit var etQuartier: EditText
    private lateinit var tvTicket: TextView
    private lateinit var tvSync: TextView

    private var lastRequestId: UUID? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etDescription = findViewById(R.id.etDescription)
        etQuartier = findViewById(R.id.etQuartier)
        tvTicket = findViewById(R.id.tvTicket)
        tvSync = findViewById(R.id.tvSync)

        findViewById<Button>(R.id.btnSend).setOnClickListener { sendReport() }
        findViewById<Button>(R.id.btnSync).setOnClickListener { startSync() }
        findViewById<Button>(R.id.btnCancel).setOnClickListener { cancelReport() }
    }

    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences("safipropre", Context.MODE_PRIVATE)
        tvTicket.text = "Dernier ticket : " + (prefs.getString("last_ticket", null) ?: "aucun")
        tvSync.text = "Synchronisations : " + prefs.getInt("sync_count", 0)
    }

    private fun sendReport() {
        val description = etDescription.text.toString()
        val quartier = etQuartier.text.toString()
        if (description.isBlank() || quartier.isBlank()) {
            Toast.makeText(this, "Remplissez les deux champs", Toast.LENGTH_SHORT).show()
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<ReportUploadWorker>()
            .setInputData(
                workDataOf(
                    ReportUploadWorker.KEY_DESCRIPTION to description,
                    ReportUploadWorker.KEY_QUARTIER to quartier
                )
            )
            .setConstraints(constraints)
            .build()

        val workManager = WorkManager.getInstance(this)
        workManager.enqueue(request)
        lastRequestId = request.id

        // L'écran « observe » le travail : ce bloc s'exécute à chaque changement d'état
        workManager.getWorkInfoByIdLiveData(request.id).observe(this) { info ->
            if (info != null && info.state == WorkInfo.State.SUCCEEDED) {
                val ticket = info.outputData.getString(ReportUploadWorker.KEY_TICKET)
                tvTicket.text = "Dernier ticket : $ticket — $quartier"
            }
        }

        Toast.makeText(this, "Signalement mis en file d'attente", Toast.LENGTH_SHORT).show()
    }

    private fun cancelReport() {
        val id = lastRequestId ?: return
        WorkManager.getInstance(this).cancelWorkById(id)
        Toast.makeText(this, "Annulation demandée", Toast.LENGTH_SHORT).show()
    }

    private fun startSync() {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        WorkManager.getInstance(this).enqueue(request)
        Toast.makeText(this, "Synchro activée", Toast.LENGTH_SHORT).show()
    }
}