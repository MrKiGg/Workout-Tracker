package com.alveteg.simon.workouts.ui.exercisepicker.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.db.entities.ExerciseWithSessionCount
import com.alveteg.simon.workouts.ui.eva.EvaTheme

/**
 * Technical exercise row: EX code, name, muscle/equipment readout and
 * real usage count ([ExerciseWithSessionCount.sessionCount]). Selected
 * rows get an orange border, tinted panel and SELECTED marker. Tap
 * toggles selection; long-press opens the exercise detail sheet.
 */
@Composable
fun ExerciseCard(
  exerciseWithSessionCount: ExerciseWithSessionCount,
  selected: Boolean,
  modifier: Modifier = Modifier,
  onLongClick: () -> Unit = {},
  onClick: () -> Unit
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val exercise = exerciseWithSessionCount.exercise

  val primaryMuscles = remember(exercise) {
    exercise.getPrimaryMuscleGroups().joinToString(" / ") { it.uppercase() }
  }
  val equipment = remember(exercise) {
    exercise.equipment.joinToString(" / ") { it.uppercase() }
  }
  val meta = remember(primaryMuscles, equipment) {
    listOf(primaryMuscles, equipment).filter { it.isNotBlank() }.joinToString("  //  ")
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 68.dp)
      .background(
        if (selected) colors.primary.copy(alpha = 0.14f) else colors.panel
      )
      .border(1.dp, if (selected) colors.primary else colors.line)
      .combinedClickable(onClick = onClick, onLongClick = onLongClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(width = 4.dp, height = 40.dp)
        .background(if (selected) colors.primary else colors.line)
    )
    Spacer(Modifier.width(10.dp))
    Box(
      modifier = Modifier
        .size(24.dp)
        .background(if (selected) colors.primary else colors.panel)
        .border(1.dp, if (selected) colors.primary else colors.textSecondary),
      contentAlignment = Alignment.Center
    ) {
      if (selected) {
        Icon(
          imageVector = Icons.Filled.Check,
          contentDescription = null,
          tint = colors.onPrimary,
          modifier = Modifier.size(18.dp)
        )
      }
    }
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = "EX-%03d".format(exercise.id),
        style = typography.caption,
        color = if (selected) colors.primary else colors.textDisabled
      )
      Text(
        text = exercise.title,
        style = typography.title,
        color = colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      if (meta.isNotBlank()) {
        Text(
          text = meta,
          style = typography.dataSmall,
          color = colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
    Spacer(Modifier.width(8.dp))
    Column(horizontalAlignment = Alignment.End) {
      if (selected) {
        Text(
          text = "SELECTED // 選択",
          style = typography.caption,
          color = colors.primary,
          fontWeight = FontWeight.Bold
        )
      }
      Text(
        text = "${exerciseWithSessionCount.sessionCount} USES",
        style = typography.dataSmall,
        color = if (exerciseWithSessionCount.sessionCount > 0) {
          colors.primaryBright
        } else {
          colors.textDisabled
        }
      )
    }
  }
}
