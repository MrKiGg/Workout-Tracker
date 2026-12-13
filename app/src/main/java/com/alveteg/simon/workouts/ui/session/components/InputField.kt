package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import java.util.Locale

/** Eva-styled numeric input backed by a [TextFieldState]. */
@Composable
fun InputField(
  textFieldState: TextFieldState,
  isValid: Boolean,
  inputTransformation: InputTransformation? = null,
  outputTransformation: OutputTransformation? = null,
  imeAction: ImeAction,
  labelText: String,
  modifier: Modifier = Modifier
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  OutlinedTextField(
    state = textFieldState,
    inputTransformation = inputTransformation,
    outputTransformation = outputTransformation,
    keyboardOptions = KeyboardOptions(
      keyboardType = KeyboardType.Number,
      imeAction = imeAction
    ),
    lineLimits = TextFieldLineLimits.SingleLine,
    isError = isValid,
    shape = RectangleShape,
    textStyle = typography.data.copy(color = colors.textPrimary),
    supportingText = {
      if (isValid) {
        Text(text = "INVALID INPUT // 無効")
      }
    },
    label = {
      Text(
        text = labelText.uppercase(Locale.ENGLISH),
        style = typography.caption
      )
    },
    colors = OutlinedTextFieldDefaults.colors(
      focusedBorderColor = colors.primary,
      unfocusedBorderColor = colors.line,
      errorBorderColor = colors.alert,
      focusedLabelColor = colors.primary,
      unfocusedLabelColor = colors.textSecondary,
      errorLabelColor = colors.alert,
      cursorColor = colors.primaryBright,
      focusedContainerColor = colors.panel,
      unfocusedContainerColor = colors.panel
    ),
    modifier = modifier
  )
}
