package com.alveteg.simon.workouts.ui.exercisepicker.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.ui.eva.EvaTheme

/**
 * Eva filter section: technical header plus square selectable chips
 * (selected = filled orange). Tapping a chip toggles that filter.
 */
@Composable
fun FilterSection(
  modifier: Modifier = Modifier,
  title: String,
  japanese: String? = null,
  filterOptions: List<String>,
  selectedFilterOptions: List<String>,
  onFilterClicked: (String) -> Unit
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 10.dp)
    ) {
      Box(
        modifier = Modifier
          .size(width = 4.dp, height = 16.dp)
          .background(colors.primary)
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = if (japanese != null) {
          "${title.uppercase()} // $japanese"
        } else {
          title.uppercase()
        },
        style = typography.label,
        color = colors.primary
      )
      Spacer(Modifier.width(10.dp))
      HorizontalDivider(
        modifier = Modifier.weight(1f),
        color = colors.line,
        thickness = 1.dp
      )
      if (selectedFilterOptions.isNotEmpty()) {
        Spacer(Modifier.width(10.dp))
        Text(
          text = "${selectedFilterOptions.size} ACTIVE",
          style = typography.dataSmall,
          color = colors.primaryBright
        )
      }
    }
    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      filterOptions.forEach { option ->
        val selected = selectedFilterOptions.contains(option)
        Box(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .background(if (selected) colors.primary else colors.panel)
            .border(1.dp, if (selected) colors.primary else colors.line)
            .clickable { onFilterClicked(option) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = option.uppercase(),
            style = typography.label,
            color = if (selected) colors.onPrimary else colors.textSecondary
          )
        }
      }
    }
  }
}
