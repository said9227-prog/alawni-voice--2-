package com.alawni.voice.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "voice_shortcuts")
data class VoiceShortcutEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val phrase: String,
  val targetPackageName: String,
  val targetAppName: String,
  val createdAtMillis: Long,
  val usageCount: Int = 0,
)
