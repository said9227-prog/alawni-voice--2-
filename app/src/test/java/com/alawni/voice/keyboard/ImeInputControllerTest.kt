package com.alawni.voice.keyboard

import android.content.Context
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.test.core.app.ApplicationProvider
import com.alawni.voice.speech.TranscriptSnapshot
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ImeInputControllerTest {

  @Test
  fun `IME inserts live composing and committed text at cursor without deleting prior text`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val editText = EditText(context)
    editText.setText("رسالة: ")
    editText.setSelection(editText.text.length)

    val ic = editText.onCreateInputConnection(EditorInfo())
    val controller = ImeInputController()

    // Partial composing update
    controller.applyTranscriptSnapshot(ic, TranscriptSnapshot(committedText = "", partialText = "السلام"))
    assertEquals("رسالة: السلام", editText.text.toString())

    // Updated partial replaces only composing region, keeping prefix untouched
    controller.applyTranscriptSnapshot(ic, TranscriptSnapshot(committedText = "", partialText = "السلام عليكم"))
    assertEquals("رسالة: السلام عليكم", editText.text.toString())

    // Final commit finalizes segment cleanly
    controller.applyTranscriptSnapshot(
      ic,
      TranscriptSnapshot(committedText = "السلام عليكم", partialText = ""),
    )
    assertEquals("رسالة: السلام عليكم ", editText.text.toString())

    // Punctuation & backspace work as expected
    controller.insertText(ic, "؟")
    assertEquals("رسالة: السلام عليكم ؟", editText.text.toString())
    controller.handleBackspace(ic)
    assertEquals("رسالة: السلام عليكم ", editText.text.toString())
  }
}
