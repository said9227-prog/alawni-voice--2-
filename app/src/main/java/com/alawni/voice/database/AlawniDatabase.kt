package com.alawni.voice.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [TranscriptionEntity::class, VoiceShortcutEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class AlawniDatabase : RoomDatabase() {
  abstract fun transcriptionDao(): TranscriptionDao
  abstract fun voiceShortcutDao(): VoiceShortcutDao

  companion object {
    @Volatile private var instance: AlawniDatabase? = null

    val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS voice_shortcuts (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            phrase TEXT NOT NULL,
            targetPackageName TEXT NOT NULL,
            targetAppName TEXT NOT NULL,
            createdAtMillis INTEGER NOT NULL,
            usageCount INTEGER NOT NULL DEFAULT 0
          )
          """.trimIndent()
        )
      }
    }

    fun getInstance(context: Context): AlawniDatabase =
      instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          AlawniDatabase::class.java,
          "alawni_voice_db",
        )
          .addMigrations(MIGRATION_1_2)
          .build()
          .also { instance = it }
      }
  }
}
