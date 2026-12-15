package com.alawni.voice.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.alawni.voice.AlawniVoiceApplication
import com.example.MainActivity
import com.example.R

class VoiceRecognitionService : Service() {

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    when (intent?.action) {
      ACTION_STOP -> {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        return START_NOT_STICKY
      }
      ACTION_START, null -> {
        createNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          startForeground(
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE,
          )
        } else {
          startForeground(NOTIFICATION_ID, notification)
        }
      }
    }
    return START_NOT_STICKY
  }

  override fun onDestroy() {
    runCatching {
      val app = applicationContext as? AlawniVoiceApplication
      // Ensure recording stops cleanly if the foreground service is killed by system
      if (app != null && app.speechEngineManager.micStatus.value.name == "LISTENING") {
        app.speechEngineManager.clearTranscript()
      }
    }
    super.onDestroy()
  }

  private fun createNotificationChannel() {
    val manager = getSystemService(NotificationManager::class.java) ?: return
    if (manager.getNotificationChannel(CHANNEL_ID) == null) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        getString(R.string.notification_channel_name),
        NotificationManager.IMPORTANCE_LOW,
      ).apply {
        setShowBadge(false)
      }
      manager.createNotificationChannel(channel)
    }
  }

  private fun buildNotification(): Notification {
    val openIntent = PendingIntent.getActivity(
      this,
      0,
      Intent(this, MainActivity::class.java),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setContentTitle(getString(R.string.notification_listening_title))
      .setContentText(getString(R.string.notification_listening_text))
      .setSmallIcon(R.mipmap.ic_launcher)
      .setOngoing(true)
      .setContentIntent(openIntent)
      .build()
  }

  companion object {
    private const val CHANNEL_ID = "alawni_voice_mic_channel"
    private const val NOTIFICATION_ID = 4102
    const val ACTION_START = "com.alawni.voice.action.START_FGS"
    const val ACTION_STOP = "com.alawni.voice.action.STOP_FGS"

    fun start(context: Context) {
      val intent = Intent(context, VoiceRecognitionService::class.java).apply {
        action = ACTION_START
      }
      runCatching {
        context.startForegroundService(intent)
      }
    }

    fun stop(context: Context) {
      val intent = Intent(context, VoiceRecognitionService::class.java).apply {
        action = ACTION_STOP
      }
      runCatching { context.stopService(intent) }
    }
  }
}
