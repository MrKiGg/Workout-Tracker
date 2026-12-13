package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.db.LocalResistanceUnit
import com.alveteg.simon.workouts.db.entities.GymSet
import com.alveteg.simon.workouts.db.entities.Rpe
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import java.util.Locale

/**
 * A set has no explicit "completed" flag in the schema, so completion is
 * derived from recorded data: any positive reps / weight / time / distance
 * means the set was performed (COMPLETE); a freshly created empty set is
 * PENDING. RPE alone does not count, it is an annotation on performed work.
 */
fun GymSet.hasRecordedData(): Boolean =
  (reps ?: 0) > 0 || (weight ?: 0f) > 0f || (time ?: 0L) > 0L || (distance ?: 0f) > 0f

private fun formatWeight(weight: Float?): String =
  weight?.let { if (it % 1f == 0f) it.toInt().toString() else it.toString() } ?: "--"

/**
 * Eva checklist row for one set: mono set number, reps x weight readout,
 * RPE and a COMPLETE // 完了 / PENDING // 待機 status derived from
 * [hasRecordedData]. Tapping opens the set editor (when [isClickable]).
 * [compact] renders a small readout chip for the history strip.
 */
@Composable
fun SetCard(
  set: GymSet,
  modifier: Modifier = Modifier,
  isClickable: Boolean = true,
  setNumber: Int? = null,
  compact: Boolean = false,
  onClick: (GymSet) -> Unit = {}
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val resistanceUnit = LocalResistanceUnit.current
  val complete = set.hasRecordedData()
  val repsText = set.reps?.toString() ?: "--"
  val weightText = formatWeight(set.weight)
  val unitLabel = resistanceUnit.label.uppercase(Locale.ENGLISH)
  val rpeColor = getSetColorFromRPE(set.rpe, null).containerColor

  if (compact) {
    Row(
      modifier = modifier
        .background(if (complete) colors.panelAlt else colors.panel)
        .border(1.dp, if (complete) colors.ok else colors.line)
        .then(if (isClickable) Modifier.clickable { onClick(set) } else Modifier)
        .padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "$repsText×$weightText$unitLabel",
        style = typography.dataSmall,
        color = colors.textPrimary,
        fontWeight = FontWeight.Bold
      )
      if (set.rpe != null) {
        Spacer(Modifier.width(6.dp))
        Text(
          text = "RPE${set.rpe.value}",
          style = typography.dataSmall,
          color = rpeColor,
          fontWeight = FontWeight.Bold
        )
      }
    }
    return
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 58.dp)
      .background(if (complete) colors.panelAlt else colors.panel)
      .border(1.dp, if (complete) colors.ok else colors.line)
      .then(if (isClickable) Modifier.clickable { onClick(set) } else Modifier)
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(24.dp)
        .background(if (complete) colors.ok else Color.Transparent)
        .border(1.dp, if (complete) colors.ok else colors.textSecondary),
      contentAlignment = Alignment.Center
    ) {
      if (complete) {
        Icon(
          imageVector = Icons.Filled.Check,
          contentDescription = null,
          tint = colors.onOk,
          modifier = Modifier.size(17.dp)
        )
      }
    }
    Spacer(Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = if (setNumber != null) {
          "SET ${setNumber.toString().padStart(2, '0')}"
        } else {
          "SET"
        },
        style = typography.caption,
        color = if (complete) colors.ok else colors.textSecondary
      )
      Text(
        text = "$repsText REPS × $weightText $unitLabel",
        style = typography.data,
        color = if (complete) colors.textPrimary else colors.textDisabled,
        fontWeight = FontWeight.Bold
      )
    }
    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = set.rpe?.let { "RPE ${it.value}" } ?: "RPE --",
        style = typography.dataSmall,
        color = if (set.rpe != null) rpeColor else colors.textDisabled,
        fontWeight = FontWeight.Bold
      )
      Text(
        text = if (complete) "COMPLETE // 完了" else "PENDING // 待機",
        style = typography.caption,
        color = if (complete) colors.ok else colors.textDisabled
      )
    }
  }
}

data class SetIndicatorColors(
  val containerColor: Color,
  val onContainerColor: Color
)

/**
 * RPE effort colors in the Eva Original palette: low effort muted,
 * moderate green, hard orange, near-failure red. [colorScheme] is kept
 * for call-site compatibility and no longer used.
 */
fun getSetColorFromRPE(setRpe: Rpe?, colorScheme: ColorScheme?): SetIndicatorColors {
  val veryLowExhaustion = SetIndicatorColors(
    containerColor = Color(0xFFA79F8D),
    onContainerColor = Color(0xFF1A0E00)
  )
  val lowExhaustion = SetIndicatorColors(
    containerColor = Color(0xFF00C853),
    onContainerColor = Color(0xFF001A0A)
  )
  val mediumExhaustion = SetIndicatorColors(
    containerColor = Color(0xFFFF7A00),
    onContainerColor = Color(0xFF1A0E00)
  )
  val highExhaustion = SetIndicatorColors(
    containerColor = Color(0xFFE60012),
    onContainerColor = Color(0xFFFFFFFF)
  )

  return when (setRpe) {
    Rpe.Level1 -> veryLowExhaustion
    Rpe.Level2 -> veryLowExhaustion
    Rpe.Level3 -> veryLowExhaustion
    Rpe.Level4 -> veryLowExhaustion
    Rpe.Level5 -> lowExhaustion
    Rpe.Level6 -> lowExhaustion
    Rpe.Level7 -> mediumExhaustion
    Rpe.Level8 -> mediumExhaustion
    Rpe.Level9 -> highExhaustion
    Rpe.Level10 -> highExhaustion
    else -> mediumExhaustion
  }
}
