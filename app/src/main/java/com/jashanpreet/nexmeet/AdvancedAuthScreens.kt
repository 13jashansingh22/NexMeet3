package com.jashanpreet.nexmeet

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AdvancedFaceUnlockScreen(
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var scanning by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }

    val primary = Color(0xFFF59E0B)

    LaunchedEffect(scanning) {

        if (scanning) {

            for (i in 0..100) {
                progress = i / 100f
                delay(30)
            }

            Toast
                .makeText(context, "Face recognized", Toast.LENGTH_SHORT)
                .show()

            onSuccess()

        }

    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, null)
        }

        Spacer(Modifier.height(20.dp))

        Icon(
            Icons.Default.Face,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = primary
        )

        Spacer(Modifier.height(30.dp))

        Text(
            if (scanning) "Scanning face..." else "Ready for scan",
            fontSize = 18.sp
        )

        Spacer(Modifier.height(20.dp))

        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = primary
        )

        Spacer(Modifier.height(40.dp))

        Button(
            onClick = { scanning = true },
            shape = RoundedCornerShape(14.dp)
        ) {

            Text("Start Face Scan")

        }

    }

}


@Composable
fun AdvancedFingerprintLoginScreen(
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var scanning by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, null)
        }

        Spacer(Modifier.height(20.dp))

        Icon(
            Icons.Default.Fingerprint,
            null,
            modifier = Modifier.size(120.dp)
        )

        Spacer(Modifier.height(20.dp))

        Text(
            if (scanning) "Scanning fingerprint..." else "Tap to scan"
        )

        Spacer(Modifier.height(40.dp))

        Button(
            onClick = {

                scanning = true

                scope.launch {

                    delay(2000)

                    Toast
                        .makeText(context, "Fingerprint matched", Toast.LENGTH_SHORT)
                        .show()

                    onSuccess()

                }

            }
        ) {

            Text("Scan Fingerprint")

        }

    }

}


@Composable
fun AdvancedOTPLoginScreen(
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, null)
        }

        Spacer(Modifier.height(20.dp))

        if (step == 0) {

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone") }
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {

                    scope.launch {

                        delay(1500)

                        Toast
                            .makeText(context, "OTP Sent", Toast.LENGTH_SHORT)
                            .show()

                        step = 1

                    }

                }
            ) {

                Text("Send OTP")

            }

        } else {

            OutlinedTextField(
                value = otp,
                onValueChange = { otp = it },
                label = { Text("Enter OTP") }
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {

                    if (otp.length == 6) {

                        onSuccess()

                    } else {

                        Toast
                            .makeText(context, "Invalid OTP", Toast.LENGTH_SHORT)
                            .show()

                    }

                }
            ) {

                Text("Verify OTP")

            }

        }

    }

}


@Composable
fun AdvancedGoogleLoginScreen(
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, null)
        }

        Spacer(Modifier.height(40.dp))

        Text(
            "Sign in with Google",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(30.dp))

        Button(
            onClick = {

                loading = true

                scope.launch {

                    delay(2000)

                    Toast
                        .makeText(context, "Google Login Success", Toast.LENGTH_SHORT)
                        .show()

                    onSuccess()

                }

            }
        ) {

            if (loading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White
                )

            } else {

                Text("Continue with Google")

            }

        }

    }

}