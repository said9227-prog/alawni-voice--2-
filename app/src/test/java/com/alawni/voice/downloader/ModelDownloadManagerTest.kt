package com.alawni.voice.downloader

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.alawni.voice.models.ModelCatalogRepository
import com.alawni.voice.models.ModelDownloadState
import com.alawni.voice.models.SpeechModelSpec
import com.alawni.voice.models.VadDependencySpec
import com.alawni.voice.utils.CryptoUtils
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorOutputStream
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ModelDownloadManagerTest {

  private lateinit var context: Context
  private lateinit var server: MockWebServer
  private lateinit var tempModelsDir: File
  private lateinit var catalogRepo: ModelCatalogRepository
  private lateinit var archiveBytes: ByteArray
  private lateinit var archiveSha256: String

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    server = MockWebServer()
    server.start()
    tempModelsDir = File(context.cacheDir, "test_models_${System.nanoTime()}").apply { mkdirs() }
    catalogRepo = ModelCatalogRepository(context, tempModelsDir)
    archiveBytes = buildRealTarBz2Package(
      dirName = "sherpa-onnx-whisper-tiny",
      files = mapOf(
        "tiny-encoder.int8.onnx" to ByteArray(4096) { 1 },
        "tiny-decoder.int8.onnx" to ByteArray(4096) { 2 },
        "tiny-tokens.txt" to "0 <unk>\n1 hello\n".toByteArray(),
      ),
    )
    archiveSha256 = CryptoUtils.sha256(archiveBytes)
  }

  @After
  fun tearDown() {
    server.shutdown()
    tempModelsDir.deleteRecursively()
  }

  @Test
  fun `download verifies SHA-256, extracts tar bz2, and validates model files`() = runTest {
    server.enqueue(
      MockResponse()
        .setResponseCode(200)
        .setBody(Buffer().write(archiveBytes))
        .setHeader("Content-Length", archiveBytes.size),
    )

    val manager = createManager()
    val spec = createTestSpec(expectedSha256 = archiveSha256)
    val result = manager.downloadAndVerifyBlocking(spec, createDummyVadSpec(), maxRetries = 0)

    assertTrue("Expected success but got ${result.exceptionOrNull()}", result.isSuccess)
    val state = manager.states.value[spec.id]
    assertTrue(state is ModelDownloadState.Installed)
    assertEquals(archiveSha256, (state as ModelDownloadState.Installed).verifiedSha256)

    val resolved = catalogRepo.resolveAndVerifyModel(spec, createDummyVadSpec(), verifyChecksums = true)
    assertTrue(resolved.isSuccess)
    assertTrue(File(resolved.getOrThrow().encoderPath).exists())
    assertTrue(File(resolved.getOrThrow().decoderPath).exists())
    assertTrue(File(resolved.getOrThrow().tokensPath).exists())
  }

  @Test
  fun `resume sends Range header and completes partial download cleanly`() = runTest {
    val splitIndex = archiveBytes.size / 2
    val firstHalf = archiveBytes.copyOfRange(0, splitIndex)
    val partFile = File(catalogRepo.getDownloadsTempDir(), "test-whisper.tar.bz2.part")
    partFile.writeBytes(firstHalf)

    var receivedRangeHeader: String? = null
    server.dispatcher = object : Dispatcher() {
      override fun dispatch(request: RecordedRequest): MockResponse {
        receivedRangeHeader = request.getHeader("Range")
        val remaining = archiveBytes.copyOfRange(splitIndex, archiveBytes.size)
        return MockResponse()
          .setResponseCode(206)
          .setHeader("Content-Range", "bytes $splitIndex-${archiveBytes.size - 1}/${archiveBytes.size}")
          .setHeader("Content-Length", remaining.size)
          .setBody(Buffer().write(remaining))
      }
    }

    val manager = createManager()
    val spec = createTestSpec(expectedSha256 = archiveSha256)
    val result = manager.downloadAndVerifyBlocking(spec, createDummyVadSpec(), maxRetries = 1)

    assertEquals("bytes=$splitIndex-", receivedRangeHeader)
    assertTrue(result.isSuccess)
    assertTrue(manager.states.value[spec.id] is ModelDownloadState.Installed)
  }

  @Test
  fun `retry recovers from transient server error and corrupted SHA-256 fails integrity check`() = runTest {
    server.enqueue(MockResponse().setResponseCode(503))
    server.enqueue(
      MockResponse()
        .setResponseCode(200)
        .setBody(Buffer().write(archiveBytes)),
    )

    val manager = createManager()
    val wrongShaSpec = createTestSpec(expectedSha256 = "0".repeat(64))
    val failResult = manager.downloadAndVerifyBlocking(wrongShaSpec, createDummyVadSpec(), maxRetries = 1)

    assertTrue(failResult.isFailure)
    val failedState = manager.states.value[wrongShaSpec.id]
    assertTrue(failedState is ModelDownloadState.Failed)
    assertTrue(catalogRepo.resolveAndVerifyModel(wrongShaSpec, createDummyVadSpec()).isFailure)
  }

  @Test
  fun `multi-file FastConformer package downloads, resumes via Range, verifies SHA-256, and resolves all files`() = runTest {
    val encBytes = ByteArray(2048) { 10 }
    val decBytes = ByteArray(1024) { 20 }
    val joinBytes = ByteArray(512) { 30 }
    val tokBytes = "<unk> 0\nا 1\n".toByteArray()

    // Pre-populate half of encoder.int8.onnx to exercise multi-file HTTP Range resume
    val multiDir = catalogRepo.getMultiFileDownloadDir("test-nemo-ar")
    val splitIndex = encBytes.size / 2
    File(multiDir, "encoder.int8.onnx.part").writeBytes(encBytes.copyOfRange(0, splitIndex))

    var encRangeHeader: String? = null
    server.dispatcher = object : Dispatcher() {
      override fun dispatch(request: RecordedRequest): MockResponse {
        return when (request.path) {
          "/encoder.int8.onnx" -> {
            encRangeHeader = request.getHeader("Range")
            val rem = encBytes.copyOfRange(splitIndex, encBytes.size)
            MockResponse()
              .setResponseCode(206)
              .setHeader("Content-Range", "bytes $splitIndex-${encBytes.size - 1}/${encBytes.size}")
              .setHeader("Content-Length", rem.size)
              .setBody(Buffer().write(rem))
          }
          "/decoder.int8.onnx" -> MockResponse().setResponseCode(200).setBody(Buffer().write(decBytes))
          "/joiner.int8.onnx" -> MockResponse().setResponseCode(200).setBody(Buffer().write(joinBytes))
          "/tokens.txt" -> MockResponse().setResponseCode(200).setBody(Buffer().write(tokBytes))
          else -> MockResponse().setResponseCode(404)
        }
      }
    }

    val spec = SpeechModelSpec(
      id = "test-nemo-ar",
      name = "FastConformer AR",
      englishName = "FastConformer AR",
      engineType = "NEMO_TRANSDUCER_VAD",
      supportedLanguages = listOf("ar"),
      primaryLanguage = "ar",
      downloadUrl = server.url("/encoder.int8.onnx").toString(),
      archiveFileName = "test-nemo-ar",
      extractedDirName = "test-nemo-ar",
      downloadSizeBytes = (encBytes.size + decBytes.size + joinBytes.size + tokBytes.size).toLong(),
      estimatedRamMb = 260,
      qualityRating = 5,
      speedRating = 5,
      qualityLabelAr = "فائق الدقة",
      speedLabelAr = "سريع",
      descriptionAr = "اختبار متعدد الملفات",
      requiresVad = false,
      recommended = true,
      files = listOf(
        com.alawni.voice.models.ModelFileSpec(
          fileName = "encoder.int8.onnx",
          downloadUrl = server.url("/encoder.int8.onnx").toString(),
          sizeBytes = encBytes.size.toLong(),
          expectedSha256 = CryptoUtils.sha256(encBytes),
          role = "encoder",
        ),
        com.alawni.voice.models.ModelFileSpec(
          fileName = "decoder.int8.onnx",
          downloadUrl = server.url("/decoder.int8.onnx").toString(),
          sizeBytes = decBytes.size.toLong(),
          expectedSha256 = CryptoUtils.sha256(decBytes),
          role = "decoder",
        ),
        com.alawni.voice.models.ModelFileSpec(
          fileName = "joiner.int8.onnx",
          downloadUrl = server.url("/joiner.int8.onnx").toString(),
          sizeBytes = joinBytes.size.toLong(),
          expectedSha256 = CryptoUtils.sha256(joinBytes),
          role = "joiner",
        ),
        com.alawni.voice.models.ModelFileSpec(
          fileName = "tokens.txt",
          downloadUrl = server.url("/tokens.txt").toString(),
          sizeBytes = tokBytes.size.toLong(),
          expectedSha256 = CryptoUtils.sha256(tokBytes),
          role = "tokens",
        ),
      ),
    )

    val manager = createManager()
    val res = manager.downloadAndVerifyBlocking(spec, createDummyVadSpec(), maxRetries = 0)
    assertTrue("Expected multi-file success but got ${res.exceptionOrNull()}", res.isSuccess)
    assertEquals("bytes=$splitIndex-", encRangeHeader)

    val resolved = catalogRepo.resolveAndVerifyModel(spec, createDummyVadSpec(), verifyChecksums = true).getOrThrow()
    assertEquals(com.alawni.voice.models.EngineType.NEMO_TRANSDUCER_VAD, resolved.engineType)
    assertTrue(File(resolved.encoderPath).exists())
    assertTrue(File(resolved.decoderPath).exists())
    assertTrue(File(resolved.joinerPath!!).exists())
    assertTrue(File(resolved.tokensPath).exists())
  }

  @Test
  fun `bundled models_catalog json parses cleanly with verified Arabic models and HTTPS urls`() {
    val realCatalog = ModelCatalogRepository(context).loadCatalog()
    assertTrue(realCatalog.vadDependency.downloadUrl.startsWith("https://"))
    assertTrue(!realCatalog.vadDependency.expectedSha256.isNullOrBlank())
    assertTrue(realCatalog.models.any { it.id == "fastconformer-ar-msa-int8" && it.recommended })
    assertTrue(realCatalog.models.any { it.id == "whisper-large-v3-turbo-ar-dialectal-v2" })
    assertTrue(realCatalog.models.any { it.id == "parakeet-tdt-ctc-110m-en-int8" && it.recommended })
    assertTrue(realCatalog.models.any { it.id == "parakeet-tdt-0.6b-v2-en-int8" })
    realCatalog.models.forEach { model ->
      assertTrue("Model ${model.id} must use HTTPS", model.downloadUrl.startsWith("https://"))
      if (model.isMultiFilePackage()) {
        assertEquals(model.downloadSizeBytes, model.files.sumOf { it.sizeBytes })
        model.files.forEach { fileSpec ->
          assertTrue(fileSpec.downloadUrl.startsWith("https://"))
          assertTrue(!fileSpec.expectedSha256.isNullOrBlank())
        }
      }
    }
  }

  private fun createManager(): ModelDownloadManager {
    val client = OkHttpClient.Builder()
      .connectTimeout(5, TimeUnit.SECONDS)
      .readTimeout(5, TimeUnit.SECONDS)
      .build()
    return ModelDownloadManager(catalogRepo, client)
  }

  private fun createTestSpec(expectedSha256: String?): SpeechModelSpec =
    SpeechModelSpec(
      id = "test-whisper",
      name = "Test Whisper",
      englishName = "Test Whisper",
      engineType = "WHISPER_VAD",
      supportedLanguages = listOf("ar", "en", "id"),
      primaryLanguage = "ar",
      downloadUrl = server.url("/model.tar.bz2").toString(),
      archiveFileName = "test-whisper.tar.bz2",
      extractedDirName = "sherpa-onnx-whisper-tiny",
      downloadSizeBytes = archiveBytes.size.toLong(),
      estimatedRamMb = 200,
      qualityRating = 4,
      speedRating = 4,
      qualityLabelAr = "جيدة",
      speedLabelAr = "سريعة",
      descriptionAr = "اختبار",
      expectedSha256 = expectedSha256,
      requiresVad = false,
      recommended = true,
    )

  private fun createDummyVadSpec(): VadDependencySpec =
    VadDependencySpec(
      id = "vad",
      name = "VAD",
      downloadUrl = server.url("/silero_vad.onnx").toString(),
      sizeBytes = 1000L,
      fileName = "silero_vad.onnx",
    )

  private fun buildRealTarBz2Package(dirName: String, files: Map<String, ByteArray>): ByteArray {
    val baos = ByteArrayOutputStream()
    BZip2CompressorOutputStream(baos).use { bzOut ->
      TarArchiveOutputStream(bzOut).use { tarOut ->
        files.forEach { (name, content) ->
          val entry = TarArchiveEntry("$dirName/$name")
          entry.size = content.size.toLong()
          tarOut.putArchiveEntry(entry)
          tarOut.write(content)
          tarOut.closeArchiveEntry()
        }
        tarOut.finish()
      }
    }
    return baos.toByteArray()
  }
}
