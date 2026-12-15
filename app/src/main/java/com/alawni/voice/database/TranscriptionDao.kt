package com.alawni.voice.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TranscriptionDao {

  @Query("SELECT * FROM transcriptions ORDER BY createdAt DESC")
  fun getAllTranscriptions(): Flow<List<TranscriptionEntity>>

  @Query(
    "SELECT * FROM transcriptions WHERE text LIKE '%' || :query || '%' OR modelName LIKE '%' || :query || '%' ORDER BY createdAt DESC"
  )
  fun searchTranscriptions(query: String): Flow<List<TranscriptionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: TranscriptionEntity): Long

  @Query("DELETE FROM transcriptions WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM transcriptions")
  suspend fun deleteAll()
}
