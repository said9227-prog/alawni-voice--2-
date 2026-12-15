package com.alawni.voice.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceShortcutDao {

  @Query("SELECT * FROM voice_shortcuts ORDER BY createdAtMillis DESC")
  fun observeAll(): Flow<List<VoiceShortcutEntity>>

  @Query("SELECT * FROM voice_shortcuts ORDER BY createdAtMillis DESC")
  suspend fun getAll(): List<VoiceShortcutEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: VoiceShortcutEntity): Long

  @Query("UPDATE voice_shortcuts SET phrase = :phrase, targetPackageName = :pkg, targetAppName = :appName WHERE id = :id")
  suspend fun updateShortcut(id: Long, phrase: String, pkg: String, appName: String)

  @Query("UPDATE voice_shortcuts SET usageCount = usageCount + 1 WHERE id = :id")
  suspend fun incrementUsage(id: Long)

  @Query("DELETE FROM voice_shortcuts WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM voice_shortcuts")
  suspend fun deleteAll()
}
