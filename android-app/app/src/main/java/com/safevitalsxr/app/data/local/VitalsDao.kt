package com.safevitalsxr.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalsDao {

    // Patients
    @Query("SELECT * FROM patients")
    fun getPatientsFlow(): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE id = :patientId")
    suspend fun getPatientById(patientId: String): PatientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatients(patients: List<PatientEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: PatientEntity)

    // Vitals
    @Query("SELECT * FROM vitals WHERE patientId = :patientId ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentVitalsFlow(patientId: String, limit: Int): Flow<List<VitalEntity>>

    @Query("SELECT * FROM vitals WHERE patientId = :patientId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestVitalFlow(patientId: String): Flow<VitalEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVital(vital: VitalEntity)

    @Query("DELETE FROM vitals WHERE timestamp < :threshold")
    suspend fun pruneOldVitals(threshold: Long)

    // Devices
    @Query("SELECT * FROM devices")
    fun getDevicesFlow(): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE deviceUuid = :uuid")
    suspend fun getDeviceByUuid(uuid: String): DeviceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevices(devices: List<DeviceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: DeviceEntity)

    // Alerts
    @Query("SELECT * FROM alerts ORDER BY timestamp DESC")
    fun getAlertsFlow(): Flow<List<AlertEntity>>

    @Query("SELECT * FROM alerts WHERE id = :alertId")
    suspend fun getAlertById(alertId: String): AlertEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<AlertEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertEntity)

    // Offline Sync Queue
    @Query("SELECT * FROM sync_queue ORDER BY timestamp ASC")
    suspend fun getSyncQueue(): List<SyncQueueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncQueueItem(item: SyncQueueEntity)

    @Query("DELETE FROM sync_queue WHERE id = :id")
    suspend fun deleteSyncQueueItem(id: Long)
}
