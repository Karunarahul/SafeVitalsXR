package com.safevitalsxr.app.presentation.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safevitalsxr.app.domain.model.Alert
import com.safevitalsxr.app.presentation.AlertsViewModel
import com.safevitalsxr.app.presentation.theme.*

@Composable
fun AlertsScreen(
    viewModel: AlertsViewModel,
    onNavigateBack: () -> Unit
) {
    val alerts by viewModel.alerts.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = TextLight)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Emergency Alert Console", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextLight)
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(alerts) { alert ->
                AlertItemCard(
                    alert = alert,
                    onAcknowledge = { viewModel.acknowledge(alert.id) },
                    onResolve = { viewModel.resolve(alert.id) }
                )
            }
        }
    }
}

@Composable
fun AlertItemCard(alert: Alert, onAcknowledge: () -> Unit, onResolve: () -> Unit) {
    val severityColor = when (alert.severity) {
        "critical" -> CriticalCrimson
        "warning" -> AlertAmber
        else -> PrimaryTeal
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, severityColor, RoundedCornerShape(16.dp))
            .background(DarkSlateBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Warning, "Warning", tint = severityColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text(alert.type, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextLight)
            }
            Text(
                text = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date(alert.timestamp)),
                color = TextMuted,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(alert.message, color = TextLight, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Status: ${alert.status.uppercase()}", color = severityColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            
            if (alert.status == "active") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onAcknowledge) {
                        Text("Acknowledge", color = AlertAmber)
                    }
                    Button(onClick = onResolve, colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)) {
                        Text("Resolve")
                    }
                }
            }
        }
    }
}
