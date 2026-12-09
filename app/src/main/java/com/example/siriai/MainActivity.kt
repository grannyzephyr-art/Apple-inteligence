<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.READ_CONTACTS" /> 
package com.example.siriai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var message by remember { mutableStateOf("Spune: Sună-l pe tata") }
            var contact by remember { mutableStateOf<String?>(null) }
            var number by remember { mutableStateOf<String?>(null) }

            val speech = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                val spoken = result.data
                    ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    ?.firstOrNull() ?: return@rememberLauncherForActivityResult
                message = spoken
                val name = spoken.lowercase(Locale("ro", "RO"))
                    .replace("sună-l pe", "")
                    .replace("sun-o pe", "")
                    .replace("sună pe", "")
                    .replace("apelează", "").trim()

                contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    ), null, null, null
                )?.use { cursor ->
                    val ni = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val pi = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    while (cursor.moveToNext()) {
                        val n = cursor.getString(ni) ?: continue
                        if (n.lowercase(Locale("ro", "RO")).contains(name)) {
                            contact = n
                            number = cursor.getString(pi)
                            break
                        }
                    }
                }
            }

            val permissions = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { granted ->
                if (granted[Manifest.permission.RECORD_AUDIO] == true) {
                    speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ro-RO")
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    })
                }
            }

            MaterialTheme {
                Column(
                    Modifier.fillMaxSize().background(Color(0xFF080A12)).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        Modifier.size(200.dp).background(
                            Brush.linearGradient(listOf(
                                Color.Cyan, Color.Blue, Color.Magenta, Color.Cyan
                            )), CircleShape
                        )
                    )
                    Spacer(Modifier.height(30.dp))
                    Text("SIRI AI", color = Color.White, fontSize = 28.sp)
                    Text(message, color = Color.LightGray)
                    Button(onClick = {
                        permissions.launch(arrayOf(
                            Manifest.permission.RECORD_AUDIO,
                            Manifest.permission.READ_CONTACTS
                        ))
                    }) { Text("🎙 Vorbește") }

                    if (contact != null && number != null) {
                        Text("Sună-l pe $contact?", color = Color.White)
                        Button(onClick = {
                            startActivity(Intent(Intent.ACTION_DIAL,
                                Uri.parse("tel:$number")))
                        }) { Text("Confirmă apelul") }
                    }
                }
            }
        }
    }
}
