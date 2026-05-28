package com.safevitalsxr.app.presentation.xr

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safevitalsxr.app.presentation.theme.*
import com.safevitalsxr.app.presentation.unity.UnityLauncherActivity

@Composable
fun XRLaunchScreen(
    patientId: String,
    patientName: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.PlayArrow, "XR Launcher", tint = PrimaryTeal, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text("Transitioning to Spatial Clinic", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextLight)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Preparing holographic telemetry panels for Patient $patientName. Mount your Meta Quest or OpenXR device now.",
            color = TextMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(360.dp)
        )
        
        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                val intent = Intent(context, UnityLauncherActivity::class.java).apply {
                    putExtra("PATIENT_ID", patientId)
                    putExtra("PATIENT_NAME", patientName)
                }
                context.startActivity(intent)
            },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .width(260.dp)
                .height(56.dp)
        ) {
            Text("Mount VR Headset & Launch", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateBack) {
            Text("Return to Flat Display", color = TextMuted)
        }
    }
}
