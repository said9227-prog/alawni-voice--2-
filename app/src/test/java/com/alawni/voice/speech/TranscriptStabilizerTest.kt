package com.alawni.voice.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class TranscriptStabilizerTest {

  @Test
  fun `partial updates do not duplicate committed Arabic words`() {
    val stabilizer = TranscriptStabilizer()

    val p1 = stabilizer.updatePartial("السلام عليكم")
    assertEquals("السلام عليكم", p1.fullText)

    val p2 = stabilizer.updatePartial("السلام عليكم كيف حالك")
    assertEquals("السلام عليكم كيف حالك", p2.fullText)

    val c1 = stabilizer.commitSegment("السلام عليكم كيف حالك")
    assertEquals("السلام عليكم كيف حالك", c1.committedText)
    assertEquals("", c1.partialText)

    // Overlapping sliding window partial must strip already-committed suffix
    val p3 = stabilizer.updatePartial("كيف حالك اليوم")
    assertEquals("اليوم", p3.partialText)
    assertEquals("السلام عليكم كيف حالك اليوم", p3.fullText)

    val c2 = stabilizer.commitSegment("كيف حالك اليوم")
    assertEquals("السلام عليكم كيف حالك اليوم", c2.committedText)
    assertEquals("السلام عليكم كيف حالك اليوم", c2.fullText)
  }

  @Test
  fun `English and Indonesian segments merge cleanly without overlap`() {
    val stabilizer = TranscriptStabilizer()
    stabilizer.commitSegment("Hello world")
    val snapEn = stabilizer.commitSegment("world how are you")
    assertEquals("Hello world how are you", snapEn.committedText)

    stabilizer.clear()
    stabilizer.commitSegment("Selamat pagi semua")
    val snapId = stabilizer.commitSegment("semua apa kabar")
    assertEquals("Selamat pagi semua apa kabar", snapId.committedText)
  }

  @Test
  fun `whisper tags and hallucinated silence phrases are stripped`() {
    val stabilizer = TranscriptStabilizer()
    val snapTag = stabilizer.commitSegment("<|ar|> [MUSIC] مرحباً بكم")
    assertEquals("مرحباً بكم", snapTag.committedText)

    val snapHallucination = stabilizer.commitSegment("Thank you.")
    assertEquals("مرحباً بكم", snapHallucination.committedText)
  }
}
