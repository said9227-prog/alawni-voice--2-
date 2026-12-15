package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Modifier
import com.alawni.voice.AlawniVoiceApplication
import com.alawni.voice.services.VoiceRecognitionService
import com.alawni.voice.speech.MicStatus
import com.alawni.voice.ui.AlawniVoiceApp
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
      ) {
        AlawniVoiceApp()
      }
    }
  }

  override fun onDestroy() {
    if (isFinishing) {
      val app = applicationContext as? AlawniVoiceApplication
      if (app != null && app.speechEngineManager.micStatus.value == MicStatus.LISTENING) {
        runBlocking {
          app.speechEngineManager.pauseListening()
        }
        VoiceRecognitionService.stop(this)
      }
    }
    super.onDestroy()
  }
}
