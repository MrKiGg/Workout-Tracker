package com.alveteg.simon.workouts.screenshot

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.alveteg.simon.workouts.ui.session.SessionContent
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
class SessionScreenshotTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun session_representative() {
    composeRule.setContent {
      EvaTheme {
        SessionContent(
          sessionWrapper = FakeData.activeSessionWrapper,
          exercises = FakeData.sessionExercises,
          muscleGroups = FakeData.activeSessionWrapper.muscleGroups,
          screenUnlocked = true,
          timerState = FakeData.runningTimerState,
          timerVisible = true,
          onEvent = {},
          onDeleteSession = {},
          onEndTime = {},
          onStartTime = {},
          onTimerButtonClick = {},
          onToggleEdit = {},
          onAddExercise = {},
          onExerciseClick = {},
          onSetClicked = {},
          onRequestDeleteExercise = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onRoot().captureRoboImage("src/test/snapshots/session_representative.png")
  }

  @Test
  fun session_empty() {
    composeRule.setContent {
      EvaTheme {
        SessionContent(
          sessionWrapper = FakeData.emptySessionWrapper,
          exercises = emptyList(),
          muscleGroups = emptyList(),
          screenUnlocked = true,
          timerState = FakeData.idleTimerState,
          timerVisible = false,
          onEvent = {},
          onDeleteSession = {},
          onEndTime = {},
          onStartTime = {},
          onTimerButtonClick = {},
          onToggleEdit = {},
          onAddExercise = {},
          onExerciseClick = {},
          onSetClicked = {},
          onRequestDeleteExercise = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onRoot().captureRoboImage("src/test/snapshots/session_empty.png")
  }

  @Test
  fun session_closed() {
    composeRule.setContent {
      EvaTheme {
        SessionContent(
          sessionWrapper = FakeData.closedSessionWrapper,
          exercises = FakeData.closedSessionExercises,
          muscleGroups = FakeData.closedSessionWrapper.muscleGroups,
          screenUnlocked = false,
          timerState = FakeData.idleTimerState,
          timerVisible = false,
          onEvent = {},
          onDeleteSession = {},
          onEndTime = {},
          onStartTime = {},
          onTimerButtonClick = {},
          onToggleEdit = {},
          onAddExercise = {},
          onExerciseClick = {},
          onSetClicked = {},
          onRequestDeleteExercise = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onRoot().captureRoboImage("src/test/snapshots/session_closed.png")
  }
}
