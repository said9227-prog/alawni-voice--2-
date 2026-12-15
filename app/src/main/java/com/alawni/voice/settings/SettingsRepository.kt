package com.alawni.voice.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.alawniDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "alawni_voice_prefs"
)

data class AppSettings(
  val selectedLanguageCode: String = "ar",
  val defaultModelId: String = "",
  val cpuThreads: Int = 2,
  val autoSaveHistory: Boolean = true,
  val useForegroundService: Boolean = true,
  val keepScreenOn: Boolean = true,
  val onboardingCompleted: Boolean = false,
  val ecoFloatingAutoRelease: Boolean = true,
)

class SettingsRepository(private val context: Context) {

  private object Keys {
    val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
    val DEFAULT_MODEL_ID = stringPreferencesKey("default_model_id")
    val CPU_THREADS = intPreferencesKey("cpu_threads")
    val AUTO_SAVE_HISTORY = booleanPreferencesKey("auto_save_history")
    val USE_FOREGROUND_SERVICE = booleanPreferencesKey("use_foreground_service")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val ECO_FLOATING_AUTO_RELEASE = booleanPreferencesKey("eco_floating_auto_release")
  }

  val settingsFlow: Flow<AppSettings> = context.alawniDataStore.data.map { prefs ->
    AppSettings(
      selectedLanguageCode = prefs[Keys.SELECTED_LANGUAGE] ?: "ar",
      defaultModelId = prefs[Keys.DEFAULT_MODEL_ID] ?: "",
      cpuThreads = (prefs[Keys.CPU_THREADS] ?: 2).coerceIn(1, 4),
      autoSaveHistory = prefs[Keys.AUTO_SAVE_HISTORY] ?: true,
      useForegroundService = prefs[Keys.USE_FOREGROUND_SERVICE] ?: true,
      keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
      onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
      ecoFloatingAutoRelease = prefs[Keys.ECO_FLOATING_AUTO_RELEASE] ?: true,
    )
  }

  suspend fun setSelectedLanguage(languageCode: String) {
    context.alawniDataStore.edit { it[Keys.SELECTED_LANGUAGE] = languageCode }
  }

  suspend fun setDefaultModelId(modelId: String) {
    context.alawniDataStore.edit { it[Keys.DEFAULT_MODEL_ID] = modelId }
  }

  suspend fun setCpuThreads(threads: Int) {
    context.alawniDataStore.edit { it[Keys.CPU_THREADS] = threads.coerceIn(1, 4) }
  }

  suspend fun setAutoSaveHistory(enabled: Boolean) {
    context.alawniDataStore.edit { it[Keys.AUTO_SAVE_HISTORY] = enabled }
  }

  suspend fun setUseForegroundService(enabled: Boolean) {
    context.alawniDataStore.edit { it[Keys.USE_FOREGROUND_SERVICE] = enabled }
  }

  suspend fun setKeepScreenOn(enabled: Boolean) {
    context.alawniDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
  }

  suspend fun setOnboardingCompleted(completed: Boolean) {
    context.alawniDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
  }

  suspend fun setEcoFloatingAutoRelease(enabled: Boolean) {
    context.alawniDataStore.edit { it[Keys.ECO_FLOATING_AUTO_RELEASE] = enabled }
  }

  suspend fun clearAllPreferences() {
    context.alawniDataStore.edit { it.clear() }
  }
}
