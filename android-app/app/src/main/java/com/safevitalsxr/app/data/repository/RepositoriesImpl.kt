package com.safevitalsxr.app.data.repository

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.safevitalsxr.app.data.local.*
import com.safevitalsxr.app.data.network.SafeVitalsApiService
import com.safevitalsxr.app.data.network.SyncWorker
import com.safevitalsxr.app.domain.model.*
import com.safevitalsxr.app.domain.repository.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class PatientRepositoryImpl(
    private val dao: VitalsDao,
    private val api: SafeVitalsApiService
) : PatientRepository {

    override fun getPatients(): Flow<List<Patient>> {
        return dao.getPatientsFlow().map { list ->
            list.map { Patient(it.id, it.name, it.medicalId, it.age, it.gender, it.status, it.bedNumber, it.roomNumber, it.assignedDoctorId, it.dob) }
        }
    }

    override suspend fun getPatientById(id: String): Patient? {
        return dao.getPatientById(id)?.let {
            Patient(it.id, it.name, it.medicalId, it.age, it.gender, it.status, it.bedNumber, it.roomNumber, it.assignedDoctorId, it.dob)
        }
    }

    override suspend fun updatePatientStatus(patientId: String, status: String) {
        val patient = dao.getPatientById(patientId)
        if (patient != null) {
            dao.insertPatient(patient.copy(status = status))
        }
    }

    override suspend fun refreshPatients() {
        // In real app, fetch from network and write to database
        // Mock data initialization if empty
        val mockList = listOf(
            PatientEntity("pat_1", "Sarah Jenkins", "MRN-30129", 45, "Female", "Stable", "Bed 4", "Room 102", "doc_1", "1981-04-12"),
            PatientEntity("pat_2", "John Doe", "MRN-30130", 62, "Male", "Critical", "Bed 1", "Room 101", "doc_1", "1964-08-22"),
            PatientEntity("pat_3", "Elena Rostova", "MRN-30131", 29, "Female", "Stable", "Bed 2", "Room 103", "doc_2", "1997-11-05")
        )
        dao.insertPatients(mockList)
    }
}

class VitalsRepositoryImpl(
    private val context: Context,
    private val dao: VitalsDao,
    private val api: SafeVitalsApiService
) : VitalsRepository {

    private val gson = Gson()
    private val workManager = WorkManager.getInstance(context)

    override fun getRecentVitals(patientId: String, limit: Int): Flow<List<Vital>> {
        return dao.getRecentVitalsFlow(patientId, limit).map { list ->
            list.map {
                val ecgType = object : TypeToken<List<Double>>() {}.type
                val anomaliesType = object : TypeToken<List<String>>() {}.type
                val ecgList: List<Double> = gson.fromJson(it.ecgJson, ecgType)
                val anomaliesList: List<String> = gson.fromJson(it.anomaliesJson, anomaliesType)
                
                Vital(
                    it.id, it.patientId, it.deviceId, it.timestamp, it.heartRate, it.spo2, it.temperature,
                    ecgList, it.motionX, it.motionY, it.motionZ, it.signalQuality, anomaliesList
                )
            }
        }
    }

    override fun getLatestVital(patientId: String): Flow<Vital?> {
        return dao.getLatestVitalFlow(patientId).map { entity ->
            entity?.let {
                val ecgType = object : TypeToken<List<Double>>() {}.type
                val anomaliesType = object : TypeToken<List<String>>() {}.type
                val ecgList: List<Double> = gson.fromJson(it.ecgJson, ecgType)
                val anomaliesList: List<String> = gson.fromJson(it.anomaliesJson, anomaliesType)
                
                Vital(
                    it.id, it.patientId, it.deviceId, it.timestamp, it.heartRate, it.spo2, it.temperature,
                    ecgList, it.motionX, it.motionY, it.motionZ, it.signalQuality, anomaliesList
                )
            }
        }
    }

    override suspend fun recordVital(vital: Vital) {
        val ecgStr = gson.toJson(vital.ecg)
        val anomaliesStr = gson.toJson(vital.anomalies)
        
        val entity = VitalEntity(
            id = vital.id ?: UUID.randomUUID().toString(),
            patientId = vital.patientId,
            deviceId = vital.deviceId,
            timestamp = vital.timestamp,
            heartRate = vital.heartRate,
            spo2 = vital.spo2,
            temperature = vital.temperature,
            ecgJson = ecgStr,
            motionX = vital.motionX,
            motionY = vital.motionY,
            motionZ = vital.motionZ,
            signalQuality = vital.signalQuality,
            anomaliesJson = anomaliesStr
        )
        
        // Write to local database first
        dao.insertVital(entity)

        // Queue upload request
        val payload = mapOf(
            "deviceUuid" to vital.deviceId,
            "timestamp" to vital.timestamp,
            "heartRate" to vital.heartRate,
            "spo2" to vital.spo2,
            "temperature" to vital.temperature,
            "ecg" to vital.ecg,
            "motion" to mapOf("x" to vital.motionX, "y" to vital.motionY, "z" to vital.motionZ),
            "signalQuality" to vital.signalQuality,
            "anomalies" to vital.anomalies
        )

        dao.insertSyncQueueItem(SyncQueueEntity(
            operationType = "RECORD_VITALS",
            payloadJson = gson.toJson(payload)
        ))

        // Trigger WorkManager job (runs immediately if online, else retries when online)
        triggerSyncJob()
    }

    override suspend fun refreshVitalsForPatient(patientId: String) {
        // Mock ECG stream generation if local db has no recent vitals
        val ecgBase = listOf(0.1, 0.2, 1.8, -0.4, 0.1, 0.2, 0.1, 0.1)
        val entity = VitalEntity(
            id = "mock_v_1",
            patientId = patientId,
            deviceId = "dev_sensor_hub_01a3",
            timestamp = System.currentTimeMillis(),
            heartRate = 72.0,
            spo2 = 98.4,
            temperature = 36.6,
            ecgJson = gson.toJson(ecgBase),
            motionX = 0.0,
            motionY = 0.98,
            motionZ = 0.0,
            signalQuality = 1.0,
            anomaliesJson = gson.toJson(emptyList<String>())
        )
        dao.insertVital(entity)
    }

    private fun triggerSyncJob() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        workManager.enqueue(syncRequest)
    }
}

