package com.jashanpreet.nexmeet

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

/**
 * Authentication Options Screen
 * Shows all available authentication methods
 */
@Composable
fun AuthOptionsScreen(
    onGoogleLogin: () -> Unit,
    onOTPLogin: () -> Unit,
    onFaceLock: () -> Unit,
    onFingerprintLogin: () -> Unit,
    onDeviceLock: () -> Unit,
    onRegularLogin: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val primaryColor = Color(0xFF6366F1)
    val backgroundColor = Color(0xFFFFFFFF)
    val textColor = Color(0xFF1F2937)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = primaryColor)
            }

            Text(
                "Choose Login Method",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            )

            Spacer(modifier = Modifier.width(48.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logo
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(primaryColor, shape = RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "🔐",
                style = TextStyle(fontSize = 36.sp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Secure Authentication",
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Choose your preferred authentication method",
            style = TextStyle(
                fontSize = 14.sp,
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Authentication Options
        AuthOptionCard(
            icon = Icons.Filled.AccountCircle,
            title = "Google Login",
            description = "Secure login with Google account",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF4285F4), Color(0xFF34A853))),
            onClick = onGoogleLogin
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthOptionCard(
            icon = Icons.Filled.Sms,
            title = "OTP Login",
            description = "Login with phone number & OTP",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))),
            onClick = onOTPLogin
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthOptionCard(
            icon = Icons.Filled.Face,
            title = "Face Lock",
            description = "Biometric face authentication",
            gradient = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFEF4444))),
            onClick = onFaceLock
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthOptionCard(
            icon = Icons.Filled.Fingerprint,
            title = "Fingerprint Login",
            description = "Biometric fingerprint authentication",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF06B6D4))),
            onClick = onFingerprintLogin
        )

        Spacer(modifier = Modifier.height(16.dp))

        AuthOptionCard(
            icon = Icons.Filled.Lock,
            title = "Device Lock",
            description = "Use device PIN/pattern/password",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF8B5CF6), Color(0xFFEC4899))),
            onClick = onDeviceLock
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Divider(modifier = Modifier.weight(1f), color = Color(0xFFE5E7EB))
            Text(
                " OR ",
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280),
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Divider(modifier = Modifier.weight(1f), color = Color(0xFFE5E7EB))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Regular Login Option
        OutlinedButton(
            onClick = onRegularLogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.Email,
                    contentDescription = "Email",
                    tint = primaryColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Email & Password Login",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryColor
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Security Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F9FF))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "🔒 Enhanced Security",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0369A1)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "All authentication methods include suspicious login detection and device security checks.",
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = Color(0xFF0C4A6E),
                        textAlign = TextAlign.Center
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AuthOptionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    gradient: Brush,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        title,
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        description,
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    )
                }

                IconButton(onClick = onClick) {
                    Icon(
                        Icons.Filled.ArrowForward,
                        contentDescription = "Go",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
