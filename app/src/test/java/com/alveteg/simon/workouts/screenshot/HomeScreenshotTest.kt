package com.alveteg.simon.workouts.screenshot

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.alveteg.simon.workouts.ui.home.HomeContent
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
class HomeScreenshotTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun home_representative() {
    composeRule.setContent {
      WorkoutTheme(themePreference = AppTheme.DARK, dynamicColor = false) {
        HomeContent(
          greeting = "Good Evening",
          tagline = "Stronger every week",
          sessions = FakeData.homeSessions,
          onOpenSettings = {},
          onNewSession = {},
          onSessionClick = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onRoot().captureRoboImage("src/test/snapshots/home_representative.png")
  }

  @Test
  fun home_empty() {
    composeRule.setContent {
      WorkoutTheme(themePreference = AppTheme.DARK, dynamicColor = false) {
        HomeContent(
          greeting = "Good Morning",
          tagline = "Start your first workout",
          sessions = emptyList(),
          onOpenSettings = {},
          onNewSession = {},
          onSessionClick = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onRoot().captureRoboImage("src/test/snapshots/home_empty.png")
  }
}
