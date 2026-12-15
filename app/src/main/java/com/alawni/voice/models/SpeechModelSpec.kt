package com.alawni.voice.models

import com.squareup.moshi.JsonClass

enum class EngineType {
  WHISPER_VAD,
  NEMO_TRANSDUCER_VAD,
  NEMO_CTC_VAD,
  OMNILINGUAL_CTC_VAD,
  ZIPFORMER_ONLINE,
}

enum class SupportedLanguage(
  val code: String,
  val displayNameAr: String,
  val nativeName: String,
  val isRtl: Boolean,
) {
  ARABIC("ar", "العربية", "العربية", true),
  ENGLISH("en", "الإنجليزية", "English", false),
  INDONESIAN("id", "الإندونيسية", "Bahasa Indonesia", false);

  companion object {
    fun fromCode(code: String): SupportedLanguage =
      entries.firstOrNull { it.code == code } ?: ARABIC
  }
}

@JsonClass(generateAdapter = true)
data class VadDependencySpec(
  val id: String,
  val name: String,
  val downloadUrl: String,
  val sizeBytes: Long,
  val fileName: String,
  val expectedSha256: String? = null,
)

@JsonClass(generateAdapter = true)
data class ModelFileSpec(
  val fileName: String,
  val downloadUrl: String,
  val sizeBytes: Long,
  val expectedSha256: String? = null,
  val role: String = "",
)

@JsonClass(generateAdapter = true)
data class SpeechModelSpec(
  val id: String,
  val name: String,
  val englishName: String,
  val engineType: String,
  val supportedLanguages: List<String>,
  val primaryLanguage: String,
  val downloadUrl: String,
  val archiveFileName: String,
  val extractedDirName: String,
  val downloadSizeBytes: Long,
  val estimatedRamMb: Int,
  val qualityRating: Int,
  val speedRating: Int,
  val qualityLabelAr: String,
  val speedLabelAr: String,
  val descriptionAr: String,
  val expectedSha256: String? = null,
  val requiresVad: Boolean = true,
  val recommended: Boolean = false,
  val requiredRoles: List<String> = emptyList(),
  val files: List<ModelFileSpec> = emptyList(),
  val sourceRepo: String? = null,
) {
  fun resolvedEngineType(): EngineType =
    when (engineType) {
      "ZIPFORMER_ONLINE" -> EngineType.ZIPFORMER_ONLINE
      "NEMO_TRANSDUCER_VAD" -> EngineType.NEMO_TRANSDUCER_VAD
      "NEMO_CTC_VAD" -> EngineType.NEMO_CTC_VAD
      "OMNILINGUAL_CTC_VAD" -> EngineType.OMNILINGUAL_CTC_VAD
      else -> EngineType.WHISPER_VAD
    }

  fun isMultiFilePackage(): Boolean = files.isNotEmpty()

  fun supports(languageCode: String): Boolean = supportedLanguages.contains(languageCode)
}

@JsonClass(generateAdapter = true)
data class ModelsCatalogPayload(
  val catalogVersion: Int,
  val vadDependency: VadDependencySpec,
  val models: List<SpeechModelSpec>,
)

@JsonClass(generateAdapter = true)
data class InstalledModelManifest(
  val modelId: String,
  val archiveSha256: String,
  val fileChecksums: Map<String, String>,
  val fileSizes: Map<String, Long>,
  val installedAtMillis: Long,
)

data class ResolvedModelFiles(
  val modelId: String,
  val engineType: EngineType,
  val modelDirPath: String,
  val encoderPath: String = "",
  val decoderPath: String = "",
  val joinerPath: String? = null,
  val singleModelPath: String? = null,
  val bpeVocabPath: String? = null,
  val tokensPath: String,
  val vadModelPath: String? = null,
)

sealed interface ModelDownloadState {
  data object NotInstalled : ModelDownloadState
  data class Downloading(
    val downloadedBytes: Long,
    val totalBytes: Long,
    val bytesPerSecond: Long,
    val etaSeconds: Long?,
    val statusTextAr: String,
  ) : ModelDownloadState {
    val progress: Float
      get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
    val percent: Int
      get() = (progress * 100f).toInt().coerceIn(0, 100)
  }

  data class Paused(
    val downloadedBytes: Long,
    val totalBytes: Long,
  ) : ModelDownloadState {
    val progress: Float
      get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
    val percent: Int
      get() = (progress * 100f).toInt().coerceIn(0, 100)
  }

  data class Verifying(val stageAr: String) : ModelDownloadState
  data class Installed(val verifiedSha256: String, val totalSizeOnDiskBytes: Long) : ModelDownloadState
  data class Failed(val reasonAr: String, val canResume: Boolean) : ModelDownloadState
}
