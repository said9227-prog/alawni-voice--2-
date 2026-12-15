package com.alawni.voice.database

import com.alawni.voice.models.SupportedLanguage
import com.alawni.voice.utils.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow

class TranscriptionRepository(private val dao: TranscriptionDao) {

  val allTranscriptions: Flow<List<TranscriptionEntity>> = dao.getAllTranscriptions()

  fun search(query: String): Flow<List<TranscriptionEntity>> =
    if (query.isBlank()) dao.getAllTranscriptions() else dao.searchTranscriptions(query.trim())

  suspend fun saveTranscription(
    text: String,
    languageCode: String,
    durationMs: Long,
    modelName: String,
  ): Long {
    val clean = text.trim()
    if (clean.isEmpty()) return -1L
    return dao.insert(
      TranscriptionEntity(
        text = clean,
        languageCode = languageCode,
        createdAt = System.currentTimeMillis(),
        durationMs = durationMs,
        modelName = modelName,
      )
    )
  }

  suspend fun deleteById(id: Long) = dao.deleteById(id)

  suspend fun clearAll() = dao.deleteAll()

  fun formatAsTxtExport(items: List<TranscriptionEntity>): String {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    return buildString {
      appendLine("ALAWNI VOICE - سجل الإملاء الصوتي")
      appendLine("====================================")
      appendLine()
      items.forEachIndexed { index, item ->
        val lang = SupportedLanguage.fromCode(item.languageCode).displayNameAr
        val dateStr = dateFormat.format(Date(item.createdAt))
        val durStr = FormatUtils.formatDuration(item.durationMs)
        appendLine("#${index + 1} | $lang | $dateStr | المدة: $durStr | النموذج: ${item.modelName}")
        appendLine(item.text)
        appendLine("------------------------------------")
      }
    }
  }
}
