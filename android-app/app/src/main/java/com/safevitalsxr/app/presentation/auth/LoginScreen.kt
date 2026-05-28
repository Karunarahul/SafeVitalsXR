package com.safevitalsxr.app.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safevitalsxr.app.presentation.LoginViewModel
import com.safevitalsxr.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit
) {
    val loginState by viewModel.loginState.collectAsState()
    var email by remember { mutableStateOf("clerk.physician@safevitals.com") }
    var mfaCode by remember { mutableStateOf("123456") }
    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(loginState) {
        if (loginState != null && loginState != "ERROR_INVALID_CREDENTIALS") {
            onLoginSuccess()
        } else if (loginState == "ERROR_INVALID_CREDENTIALS") {
            showError = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        // Futuristic glowing background ornament
        Box(
            modifier = Modifier
                .size(300.dp)
                .background(PrimaryTeal.copy(alpha = 0.15f), RoundedCornerShape(150.dp))
                .align(Alignment.TopEnd)
                .offset(50.dp, (-50).dp)
        )

        Column(
            modifier = Modifier
                .width(360.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, SurfaceGlass, RoundedCornerShape(24.dp))
                .background(DarkSlateBg)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = "SafeVitals logo",
                tint = PrimaryTeal,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text("SafeVitals XR OS", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextLight)
            Text("Enterprise Clinical Gateway", fontSize = 12.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; showError = false },
                label = { Text("Clinician Email (Clerk ID)") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryTeal,
                    unfocusedBorderColor = SurfaceGlass,
                    focusedLabelColor = PrimaryTeal,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = mfaCode,
                onValueChange = { mfaCode = it; showError = false },
                label = { Text("MFA Verification Code") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryTeal,
                    unfocusedBorderColor = SurfaceGlass,
                    focusedLabelColor = PrimaryTeal,
                    unfocusedLabelColor = TextMuted,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (showError) {
                Text("Invalid login. Try default MFA 123456", color = CriticalCrimson, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                onClick = { viewModel.login(email, mfaCode) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Authorize Session", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
