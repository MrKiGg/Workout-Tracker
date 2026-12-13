package com.alveteg.simon.workouts.ui.eva

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.alveteg.simon.workouts.R

/**
 * Bundled fonts (SIL OFL 1.1, see docs/licenses/):
 * Archivo + Archivo Black for titles/labels, JetBrains Mono for data.
 * Bundling (instead of downloadable Google Fonts) keeps rendering
 * identical on device and in Roborazzi screenshot tests.
 */
val EvaArchivo = FontFamily(
  Font(R.font.archivo_regular, FontWeight.Normal),
  Font(R.font.archivo_semibold, FontWeight.SemiBold),
  Font(R.font.archivo_bold, FontWeight.Bold)
)

val EvaArchivoBlack = FontFamily(
  Font(R.font.archivo_black, FontWeight.Normal)
)

val EvaJetBrainsMono = FontFamily(
  Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
  Font(R.font.jetbrains_mono_bold, FontWeight.Bold)
)

@Immutable
data class EvaTypography(
  /** Big display titles (Archivo Black). */
  val display: TextStyle,
  /** Screen / panel headlines. */
  val headline: TextStyle,
  /** Component titles. */
  val title: TextStyle,
  /** Uppercase technical labels with wide tracking. */
  val label: TextStyle,
  /** Small uppercase captions / codes. */
  val caption: TextStyle,
  val body: TextStyle,
  val bodySmall: TextStyle,
  /** Large mono data (timer, headline numbers). */
  val dataLarge: TextStyle,
  /** Mono data values (weight, reps, table cells). */
  val data: TextStyle,
  val dataSmall: TextStyle
)

val DefaultEvaTypography = EvaTypography(
  display = TextStyle(
    fontFamily = EvaArchivoBlack,
    fontWeight = FontWeight.Normal,
    fontSize = 36.sp,
    lineHeight = 40.sp,
    letterSpacing = 0.5.sp
  ),
  headline = TextStyle(
    fontFamily = EvaArchivo,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 28.sp,
    letterSpacing = 1.sp
  ),
  title = TextStyle(
    fontFamily = EvaArchivo,
    fontWeight = FontWeight.SemiBold,
    fontSize = 17.sp,
    lineHeight = 21.sp,
    letterSpacing = 0.5.sp
  ),
  label = TextStyle(
    fontFamily = EvaArchivo,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    lineHeight = 15.sp,
    letterSpacing = 2.sp
  ),
  caption = TextStyle(
    fontFamily = EvaArchivo,
    fontWeight = FontWeight.SemiBold,
    fontSize = 10.sp,
    lineHeight = 13.sp,
    letterSpacing = 1.5.sp
  ),
  body = TextStyle(
    fontFamily = EvaArchivo,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 20.sp
  ),
  bodySmall = TextStyle(
    fontFamily = EvaArchivo,
    fontWeight = FontWeight.Normal,
    fontSize = 13.sp,
    lineHeight = 17.sp
  ),
  dataLarge = TextStyle(
    fontFamily = EvaJetBrainsMono,
    fontWeight = FontWeight.Bold,
    fontSize = 44.sp,
    lineHeight = 48.sp
  ),
  data = TextStyle(
    fontFamily = EvaJetBrainsMono,
    fontWeight = FontWeight.Normal,
    fontSize = 15.sp,
    lineHeight = 19.sp
  ),
  dataSmall = TextStyle(
    fontFamily = EvaJetBrainsMono,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 15.sp
  )
)
