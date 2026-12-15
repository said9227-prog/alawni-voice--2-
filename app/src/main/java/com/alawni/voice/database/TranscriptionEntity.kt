package com.alawni.voice.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transcriptions")
data class TranscriptionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val text: String,
  val languageCode: String,
  val createdAt: Long = System.currentTimeMillis(),
  val durationMs: Long,
  val modelName: String,
)
