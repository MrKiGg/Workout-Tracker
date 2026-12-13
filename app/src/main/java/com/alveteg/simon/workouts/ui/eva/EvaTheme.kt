package com.alveteg.simon.workouts.ui.eva

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import android.app.Activity
import androidx.compose.ui.unit.dp

val LocalEvaColors = staticCompositionLocalOf { OriginalEvaColors }
val LocalEvaTypography = staticCompositionLocalOf { DefaultEvaTypography }

/** Accessors mirroring MaterialTheme: `EvaTheme.colors.primary`. */
object EvaTheme {
  val colors: EvaColorScheme
    @Composable
    @ReadOnlyComposable
    get() = LocalEvaColors.current

  val typography: EvaTypography
    @Composable
    @ReadOnlyComposable
    get() = LocalEvaTypography.current
}

/**
 * Eva design-system theme. Provides [EvaColorScheme]/[EvaTypography] via
 * CompositionLocal and wraps Material3 with a derived dark color scheme,
 * square shapes and matching typography so existing Material components
 * inherit the Eva look during the migration.
 */
@Composable
fun EvaTheme(
  colors: EvaColorScheme = OriginalEvaColors,
  typography: EvaTypography = DefaultEvaTypography,
  content: @Composable () -> Unit
) {
  val materialColors = darkColorScheme(
    primary = colors.primary,
    onPrimary = colors.onPrimary,
    primaryContainer = colors.panelAlt,
    onPrimaryContainer = colors.primaryBright,
    secondary = colors.primaryBright,
    onSecondary = colors.onPrimary,
    secondaryContainer = colors.panelAlt,
    onSecondaryContainer = colors.textPrimary,
    tertiary = colors.ok,
    onTertiary = colors.onOk,
    tertiaryContainer = colors.panelAlt,
    onTertiaryContainer = colors.ok,
    background = colors.background,
    onBackground = colors.textPrimary,
    surface = colors.panel,
    onSurface = colors.textPrimary,
    surfaceVariant = colors.panelAlt,
    onSurfaceVariant = colors.textSecondary,
    surfaceTint = colors.primary,
    inverseSurface = colors.textPrimary,
    inverseOnSurface = colors.background,
    inversePrimary = colors.primary,
    error = colors.alert,
    onError = colors.onAlert,
    errorContainer = colors.panelAlt,
    onErrorContainer = colors.alert,
    outline = colors.line,
    outlineVariant = colors.line,
    scrim = colors.background
  )
  val materialTypography = Typography(
    displayLarge = typography.display,
    displayMedium = typography.display,
    displaySmall = typography.headline,
    headlineLarge = typography.headline,
    headlineMedium = typography.headline,
    headlineSmall = typography.title,
    titleLarge = typography.title,
    titleMedium = typography.title,
    titleSmall = typography.label,
    bodyLarge = typography.body,
    bodyMedium = typography.body,
    bodySmall = typography.bodySmall,
    labelLarge = typography.label,
    labelMedium = typography.label,
    labelSmall = typography.caption
  )
  val square = RoundedCornerShape(0.dp)
  val shapes = Shapes(
    extraSmall = square,
    small = square,
    medium = square,
    large = square,
    extraLarge = square
  )
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val insetsController = WindowCompat.getInsetsController(window, view)
        insetsController.isAppearanceLightStatusBars = false
        insetsController.isAppearanceLightNavigationBars = false
      }
    }
  }
  CompositionLocalProvider(
    LocalEvaColors provides colors,
    LocalEvaTypography provides typography
  ) {
    MaterialTheme(
      colorScheme = materialColors,
      typography = materialTypography,
      shapes = shapes,
      content = content
    )
  }
}
