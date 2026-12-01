package com.pakpoint.stonic

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) permissions += Manifest.permission.POST_NOTIFICATIONS
        if (permissions.any { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }) permissionLauncher.launch(permissions.toTypedArray())
        setContent { StonicScreen(onStart = { startVoiceService() }, onStop = { stopService(Intent(this, VoiceService::class.java)) }) }
    }
    private fun startVoiceService() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            ContextCompat.startForegroundService(this, Intent(this, VoiceService::class.java))
        }
    }
}

@Composable
private fun StonicScreen(onStart: () -> Unit, onStop: () -> Unit) {
    var listening by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val bg = Brush.verticalGradient(listOf(Color(0xFF090B18), Color(0xFF17132D), Color(0xFF080A13)))
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF9B8CFF), background = Color(0xFF090B18))) {
        Column(Modifier.fillMaxSize().background(bg).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            Text("STONIC", style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Black)
            Text("YOUR PERSONAL AI ASSISTANT", color = Color(0xFFAAA5C7), style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(52.dp))
            Box(Modifier.size(210.dp).background(Brush.radialGradient(listOf(Color(0xFF7865FF), Color(0xFF28204E), Color.Transparent)), CircleShape), contentAlignment = Alignment.Center) {
                Surface(Modifier.size(132.dp), shape = CircleShape, color = Color(0xFF211B42), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF9B8CFF))) {
                    Box(contentAlignment = Alignment.Center) { Text("S", color = Color.White, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold) }
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(if (listening) "Listening service requested" else "Ready when you are", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text("Voice • Chat • Phone assistant", color = Color(0xFFAAA5C7))
            Spacer(Modifier.height(26.dp))
            Button(onClick = { if (!listening) onStart() else onStop(); listening = !listening }, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Text(if (listening) "STOP LISTENING" else "START VOICE ASSISTANT", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Type a message…") }, shape = RoundedCornerShape(16.dp), singleLine = true)
            Text("Chat and Gemini connection are the next development step.", color = Color(0xFFAAA5C7), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 12.dp))
            Spacer(Modifier.weight(1f))
            Text("STONIC AI  •  VERSION 1.0.0", color = Color(0xFF77718F), style = MaterialTheme.typography.labelSmall)
        }
    }
}
