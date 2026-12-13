package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.db.LocalResistanceUnit
import com.alveteg.simon.workouts.db.ResistanceUnit
import com.alveteg.simon.workouts.ui.SetWrapper
import com.alveteg.simon.workouts.ui.eva.EvaButton
import com.alveteg.simon.workouts.ui.eva.EvaButtonKind
import com.alveteg.simon.workouts.ui.eva.EvaNumberField
import com.alveteg.simon.workouts.ui.eva.EvaPanelHeader
import com.alveteg.simon.workouts.ui.eva.EvaStatus
import com.alveteg.simon.workouts.ui.eva.EvaStepper
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import com.alveteg.simon.workouts.ui.session.SessionEvent
import timber.log.Timber
import java.util.Locale
import kotlin.math.roundToInt

private fun formatWeightInput(weight: Float?): String =
  weight?.let { value ->
    when {
      value == 0f -> ""
      value % 1f == 0f -> value.toInt().toString()
      else -> value.toString()
    }
  } ?: ""

/**
 * Eva set editor sheet: technical header with COMPLETE/PENDING status,
 * RPE selector, mono number fields and steppers for reps and load.
 * Edits are saved automatically on every change, as before; clearing a
 * field does not erase the stored value (previous behaviour).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetBottomSheet(
  setWrapper: SetWrapper,
  sheetState: SheetState,
  onDeleteSet: () -> Unit,
  onEvent: (SessionEvent) -> Unit,
  onDismissRequest: () -> Unit
) {
  val colors = EvaTheme.colors
  val resistanceUnit = LocalResistanceUnit.current
  val exerciseName = setWrapper.exerciseWrapper.exercise.title
  val setNumber = setWrapper.exerciseWrapper.sets.indexOf(setWrapper.set).let { index ->
    if (index == -1) setWrapper.exerciseWrapper.sets.size else index
  } + 1
  val complete = setWrapper.set.hasRecordedData()

  var repsText by remember(setWrapper.set.setId) {
    mutableStateOf(setWrapper.set.reps?.toString() ?: "")
  }
  var weightText by remember(setWrapper.set.setId) {
    mutableStateOf(formatWeightInput(setWrapper.set.weight))
  }

  LaunchedEffect(repsText, weightText) {
    val reps = repsText.toIntOrNull()
    val weight = weightText.toFloatOrNull()
    Timber.d("Reps: $reps, Weight: $weight")

    var updatedSet = setWrapper.set
    reps?.let { updatedSet = updatedSet.copy(reps = it) }
    weight?.let { updatedSet = updatedSet.copy(weight = it) }

    if (updatedSet != setWrapper.set) {
      onEvent(SessionEvent.ChangeSet(updatedSet))
    }
  }

  val weightStep = if (resistanceUnit == ResistanceUnit.LB) 5f else 2.5f
  fun stepWeight(delta: Float) {
    val current = weightText.toFloatOrNull() ?: 0f
    val next = (current + delta).coerceAtLeast(0f)
    weightText = formatWeightInput(
      (next * 10f).roundToInt() / 10f
    ).ifEmpty { "0" }
  }
  fun stepReps(delta: Int) {
    val current = repsText.toIntOrNull() ?: 0
    repsText = (current + delta).coerceAtLeast(0).toString()
  }

  ModalBottomSheet(
    onDismissRequest = onDismissRequest,
    sheetState = sheetState,
    shape = RectangleShape,
    containerColor = colors.panel,
    contentColor = colors.textPrimary,
    contentWindowInsets = { WindowInsets(0, 8, 0, 8) },
    dragHandle = {}
  ) {
    EvaPanelHeader(
      title = "SET ${setNumber.toString().padStart(2, '0')} // 編集",
      japanese = exerciseName.uppercase(Locale.ENGLISH),
      code = "SET-EDIT",
      status = if (complete) EvaStatus.NOMINAL else EvaStatus.STANDBY
    )
    HorizontalDivider(color = colors.line, thickness = 1.dp)
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.padding(vertical = 16.dp)
    ) {
      RpeInput(
        setWrapper = setWrapper,
        onEvent = onEvent,
        modifier = Modifier
      )
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .padding(horizontal = 16.dp)
          .fillMaxWidth()
      ) {
        EvaNumberField(
          value = repsText,
          onValueChange = { input ->
            if (input.all { it.isDigit() }) repsText = input
          },
          label = "Reps // 回数",
          modifier = Modifier.weight(1f)
        )
        EvaNumberField(
          value = weightText,
          onValueChange = { input ->
            val isFloat = input.count { it == '.' } <= 1 &&
              input.all { it.isDigit() || it == '.' }
            if (isFloat) weightText = input
          },
          label = "Load // 重量",
          unit = resistanceUnit.label.uppercase(Locale.ENGLISH),
          modifier = Modifier.weight(1f)
        )
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .padding(horizontal = 16.dp)
          .fillMaxWidth()
      ) {
        EvaStepper(
          value = repsText.ifEmpty { "0" },
          onDecrement = { stepReps(-1) },
          onIncrement = { stepReps(1) },
          label = "Reps",
          modifier = Modifier.weight(1f)
        )
        EvaStepper(
          value = weightText.ifEmpty { "0" },
          onDecrement = { stepWeight(-weightStep) },
          onIncrement = { stepWeight(weightStep) },
          label = "Load",
          unit = resistanceUnit.label.uppercase(Locale.ENGLISH),
          modifier = Modifier.weight(1f)
        )
      }
      EvaButton(
        text = "DELETE SET // 削除",
        onClick = onDeleteSet,
        kind = EvaButtonKind.DANGER,
        modifier = Modifier
          .padding(horizontal = 16.dp)
          .fillMaxWidth()
          .height(50.dp)
      )
      Spacer(Modifier.navigationBarsPadding())
    }
  }
}
