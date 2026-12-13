package com.alveteg.simon.workouts.screenshot

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.alveteg.simon.workouts.db.ResistanceUnit
import com.alveteg.simon.workouts.ui.settings.SettingsContent
import com.alveteg.simon.workouts.ui.theme.AppTheme
import com.alveteg.simon.workouts.ui.theme.WorkoutTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class SettingsScreenshotTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun settings_representative() {
    composeRule.setContent {
      WorkoutTheme(themePreference = AppTheme.DARK, dynamicColor = false) {
        SettingsContent(
          targetFrequency = 4f,
          secondaryWeight = 0.5f,
          resistanceUnit = ResistanceUnit.LB,
          appTheme = AppTheme.DARK,
          useDynamicColor = true,
          onBack = {},
          onResistanceUnitChange = {},
          onTargetFrequencyChange = {},
          onSecondaryMuscleWeightChange = {},
          onThemeChange = {},
          onDynamicColorChange = {},
          onExportDatabase = {},
          onImportDatabase = {},
          onOpenNotificationSettings = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onRoot().captureRoboImage("src/test/snapshots/settings_representative.png")
  }

  /** Values matching UserPreferencesRepository defaults. */
  @Test
  fun settings_defaults() {
    composeRule.setContent {
      WorkoutTheme(themePreference = AppTheme.DARK, dynamicColor = false) {
        SettingsContent(
          targetFrequency = 2f,
          secondaryWeight = 0.2f,
          resistanceUnit = ResistanceUnit.KG,
          appTheme = AppTheme.DARK,
          useDynamicColor = false,
          onBack = {},
          onResistanceUnitChange = {},
          onTargetFrequencyChange = {},
          onSecondaryMuscleWeightChange = {},
          onThemeChange = {},
          onDynamicColorChange = {},
          onExportDatabase = {},
          onImportDatabase = {},
          onOpenNotificationSettings = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onRoot().captureRoboImage("src/test/snapshots/settings_defaults.png")
  }
}
