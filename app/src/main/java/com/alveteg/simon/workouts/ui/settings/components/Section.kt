package com.alveteg.simon.workouts.ui.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.ui.eva.EvaPanel
import com.alveteg.simon.workouts.ui.eva.EvaPanelHeader
import com.alveteg.simon.workouts.ui.eva.EvaStatus

/** Settings section as an Eva telemetry panel with bilingual header. */
@Composable
fun SettingsSection(
  title: String,
  modifier: Modifier = Modifier,
  japanese: String? = null,
  code: String? = null,
  status: EvaStatus? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  EvaPanel(
    modifier = modifier.fillMaxWidth(),
    header = {
      EvaPanelHeader(
        title = title,
        japanese = japanese,
        code = code,
        status = status
      )
    }
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(16.dp),
      content = content
    )
  }
}
