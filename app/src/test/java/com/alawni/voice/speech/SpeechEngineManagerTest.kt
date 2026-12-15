package com.alawni.voice.speech

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.alawni.voice.models.EngineType
import com.alawni.voice.models.InstalledModelManifest
import com.alawni.voice.models.ModelCatalogRepository
import com.alawni.voice.models.ResolvedModelFiles
import com.alawni.voice.models.SupportedLanguage
import com.alawni.voice.utils.CryptoUtils
import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SpeechEngineManagerTest {

  private lateinit var context: Context
  private lateinit var modelsDir: File
  private lateinit var catalogRepo: ModelCatalogRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    modelsDir = File(context.cacheDir, "engine_test_${System.nanoTime()}").apply { mkdirs() }
    catalogRepo = ModelCatalogRepository(context, modelsDir)
    installFakeVerifiedModel("fastconformer-ar-msa-int8")
    installFakeVerifiedModel("zipformer-streaming-en-2023")
  }

  @After
  fun tearDown() {
    modelsDir.deleteRecursively()
  }

  @Test
  fun `loading unverified model fails and verified FastConformer Arabic model loads offline`() = runTest {
    val backend = FakeSpeechBackend()
    val manager = SpeechEngineManager(catalogRepo, backend)

    val missing = manager.loadModel("whisper-small-multilingual", SupportedLanguage.ARABIC)
    assertTrue(missing.isFailure)
    assertEquals(EngineLoadState.ERROR, manager.engineLoadState.value)

    val loaded = manager.loadModel("fastconformer-ar-msa-int8", SupportedLanguage.ARABIC)
    assertTrue(loaded.isSuccess)
    assertEquals(EngineLoadState.READY, manager.engineLoadState.value)
    assertTrue(backend.isLoaded)
    assertEquals("ar", backend.activeLanguageCode)
    assertEquals(EngineType.NEMO_TRANSDUCER_VAD, backend.engineType)
  }

  @Test
  fun `live partial and final chunks update transcript without duplicates and handle language switch`() = runTest {
    val backend = FakeSpeechBackend(
      responses = ArrayDeque(
        listOf(
          "${SherpaRecognizerBackend.PARTIAL_PREFIX}السلام",
          "${SherpaRecognizerBackend.PARTIAL_PREFIX}السلام عليكم",
          "${SherpaRecognizerBackend.FINAL_PREFIX}السلام عليكم كيف حالك",
          "${SherpaRecognizerBackend.PARTIAL_PREFIX}كيف حالك اليوم",
        )
      ),
      flushResponse = "اليوم",
    )
    val manager = SpeechEngineManager(catalogRepo, backend)
    assertTrue(manager.loadModel("fastconformer-ar-msa-int8", SupportedLanguage.ARABIC).isSuccess)

    val frame = FloatArray(512) { 0.05f }
    manager.processPcmFrame(frame)
    assertEquals("السلام", manager.transcript.value.fullText)

    manager.processPcmFrame(frame)
    assertEquals("السلام عليكم", manager.transcript.value.fullText)

    manager.processPcmFrame(frame)
    assertEquals("السلام عليكم كيف حالك", manager.transcript.value.committedText)

    manager.processPcmFrame(frame)
    assertEquals("اليوم", manager.transcript.value.partialText)
    assertEquals("السلام عليكم كيف حالك اليوم", manager.transcript.value.fullText)

    val pausedSnap = manager.pauseListening()
    assertEquals("السلام عليكم كيف حالك اليوم", pausedSnap.committedText)
    assertEquals("", pausedSnap.partialText)

    // Switch to English streaming Zipformer -> must release previous model first
    val switchRes = manager.loadModel("zipformer-streaming-en-2023", SupportedLanguage.ENGLISH)
    assertTrue(switchRes.isSuccess)
    assertEquals(1, backend.releaseCount)
    assertEquals("en", backend.activeLanguageCode)

    val stopResult = manager.stopListening()
    assertNotNull(stopResult)
    assertEquals("السلام عليكم كيف حالك اليوم", stopResult?.text)
  }

  @Test
  fun `unsupported language for selected model is rejected safely`() = runTest {
    val backend = FakeSpeechBackend()
    val manager = SpeechEngineManager(catalogRepo, backend)

    val res = manager.loadModel("zipformer-streaming-en-2023", SupportedLanguage.ARABIC)
    assertTrue(res.isFailure)
    assertFalse(backend.isLoaded)
  }

  @Test
  fun `parakeet 110m English NEMO_CTC_VAD model resolves and loads offline`() = runTest {
    installFakeVerifiedModel("parakeet-tdt-ctc-110m-en-int8")
    val backend = FakeSpeechBackend()
    val manager = SpeechEngineManager(catalogRepo, backend)

    val loaded = manager.loadModel("parakeet-tdt-ctc-110m-en-int8", SupportedLanguage.ENGLISH)
    assertTrue(loaded.isSuccess)
    assertEquals(EngineType.NEMO_CTC_VAD, backend.engineType)
    assertEquals("en", backend.activeLanguageCode)
  }

  private fun installFakeVerifiedModel(modelId: String) {
    val spec = catalogRepo.getModelById(modelId)!!
    val installDir = catalogRepo.getModelInstallDir(modelId).apply { mkdirs() }
    val root = File(installDir, spec.extractedDirName).apply { mkdirs() }
    val tok = File(root, "tokens.txt").apply { writeText("0 <blank>\n1 a\n") }
    val engineType = spec.resolvedEngineType()
    val files = mutableListOf(tok)
    if (engineType == EngineType.NEMO_CTC_VAD || engineType == EngineType.OMNILINGUAL_CTC_VAD) {
      files += File(root, "model.int8.onnx").apply { writeBytes(ByteArray(128) { 5 }) }
    } else {
      files += File(root, "encoder.int8.onnx").apply { writeBytes(ByteArray(128) { 1 }) }
      files += File(root, "decoder.int8.onnx").apply { writeBytes(ByteArray(128) { 2 }) }
      if (engineType == EngineType.ZIPFORMER_ONLINE || engineType == EngineType.NEMO_TRANSDUCER_VAD) {
        files += File(root, "joiner.int8.onnx").apply { writeBytes(ByteArray(128) { 3 }) }
      }
    }
    if (spec.requiresVad) {
      val vad = catalogRepo.getVadFile(catalogRepo.loadCatalog().vadDependency)
      vad.parentFile?.mkdirs()
      vad.writeBytes(ByteArray(150_000) { 4 })
    }
    val checksums = files.associate {
      it.relativeTo(installDir).path.replace('\\', '/') to CryptoUtils.sha256(it)
    }
    val sizes = files.associate {
      it.relativeTo(installDir).path.replace('\\', '/') to it.length()
    }
    catalogRepo.saveManifest(
      InstalledModelManifest(
        modelId = modelId,
        archiveSha256 = "abc",
        fileChecksums = checksums,
        fileSizes = sizes,
        installedAtMillis = 1234L,
      )
    )
  }

  private class FakeSpeechBackend(
    private val responses: ArrayDeque<String> = ArrayDeque(),
    private val flushResponse: String? = null,
  ) : RecognizerBackend {
    override var isLoaded: Boolean = false
    override var activeModelId: String? = null
    override var activeLanguageCode: String? = null
    override var engineType: EngineType? = null
    var releaseCount = 0

    override fun load(files: ResolvedModelFiles, language: SupportedLanguage, numThreads: Int) {
      if (isLoaded) release()
      activeModelId = files.modelId
      activeLanguageCode = language.code
      engineType = files.engineType
      isLoaded = true
    }

    override fun feedPcmChunk(samples: FloatArray, sampleRate: Int): String? =
      if (responses.isNotEmpty()) responses.removeFirst() else null

    override fun flushFinal(): String? = flushResponse

    override fun resetSession() = Unit

    override fun release() {
      if (isLoaded) releaseCount++
      isLoaded = false
      activeModelId = null
      activeLanguageCode = null
      engineType = null
    }
  }
}
