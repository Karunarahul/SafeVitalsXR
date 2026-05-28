package com.safevitalsxr.app.presentation.devices

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safevitalsxr.app.domain.model.Device
import com.safevitalsxr.app.presentation.DeviceViewModel
import com.safevitalsxr.app.presentation.theme.*

@Composable
fun DeviceManagementScreen(
    viewModel: DeviceViewModel,
    onNavigateBack: () -> Unit
) {
    val devices by viewModel.devices.collectAsState()
    var showPairingDialog by remember { mutableStateOf(false) }
    var mockScannedUuid by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = TextLight)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Device Registry System", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextLight)
            }

            Button(
                onClick = { showPairingDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Add, "Pair")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pair New Device")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(devices) { device ->
                DeviceRegistryItem(device = device, onUnpair = { viewModel.unpair(device.deviceUuid) })
            }
        }
    }

    if (showPairingDialog) {
        AlertDialog(
            onDismissRequest = { showPairingDialog = false },
            title = { Text("Scan Device QR Code") },
            text = {
                Column {
                    Text("Align QR code on the sensor housing to provision trust bindings.")
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = mockScannedUuid,
                        onValueChange = { mockScannedUuid = it },
                        label = { Text("Simulate Scanned Device UUID") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mockScannedUuid.isNotEmpty()) {
                            viewModel.pair(mockScannedUuid, "pat_1") // Map to first patient
                            showPairingDialog = false
                            mockScannedUuid = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                ) {
                    Text("Link Binding")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPairingDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun DeviceRegistryItem(device: Device, onUnpair: () -> Unit) {
    val healthColor = when (device.deviceHealth) {
        "healthy" -> PrimaryTeal
        "degraded" -> AlertAmber
        else -> CriticalCrimson
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, SurfaceGlass, RoundedCornerShape(16.dp))
            .background(DarkSlateBg)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(device.deviceName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextLight)
            Text("UUID: ${device.deviceUuid}", fontSize = 12.sp, color = TextMuted)
            Text("Binding: ${device.patientBinding ?: "Unbound"}", fontSize = 12.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Health: ${device.deviceHealth.uppercase()}", color = healthColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Battery: ${device.batteryLevel}%", color = TextLight, fontSize = 12.sp)
                Text("Status: ${device.connectionStatus.uppercase()}", color = if (device.connectionStatus == "online") PrimaryTeal else TextMuted, fontSize = 12.sp)
            }
        }
        
        if (device.patientBinding != null) {
            Button(
                onClick = onUnpair,
                colors = ButtonDefaults.buttonColors(containerColor = CriticalCrimson),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Unpair")
            }
        }
    }
}
