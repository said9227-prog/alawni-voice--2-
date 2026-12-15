package com.alawni.voice

import android.app.Application
import com.alawni.voice.database.AlawniDatabase
import com.alawni.voice.database.TranscriptionRepository
import com.alawni.voice.database.VoiceShortcutRepository
import com.alawni.voice.downloader.ModelDownloadManager
import com.alawni.voice.models.ModelCatalogRepository
import com.alawni.voice.settings.SettingsRepository
import com.alawni.voice.shortcuts.InstalledAppsRepository
import com.alawni.voice.speech.SpeechEngineManager
import com.alawni.voice.utils.NetworkMonitor

class AlawniVoiceApplication : Application() {

  val database: AlawniDatabase by lazy { AlawniDatabase.getInstance(this) }
  val transcriptionRepository: TranscriptionRepository by lazy {
    TranscriptionRepository(database.transcriptionDao())
  }
  val voiceShortcutRepository: VoiceShortcutRepository by lazy {
    VoiceShortcutRepository(database.voiceShortcutDao())
  }
  val installedAppsRepository: InstalledAppsRepository by lazy {
    InstalledAppsRepository(this)
  }
  val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
  val catalogRepository: ModelCatalogRepository by lazy { ModelCatalogRepository(this) }
  val downloadManager: ModelDownloadManager by lazy { ModelDownloadManager(catalogRepository) }
  val speechEngineManager: SpeechEngineManager by lazy { SpeechEngineManager(catalogRepository) }
  val networkMonitor: NetworkMonitor by lazy { NetworkMonitor(this) }
}
