package com.alveteg.simon.workouts.ui.eva

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Design tokens for the Eva design system.
 *
 * Only the [OriginalEvaColors] variant is implemented for now; the
 * [EvaColorScheme] shape leaves room for Modern/Mono variants later.
 */
@Immutable
data class EvaColorScheme(
  val background: Color,
  val panel: Color,
  val panelAlt: Color,
  val line: Color,
  val primary: Color,
  val primaryBright: Color,
  val alert: Color,
  val ok: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textDisabled: Color,
  /** Text/icons drawn on top of [primary] or [primaryBright]. */
  val onPrimary: Color = Color(0xFF1A0E00),
  /** Text/icons drawn on top of [alert]. */
  val onAlert: Color = Color(0xFFFFFFFF),
  /** Text/icons drawn on top of [ok]. */
  val onOk: Color = Color(0xFF001A0A),
  /**
   * Countdown digits/header, sampled from Jefe's EVA-UI reference
   * screenshot (dominant pixel of the clock): #F8EF18.
   */
  val timerYellow: Color = Color(0xFFF8EF18),
  /** Unlit seven-segment bars of the countdown, barely visible. */
  val timerGhost: Color = Color(0xFF1C1607)
)

/** Original theme: black / orange / red / green terminal palette. */
val OriginalEvaColors = EvaColorScheme(
  background = Color(0xFF050505),
  panel = Color(0xFF0D0D0B),
  panelAlt = Color(0xFF161511),
  line = Color(0xFF3A3524),
  primary = Color(0xFFFF7A00),
  primaryBright = Color(0xFFFFB000),
  alert = Color(0xFFE60012),
  ok = Color(0xFF00C853),
  textPrimary = Color(0xFFF5EFE0),
  textSecondary = Color(0xFFA79F8D),
  textDisabled = Color(0xFF5C574C),
  timerYellow = Color(0xFFF8EF18),
  timerGhost = Color(0xFF1C1607)
)
