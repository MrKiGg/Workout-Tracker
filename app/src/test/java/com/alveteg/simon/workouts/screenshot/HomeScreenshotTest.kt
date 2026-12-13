package com.alveteg.simon.workouts.screenshot

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.alveteg.simon.workouts.ui.home.HomeContent
import com.alveteg.simon.workouts.ui.eva.EvaTheme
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
      EvaTheme {
        HomeContent(
          greeting = "Good Evening",
          tagline = "Stronger every week",
          sessions = FakeData.homeSessions,
          weeklySessions = 2,
          weeklyTarget = 3f,
          todayLabel = "FRI 2024-06-14",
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
      EvaTheme {
        HomeContent(
          greeting = "Good Morning",
          tagline = "Start your first workout",
          sessions = emptyList(),
          weeklySessions = 0,
          weeklyTarget = 2f,
          todayLabel = "FRI 2024-06-14",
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
