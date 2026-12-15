package com.alawni.voice.downloader

import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream

object TarBz2Extractor {

  /**
   * Safely extracts a .tar.bz2 archive into [destinationDir], preventing Zip-Slip path traversal
   * and reporting extracted byte count.
   */
  fun extract(
    archiveFile: File,
    destinationDir: File,
    onEntryExtracted: ((String) -> Unit)? = null,
  ) {
    if (!archiveFile.exists() || archiveFile.length() == 0L) {
      throw IllegalStateException("ملف الحزمة المضغوط غير موجود أو فارغ")
    }
    if (!destinationDir.exists()) {
      destinationDir.mkdirs()
    }
    val canonicalDest = destinationDir.canonicalFile

    FileInputStream(archiveFile).use { fis ->
      BufferedInputStream(fis, 64 * 1024).use { bis ->
        BZip2CompressorInputStream(bis, true).use { bzIn ->
          TarArchiveInputStream(bzIn).use { tarIn ->
            var entry = tarIn.nextEntry
            val buffer = ByteArray(32 * 1024)
            while (entry != null) {
              val entryName = entry.name.trimStart('/')
              val outFile = File(canonicalDest, entryName)
              val canonicalOut = outFile.canonicalFile
              if (!canonicalOut.path.startsWith(canonicalDest.path + File.separator) &&
                canonicalOut.path != canonicalDest.path
              ) {
                throw SecurityException("مسار غير آمن داخل الأرشيف: ${entry.name}")
              }

              if (entry.isDirectory) {
                canonicalOut.mkdirs()
              } else {
                canonicalOut.parentFile?.mkdirs()
                canonicalOut.outputStream().use { out ->
                  while (true) {
                    val read = tarIn.read(buffer)
                    if (read <= 0) break
                    out.write(buffer, 0, read)
                  }
                }
                onEntryExtracted?.invoke(entryName)
              }
              entry = tarIn.nextEntry
            }
          }
        }
      }
    }
  }
}
