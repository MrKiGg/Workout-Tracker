package com.alveteg.simon.workouts

import com.alveteg.simon.workouts.ui.eva.SevenSegment
import com.alveteg.simon.workouts.ui.eva.segmentsForChar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SevenSegmentTest {

  @Test
  fun everyDigitLightsTheClassicSegments() {
    val expected = mapOf(
      '0' to setOf(
        SevenSegment.A, SevenSegment.B, SevenSegment.C,
        SevenSegment.D, SevenSegment.E, SevenSegment.F
      ),
      '1' to setOf(SevenSegment.B, SevenSegment.C),
      '2' to setOf(
        SevenSegment.A, SevenSegment.B, SevenSegment.G,
        SevenSegment.E, SevenSegment.D
      ),
      '3' to setOf(
        SevenSegment.A, SevenSegment.B, SevenSegment.G,
        SevenSegment.C, SevenSegment.D
      ),
      '4' to setOf(
        SevenSegment.F, SevenSegment.G, SevenSegment.B, SevenSegment.C
      ),
      '5' to setOf(
        SevenSegment.A, SevenSegment.F, SevenSegment.G,
        SevenSegment.C, SevenSegment.D
      ),
      '6' to setOf(
        SevenSegment.A, SevenSegment.F, SevenSegment.G,
        SevenSegment.E, SevenSegment.C, SevenSegment.D
      ),
      '7' to setOf(SevenSegment.A, SevenSegment.B, SevenSegment.C),
      '8' to SevenSegment.entries.toSet(),
      '9' to setOf(
        SevenSegment.A, SevenSegment.B, SevenSegment.C,
        SevenSegment.D, SevenSegment.F, SevenSegment.G
      )
    )
    expected.forEach { (digit, segments) ->
      assertEquals("digit $digit", segments, segmentsForChar(digit))
    }
  }

  @Test
  fun referenceTimeDigits() {
    // 5:40:00 from the EVA-UI reference screenshot.
    assertEquals(5, segmentsForChar('5').size)
    assertEquals(4, segmentsForChar('4').size)
    assertEquals(6, segmentsForChar('0').size)
  }

  @Test
  fun minusLightsOnlyTheMiddleBar() {
    assertEquals(setOf(SevenSegment.G), segmentsForChar('-'))
  }

  @Test
  fun unknownCharactersRenderBlank() {
    assertTrue(segmentsForChar(' ').isEmpty())
    assertTrue(segmentsForChar('X').isEmpty())
    assertTrue(segmentsForChar(':').isEmpty())
  }
}
