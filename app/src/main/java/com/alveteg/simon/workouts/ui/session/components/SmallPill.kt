package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import java.util.Locale

/** Square Eva tag for primary muscle groups. */
@Composable
fun SmallPill(text: String, modifier: Modifier = Modifier) {
  val colors = EvaTheme.colors
  Text(
    text = text.uppercase(Locale.ENGLISH),
    style = EvaTheme.typography.caption,
    color = colors.primary,
    modifier = modifier
      .background(colors.panelAlt)
      .border(1.dp, colors.primary)
      .padding(horizontal = 8.dp, vertical = 5.dp)
  )
}

/** Square Eva tag for secondary muscle groups. */
@Composable
fun OutlinedSmallPill(text: String, modifier: Modifier = Modifier) {
  val colors = EvaTheme.colors
  Text(
    text = text.uppercase(Locale.ENGLISH),
    style = EvaTheme.typography.caption,
    color = colors.textSecondary,
    modifier = modifier
      .border(1.dp, colors.line)
      .padding(horizontal = 8.dp, vertical = 5.dp)
  )
}
