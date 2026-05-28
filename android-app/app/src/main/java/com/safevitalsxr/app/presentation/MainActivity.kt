package com.safevitalsxr.app.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.safevitalsxr.app.presentation.profile.ProfileScreen
import com.safevitalsxr.app.presentation.theme.SafeVitalsXRTheme
import com.safevitalsxr.app.presentation.auth.LoginScreen
import com.safevitalsxr.app.presentation.dashboard.DashboardScreen
import com.safevitalsxr.app.presentation.patient.PatientDetailScreen
import com.safevitalsxr.app.presentation.devices.DeviceManagementScreen
import com.safevitalsxr.app.presentation.alerts.AlertsScreen
import com.safevitalsxr.app.presentation.xr.XRLaunchScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            SafeVitalsXRTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val context = LocalContext.current
                    
                    // Instantiate Repository Factory
                    val factory = remember { MainViewModelFactory(context.applicationContext as android.app.Application) }
                    
                    // Setup Session Auth State
                    var sessionToken by remember { mutableStateOf<String?>(null) }

                    // Navigation routing host
                    NavHost(
                        navController = navController,
                        startDestination = if (sessionToken == null) "login" else "dashboard"
                    ) {
                        composable("login") {
                            val loginViewModel: LoginViewModel = viewModel()
                            LoginScreen(
                                viewModel = loginViewModel,
                                onLoginSuccess = {
                                    sessionToken = "active_jwt"
                                    navController.navigate("dashboard") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("dashboard") {
                            val dashboardViewModel = remember {
                                DashboardViewModel(
                                    context.applicationContext as android.app.Application,
                                    factory.patientRepository,
                                    factory.alertRepository
                                )
                            }
                            DashboardScreen(
                                viewModel = dashboardViewModel,
                                onSelectPatient = { patientId ->
                                    navController.navigate("patient/$patientId")
                                },
                                onNavigateDevices = {
                                    navController.navigate("devices")
                                },
                                onNavigateAlerts = {
                                    navController.navigate("alerts")
                                },
                                onNavigateProfile = {
                                    navController.navigate("profile")
                                }
                            )
                        }

                        composable(
                            route = "patient/{patientId}",
                            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val patientId = backStackEntry.arguments?.getString("patientId") ?: "pat_1"
                            val patientViewModel = remember {
                                PatientViewModel(
                                    context.applicationContext as android.app.Application,
                                    factory.patientRepository,
                                    factory.vitalsRepository
                                )
                            }
                            PatientDetailScreen(
                                patientId = patientId,
                                viewModel = patientViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onLaunchXR = { pId, pName ->
                                    navController.navigate("xr_launch/$pId/$pName")
                                }
                            )
                        }

                        composable("devices") {
                            val deviceViewModel = remember {
                                DeviceViewModel(
                                    context.applicationContext as android.app.Application,
                                    factory.deviceRepository
                                )
                            }
                            DeviceManagementScreen(
                                viewModel = deviceViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable("alerts") {
                            val alertsViewModel = remember {
                                AlertsViewModel(
                                    context.applicationContext as android.app.Application,
                                    factory.alertRepository
                                )
                            }
                            AlertsScreen(
                                viewModel = alertsViewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable("profile") {
                            ProfileScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onLogout = {
                                    sessionToken = null
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(
                            route = "xr_launch/{patientId}/{patientName}",
                            arguments = listOf(
                                navArgument("patientId") { type = NavType.StringType },
                                navArgument("patientName") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val patientId = backStackEntry.arguments?.getString("patientId") ?: "pat_1"
                            val patientName = backStackEntry.arguments?.getString("patientName") ?: "Sarah"
                            XRLaunchScreen(
                                patientId = patientId,
                                patientName = patientName,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
