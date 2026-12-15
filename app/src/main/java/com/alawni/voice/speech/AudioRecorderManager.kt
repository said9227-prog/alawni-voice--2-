package com.alawni.voice.speech

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlin.math.sqrt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

class AudioRecorderManager(
  private val audioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
  companion object {
    const val SAMPLE_RATE = 16_000
    const val FRAME_SAMPLES = 512
  }

  @SuppressLint("MissingPermission")
  suspend fun captureLoop(
    onAudioFrame: suspend (samples: FloatArray, rmsAmplitude: Float) -> Unit,
    onError: (Throwable) -> Unit,
  ) = withContext(audioDispatcher) {
    val minBufferBytes = AudioRecord.getMinBufferSize(
      SAMPLE_RATE,
      AudioFormat.CHANNEL_IN_MONO,
      AudioFormat.ENCODING_PCM_16BIT,
    )
    if (minBufferBytes <= 0) {
      onError(IllegalStateException("تعذر تهيئة معدل أخذ العينات 16kHz على هذا الجهاز"))
      return@withContext
    }

    val bufferBytes = maxOf(minBufferBytes * 2, FRAME_SAMPLES * 2 * 4)
    val recorder = createAudioRecord(bufferBytes)
    if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
      runCatching { recorder?.release() }
      onError(IllegalStateException("تعذر فتح الميكروفون. تأكد من عدم استخدامه بواسطة تطبيق آخر."))
      return@withContext
    }

    // Pre-allocate reused frame buffers to avoid GC pressure on mid-range hardware
    val shortBuf = ShortArray(FRAME_SAMPLES)
    val floatBuf = FloatArray(FRAME_SAMPLES)

    try {
      recorder.startRecording()
      if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
        onError(IllegalStateException("فشل بدء التسجيل الصوتي من الميكروفون"))
        return@withContext
      }

      while (currentCoroutineContext().isActive) {
        val read = recorder.read(shortBuf, 0, FRAME_SAMPLES)
        if (read > 0) {
          var sumSquares = 0.0
          for (i in 0 until read) {
            val normalized = shortBuf[i] / 32768.0f
            floatBuf[i] = normalized
            sumSquares += (normalized * normalized).toDouble()
          }
          val rms = sqrt(sumSquares / read).toFloat().coerceIn(0f, 1f)
          val normalizedLevel = (rms * 4.5f).coerceIn(0f, 1f)
          val frame = if (read == FRAME_SAMPLES) floatBuf else floatBuf.copyOf(read)
          onAudioFrame(frame, normalizedLevel)
        } else if (read < 0) {
          onError(IllegalStateException("انقطع بث الميكروفون (رمز الخطأ: $read)"))
          break
        }
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: SecurityException) {
      onError(IllegalStateException("تم رفض إذن الوصول إلى الميكروفون"))
    } catch (e: Exception) {
      onError(e)
    } finally {
      runCatching {
        if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
          recorder.stop()
        }
      }
      runCatching { recorder.release() }
    }
  }

  @SuppressLint("MissingPermission")
  private fun createAudioRecord(bufferBytes: Int): AudioRecord? {
    val primary = runCatching {
      AudioRecord(
        MediaRecorder.AudioSource.VOICE_RECOGNITION,
        SAMPLE_RATE,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
        bufferBytes,
      )
    }.getOrNull()

    if (primary != null && primary.state == AudioRecord.STATE_INITIALIZED) {
      return primary
    }
    runCatching { primary?.release() }

    return runCatching {
      AudioRecord(
        MediaRecorder.AudioSource.MIC,
        SAMPLE_RATE,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
        bufferBytes,
      )
    }.getOrNull()
  }
}
