package com.alveteg.simon.workouts.ui.eva

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.min

/** One bar of a seven-segment digit, named clockwise from the top. */
enum class SevenSegment { A, B, C, D, E, F, G }

/**
 * Which segments light up for [char]. Digits use the classic seven-segment
 * map, '-' lights the middle bar and anything else renders blank (the
 * ghost segments still show), so unexpected input never crashes the timer.
 */
fun segmentsForChar(char: Char): Set<SevenSegment> = when (char) {
  '0' -> setOf(
    SevenSegment.A, SevenSegment.B, SevenSegment.C,
    SevenSegment.D, SevenSegment.E, SevenSegment.F
  )
  '1' -> setOf(SevenSegment.B, SevenSegment.C)
  '2' -> setOf(
    SevenSegment.A, SevenSegment.B, SevenSegment.G,
    SevenSegment.E, SevenSegment.D
  )
  '3' -> setOf(
    SevenSegment.A, SevenSegment.B, SevenSegment.G,
    SevenSegment.C, SevenSegment.D
  )
  '4' -> setOf(
    SevenSegment.F, SevenSegment.G, SevenSegment.B, SevenSegment.C
  )
  '5' -> setOf(
    SevenSegment.A, SevenSegment.F, SevenSegment.G,
    SevenSegment.C, SevenSegment.D
  )
  '6' -> setOf(
    SevenSegment.A, SevenSegment.F, SevenSegment.G,
    SevenSegment.E, SevenSegment.C, SevenSegment.D
  )
  '7' -> setOf(SevenSegment.A, SevenSegment.B, SevenSegment.C)
  '8' -> SevenSegment.entries.toSet()
  '9' -> setOf(
    SevenSegment.A, SevenSegment.B, SevenSegment.C,
    SevenSegment.D, SevenSegment.F, SevenSegment.G
  )
  '-' -> setOf(SevenSegment.G)
  else -> emptySet()
}

// Digit geometry in a 58x100 unit box, scaled to the available width.
// Thick bars with angled ends, matching the EVA-UI reference display.
private const val DIGIT_WIDTH = 58f
private const val DIGIT_HEIGHT = 100f
private const val COLON_WIDTH = 30f
private const val CHAR_SPACING = 13f

/** Slight forward lean of the reference digits, as x offset per unit of y. */
private const val SLANT = 0.07f

private fun segmentPolygon(segment: SevenSegment): List<Offset> = when (segment) {
  SevenSegment.A -> listOf(
    Offset(6f, 0f), Offset(52f, 0f), Offset(58f, 8f),
    Offset(50f, 16f), Offset(8f, 16f), Offset(0f, 8f)
  )
  SevenSegment.B -> listOf(
    Offset(42f, 10f), Offset(50f, 2f), Offset(58f, 10f),
    Offset(58f, 40f), Offset(50f, 48f), Offset(42f, 40f)
  )
  SevenSegment.C -> listOf(
    Offset(42f, 60f), Offset(50f, 52f), Offset(58f, 60f),
    Offset(58f, 90f), Offset(50f, 98f), Offset(42f, 90f)
  )
  SevenSegment.D -> listOf(
    Offset(6f, 84f), Offset(52f, 84f), Offset(58f, 92f),
    Offset(50f, 100f), Offset(8f, 100f), Offset(0f, 92f)
  )
  SevenSegment.E -> listOf(
    Offset(0f, 60f), Offset(8f, 52f), Offset(16f, 60f),
    Offset(16f, 90f), Offset(8f, 98f), Offset(0f, 90f)
  )
  SevenSegment.F -> listOf(
    Offset(0f, 10f), Offset(8f, 2f), Offset(16f, 10f),
    Offset(16f, 40f), Offset(8f, 48f), Offset(0f, 40f)
  )
  SevenSegment.G -> listOf(
    Offset(6f, 42f), Offset(52f, 42f), Offset(58f, 50f),
    Offset(50f, 58f), Offset(8f, 58f), Offset(0f, 50f)
  )
}

private fun charWidth(char: Char): Float =
  if (char == ':' || char == '.') COLON_WIDTH else DIGIT_WIDTH

/**
 * Seven-segment readout for a preformatted time such as "1:30" or
 * "5:40:00". Digits are drawn with Canvas paths (no extra font), unlit
 * segments show as faint ghosts, and the whole readout scales to the
 * available width so long times never overflow. [contentDescription]
 * keeps the time readable by screen readers.
 */
@Composable
fun EvaSevenSegmentText(
  text: String,
  color: Color,
  ghostColor: Color,
  contentDescription: String,
  modifier: Modifier = Modifier
) {
  BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
    val availableWidth = if (maxWidth.value.isFinite()) maxWidth else 320.dp
    val unitsWide = text.sumOf { charWidth(it).toDouble() }.toFloat() +
      CHAR_SPACING * (text.length - 1).coerceAtLeast(0) +
      SLANT * DIGIT_HEIGHT
    val heightDp = min(96f, availableWidth.value * DIGIT_HEIGHT / unitsWide)
    val widthDp = heightDp * unitsWide / DIGIT_HEIGHT

    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center
    ) {
      Canvas(
        modifier = Modifier
          .width(widthDp.dp)
          .height(heightDp.dp)
          .semantics { this.contentDescription = contentDescription }
      ) {
        val scale = size.height / DIGIT_HEIGHT
        var cursorX = 0f

        fun point(x: Float, y: Float): Offset = Offset(
          x = (cursorX + x + (DIGIT_HEIGHT - y) * SLANT) * scale,
          y = y * scale
        )

        fun drawPolygon(points: List<Offset>, fill: Color) {
          val path = Path()
          points.forEachIndexed { index, offset ->
            val p = point(offset.x, offset.y)
            if (index == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
          }
          path.close()
          drawPath(path, fill)
        }

        fun drawDot(centerY: Float, fill: Color) {
          val half = 7f
          val centerX = COLON_WIDTH / 2f
          drawPolygon(
            listOf(
              Offset(centerX - half, centerY - half),
              Offset(centerX + half, centerY - half),
              Offset(centerX + half, centerY + half),
              Offset(centerX - half, centerY + half)
            ),
            fill
          )
        }

        text.forEach { char ->
          when (char) {
            ':' -> {
              drawDot(32f, ghostColor)
              drawDot(68f, ghostColor)
              drawDot(32f, color)
              drawDot(68f, color)
            }
            '.' -> {
              drawDot(92f, ghostColor)
              drawDot(92f, color)
            }
            else -> {
              val lit = segmentsForChar(char)
              SevenSegment.entries.forEach { segment ->
                drawPolygon(segmentPolygon(segment), ghostColor)
              }
              lit.forEach { segment ->
                drawPolygon(segmentPolygon(segment), color)
              }
            }
          }
          cursorX += charWidth(char) + CHAR_SPACING
        }
      }
    }
  }
}
