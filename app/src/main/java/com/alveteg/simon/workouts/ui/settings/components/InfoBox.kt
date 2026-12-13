package com.alveteg.simon.workouts.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.ui.eva.EvaTheme

/** Warning readout: red-bordered panel with alert marker. */
@Composable
fun InfoBox(text: String, modifier: Modifier = Modifier) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(colors.panelAlt)
      .border(1.dp, colors.alert)
      .padding(horizontal = 12.dp, vertical = 10.dp)
  ) {
    Text(
      text = "▲",
      style = typography.data,
      color = colors.alert,
      fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.width(8.dp))
    Text(
      text = text,
      style = typography.bodySmall,
      color = colors.textSecondary
    )
  }
}
