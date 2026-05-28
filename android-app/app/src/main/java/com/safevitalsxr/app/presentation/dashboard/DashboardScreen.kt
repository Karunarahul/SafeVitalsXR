package com.safevitalsxr.app.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safevitalsxr.app.domain.model.Patient
import com.safevitalsxr.app.presentation.DashboardViewModel
import com.safevitalsxr.app.presentation.theme.*

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onSelectPatient: (String) -> Unit,
    onNavigateDevices: () -> Unit,
    onNavigateAlerts: () -> Unit,
    onNavigateProfile: () -> Unit
) {
    val patients by viewModel.patients.collectAsState()
    val alerts by viewModel.alerts.collectAsState()
    
    val activeAlerts = alerts.filter { it.status == "active" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        // App header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("SafeVitals XR OS", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextLight)
                Text("Ward 4C Central Monitoring", fontSize = 14.sp, color = TextMuted)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(onClick = onNavigateAlerts) {
                    BadgedBox(badge = {
                        if (activeAlerts.isNotEmpty()) {
                            Badge(containerColor = CriticalCrimson) { Text(activeAlerts.size.toString()) }
                        }
                    }) {
                        Icon(Icons.Filled.Notifications, "Alerts", tint = TextLight)
                    }
                }
                IconButton(onClick = onNavigateDevices) {
                    Icon(Icons.Filled.Settings, "Devices", tint = TextLight)
                }
                IconButton(onClick = onNavigateProfile) {
                    Icon(Icons.Filled.Person, "Profile", tint = TextLight)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Overview Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, SurfaceGlass, RoundedCornerShape(16.dp))
                .background(DarkSlateBg)
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DashboardOverviewStat("Total Beds", patients.size.toString(), Icons.Filled.Home, PrimaryTeal)
            HorizontalDivider(modifier = Modifier.width(1.dp).height(40.dp), color = SurfaceGlass)
            DashboardOverviewStat("Critical Alarms", activeAlerts.size.toString(), Icons.Filled.Warning, if (activeAlerts.isNotEmpty()) CriticalCrimson else TextMuted)
            HorizontalDivider(modifier = Modifier.width(1.dp).height(40.dp), color = SurfaceGlass)
            DashboardOverviewStat("Gateways Active", "1 Online", Icons.Filled.Settings, PrimaryTeal)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Patient Directory", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextLight)
        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(260.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(patients) { patient ->
                PatientCard(patient = patient, onClick = { onSelectPatient(patient.id) })
            }
        }
    }
}

@Composable
fun DashboardOverviewStat(title: String, value: String, icon: ImageVector, iconColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(32.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, fontSize = 12.sp, color = TextMuted)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextLight)
        }
    }
}

@Composable
fun PatientCard(patient: Patient, onClick: () -> Unit) {
    val statusColor = when (patient.status) {
        "Critical" -> CriticalCrimson
        "Stable" -> PrimaryTeal
        else -> TextMuted
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, SurfaceGlass, RoundedCornerShape(16.dp))
            .background(DarkSlateBg)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(patient.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextLight)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(patient.status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("MRN: ${patient.medicalId}", fontSize = 12.sp, color = TextMuted)
            Text("Bed: ${patient.bedNumber} | Room: ${patient.roomNumber}", fontSize = 12.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Favorite, null, tint = CriticalCrimson, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("72 bpm", fontSize = 12.sp, color = TextLight)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, null, tint = PrimaryTeal, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("98%", fontSize = 12.sp, color = TextLight)
                }
            }
        }
    }
}
