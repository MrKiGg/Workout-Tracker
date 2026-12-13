package com.alveteg.simon.workouts.ui.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.ui.eva.EvaTheme

/** Technical setting label + description above its control. */
@Composable
fun GenericInput(
  label: String,
  description: String,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable () -> Unit
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Column(modifier) {
    Text(
      text = label.uppercase(),
      style = typography.label,
      color = if (enabled) colors.textPrimary else colors.textDisabled
    )
    if (description.isNotBlank()) {
      Spacer(Modifier.height(2.dp))
      Text(
        text = description,
        style = typography.bodySmall,
        color = if (enabled) colors.textSecondary else colors.textDisabled
      )
    }
    Spacer(Modifier.height(8.dp))
    content()
  }
}
