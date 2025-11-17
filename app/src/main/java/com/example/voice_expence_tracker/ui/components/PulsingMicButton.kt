package com.example.voice_expence_tracker.ui.components

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import com.example.voice_expence_tracker.voice.VoiceRecognitionManager
import com.example.voice_expence_tracker.voice.parseExpenseInput
import com.example.voice_expence_tracker.data.remote.ExpenseDto
import com.example.voice_expence_tracker.ui.viewmodel.ExpenseViewModel

@Composable
fun PulsingMicButton(
    viewModel: ExpenseViewModel = viewModel()
) {
    val context = LocalContext.current
    val speechManager = remember { VoiceRecognitionManager(context) }
    DisposableEffect(Unit) { onDispose { speechManager.destroy() } }

    var isListening by remember { mutableStateOf(false) }
    var showListeningText by remember { mutableStateOf(false) }
    var wantToStart by remember { mutableStateOf(false) }

    // permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted && wantToStart) {
                isListening = true
                showListeningText = true

                speechManager.startListening(onResult = { text ->
                    // stop UI
                    isListening = false
                    showListeningText = false
                    wantToStart = false

                    // parse
                    val parsed = parseExpenseInput(text)
                    if (parsed.amount <= 0.0) {
                        Toast.makeText(context, "Couldn't detect amount. Say 'I spent 200 on food'", Toast.LENGTH_LONG).show()
                        return@startListening
                    }

                    val dto = ExpenseDto(
                        amount = parsed.amount,
                        category = parsed.category,
                        description = parsed.description,
                        date = parsed.date
                    )

                    viewModel.saveExpense(dto) {
                        Toast.makeText(context, "Expense saved", Toast.LENGTH_SHORT).show()
                    }

                }, onError = { err ->
                    isListening = false
                    showListeningText = false
                    wantToStart = false
                    Toast.makeText(context, "Speech error: $err", Toast.LENGTH_SHORT).show()
                })
            } else {
                wantToStart = false
                if (!granted) Toast.makeText(context, "Microphone permission required", Toast.LENGTH_SHORT).show()
            }
        }
    )

    val infinite = rememberInfiniteTransition()
    val pulse by infinite.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(animation = tween(900, easing = LinearEasing), repeatMode = RepeatMode.Reverse)
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
            if (isListening) {
                Canvas(modifier = Modifier.size(120.dp)) {
                    drawCircle(color = Color(0xFFEF5350).copy(alpha = 0.28f), radius = (size.minDimension / 2) * pulse)
                }
            }

            Button(
                onClick = {
                    wantToStart = true
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                colors = ButtonDefaults.buttonColors(containerColor = if (isListening) Color(0xFFEF5350) else Color(0xFF1E88E5)),
                modifier = Modifier.size(80.dp),
                shape = androidx.compose.foundation.shape.CircleShape
            ) {
                Icon(imageVector = Icons.Default.Mic, contentDescription = "Mic", tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (showListeningText) {
            Text(text = "Listening...", color = Color.Gray)
        }
    }
}
