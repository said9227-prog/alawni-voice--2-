package com.alawni.voice.utils

import java.io.File
import java.io.InputStream
import java.security.MessageDigest

object CryptoUtils {

  fun sha256(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().buffered(64 * 1024).use { input ->
      updateDigest(digest, input)
    }
    return digest.digest().toHexString()
  }

  fun sha256(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256")
    return digest.digest(bytes).toHexString()
  }

  private fun updateDigest(digest: MessageDigest, input: InputStream) {
    val buffer = ByteArray(64 * 1024)
    while (true) {
      val read = input.read(buffer)
      if (read <= 0) break
      digest.update(buffer, 0, read)
    }
  }

  private fun ByteArray.toHexString(): String =
    joinToString(separator = "") { byte -> "%02x".format(byte) }
}
