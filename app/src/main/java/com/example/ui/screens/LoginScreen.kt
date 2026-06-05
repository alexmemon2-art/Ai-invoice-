package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    loginError: String?,
    registrationSuccess: Boolean,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String, String, Int) -> Unit,
    onClearError: () -> Unit = {}
) {
    var isSignUpMode by remember { mutableStateOf(false) }

    // Form states
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var businessName by remember { mutableStateOf("") }
    var businessAddress by remember { mutableStateOf("") }
    var selectedLogoIndex by remember { mutableStateOf(1) } // Preset 1 to 5

    var passwordVisible by remember { mutableStateOf(false) }

    // Presets for Logos represented as characters with their specific glowing rings
    val logoPresets = listOf(
        Pair("🛸", "Cyberspace Corp"),
        Pair("🛡️", "Aegis Ledger"),
        Pair("⚡", "Volt Invoice"),
        Pair("🔮", "Spectral AI"),
        Pair("🌌", "Cosmo Quantum")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeBackground),
        contentAlignment = Alignment.Center
    ) {
        // High-tech decorative background ambient elements
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ThemePrimaryAccent.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 24.dp)
                .border(
                    BorderStroke(1.dp, ThemeBorderGlowing.copy(alpha = 0.45f)),
                    RoundedCornerShape(24.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary.copy(alpha = 0.95f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header HUD Icon
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(ThemePrimaryAccent.copy(alpha = 0.12f))
                        .border(1.2.dp, ThemePrimaryAccent.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSignUpMode) "🛸" else "🪐",
                        fontSize = 32.sp
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isSignUpMode) "REGISTER MERCHANT" else "FUTURELEDGER SIGNIN",
                        style = TextStyle(
                            brush = Brush.linearGradient(
                                colors = listOf(ThemePrimaryAccent, ThemeSecondaryAccent)
                            ),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        )
                    )
                    Text(
                        text = "SECURE LOCAL STORAGE PROTOCOL LINK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 2.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Error / Success Indicators
                loginError?.let {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = GlowError.copy(alpha = 0.12f)),
                        border = BorderStroke(1.dp, GlowError.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "SECURITY ERROR: $it",
                            color = GlowError,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (registrationSuccess) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = GlowSuccess.copy(alpha = 0.12f)),
                        border = BorderStroke(1.dp, GlowSuccess.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "REGISTRATION SUCCESS: Account created! Sign in using your password.",
                            color = GlowSuccess,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Fields
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; onClearError() },
                    label = { Text("Username") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User Icon", tint = ThemePrimaryAccent) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                        focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                if (isSignUpMode) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; onClearError() },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email Icon", tint = ThemePrimaryAccent) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text("Business / Store Name") },
                        leadingIcon = { Text("🏬", modifier = Modifier.padding(start = 12.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = businessAddress,
                        onValueChange = { businessAddress = it },
                        label = { Text("Business Address") },
                        leadingIcon = { Text("📍", modifier = Modifier.padding(start = 12.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Logo presets choice (Profile picture options)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "CHOOSE LOGO / PROFILE PICTURE OPTION",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemePrimaryAccent,
                            letterSpacing = 1.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            logoPresets.forEachIndexed { index, pair ->
                                val actualIdx = index + 1
                                Box(
                                    modifier = Modifier
                                        .size(45.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selectedLogoIndex == actualIdx) ThemePrimaryAccent.copy(alpha = 0.2f) else ThemeSurfaceSecondary)
                                        .border(
                                            1.5.dp,
                                            if (selectedLogoIndex == actualIdx) ThemePrimaryAccent else Color.Transparent,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedLogoIndex = actualIdx },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(pair.first, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; onClearError() },
                    label = { Text("Password Secret") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock Icon", tint = ThemePrimaryAccent) },
                    trailingIcon = {
                        Text(
                            text = if (passwordVisible) "HIDE" else "SHOW",
                            color = ThemeSecondaryAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clickable { passwordVisible = !passwordVisible }
                        )
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordTransformationCustom(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextClassic, unfocusedTextColor = TextClassic,
                        focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeBorderGlowing
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Action Confirm Button
                Button(
                    onClick = {
                        if (isSignUpMode) {
                            onRegister(username, email, password, businessName, businessAddress, selectedLogoIndex)
                            // Toggle back automatically to login to let user authenticate!
                            isSignUpMode = false
                        } else {
                            onLogin(username, password)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSignUpMode) ThemeSecondaryAccent else ThemePrimaryAccent
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isSignUpMode) "AUTHORIZE & REGISTER" else "ACCESS SYSTEM LINK",
                            color = ThemeBackground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Icon(Icons.Default.PlayArrow, contentDescription = "Submit Icon", tint = ThemeBackground)
                    }
                }

                // Switch Signin/Signup
                Text(
                    text = if (isSignUpMode) "Already has accounts? Load Sign-In Terminal" else "Establish custom business? Create account",
                    fontSize = 12.sp,
                    color = ThemeSecondaryAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clickable {
                            isSignUpMode = !isSignUpMode
                            onClearError()
                        }
                )

                // Quick Hint
                Text(
                    text = "Root Terminal Default Access: admin / admin123",
                    fontSize = 10.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

class PasswordTransformationCustom : VisualTransformation {
    override fun filter(text: androidx.compose.ui.text.AnnotatedString): TransformedText {
        return TransformedText(
            androidx.compose.ui.text.AnnotatedString("•".repeat(text.text.length)),
            OffsetMapping.Identity
        )
    }
}
