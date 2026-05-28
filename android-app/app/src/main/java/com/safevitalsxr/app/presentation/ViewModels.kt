package com.safevitalsxr.app.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.safevitalsxr.app.data.local.VitalsDatabase
import com.safevitalsxr.app.data.network.SafeVitalsApiService
import com.safevitalsxr.app.data.repository.*
import com.safevitalsxr.app.domain.model.*
import com.safevitalsxr.app.domain.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainViewModelFactory(private val application: Application) {
    private val db = VitalsDatabase.getDatabase(application)
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8000/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    private val api = retrofit.create(SafeVitalsApiService::class.java)

    val patientRepository: PatientRepository = PatientRepositoryImpl(db.dao, api)
    val vitalsRepository: VitalsRepository = VitalsRepositoryImpl(application, db.dao, api)
    val deviceRepository: DeviceRepository = DeviceRepositoryImpl(db.dao, api)
    val alertRepository: AlertRepository = AlertRepositoryImpl(db.dao, api)
}

// 1. Login ViewModel
class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val _loginState = MutableStateFlow<String?>(null)
    val loginState: StateFlow<String?> = _loginState.asStateFlow()

    fun login(email: String, mfaCode: String) {
        viewModelScope.launch {
            if (email.contains("@") && mfaCode.length == 6) {
                _loginState.value = "mock_token_jwt_clerk_active"
            } else {
                _loginState.value = "ERROR_INVALID_CREDENTIALS"
            }
        }
    }
    
    fun resetState() {
        _loginState.value = null
    }
}

// 2. Dashboard ViewModel
class DashboardViewModel(
    application: Application,
    private val patientRepo: PatientRepository,
    private val alertRepo: AlertRepository
) : AndroidViewModel(application) {

    val patients = patientRepo.getPatients().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val alerts = alertRepo.getAlerts().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    init {
        viewModelScope.launch {
            patientRepo.refreshPatients()
        }
    }
}

// 3. Patient Telemetry ViewModel
class PatientViewModel(
    application: Application,
    private val patientRepo: PatientRepository,
    private val vitalsRepo: VitalsRepository
) : AndroidViewModel(application) {

    private val _selectedPatient = MutableStateFlow<Patient?>(null)
    val selectedPatient: StateFlow<Patient?> = _selectedPatient.asStateFlow()

    private val _vitalsHistory = MutableStateFlow<List<Vital>>(emptyList())
    val vitalsHistory: StateFlow<List<Vital>> = _vitalsHistory.asStateFlow()

    private val _latestVital = MutableStateFlow<Vital?>(null)
    val latestVital: StateFlow<Vital?> = _latestVital.asStateFlow()

    fun loadPatient(patientId: String) {
        viewModelScope.launch {
            _selectedPatient.value = patientRepo.getPatientById(patientId)
            
            // Collect vitals history flow
            vitalsRepo.getRecentVitals(patientId, 50).collect {
                _vitalsHistory.value = it
            }
        }
        viewModelScope.launch {
            // Collect live single telemetry changes
            vitalsRepo.getLatestVital(patientId).collect {
                _latestVital.value = it
            }
        }
        viewModelScope.launch {
            vitalsRepo.refreshVitalsForPatient(patientId)
        }
    }

    fun updateStatus(patientId: String, status: String) {
        viewModelScope.launch {
            patientRepo.updatePatientStatus(patientId, status)
            _selectedPatient.value = patientRepo.getPatientById(patientId)
        }
    }
}

// 4. Alerts ViewModel
class AlertsViewModel(
    application: Application,
    private val alertRepo: AlertRepository
) : AndroidViewModel(application) {

    val alerts = alertRepo.getAlerts().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    fun acknowledge(alertId: String) {
        viewModelScope.launch {
            alertRepo.acknowledgeAlert(alertId)
        }
    }

    fun resolve(alertId: String) {
        viewModelScope.launch {
            alertRepo.resolveAlert(alertId)
        }
    }
}

// 5. Device Manager ViewModel
class DeviceViewModel(
    application: Application,
    private val deviceRepo: DeviceRepository
) : AndroidViewModel(application) {

    val devices = deviceRepo.getDevices().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    fun pair(uuid: String, patientId: String) {
        viewModelScope.launch {
            deviceRepo.pairDevice(uuid, patientId)
        }
    }

    fun unpair(uuid: String) {
        viewModelScope.launch {
            deviceRepo.unpairDevice(uuid)
        }
    }
}
