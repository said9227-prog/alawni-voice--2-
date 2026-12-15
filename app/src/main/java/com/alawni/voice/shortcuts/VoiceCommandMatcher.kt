package com.alawni.voice.shortcuts

import com.alawni.voice.database.VoiceShortcutEntity
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

data class CommandMatchResult(
  val shortcut: VoiceShortcutEntity,
  val score: Double,
  val matchedTranscript: String,
  val isCloseCommand: Boolean = false,
)

/**
 * Fast, deterministic offline command matcher supporting:
 * - Multiple phrases separated by commas/semicolons/pipes (e.g. "camera, cam, ca")
 * - App launching prefixes ("open WhatsApp", "افتح الواتس")
 * - App closing prefixes ("close WhatsApp", "اغلق الواتس", "exit WhatsApp")
 */
object VoiceCommandMatcher {

  private val PUNCTUATION_REGEX = Regex("[\\p{Punct}،؟؛ـ]+")
  private val MULTI_SPACE_REGEX = Regex("\\s+")

  private val OPEN_COMMAND_PREFIXES = listOf(
    "please open ",
    "please launch ",
    "please start ",
    "hey open ",
    "open ",
    "launch ",
    "start ",
    "run ",
    "go to ",
    "افتح ",
    "شغل ",
    "شغّل ",
  )

  private val CLOSE_COMMAND_PREFIXES = listOf(
    "please close ",
    "please exit ",
    "please stop ",
    "close ",
    "exit ",
    "stop ",
    "shut down ",
    "اغلق ",
    "أغلق ",
    "قفل ",
    "سكر ",
    "إيقاف ",
  )

  fun match(spokenText: String, shortcuts: List<VoiceShortcutEntity>): CommandMatchResult? {
    if (spokenText.isBlank() || shortcuts.isEmpty()) return null

    val spokenClean = normalize(spokenText)
    if (spokenClean.isBlank()) return null

    val isClose = isCloseCommandText(spokenClean)
    val spokenStripped = stripCommandPrefix(spokenClean, if (isClose) CLOSE_COMMAND_PREFIXES else OPEN_COMMAND_PREFIXES)
    val spokenCollapsed = spokenStripped.replace(" ", "")

    var bestMatch: CommandMatchResult? = null

    for (shortcut in shortcuts) {
      // Support multiple comma/semicolon/pipe separated phrases in database (e.g. "camera, cam, ca")
      val rawPhrases = shortcut.phrase.split(Regex("[,;|،]+"))
      for (rawPhrase in rawPhrases) {
        val targetClean = normalize(rawPhrase)
        if (targetClean.isBlank()) continue
        val targetStripped = stripCommandPrefix(targetClean, OPEN_COMMAND_PREFIXES)
        val targetCollapsed = targetStripped.replace(" ", "")

        val score = when {
          spokenClean == targetClean -> 1.0
          spokenStripped == targetStripped && spokenStripped.isNotEmpty() -> 0.98
          spokenCollapsed == targetCollapsed && spokenCollapsed.isNotEmpty() -> 0.96
          spokenClean.endsWith(" $targetClean") || spokenClean.startsWith("$targetClean ") -> 0.93
          targetStripped.length >= 2 &&
            (spokenStripped == targetStripped ||
              spokenStripped.split(" ").contains(targetStripped) ||
              spokenCollapsed.contains(targetCollapsed)) -> 0.90
          spokenStripped.length >= 3 && targetStripped.length >= 3 -> {
            val simWords = similarity(spokenStripped, targetStripped)
            val simCollapsed = similarity(spokenCollapsed, targetCollapsed)
            val maxSim = max(simWords, simCollapsed)
            if (maxSim >= 0.78) min(0.89, maxSim * 0.94) else 0.0
          }
          else -> 0.0
        }

        if (score >= 0.75 && (bestMatch == null || score > bestMatch.score)) {
          bestMatch = CommandMatchResult(
            shortcut = shortcut,
            score = score,
            matchedTranscript = spokenText.trim(),
            isCloseCommand = isClose,
          )
        }
      }
    }

    return bestMatch
  }

  private fun isCloseCommandText(normalized: String): Boolean {
    return CLOSE_COMMAND_PREFIXES.any { normalized.startsWith(it) } ||
      normalized.startsWith("اغلق ") ||
      normalized.startsWith("أغلق ")
  }

  internal fun normalize(raw: String): String {
    val noPunct = PUNCTUATION_REGEX.replace(raw.lowercase(Locale.ROOT), " ")
    return MULTI_SPACE_REGEX.replace(noPunct, " ").trim()
  }

  internal fun stripCommandPrefix(normalized: String, prefixes: List<String>): String {
    var current = normalized
    var changed = true
    while (changed) {
      changed = false
      for (prefix in prefixes) {
        if (current.startsWith(prefix)) {
          current = current.removePrefix(prefix).trimStart()
          changed = true
          break
        }
      }
    }
    // Also check open prefixes if running close check
    if (current == normalized) {
      for (prefix in OPEN_COMMAND_PREFIXES) {
        if (current.startsWith(prefix)) {
          current = current.removePrefix(prefix).trimStart()
          break
        }
      }
    }
    return current
  }

  internal fun similarity(a: String, b: String): Double {
    if (a == b) return 1.0
    val maxLen = max(a.length, b.length)
    if (maxLen == 0) return 1.0
    val dist = levenshtein(a, b)
    return (1.0 - dist.toDouble() / maxLen.toDouble()).coerceIn(0.0, 1.0)
  }

  private fun levenshtein(a: String, b: String): Int {
    val dp = IntArray(b.length + 1) { it }
    for (i in 1..a.length) {
      var prev = dp[0]
      dp[0] = i
      for (j in 1..b.length) {
        val temp = dp[j]
        val cost = if (a[i - 1] == b[j - 1]) 0 else 1
        dp[j] = min(min(dp[j] + 1, dp[j - 1] + 1), prev + cost)
        prev = temp
      }
    }
    return dp[b.length]
  }
}
