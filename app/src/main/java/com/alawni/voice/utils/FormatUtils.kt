package com.alawni.voice.utils

import java.util.Locale

object FormatUtils {

  fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
      gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
      mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
      else -> String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
    }
  }

  fun formatEta(seconds: Long?): String {
    if (seconds == null || seconds < 0L) return "جاري التقدير..."
    val mins = seconds / 60
    val secs = seconds % 60
    return when {
      mins >= 60 -> {
        val hours = mins / 60
        val remMins = mins % 60
        "${hours} س ${remMins} د"
      }
      mins > 0 -> "${mins} د ${secs} ث"
      else -> "${secs} ث"
    }
  }

  fun formatDuration(durationMs: Long): String {
    val totalSecs = (durationMs / 1000L).coerceAtLeast(0L)
    val mins = totalSecs / 60
    val secs = totalSecs % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
  }
}
