package com.alveteg.simon.workouts

import com.alveteg.simon.workouts.db.RepeatSessionPlanner
import com.alveteg.simon.workouts.db.entities.SessionExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepeatSessionPlannerTest {

  private fun sourceExercise(
    id: Long,
    exerciseId: Long,
    order: Int,
    comment: String? = null
  ) = SessionExercise(
    sessionExerciseId = id,
    parentSessionId = 42L,
    parentExerciseId = exerciseId,
    exerciseOrder = order,
    comment = comment
  )

  @Test
  fun plan_preservesOrderExerciseAndSetCount() {
    val plan = RepeatSessionPlanner.plan(
      listOf(
        sourceExercise(id = 1, exerciseId = 10, order = 0) to 4,
        sourceExercise(id = 2, exerciseId = 11, order = 1) to 3,
        sourceExercise(id = 3, exerciseId = 12, order = 2) to 2
      )
    )

    assertEquals(listOf(10L, 11L, 12L), plan.map { it.parentExerciseId })
    assertEquals(listOf(0, 1, 2), plan.map { it.exerciseOrder })
    assertEquals(listOf(4, 3, 2), plan.map { it.setCount })
  }

  @Test
  fun plan_keepsRepeatedExercisesAndComments() {
    val plan = RepeatSessionPlanner.plan(
      listOf(
        sourceExercise(id = 1, exerciseId = 10, order = 0, comment = "top set") to 1,
        sourceExercise(id = 2, exerciseId = 10, order = 1) to 3
      )
    )

    assertEquals(2, plan.size)
    assertEquals("top set", plan[0].comment)
    assertNull(plan[1].comment)
  }

  @Test
  fun plan_inheritsLegacyOrderMinusOne() {
    val plan = RepeatSessionPlanner.plan(
      listOf(sourceExercise(id = 1, exerciseId = 10, order = -1) to 2)
    )

    assertEquals(-1, plan.single().exerciseOrder)
  }

  @Test
  fun plan_emptySessionProducesEmptyPlan() {
    assertTrue(RepeatSessionPlanner.plan(emptyList()).isEmpty())
  }

  @Test
  fun emptySets_areBornPendingWithNoRecordedData() {
    val sets = RepeatSessionPlanner.emptySets(parentSessionExerciseId = 99L, setCount = 3)

    assertEquals(3, sets.size)
    sets.forEach { set ->
      assertEquals(99L, set.parentSessionExerciseId)
      assertEquals(0L, set.setId)
      assertNull(set.reps)
      assertNull(set.weight)
      assertNull(set.time)
      assertNull(set.distance)
      assertNull(set.rpe)
    }
  }

  @Test
  fun emptySets_zeroCountProducesNoSets() {
    assertTrue(RepeatSessionPlanner.emptySets(parentSessionExerciseId = 99L, setCount = 0).isEmpty())
  }
}
