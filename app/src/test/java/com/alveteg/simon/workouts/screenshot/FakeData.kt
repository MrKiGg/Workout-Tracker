package com.alveteg.simon.workouts.screenshot

import com.alveteg.simon.workouts.db.MuscleGroup
import com.alveteg.simon.workouts.db.entities.Exercise
import com.alveteg.simon.workouts.db.entities.ExerciseWithSessionCount
import com.alveteg.simon.workouts.db.entities.GymSet
import com.alveteg.simon.workouts.db.entities.Rpe
import com.alveteg.simon.workouts.db.entities.Session
import com.alveteg.simon.workouts.db.entities.SessionExercise
import com.alveteg.simon.workouts.ui.ExerciseWrapper
import com.alveteg.simon.workouts.ui.SessionWrapper
import com.alveteg.simon.workouts.ui.TimerState
import java.time.LocalDateTime

/**
 * Deterministic fixtures for screenshot tests: fixed dates and values only,
 * never now() or random, so captures are stable across runs.
 *
 * Session dates are fixed in 2024 so rendered text is stable forever.
 * The most recent home session has end = null (IN PROGRESS chip).
 */
object FakeData {

  val benchPress = Exercise(
    id = 1L,
    title = "Bench Press",
    type = "strength",
    force = listOf("push"),
    equipment = listOf("barbell"),
    targets = listOf(MuscleGroup.CHEST),
    synergists = listOf(MuscleGroup.SHOULDERS, MuscleGroup.BICEPS)
  )

  val squat = Exercise(
    id = 2L,
    title = "Squat",
    type = "strength",
    force = listOf("push"),
    equipment = listOf("barbell"),
    targets = listOf(MuscleGroup.QUADRICEPS),
    synergists = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS)
  )

  val deadlift = Exercise(
    id = 3L,
    title = "Deadlift",
    type = "strength",
    force = listOf("pull"),
    equipment = listOf("barbell"),
    targets = listOf(MuscleGroup.BACK),
    synergists = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS)
  )

  val overheadPress = Exercise(
    id = 4L,
    title = "Overhead Press",
    type = "strength",
    force = listOf("push"),
    equipment = listOf("dumbbell"),
    targets = listOf(MuscleGroup.SHOULDERS),
    synergists = listOf(MuscleGroup.BICEPS)
  )

  val pullUp = Exercise(
    id = 5L,
    title = "Pull Up",
    type = "strength",
    force = listOf("pull"),
    equipment = listOf("bodyweight"),
    targets = listOf(MuscleGroup.BACK),
    synergists = listOf(MuscleGroup.BICEPS)
  )

  val pickerExercises: List<ExerciseWithSessionCount> = listOf(
    ExerciseWithSessionCount(benchPress, sessionCount = 12),
    ExerciseWithSessionCount(squat, sessionCount = 9),
    ExerciseWithSessionCount(deadlift, sessionCount = 7),
    ExerciseWithSessionCount(overheadPress, sessionCount = 4),
    ExerciseWithSessionCount(pullUp, sessionCount = 0)
  )

  val selectedPickerExercises: List<Exercise> = listOf(benchPress, squat)

  private fun session(id: Long, start: LocalDateTime, end: LocalDateTime?): Session =
    Session(sessionId = id, start = start, end = end)

  val homeSessions: List<SessionWrapper> = listOf(
    SessionWrapper(
      session = session(
        id = 3L,
        start = LocalDateTime.of(2024, 6, 14, 18, 30),
        end = null
      ),
      muscleGroups = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.BICEPS)
    ),
    SessionWrapper(
      session = session(
        id = 2L,
        start = LocalDateTime.of(2024, 6, 12, 7, 15),
        end = LocalDateTime.of(2024, 6, 12, 8, 20)
      ),
      muscleGroups = listOf(MuscleGroup.QUADRICEPS, MuscleGroup.GLUTES)
    ),
    SessionWrapper(
      session = session(
        id = 1L,
        start = LocalDateTime.of(2024, 6, 10, 18, 0),
        end = LocalDateTime.of(2024, 6, 10, 19, 10)
      ),
      muscleGroups = listOf(MuscleGroup.BACK, MuscleGroup.BICEPS)
    )
  )

  val activeSessionWrapper = SessionWrapper(
    session = session(
      id = 3L,
      start = LocalDateTime.of(2024, 6, 14, 18, 30),
      end = null
    ),
    muscleGroups = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.BICEPS)
  )

  val emptySessionWrapper = SessionWrapper(
    session = session(
      id = 4L,
      start = LocalDateTime.of(2024, 6, 15, 9, 0),
      end = null
    ),
    muscleGroups = emptyList()
  )

  val sessionExercises: List<ExerciseWrapper> = listOf(
    ExerciseWrapper(
      sessionExercise = SessionExercise(
        sessionExerciseId = 1L,
        parentSessionId = 3L,
        parentExerciseId = benchPress.id,
        exerciseOrder = 0
      ),
      exercise = benchPress,
      sets = listOf(
        GymSet(setId = 1L, parentSessionExerciseId = 1L, reps = 10, weight = 60f, rpe = Rpe.Level7),
        GymSet(setId = 2L, parentSessionExerciseId = 1L, reps = 8, weight = 70f, rpe = Rpe.Level8),
        GymSet(setId = 3L, parentSessionExerciseId = 1L, reps = 6, weight = 80f, rpe = Rpe.Level9)
      )
    ),
    ExerciseWrapper(
      sessionExercise = SessionExercise(
        sessionExerciseId = 2L,
        parentSessionId = 3L,
        parentExerciseId = overheadPress.id,
        exerciseOrder = 1,
        comment = "Keep elbows tucked"
      ),
      exercise = overheadPress,
      sets = listOf(
        GymSet(setId = 4L, parentSessionExerciseId = 2L, reps = 12, weight = 20f, rpe = Rpe.Level6),
        GymSet(setId = 5L, parentSessionExerciseId = 2L, reps = 10, weight = 22.5f, rpe = Rpe.Level8),
        GymSet(setId = 6L, parentSessionExerciseId = 2L, reps = null, weight = null, rpe = null)
      )
    )
  )

  val closedSessionWrapper = SessionWrapper(
    session = session(
      id = 2L,
      start = LocalDateTime.of(2024, 6, 12, 7, 15),
      end = LocalDateTime.of(2024, 6, 12, 8, 20)
    ),
    muscleGroups = listOf(MuscleGroup.QUADRICEPS, MuscleGroup.GLUTES)
  )

  val closedSessionExercises: List<ExerciseWrapper> = listOf(
    ExerciseWrapper(
      sessionExercise = SessionExercise(
        sessionExerciseId = 3L,
        parentSessionId = 2L,
        parentExerciseId = squat.id,
        exerciseOrder = 0
      ),
      exercise = squat,
      sets = listOf(
        GymSet(setId = 7L, parentSessionExerciseId = 3L, reps = 8, weight = 80f, rpe = Rpe.Level7),
        GymSet(setId = 8L, parentSessionExerciseId = 3L, reps = 8, weight = 90f, rpe = Rpe.Level8),
        GymSet(setId = 9L, parentSessionExerciseId = 3L, reps = 6, weight = 100f, rpe = Rpe.Level9)
      )
    )
  )

  val runningTimerState = TimerState(time = 45_000L, running = true, maxTime = 90_000L)
  val idleTimerState = TimerState(time = 0L, running = false, maxTime = 0L)
}
