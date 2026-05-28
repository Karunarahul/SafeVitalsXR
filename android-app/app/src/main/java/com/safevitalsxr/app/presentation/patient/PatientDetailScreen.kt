package com.safevitalsxr.app.presentation.patient

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safevitalsxr.app.presentation.PatientViewModel
import com.safevitalsxr.app.presentation.theme.*

@Composable
fun PatientDetailScreen(
    patientId: String,
    viewModel: PatientViewModel,
    onNavigateBack: () -> Unit,
    onLaunchXR: (String, String) -> Unit
) {
    val patient by viewModel.selectedPatient.collectAsState()
    val vitalsHistory by viewModel.vitalsHistory.collectAsState()
    val latestVital by viewModel.latestVital.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(patientId) {
        viewModel.loadPatient(patientId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        // Header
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
                Column {
                    Text(patient?.name ?: "Loading Patient...", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextLight)
                    Text("MRN: ${patient?.medicalId ?: ""}", fontSize = 12.sp, color = TextMuted)
                }
            }
            
            // Launch XR Button
            Button(
                onClick = {
                    patient?.let {
                        onLaunchXR(it.id, it.name)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, "XR")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Launch Spatial XR", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Clinical Vitals Grid Readouts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            VitalMetricCard(
                title = "Heart Rate",
                value = "${latestVital?.heartRate ?: 72.0}",
                unit = "bpm",
                icon = Icons.Filled.Favorite,
                iconColor = CriticalCrimson,
                modifier = Modifier.weight(1f)
            )
            VitalMetricCard(
                title = "SpO2 (Oxygen)",
                value = "${latestVital?.spo2 ?: 98.4}",
                unit = "%",
                icon = Icons.Filled.Info,
                iconColor = PrimaryTeal,
                modifier = Modifier.weight(1f)
            )
            VitalMetricCard(
                title = "Body Temp",
                value = "${latestVital?.temperature ?: 36.6}",
                unit = "°C",
                icon = Icons.Filled.Info,
                iconColor = AlertAmber,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ECG Real-time rolling waveform
        Text("Real-Time ECG Waveform (Lead II)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextLight)
        Spacer(modifier = Modifier.height(8.dp))
        
        val ecgPoints = latestVital?.ecg ?: listOf(0.1, 0.2, 1.8, -0.4, 0.1, 0.2, 0.1, 0.1)
        ECGWaveformCanvas(ecgPoints = ecgPoints)

        Spacer(modifier = Modifier.height(20.dp))

        // Timeline logs
        Text("Vitals Log History", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextLight)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, SurfaceGlass, RoundedCornerShape(12.dp))
                .background(DarkSlateBg)
                .padding(8.dp)
        ) {
            items(vitalsHistory) { vital ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date(vital.timestamp)),
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                    Text("HR: ${vital.heartRate} bpm", color = TextLight, fontSize = 12.sp)
                    Text("SpO2: ${vital.spo2}%", color = TextLight, fontSize = 12.sp)
                    Text("Temp: ${vital.temperature}°C", color = TextLight, fontSize = 12.sp)
                }
                HorizontalDivider(color = SurfaceGlass)
            }
        }
    }
}

@Composable
fun VitalMetricCard(title: String, value: String, unit: String, icon: ImageVector, iconColor: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, SurfaceGlass, RoundedCornerShape(16.dp))
            .background(DarkSlateBg)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, fontSize = 12.sp, color = TextMuted)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextLight)
            Spacer(modifier = Modifier.width(4.dp))
            Text(unit, fontSize = 12.sp, color = TextMuted, modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}

@Composable
fun ECGWaveformCanvas(ecgPoints: List<Double>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, SurfaceGlass, RoundedCornerShape(16.dp))
            .background(Color(0xFF070B13))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val midY = height / 2f
            
            // Draw gridlines
            val gridStep = 20.dp.toPx()
            for (x in 0 until (width / gridStep).toInt()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(x * gridStep, 0f),
                    end = Offset(x * gridStep, height),
                    strokeWidth = 1f
                )
            }
            for (y in 0 until (height / gridStep).toInt()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(0f, y * gridStep),
                    end = Offset(width, y * gridStep),
                    strokeWidth = 1f
                )
            }

            if (ecgPoints.size > 1) {
                val path = Path()
                val stepX = width / (ecgPoints.size - 1)
                
                path.moveTo(0f, midY - (ecgPoints[0].toFloat() * 30.dp.toPx()))
                for (i in 1 until ecgPoints.size) {
                    val x = i * stepX
                    val y = midY - (ecgPoints[i].toFloat() * 30.dp.toPx())
                    path.lineTo(x, y)
                }
                
                drawPath(
                    path = path,
                    color = PrimaryTeal,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}