class DeviceRepositoryImpl(
    private val dao: VitalsDao,
    private val api: SafeVitalsApiService
) : DeviceRepository {

    override fun getDevices(): Flow<List<Device>> {
        return dao.getDevicesFlow().map { list ->
            list.map { Device(it.deviceUuid, it.deviceName, it.firmwareVersion, it.hardwareRevision, it.connectionStatus, it.batteryLevel, it.patientBinding, it.hospitalBinding, it.lastSeen, it.signalStrength, it.deviceHealth, it.registrationStatus) }
        }
    }

    override suspend fun registerDevice(device: Device) {
        val entity = DeviceEntity(
            device.deviceUuid, device.deviceName, device.firmwareVersion, device.hardwareRevision,
            device.connectionStatus, device.batteryLevel, device.patientBinding, device.hospitalBinding,
            device.lastSeen, device.signalStrength, device.deviceHealth, device.registrationStatus
        )
        dao.insertDevice(entity)
    }

    override suspend fun pairDevice(deviceUuid: String, patientId: String) {
        val device = dao.getDeviceByUuid(deviceUuid)
        if (device != null) {
            dao.insertDevice(device.copy(patientBinding = patientId, registrationStatus = "Paired"))
        }
    }

    override suspend fun unpairDevice(deviceUuid: String) {
        val device = dao.getDeviceByUuid(deviceUuid)
        if (device != null) {
            dao.insertDevice(device.copy(patientBinding = null, registrationStatus = "Registered"))
        }
    }
}

class AlertRepositoryImpl(
    private val dao: VitalsDao,
    private val api: SafeVitalsApiService
) : AlertRepository {

    override fun getAlerts(): Flow<List<Alert>> {
        return dao.getAlertsFlow().map { list ->
            list.map { Alert(it.id, it.patientId, it.deviceId, it.severity, it.type, it.message, it.timestamp, it.status, it.acknowledgedBy, it.resolvedBy) }
        }
    }

    override suspend fun acknowledgeAlert(alertId: String) {
        val alert = dao.getAlertById(alertId)
        if (alert != null) {
            dao.insertAlert(alert.copy(status = "acknowledged", acknowledgedBy = "doc_clerk_mock"))
        }
    }

    override suspend fun resolveAlert(alertId: String) {
        val alert = dao.getAlertById(alertId)
        if (alert != null) {
            dao.insertAlert(alert.copy(status = "resolved", resolvedBy = "doc_clerk_mock"))
        }
    }
}
