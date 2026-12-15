package com.alawni.voice.speech

import com.alawni.voice.models.EngineType
import com.alawni.voice.models.ResolvedModelFiles
import com.alawni.voice.models.SupportedLanguage

enum class MicStatus(val labelAr: String) {
  READY("جاهز"),
  LISTENING("يستمع"),
  PROCESSING("يعالج الصوت"),
  PAUSED("متوقف مؤقتاً"),
  ERROR("خطأ"),
}

enum class EngineLoadState {
  UNLOADED,
  LOADING,
  READY,
  ERROR,
}

data class TranscriptSnapshot(
  val committedText: String = "",
  val partialText: String = "",
) {
  val fullText: String
    get() = when {
      committedText.isBlank() -> partialText.trim()
      partialText.isBlank() -> committedText.trim()
      else -> "${committedText.trim()} ${partialText.trim()}"
    }
}

data class SpeechSessionResult(
  val text: String,
  val languageCode: String,
  val durationMs: Long,
  val modelName: String,
)

interface RecognizerBackend {
  val isLoaded: Boolean
  val activeModelId: String?
  val activeLanguageCode: String?
  val engineType: EngineType?

  fun load(
    files: ResolvedModelFiles,
    language: SupportedLanguage,
    numThreads: Int,
  )

  fun feedPcmChunk(samples: FloatArray, sampleRate: Int): String?

  fun flushFinal(): String?

  fun resetSession()

  fun release()
}
