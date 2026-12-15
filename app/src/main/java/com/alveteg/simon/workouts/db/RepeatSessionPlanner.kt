package com.alveteg.simon.workouts.db

import com.alveteg.simon.workouts.db.entities.GymSet
import com.alveteg.simon.workouts.db.entities.SessionExercise

/**
 * Pure planning logic for repeating a previous session (Option A).
 *
 * The copy keeps the exercise structure of the source session — same
 * exercises (including repeats), same order, same comment and the same
 * number of sets per exercise — but every copied set is born empty, so
 * it renders as PENDING until today's data is recorded. Recorded
 * values (reps/weight/time/distance/RPE) are never carried over.
 */
object RepeatSessionPlanner {

  /** One exercise to recreate in the new session. */
  data class PlannedExercise(
    val parentExerciseId: Long,
    val exerciseOrder: Int,
    val comment: String?,
    val setCount: Int
  )

  /**
   * Builds the copy plan from the source session's exercises paired
   * with how many sets each one had. Input order is preserved as-is
   * (the DAO already returns exercises in session order); a legacy
   * [SessionExercise.exerciseOrder] of -1 is inherited unchanged.
   */
  fun plan(source: List<Pair<SessionExercise, Int>>): List<PlannedExercise> =
    source.map { (sessionExercise, setCount) ->
      PlannedExercise(
        parentExerciseId = sessionExercise.parentExerciseId,
        exerciseOrder = sessionExercise.exerciseOrder,
        comment = sessionExercise.comment,
        setCount = setCount.coerceAtLeast(0)
      )
    }

  /** Empty (PENDING) sets for a freshly copied session exercise. */
  fun emptySets(parentSessionExerciseId: Long, setCount: Int): List<GymSet> =
    List(setCount.coerceAtLeast(0)) {
      GymSet(parentSessionExerciseId = parentSessionExerciseId)
    }
}
