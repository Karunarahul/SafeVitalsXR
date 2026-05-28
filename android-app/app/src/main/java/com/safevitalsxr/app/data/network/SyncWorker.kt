package com.safevitalsxr.app.data.network

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.safevitalsxr.app.data.local.VitalsDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val db = VitalsDatabase.getDatabase(context)
    
    // In production, load base URL from secure configurations
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8000/") // Localhost mapping for Android Emulator
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService = retrofit.create(SafeVitalsApiService::class.java)
    private val gson = Gson()

    override suspend fun doWork(): Result {
        Log.i("SyncWorker", "Executing offline synchronization loop...")
        val queue = db.dao.getSyncQueue()
        
        if (queue.isEmpty()) {
            Log.i("SyncWorker", "Sync queue is empty. Sleeping.")
            return Result.success()
        }

        val serverSecret = "Bearer default_hospital_secret"

        for (item in queue) {
            try {
                val type = object : TypeToken<Map<String, Any>>() {}.type
                val payload: Map<String, Any> = gson.fromJson(item.payloadJson, type)

                val response = when (item.operationType) {
                    "RECORD_VITALS" -> {
                        apiService.uploadVitals(serverSecret, payload)
                    }
                    "REGISTER_DEVICE" -> {
                        // Cast map safely
                        val stringPayload = payload.mapValues { it.value.toString() }
                        apiService.registerDevice(serverSecret, stringPayload)
                    }
                    else -> null
                }

                if (response != null && response.isSuccessful) {
                    Log.d("SyncWorker", "Successfully synchronized item ${item.id}")
                    db.dao.deleteSyncQueueItem(item.id)
                } else {
                    Log.w("SyncWorker", "Failed to sync item ${item.id}. Status: ${response?.code()}")
                    return Result.retry()
                }
            } catch (e: Exception) {
                Log.e("SyncWorker", "Exception syncing item ${item.id}: ${e.message}")
                return Result.retry()
            }
        }

        return Result.success()
    }
}
