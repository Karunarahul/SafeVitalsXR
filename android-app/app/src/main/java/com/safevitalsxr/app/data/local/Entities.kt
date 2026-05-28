package com.safevitalsxr.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey val id: String,
    val name: String,
    val medicalId: String,
    val age: Int,
    val gender: String,
    val status: String,
    val bedNumber: String,
    val roomNumber: String,
    val assignedDoctorId: String?,
    val dob: String
)

@Entity(tableName = "vitals")
data class VitalEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val id: String?,
    val patientId: String,
    val deviceId: String,
    val timestamp: Long,
    val heartRate: Double,
    val spo2: Double,
    val temperature: Double,
    val ecgJson: String, // List<Double> serialized to JSON string
    val motionX: Double,
    val motionY: Double,
    val motionZ: Double,
    val signalQuality: Double,
    val anomaliesJson: String // List<String> serialized to JSON string
)

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val deviceUuid: String,
    val deviceName: String,
    val firmwareVersion: String,
    val hardwareRevision: String,
    val connectionStatus: String,
    val batteryLevel: Int,
    val patientBinding: String?,
    val hospitalBinding: String,
    val lastSeen: Long,
    val signalStrength: Int,
    val deviceHealth: String,
    val registrationStatus: String
)

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val deviceId: String,
    val severity: String,
    val type: String,
    val message: String,
    val timestamp: Long,
    val status: String,
    val acknowledgedBy: String?,
    val resolvedBy: String?
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val operationType: String, // "ACKNOWLEDGE_ALERT" | "RESOLVE_ALERT" | "UPDATE_PATIENT_STATUS" | "PAIR_DEVICE"
    val payloadJson: String,
    val timestamp: Long = System.currentTimeMillis()
)
