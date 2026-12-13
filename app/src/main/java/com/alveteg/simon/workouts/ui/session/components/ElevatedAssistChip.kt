package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.ui.eva.EvaTheme

/** Square Eva assist chip (external exercise references). */
@Composable
fun ElevatedAssistChip(
  onClick: () -> Unit,
  label: @Composable () -> Unit,
  enabled: Boolean = true,
  leadingIcon: ImageVector,
  leadingIconDescription: String,
  modifier: Modifier = Modifier
) {
  val colors = EvaTheme.colors
  ElevatedAssistChip(
    modifier = modifier,
    onClick = onClick,
    enabled = enabled,
    shape = RectangleShape,
    border = BorderStroke(1.dp, colors.line),
    leadingIcon = {
      Icon(
        imageVector = leadingIcon,
        contentDescription = leadingIconDescription,
        Modifier.size(AssistChipDefaults.IconSize)
      )
    },
    label = label,
    colors = AssistChipDefaults.elevatedAssistChipColors(
      containerColor = colors.panelAlt,
      labelColor = colors.primary,
      leadingIconContentColor = colors.primary,
      trailingIconContentColor = colors.primary,
    ),
    elevation = AssistChipDefaults.elevatedAssistChipElevation(
      elevation = 0.dp,
      pressedElevation = 0.dp
    )
  )
}
