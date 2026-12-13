package com.alveteg.simon.workouts.ui.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.alveteg.simon.workouts.db.entities.Session
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import java.time.format.TextStyle
import java.util.Locale

/** Mono date block (month / day / year) in the Eva data style. */
@Composable
fun SessionDate(
  session: Session,
  modifier: Modifier = Modifier
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val month = session.start.month
    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
    .uppercase(Locale.ENGLISH)
  val day = session.start.dayOfMonth.toString().padStart(2, '0')

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier
  ) {
    Text(
      text = month,
      style = typography.dataSmall,
      color = colors.primary,
      fontWeight = FontWeight.Bold
    )
    Text(
      text = day,
      style = typography.data,
      color = colors.textPrimary,
      fontWeight = FontWeight.Bold
    )
    Text(
      text = session.start.year.toString(),
      style = typography.dataSmall,
      color = colors.textDisabled
    )
  }
}
