package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.RectangleShape
import com.alveteg.simon.workouts.ui.eva.EvaButton
import com.alveteg.simon.workouts.ui.eva.EvaButtonKind
import com.alveteg.simon.workouts.ui.eva.EvaTheme

/** Eva-styled destructive confirmation: square panel, red confirm. */
@Composable
fun DeletionAlertDialog(
  onDismiss: () -> Unit,
  onDelete: () -> Unit,
  title: @Composable () -> Unit,
  text: @Composable () -> Unit
) {
  val colors = EvaTheme.colors
  AlertDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      EvaButton(
        text = "DELETE // 削除",
        onClick = onDelete,
        kind = EvaButtonKind.DANGER
      )
    },
    dismissButton = {
      EvaButton(
        text = "CANCEL",
        onClick = onDismiss,
        kind = EvaButtonKind.SECONDARY
      )
    },
    title = title,
    text = text,
    shape = RectangleShape,
    containerColor = colors.panel,
    titleContentColor = colors.alert,
    textContentColor = colors.textSecondary
  )
}
