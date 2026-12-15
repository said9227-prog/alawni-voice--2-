package com.alawni.voice.database

import kotlinx.coroutines.flow.Flow

class VoiceShortcutRepository(private val dao: VoiceShortcutDao) {

  fun observeShortcuts(): Flow<List<VoiceShortcutEntity>> = dao.observeAll()

  suspend fun getAllShortcuts(): List<VoiceShortcutEntity> = dao.getAll()

  suspend fun saveShortcut(
    phrase: String,
    targetPackageName: String,
    targetAppName: String,
    existingId: Long? = null,
  ) {
    val cleanPhrase = phrase.trim()
    if (cleanPhrase.isBlank() || targetPackageName.isBlank()) return
    if (existingId != null && existingId > 0L) {
      dao.updateShortcut(
        id = existingId,
        phrase = cleanPhrase,
        pkg = targetPackageName,
        appName = targetAppName,
      )
    } else {
      dao.insert(
        VoiceShortcutEntity(
          phrase = cleanPhrase,
          targetPackageName = targetPackageName,
          targetAppName = targetAppName,
          createdAtMillis = System.currentTimeMillis(),
        )
      )
    }
  }

  suspend fun recordUsage(id: Long) {
    dao.incrementUsage(id)
  }

  suspend fun deleteShortcut(id: Long) {
    dao.deleteById(id)
  }

  suspend fun clearAll() {
    dao.deleteAll()
  }
}
