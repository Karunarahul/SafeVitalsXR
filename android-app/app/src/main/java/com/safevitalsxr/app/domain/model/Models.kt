package com.safevitalsxr.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Patient(
    val id: String,
    val name: String,
    val medicalId: String,
    val age: Int,
    val gender: String,
    val status: String, // "Stable", "Critical", "Discharged"
    val bedNumber: String,
    val roomNumber: String,
    val assignedDoctorId: String? = null,
    val dob: String
)

@Serializable
data class Vital(
    val id: String? = null,
    val patientId: String,
    val deviceId: String,
    val timestamp: Long,
    val heartRate: Double,
    val spo2: Double,
    val temperature: Double,
    val ecg: List<Double>,
    val motionX: Double,
    val motionY: Double,
    val motionZ: Double,
    val signalQuality: Double,
    val anomalies: List<String>
)

@Serializable
data class Device(
    val deviceUuid: String,
    val deviceName: String,
    val firmwareVersion: String,
    val hardwareRevision: String,
    val connectionStatus: String, // "online", "offline", "maintenance"
    val batteryLevel: Int,
    val patientBinding: String? = null,
    val hospitalBinding: String,
    val lastSeen: Long,
    val signalStrength: Int,
    val deviceHealth: String, // "healthy", "degraded", "fault"
    val registrationStatus: String // "FactoryProvisioned", "Registered", "Paired"
)

@Serializable
data class Alert(
    val id: String,
    val patientId: String,
    val deviceId: String,
    val severity: String, // "info", "warning", "critical"
    val type: String, // "ECG_SPIKE", "SPO2_DROP", "FALL_DETECTED"
    val message: String,
    val timestamp: Long,
    val status: String, // "active", "acknowledged", "resolved"
    val acknowledgedBy: String? = null,
    val resolvedBy: String? = null
)
