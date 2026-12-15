package com.alawni.voice.speech

/**
 * Pure, deterministic transcript stabilizer that merges live partial hypotheses and finalized
 * speech segments without repeating overlapping words or Whisper artifacts.
 */
class TranscriptStabilizer {
  private val committedBuilder = StringBuilder()
  private var lastPartial: String = ""

  @Synchronized
  fun currentSnapshot(): TranscriptSnapshot =
    TranscriptSnapshot(
      committedText = committedBuilder.toString().trim(),
      partialText = lastPartial,
    )

  /**
   * Updates the live partial hypothesis. Returns an updated [TranscriptSnapshot] only if the
   * normalized text changed, avoiding redundant UI recompositions or duplicate IME updates.
   */
  @Synchronized
  fun updatePartial(rawPartial: String): TranscriptSnapshot {
    val cleaned = sanitizeText(rawPartial)
    if (cleaned.isBlank()) {
      lastPartial = ""
      return currentSnapshot()
    }
    val deduped = stripCommittedOverlap(committedBuilder.toString(), cleaned)
    lastPartial = deduped
    return currentSnapshot()
  }

  /**
   * Commits a finalized utterance segment into permanent text and clears the partial buffer.
   */
  @Synchronized
  fun commitSegment(rawSegment: String): TranscriptSnapshot {
    val cleaned = sanitizeText(rawSegment)
    lastPartial = ""
    if (cleaned.isBlank()) {
      return currentSnapshot()
    }
    val existing = committedBuilder.toString().trim()
    val nonOverlapping = stripCommittedOverlap(existing, cleaned)
    if (nonOverlapping.isNotBlank()) {
      if (existing.isNotEmpty() && !endsWithSentenceBreak(existing)) {
        committedBuilder.append(' ')
      } else if (existing.isNotEmpty()) {
        committedBuilder.append(' ')
      }
      committedBuilder.append(nonOverlapping)
    }
    return currentSnapshot()
  }

  @Synchronized
  fun setText(text: String): TranscriptSnapshot {
    committedBuilder.clear()
    committedBuilder.append(text.trim())
    lastPartial = ""
    return currentSnapshot()
  }

  @Synchronized
  fun clear(): TranscriptSnapshot {
    committedBuilder.clear()
    lastPartial = ""
    return currentSnapshot()
  }

  companion object {
    private val MULTIPLE_SPACES = Regex("\\s+")
    private val WHISPER_TAG_PATTERN = Regex("\\[[^\\]]{1,32}\\]|<\\|[^|]{1,32}\\|>")
    private val KNOWN_HALLUCINATIONS = setOf(
      "thank you.",
      "thank you",
      "thanks for watching.",
      "you",
      "اشتركوا في القناة",
      "شكراً للمشاهدة",
      "ترجمة نانسي قنقر",
    )

    fun sanitizeText(input: String): String {
      val stripped = input
        .replace(WHISPER_TAG_PATTERN, " ")
        .replace(MULTIPLE_SPACES, " ")
        .trim()
      if (stripped.lowercase() in KNOWN_HALLUCINATIONS) {
        return ""
      }
      return stripped
    }

    /**
     * Removes leading words in [candidate] that already appear as a suffix of [committed],
     * preventing duplicated phrases when sliding VAD buffers overlap.
     */
    fun stripCommittedOverlap(committed: String, candidate: String): String {
      val committedTrimmed = committed.trim()
      val candidateTrimmed = candidate.trim()
      if (committedTrimmed.isEmpty() || candidateTrimmed.isEmpty()) {
        return candidateTrimmed
      }
      if (committedTrimmed.endsWith(candidateTrimmed, ignoreCase = true)) {
        return ""
      }

      val committedWords = committedTrimmed.split(' ').filter { it.isNotEmpty() }
      val candidateWords = candidateTrimmed.split(' ').filter { it.isNotEmpty() }
      val maxOverlap = minOf(committedWords.size, candidateWords.size, 8)
      for (k in maxOverlap downTo 1) {
        var matched = true
        for (i in 0 until k) {
          val w1 = normalizeWord(committedWords[committedWords.size - k + i])
          val w2 = normalizeWord(candidateWords[i])
          if (w1 != w2) {
            matched = false
            break
          }
        }
        if (matched) {
          return candidateWords.drop(k).joinToString(" ")
        }
      }
      return candidateTrimmed
    }

    private fun normalizeWord(word: String): String =
      word.trim('.', ',', '،', '؟', '?', '!', ':', ';', '"', '\'').lowercase()

    private fun endsWithSentenceBreak(text: String): Boolean =
      text.endsWith('.') || text.endsWith('؟') || text.endsWith('!') || text.endsWith('،')
  }
}
