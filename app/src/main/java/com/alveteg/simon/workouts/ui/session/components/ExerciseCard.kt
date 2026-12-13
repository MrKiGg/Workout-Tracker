package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.ui.ExerciseWrapper
import com.alveteg.simon.workouts.ui.SetWrapper
import com.alveteg.simon.workouts.ui.eva.EvaButton
import com.alveteg.simon.workouts.ui.eva.EvaButtonKind
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import com.alveteg.simon.workouts.ui.session.SessionEvent
import com.alveteg.simon.workouts.utils.Event
import java.util.Locale

/**
 * Eva sector panel for one exercise in the session: EX-01 code, title,
 * muscle groups, checklist rows for its sets and an ADD SET action.
 * Tapping the header opens the exercise detail/history sheet; long-press
 * drag (applied by the caller via [modifier]) reorders / deletes.
 */
@Composable
fun ExerciseCard(
  modifier: Modifier = Modifier,
  exerciseWrapper: ExerciseWrapper,
  editable: Boolean = false,
  index: Int = 0,
  onEvent: (Event) -> Unit = {},
  onSetClicked: (SetWrapper) -> Unit = {},
  onClick: (ExerciseWrapper) -> Unit = {}
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val exercise = exerciseWrapper.exercise
  val sets = exerciseWrapper.sets
  val completedSets = sets.count { it.hasRecordedData() }
  val muscleLabel = (exercise.getPrimaryMuscleGroups() + exercise.getSecondaryMuscleGroups())
    .distinct()
    .take(3)
    .joinToString(", ") { it.uppercase(Locale.ENGLISH) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .then(modifier)
      .background(colors.panel)
      .border(1.dp, colors.line)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(colors.panelAlt)
        .clickable { onClick(exerciseWrapper) }
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(width = 4.dp, height = 34.dp)
          .background(colors.primary)
      )
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "EX-${(index + 1).toString().padStart(2, '0')}",
            style = typography.dataSmall,
            color = colors.primary,
            fontWeight = FontWeight.Bold
          )
          if (muscleLabel.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
            Text(
              text = muscleLabel,
              style = typography.caption,
              color = colors.textSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
        Text(
          text = exercise.title.uppercase(Locale.ENGLISH),
          style = typography.title,
          color = colors.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      Spacer(Modifier.width(8.dp))
      Column(horizontalAlignment = Alignment.End) {
        Icon(
          imageVector = Icons.Filled.Info,
          contentDescription = "Exercise details and history.",
          tint = colors.primary,
          modifier = Modifier.size(20.dp)
        )
        Text(
          text = "$completedSets/${sets.size} SETS",
          style = typography.dataSmall,
          color = colors.textSecondary
        )
      }
    }
    HorizontalDivider(color = colors.line, thickness = 1.dp)
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      if (sets.isEmpty()) {
        Text(
          text = "NO SETS LOGGED // 記録なし",
          style = typography.caption,
          color = colors.textDisabled,
          modifier = Modifier.padding(vertical = 6.dp)
        )
      } else {
        sets.forEachIndexed { setIndex, set ->
          SetCard(
            set = set,
            setNumber = setIndex + 1,
            isClickable = editable,
            onClick = { onSetClicked(SetWrapper(set, exerciseWrapper)) }
          )
        }
      }
      if (editable) {
        Spacer(Modifier.height(2.dp))
        EvaButton(
          text = "ADD SET // 追加",
          onClick = { onEvent(SessionEvent.CreateSet(exerciseWrapper)) },
          kind = EvaButtonKind.SECONDARY,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
        )
      }
    }
  }
}
