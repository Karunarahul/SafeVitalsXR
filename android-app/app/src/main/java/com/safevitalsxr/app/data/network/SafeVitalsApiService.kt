package com.safevitalsxr.app.data.network

import com.safevitalsxr.app.domain.model.Patient
import com.safevitalsxr.app.domain.model.Device
import com.safevitalsxr.app.domain.model.Alert
import com.safevitalsxr.app.domain.model.Vital
import retrofit2.Response
import retrofit2.http.*

interface SafeVitalsApiService {

    @GET("health")
    suspend fun checkHealth(): Response<Map<String, String>>

    @GET("api/dashboard/summary")
    suspend fun getDashboardSummary(
        @Header("Authorization") token: String
    ): Response<Map<String, String>>

    // Device actions
    @POST("register_device")
    suspend fun registerDevice(
        @Header("Authorization") serverToken: String,
        @Body devicePayload: Map<String, String>
    ): Response<Map<String, Any>>

    @POST("heartbeat_device")
    suspend fun sendHeartbeat(
        @Header("Authorization") serverToken: String,
        @Body heartbeatPayload: Map<String, Any>
    ): Response<Map<String, Any>>

    // Telemetry Sync (from local cache when returning online)
    @POST("record_vitals")
    suspend fun uploadVitals(
        @Header("Authorization") serverToken: String,
        @Body vitalsPayload: Map<String, Any>
    ): Response<Map<String, Any>>
}
