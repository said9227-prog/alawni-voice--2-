package com.alawni.voice.keyboard

import android.view.inputmethod.InputConnection
import com.alawni.voice.speech.TranscriptSnapshot

/**
 * Pure controller bridging [TranscriptSnapshot] updates from the offline speech engine to Android's
 * [InputConnection] without deleting existing text or duplicating committed segments.
 */
class ImeInputController {
  private var lastCommittedLength = 0
  private var lastComposingText = ""

  fun resetSession() {
    lastCommittedLength = 0
    lastComposingText = ""
  }

  /**
   * Synchronizes [snapshot] into [ic] at the current cursor position:
   * - Newly committed text since the last call is appended via [InputConnection.commitText].
   * - Active partial hypothesis is rendered as composing text via [InputConnection.setComposingText].
   */
  fun applyTranscriptSnapshot(ic: InputConnection?, snapshot: TranscriptSnapshot) {
    if (ic == null) return
    ic.beginBatchEdit()
    try {
      val committed = snapshot.committedText
      if (committed.length > lastCommittedLength) {
        val delta = committed.substring(lastCommittedLength).trimStart()
        lastCommittedLength = committed.length
        if (delta.isNotEmpty()) {
          // Replace any active composing region with the finalized delta + trailing space
          ic.commitText("$delta ", 1)
          lastComposingText = ""
        }
      }

      val partial = snapshot.partialText
      if (partial.isNotBlank()) {
        if (partial != lastComposingText) {
          ic.setComposingText(partial, 1)
          lastComposingText = partial
        }
      } else if (lastComposingText.isNotEmpty()) {
        ic.setComposingText("", 1)
        ic.finishComposingText()
        lastComposingText = ""
      }
    } finally {
      ic.endBatchEdit()
    }
  }

  fun insertText(ic: InputConnection?, text: String) {
    if (ic == null) return
    ic.beginBatchEdit()
    try {
      if (lastComposingText.isNotEmpty()) {
        ic.commitText(lastComposingText, 1)
        lastComposingText = ""
      }
      ic.commitText(text, 1)
    } finally {
      ic.endBatchEdit()
    }
  }

  fun handleBackspace(ic: InputConnection?) {
    if (ic == null) return
    ic.beginBatchEdit()
    try {
      if (lastComposingText.isNotEmpty()) {
        ic.setComposingText("", 1)
        ic.finishComposingText()
        lastComposingText = ""
      } else {
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
          ic.commitText("", 1)
        } else {
          ic.deleteSurroundingText(1, 0)
        }
      }
    } finally {
      ic.endBatchEdit()
    }
  }
}
