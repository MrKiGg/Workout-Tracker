package com.alveteg.simon.workouts.screenshot

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.alveteg.simon.workouts.ui.exercisepicker.ExercisePickerContent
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
class ExercisePickerScreenshotTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun exercise_picker_representative() {
    composeRule.setContent {
      WorkoutTheme(themePreference = AppTheme.DARK, dynamicColor = false) {
        ExercisePickerContent(
          exercises = FakeData.pickerExercises,
          selectedExercises = FakeData.selectedPickerExercises,
          muscleFilter = emptyList(),
          equipmentFilter = emptyList(),
          filterSelected = false,
          searchText = "",
          onEvent = {},
          onOpenFilterSheet = {},
          onExerciseLongClick = {},
          onConfirmSelection = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onRoot()
      .captureRoboImage("src/test/snapshots/exercise_picker_representative.png")
  }

  @Test
  fun exercise_picker_empty() {
    composeRule.setContent {
      WorkoutTheme(themePreference = AppTheme.DARK, dynamicColor = false) {
        ExercisePickerContent(
          exercises = emptyList(),
          selectedExercises = emptyList(),
          muscleFilter = emptyList(),
          equipmentFilter = emptyList(),
          filterSelected = false,
          searchText = "no matches",
          onEvent = {},
          onOpenFilterSheet = {},
          onExerciseLongClick = {},
          onConfirmSelection = {}
        )
      }
    }
    composeRule.waitForIdle()
    composeRule.onRoot().captureRoboImage("src/test/snapshots/exercise_picker_empty.png")
  }
}
