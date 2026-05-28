package com.safevitalsxr.app.domain.repository

import com.safevitalsxr.app.domain.model.Patient
import com.safevitalsxr.app.domain.model.Vital
import com.safevitalsxr.app.domain.model.Device
import com.safevitalsxr.app.domain.model.Alert
import kotlinx.coroutines.flow.Flow

interface PatientRepository {
    fun getPatients(): Flow<List<Patient>>
    suspend fun getPatientById(id: String): Patient?
    suspend fun updatePatientStatus(patientId: String, status: String)
    suspend fun refreshPatients()
}

interface VitalsRepository {
    fun getRecentVitals(patientId: String, limit: Int): Flow<List<Vital>>
    fun getLatestVital(patientId: String): Flow<Vital?>
    suspend fun recordVital(vital: Vital)
    suspend fun refreshVitalsForPatient(patientId: String)
}

interface DeviceRepository {
    fun getDevices(): Flow<List<Device>>
    suspend fun registerDevice(device: Device)
    suspend fun pairDevice(deviceUuid: String, patientId: String)
    suspend fun unpairDevice(deviceUuid: String)
}

interface AlertRepository {
    fun getAlerts(): Flow<List<Alert>>
    suspend fun acknowledgeAlert(alertId: String)
    suspend fun resolveAlert(alertId: String)
}
