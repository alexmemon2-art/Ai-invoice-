package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.gemini.GeminiParsedCommand
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun VoiceSearchScreen(
    voiceTranscript: String,
    voiceLoading: Boolean,
    lastParsedCommand: GeminiParsedCommand?,
    voiceHistory: List<String>,
    backupStatus: String,
    backupLogs: List<String>,
    isBackingUp: Boolean,
    onVoiceInput: (String) -> Unit,
    onManualSync: () -> Unit
) {
    val context = LocalContext.current
    var textInput by remember { mutableStateOf("") }

    // Android native Speech Recognizer Launcher supporting English/Urdu speech!
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val results = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                val spokenText = results?.firstOrNull() ?: ""
                if (spokenText.isNotEmpty()) {
                    onVoiceInput(spokenText)
                }
            }
        }
    )

    fun launchSpeechInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US") // Primary
            putExtra(RecognizerIntent.EXTRA_SUPPORTED_LANGUAGES, "ur-PK") // Secondary / Urdu support!
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak command (e.g. 'Cancel invoice 2', 'Receive 3000 from Bilal')")
        }
        try {
            speechRecognizerLauncher.launch(intent)
        } catch (e: Exception) {
            // Devices without speech input module fallback nicely
        }
    }

    // Microphone Pulse Animation
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutBack),
            repeatMode = RepeatMode.Reverse
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hands-Free Cockpit",
                        style = TextStyle(
                            brush = Brush.linearGradient(
                                colors = listOf(ThemePrimaryAccent, ThemeSecondaryAccent)
                            ),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "AI HYBRID SPEECH COCKPIT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThemePrimaryAccent.copy(alpha = 0.8f),
                        letterSpacing = 1.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2D1B4E))
                        .border(1.dp, ThemePrimaryAccent.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🗣️", fontSize = 18.sp)
                }
            }
        }

        // Giant Glowing Microphone / Speech button
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .background(ThemeSurfacePrimary)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "HYBRID TRANSLATION RECOGNIZER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // The glowing physical record button
                Box(contentAlignment = Alignment.Center) {
                    if (voiceLoading) {
                        // Halo spinning animation
                        CircularProgressIndicator(
                            color = ThemePrimaryAccent,
                            strokeWidth = 4.dp,
                            modifier = Modifier
                                .size(110.dp)
                                .scale(pulseScale)
                        )
                    } else {
                        // Pulse glow ring
                        Box(
                            modifier = Modifier
                                .size(105.dp)
                                .clip(CircleShape)
                                .scale(pulseScale)
                                .background(ThemePrimaryAccent.copy(alpha = 0.15f))
                        )
                    }

                    // Solid record button
                    Button(
                        onClick = { launchSpeechInput() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (voiceLoading) ThemeSurfaceSecondary else ThemePrimaryAccent,
                            contentColor = ThemeBackground
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(84.dp)
                            .testTag("microphone_button")
                            .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Text(
                            text = "🎤",
                            fontSize = 32.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (voiceLoading) "AI model is parsing speech payload..." else "Tap Mic with Urdu / English instructions",
                    color = if (voiceLoading) ThemeSecondaryAccent else TextClassic,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Urdu: 'Cancel invoice #1' / 'Ali se teen hazaar payment received'",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Fallback Manual Command typing bar
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .background(ThemeSurfacePrimary)
                    .padding(16.dp)
            ) {
                Text(
                    text = "MANUAL INSTRUCTION TERMINAL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ThemeTertiaryAccent,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Or write instructions here...", color = TextSecondary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_command_text_input")
                        .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (textInput.isNotEmpty()) {
                                    onVoiceInput(textInput)
                                    textInput = ""
                                }
                            }
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Send Command Icon", tint = ThemeSecondaryAccent)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextClassic,
                        unfocusedTextColor = TextClassic,
                        focusedContainerColor = ThemeSurfaceSecondary,
                        unfocusedContainerColor = ThemeSurfaceSecondary,
                        focusedBorderColor = ThemePrimaryAccent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            if (textInput.isNotEmpty()) {
                                onVoiceInput(textInput)
                                textInput = ""
                            }
                        }
                    ),
                    singleLine = true
                )
            }
        }

        // Animated results card
        if (voiceTranscript.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ThemeSecondaryAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = ThemeSurfaceSecondary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "EXTRACTED METRIC PAYLOAD",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemeSecondaryAccent,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Extracted prompt text
                        Text(
                            text = "\"$voiceTranscript\"",
                            color = TextClassic,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        if (lastParsedCommand != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ThemeSurfacePrimary)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "CLASSIFICATION: [${lastParsedCommand.action}]",
                                    color = ThemePrimaryAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    "STATUS: OK",
                                    color = GlowSuccess,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            // Dynamic parsing variables list
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (lastParsedCommand.name != null) {
                                    VariablePill(label = "Target Customer/Product", value = lastParsedCommand.name)
                                }
                                if (lastParsedCommand.amount != null) {
                                    VariablePill(label = "Currency Amount", value = "Rs. ${lastParsedCommand.amount}")
                                }
                                if (lastParsedCommand.sku != null) {
                                    VariablePill(label = "Assigned SKU", value = lastParsedCommand.sku)
                                }
                                if (lastParsedCommand.stock != null) {
                                    VariablePill(label = "Stock Level", value = lastParsedCommand.stock.toString())
                                }
                                if (lastParsedCommand.targetId != null) {
                                    VariablePill(label = "Target Invoice ID", value = "#${lastParsedCommand.targetId}")
                                }
                                if (lastParsedCommand.searchQuery != null) {
                                    VariablePill(label = "Search String", value = lastParsedCommand.searchQuery)
                                }
                                
                                lastParsedCommand.explanation?.let { exp ->
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "📣 AI Synthesized Voice explanation: \"$exp\"",
                                        color = ThemeTertiaryAccent,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Nightly Google Cloud Firestore WorkManager sync card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .background(ThemeSurfacePrimary)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "DAILY CLOUD BACKUP MANAGER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlowSuccess,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "WorkManager Auto Sync: Nightly 11:00 PM",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isBackingUp) ThemeSurfaceSecondary else GlowSuccess.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = backupStatus.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isBackingUp) ThemeSecondaryAccent else GlowSuccess
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Manual Back up push button
                Button(
                    onClick = onManualSync,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("backup_sync_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeBorderGlowing),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isBackingUp
                ) {
                    if (isBackingUp) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ThemeSecondaryAccent, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Verifying local Room buffers...", color = TextClassic)
                    } else {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Sync Icon", tint = ThemeSecondaryAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Trigger WorkManager Backup Now", color = TextClassic, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Display backup log activities in cyber format
                Text(
                    text = "SYNC LOGS:",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    backupLogs.take(3).forEach { log ->
                        Text(
                            text = "⚡ $log",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // Live Hacker-Matrix command terminal logs feed
        item {
            Text(
                text = "OPERATIONAL RECONSTRUCTION FEED",
                fontSize = 12.sp,
                color = ThemeSecondaryAccent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(voiceHistory) { log ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ThemeBorderGlowing.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                colors = CardDefaults.cardColors(containerColor = ThemeSurfacePrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = log,
                        color = TextClassic,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun VariablePill(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(ThemeSurfacePrimary)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(value, color = ThemeSecondaryAccent, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
    }
}
