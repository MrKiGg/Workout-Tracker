package com.alveteg.simon.workouts.ui.settings.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.alveteg.simon.workouts.ui.eva.EvaStepper

/** Labelled Eva stepper with mono value readout. */
@Composable
fun StepperInput(
  label: String,
  description: String,
  value: String,
  unit: String? = null,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true
) {
  GenericInput(
    label = label,
    description = description,
    modifier = modifier,
    enabled = enabled
  ) {
    EvaStepper(
      value = value,
      unit = unit,
      onDecrement = onDecrement,
      onIncrement = onIncrement,
      enabled = enabled
    )
  }
}
