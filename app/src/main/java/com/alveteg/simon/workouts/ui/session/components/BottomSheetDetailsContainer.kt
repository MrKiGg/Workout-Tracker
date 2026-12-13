package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import java.util.Locale

/** Titled section inside a bottom sheet, Eva technical label style. */
@Composable
fun BottomSheetDetailsContainer(
  text: String = "",
  modifier: Modifier = Modifier,
  titleInset: Dp = 0.dp,
  content: @Composable () -> Unit
) {
  val colors = EvaTheme.colors
  Column(
    modifier = modifier,
  ) {
    if (text.isNotEmpty()) {
      Text(
        text = text.uppercase(Locale.ENGLISH),
        style = EvaTheme.typography.label,
        color = colors.primary,
        modifier = Modifier.padding(horizontal = titleInset)
      )
    }
    content()
  }
}
