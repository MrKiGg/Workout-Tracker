package com.alveteg.simon.workouts.ui.settings.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.alveteg.simon.workouts.ui.eva.EvaSegmentedControl

/** Labelled Eva segmented selector (square segments, orange selection). */
@Composable
fun <T> SegmentedInput(
  label: String,
  description: String,
  options: List<T>,
  selectedOption: T,
  onOptionSelect: (T) -> Unit,
  labelProvider: (T) -> String,
  modifier: Modifier = Modifier,
  enabled: Boolean = true
) {
  GenericInput(
    label = label,
    description = description,
    modifier = modifier,
    enabled = enabled
  ) {
    EvaSegmentedControl(
      options = options.map(labelProvider),
      selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0),
      onSelect = { index -> onOptionSelect(options[index]) },
      modifier = Modifier.fillMaxWidth(),
      enabled = enabled
    )
  }
}
