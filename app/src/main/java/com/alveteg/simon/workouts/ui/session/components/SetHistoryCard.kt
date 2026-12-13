package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.ui.ExerciseWrapper
import com.alveteg.simon.workouts.ui.SessionWrapper
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import com.alveteg.simon.workouts.ui.home.components.SessionDate
import java.time.LocalDate

/** Eva history entry: mono date block + compact set readouts. */
@Composable
fun SetHistoryCard(
  modifier: Modifier = Modifier,
  sessionWrapper: SessionWrapper,
  exerciseWrapper: ExerciseWrapper,
) {
  val colors = EvaTheme.colors
  val sets = exerciseWrapper.sets
  Row(
    modifier = modifier
      .background(colors.panel)
      .border(1.dp, colors.line)
      .padding(horizontal = 8.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    SessionDate(sessionWrapper.session)
    sets.forEach { set ->
      SetCard(set = set, isClickable = false, compact = true)
    }
    if (sessionWrapper.session.start.year != LocalDate.now().year) {
      VerticalDivider(color = colors.line)
      Text(
        text = sessionWrapper.session.start.year.toString(),
        style = EvaTheme.typography.dataSmall,
        color = colors.textDisabled
      )
      Spacer(Modifier.width(2.dp))
    }
  }
}
