
package com.aram.assistant

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AramApp()
        }
    }
}

@Composable
fun AramApp() {
    val context = LocalContext.current
    var heardText by remember { mutableStateOf("هنوز چیزی نشنیده‌ام") }
    var answer by remember { mutableStateOf("سلام! من آرام هستم.") }
    var status by remember { mutableStateOf("آماده") }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) { result ->
            ttsReady = result == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.language = Locale("fa", "IR")
            }
        }
        tts = engine

        onDispose {
            recognizer?.destroy()
            engine.shutdown()
        }
    }

    fun speak(text: String) {
        if (ttsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "aram")
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                status = "آماده شنیدن"
                recognizer?.startListening(
                    Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                        )
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                    }
                )
            } else {
                status = "اجازه میکروفون داده نشد"
            }
        }

    DisposableEffect(recognizer) {
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                status = "دارم گوش می‌دهم..."
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                status = "در حال پردازش..."
            }

            override fun onError(error: Int) {
                status = "خطا در تشخیص صدا؛ دوباره امتحان کن"
            }

            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )
                heardText = words?.firstOrNull() ?: "متوجه نشدم"

                answer = when {
                    heardText.contains("سلام") ->
                        "سلام! خوشحالم با تو صحبت می‌کنم."
                    heardText.contains("اسمت") ->
                        "اسم من آرام است."
                    heardText.contains("خوبی") ->
                        "ممنونم، خوبم! تو چطوری؟"
                    else ->
                        "صدایت را شنیدم. هنوز در حال یادگیری هستم."
                }

                status = "پاسخ آماده است"
                speak(answer)
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        onDispose { }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("آرام", fontSize = 36.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text("دستیار صوتی فارسی", fontSize = 20.sp)

                Spacer(modifier = Modifier.height(28.dp))
                Text("وضعیت: $status")

                Spacer(modifier = Modifier.height(20.dp))
                Text("صدای تو:")
                Text(heardText)

                Spacer(modifier = Modifier.height(20.dp))
                Text("پاسخ آرام:")
                Text(answer)

                Spacer(modifier = Modifier.height(28.dp))

                Button(onClick = {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }) {
                    Text("🎤 صحبت با آرام")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(onClick = {
                    speak(answer)
                }) {
                    Text("🔊 شنیدن پاسخ")
                }
            }
        }
    }
}
