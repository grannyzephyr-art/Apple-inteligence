package com.example.siriai

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
            }
        }
        setContent { SiriHome(onSpeak = { say(it) }) }
    }

    private fun say(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "siri_reply")
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun SiriHome(onSpeak: (String) -> Unit) {
    var heard by remember { mutableStateOf("Tap the orb and say something") }
    var reply by remember { mutableStateOf("Hi! I'm your Siri-style assistant.") }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val text = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!text.isNullOrBlank()) {
            heard = text
            // Demo response only. Connect a private AI backend for real AI answers.
            reply = demoReply(text)
            onSpeak(reply)
        }
    }

    val pulse = rememberInfiniteTransition(label = "orb")
    val glow by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    MaterialTheme(colorScheme = darkColorScheme()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF17191F), Color(0xFF08090D), Color.Black)
                    )
                )
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(38.dp))
                Text("Siri AI", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
                Text("Your AI assistant", color = Color.LightGray, fontSize = 14.sp)
                Spacer(Modifier.weight(1f))

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(260.dp)) {
                    Box(
                        Modifier
                            .size(220.dp)
                            .scale(glow)
                            .blur(34.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF54D9FF),
                                        Color(0xFF9B78FF),
                                        Color(0xFFFFB7D5),
                                        Color(0xFF5C9BFF)
                                    )
                                ),
                                CircleShape
                            )
                    )
                    Box(
                        Modifier
                            .size(178.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFFE7F8FF),
                                        Color(0xFF9B8CFF),
                                        Color(0xFF293C69),
                                        Color(0xFF080B16)
                                    )
                                ),
                                CircleShape
                            )
                    )
                    Box(
                        Modifier
                            .size(132.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFFFFFFF), Color(0xFFB7D8FF), Color(0xFF7163B8), Color.Transparent)
                                ),
                                CircleShape
                            )
                    )
                }

                Spacer(Modifier.height(24.dp))
                Text(heard, color = Color.White, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = Color(0xFF242630).copy(alpha = 0.82f),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text(
                        reply,
                        color = Color(0xFFE6E6EF),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        fontSize = 14.sp
                    )
                }

                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Talk to Siri AI")
                        }
                        try {
                            speechLauncher.launch(intent)
                        } catch (_: Exception) {
                            heard = "Speech recognition is not available on this device."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5869C9)),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth().height(58.dp)
                ) {
                    Text("🎙  Talk to Siri AI", fontSize = 17.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    "Prototype • Internet AI connection not added yet",
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
        }
    }
}

private fun demoReply(input: String): String {
    val lower = input.lowercase(Locale.getDefault())
    return when {
        "hello" in lower || "hi" in lower || "salut" in lower -> "Hello! How can I help you?"
        "time" in lower || "ora" in lower -> "I heard you ask about the time. Add an AI connection for a full answer."
        else -> "I heard: \"$input\". This is the demo version; connect an AI service to get intelligent answers."
    }
}
