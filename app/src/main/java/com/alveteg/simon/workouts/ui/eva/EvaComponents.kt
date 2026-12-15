package com.alveteg.simon.workouts.ui.eva

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Panel header shape with a subtle diagonal cut on the top-right corner. */
private val EvaHeaderShape = GenericShape { size, _ ->
  val cut = 14f
  moveTo(0f, 0f)
  lineTo(size.width - cut, 0f)
  lineTo(size.width, cut)
  lineTo(size.width, size.height)
  lineTo(0f, size.height)
  close()
}

enum class EvaStatus { NOMINAL, ALERT, CRITICAL, STANDBY }

/**
 * Base telemetry panel: flat [EvaColorScheme.panel] background, 1dp
 * [EvaColorScheme.line] border, square corners, no shadow.
 */
@Composable
fun EvaPanel(
  modifier: Modifier = Modifier,
  header: (@Composable () -> Unit)? = null,
  contentPadding: Boolean = true,
  content: @Composable ColumnScope.() -> Unit
) {
  val colors = EvaTheme.colors
  Column(
    modifier = modifier
      .background(colors.panel)
      .border(1.dp, colors.line)
  ) {
    if (header != null) {
      header()
      HorizontalDivider(color = colors.line, thickness = 1.dp)
    }
    Column(
      modifier = if (contentPadding) Modifier.padding(12.dp) else Modifier,
      content = content
    )
  }
}

/**
 * Bilingual technical header: English title, optional Japanese accent,
 * and a right-aligned code/status slot. Diagonal cut top-right.
 */
@Composable
fun EvaPanelHeader(
  title: String,
  modifier: Modifier = Modifier,
  japanese: String? = null,
  code: String? = null,
  status: EvaStatus? = null
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(EvaHeaderShape)
      .background(colors.panelAlt)
      .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(width = 4.dp, height = 18.dp)
        .background(colors.primary)
    )
    Spacer(Modifier.width(8.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title.uppercase(),
        style = typography.label,
        color = colors.primary
      )
      if (japanese != null) {
        Text(
          text = japanese,
          style = typography.caption,
          color = colors.textSecondary
        )
      }
    }
    if (code != null) {
      Text(
        text = code,
        style = typography.dataSmall,
        color = colors.textSecondary
      )
      Spacer(Modifier.width(8.dp))
    }
    if (status != null) {
      EvaStatusChip(status = status)
    }
  }
}

/** Status chip; meaning is carried by text, not color alone. */
@Composable
fun EvaStatusChip(
  status: EvaStatus,
  modifier: Modifier = Modifier,
  label: String = status.name
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val accent = when (status) {
    EvaStatus.NOMINAL -> colors.ok
    EvaStatus.ALERT -> colors.primaryBright
    EvaStatus.CRITICAL -> colors.alert
    EvaStatus.STANDBY -> colors.textDisabled
  }
  Row(
    modifier = modifier
      .border(1.dp, accent)
      .padding(horizontal = 6.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(6.dp)
        .background(accent)
    )
    Spacer(Modifier.width(6.dp))
    Text(
      text = label.uppercase(),
      style = typography.caption,
      color = accent
    )
  }
}

/**
 * Segmented telemetry bar. [fraction] must come from real data
 * (0f..1f); it is clamped for display.
 */
@Composable
fun TelemetryBar(
  fraction: Float,
  modifier: Modifier = Modifier,
  label: String? = null,
  japanese: String? = null,
  segments: Int = 20,
  alert: Boolean = false
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val clamped = fraction.coerceIn(0f, 1f)
  val filled = (clamped * segments).toInt()
  val accent = if (alert) colors.alert else colors.primary
  Column(modifier = modifier.fillMaxWidth()) {
    if (label != null) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = label.uppercase(),
          style = typography.label,
          color = colors.textSecondary,
          modifier = Modifier.weight(1f)
        )
        if (japanese != null) {
          Text(
            text = japanese,
            style = typography.caption,
            color = colors.textDisabled
          )
          Spacer(Modifier.width(8.dp))
        }
        Text(
          text = "${(clamped * 100).toInt()}%",
          style = typography.data,
          color = colors.primaryBright,
          fontWeight = FontWeight.Bold
        )
      }
      Spacer(Modifier.height(6.dp))
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      repeat(segments) { index ->
        Box(
          modifier = Modifier
            .weight(1f)
            .height(12.dp)
            .background(if (index < filled) accent else colors.panelAlt)
            .border(1.dp, colors.line)
        )
      }
    }
  }
}

enum class EvaButtonKind { PRIMARY, SECONDARY, DANGER }

@Composable
fun EvaButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  kind: EvaButtonKind = EvaButtonKind.PRIMARY,
  enabled: Boolean = true
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val label: @Composable () -> Unit = {
    Text(text = text.uppercase(), style = typography.label)
  }
  when (kind) {
    EvaButtonKind.PRIMARY -> Button(
      onClick = onClick,
      modifier = modifier.heightIn(min = 48.dp),
      enabled = enabled,
      shape = RectangleShape,
      colors = ButtonDefaults.buttonColors(
        containerColor = colors.primary,
        contentColor = colors.onPrimary,
        disabledContainerColor = colors.panelAlt,
        disabledContentColor = colors.textDisabled
      ),
      content = { label() }
    )
    EvaButtonKind.DANGER -> Button(
      onClick = onClick,
      modifier = modifier.heightIn(min = 48.dp),
      enabled = enabled,
      shape = RectangleShape,
      colors = ButtonDefaults.buttonColors(
        containerColor = colors.alert,
        contentColor = colors.onAlert,
        disabledContainerColor = colors.panelAlt,
        disabledContentColor = colors.textDisabled
      ),
      content = { label() }
    )
    EvaButtonKind.SECONDARY -> OutlinedButton(
      onClick = onClick,
      modifier = modifier.heightIn(min = 48.dp),
      enabled = enabled,
      shape = RectangleShape,
      colors = ButtonDefaults.outlinedButtonColors(
        contentColor = colors.primary,
        disabledContentColor = colors.textDisabled
      ),
      border = androidx.compose.foundation.BorderStroke(
        1.dp,
        if (enabled) colors.primary else colors.line
      ),
      content = { label() }
    )
  }
}

/** Technical numeric input: mono value, uppercase label, unit suffix. */
@Composable
fun EvaNumberField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  unit: String? = null,
  enabled: Boolean = true,
  isError: Boolean = false
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier,
    enabled = enabled,
    isError = isError,
    singleLine = true,
    textStyle = typography.data.copy(color = colors.textPrimary),
    label = {
      Text(text = label.uppercase(), style = typography.caption)
    },
    suffix = if (unit != null) {
      {
        Text(
          text = unit,
          style = typography.dataSmall,
          color = colors.textSecondary
        )
      }
    } else {
      null
    },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    colors = OutlinedTextFieldDefaults.colors(
      focusedBorderColor = colors.primary,
      unfocusedBorderColor = colors.line,
      errorBorderColor = colors.alert,
      focusedLabelColor = colors.primary,
      unfocusedLabelColor = colors.textSecondary,
      errorLabelColor = colors.alert,
      cursorColor = colors.primaryBright,
      focusedContainerColor = colors.panel,
      unfocusedContainerColor = colors.panel,
      disabledContainerColor = colors.panel,
      disabledBorderColor = colors.line,
      disabledLabelColor = colors.textDisabled,
      disabledTextColor = colors.textDisabled
    )
  )
}

/** Console-style - value + stepper. */
@Composable
fun EvaStepper(
  value: String,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  modifier: Modifier = Modifier,
  label: String? = null,
  unit: String? = null,
  enabled: Boolean = true
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Column(modifier = modifier) {
    if (label != null) {
      Text(
        text = label.uppercase(),
        style = typography.caption,
        color = colors.textSecondary
      )
      Spacer(Modifier.height(4.dp))
    }
    Row(
      modifier = Modifier.border(1.dp, colors.line),
      verticalAlignment = Alignment.CenterVertically
    ) {
      StepperButton(text = "-", enabled = enabled, onClick = onDecrement)
      Box(
        modifier = Modifier
          .background(colors.panel)
          .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = if (unit != null) "$value $unit" else value,
          style = typography.data,
          color = if (enabled) colors.textPrimary else colors.textDisabled,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center
        )
      }
      StepperButton(text = "+", enabled = enabled, onClick = onIncrement)
    }
  }
}

@Composable
private fun StepperButton(text: String, enabled: Boolean, onClick: () -> Unit) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Box(
    modifier = Modifier
      .size(48.dp)
      .background(colors.panelAlt)
      .clickable(enabled = enabled, onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text,
      style = typography.data,
      color = if (enabled) colors.primary else colors.textDisabled,
      fontWeight = FontWeight.Bold
    )
  }
}

/** Combat-checklist row: completed / pending set or task. */
@Composable
fun EvaChecklistRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  detail: String? = null,
  enabled: Boolean = true
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(if (checked) colors.panelAlt else colors.panel)
      .border(1.dp, if (checked) colors.ok else colors.line)
      .clickable(enabled = enabled) { onCheckedChange(!checked) }
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(22.dp)
        .background(if (checked) colors.ok else Color.Transparent)
        .border(1.dp, if (checked) colors.ok else colors.textSecondary),
      contentAlignment = Alignment.Center
    ) {
      if (checked) {
        Icon(
          imageVector = Icons.Filled.Check,
          contentDescription = null,
          tint = colors.onOk,
          modifier = Modifier.size(16.dp)
        )
      }
    }
    Spacer(Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = typography.body,
        color = when {
          !enabled -> colors.textDisabled
          checked -> colors.textSecondary
          else -> colors.textPrimary
        }
      )
      if (detail != null) {
        Text(
          text = detail,
          style = typography.dataSmall,
          color = colors.textSecondary
        )
      }
    }
    Text(
      text = if (checked) "COMPLETE // 完了" else "PENDING // 待機",
      style = typography.caption,
      color = if (checked) colors.ok else colors.textDisabled
    )
  }
}

/** Sector telemetry table: mono header + rows. */
@Composable
fun EvaDataTable(
  headers: List<String>,
  rows: List<List<String>>,
  modifier: Modifier = Modifier,
  columnWeights: List<Float>? = null
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val weights = columnWeights ?: List(headers.size) { 1f }
  Column(
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, colors.line)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(colors.panelAlt)
        .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
      headers.forEachIndexed { index, header ->
        Text(
          text = header.uppercase(),
          style = typography.caption,
          color = colors.primary,
          modifier = Modifier.weight(weights.getOrElse(index) { 1f })
        )
      }
    }
    rows.forEachIndexed { rowIndex, row ->
      HorizontalDivider(color = colors.line, thickness = 1.dp)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(if (rowIndex % 2 == 0) colors.panel else colors.panelAlt)
          .padding(horizontal = 8.dp, vertical = 6.dp)
      ) {
        row.forEachIndexed { index, cell ->
          Text(
            text = cell,
            style = typography.dataSmall,
            color = colors.textPrimary,
            modifier = Modifier.weight(weights.getOrElse(index) { 1f })
          )
        }
      }
    }
  }
}

/**
 * Rest/active countdown display, styled after Jefe's EVA-UI reference:
 * seven-segment digits in timerYellow (#F8EF18) with faint ghost
 * segments, Japanese header left / English right, orange-to-green
 * gradient bar on top and a yellow panel border. Alert (final seconds)
 * switches digits, header and border to the alert red; paused dims the
 * yellow instead of going grey so the clock keeps its identity.
 * [timeText] is preformatted by the caller (e.g. "1:30", "5:40:00").
 */
@Composable
fun EvaTimerDisplay(
  timeText: String,
  modifier: Modifier = Modifier,
  label: String = "ACTIVE TIME REMAINING",
  japanese: String = "活動限界まで",
  alert: Boolean = false,
  running: Boolean = true
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val accent = when {
    alert -> colors.alert
    running -> colors.timerYellow
    else -> colors.timerYellow.copy(alpha = 0.45f)
  }
  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(colors.panel)
      .border(1.dp, accent)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .background(
          Brush.horizontalGradient(
            listOf(colors.primary, colors.timerYellow, colors.ok)
          )
        )
    )
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = japanese,
          style = typography.title,
          color = accent
        )
        Spacer(Modifier.weight(1f))
        Text(
          text = label,
          style = typography.label,
          color = accent,
          textAlign = TextAlign.End
        )
      }
      Spacer(Modifier.height(6.dp))
      EvaSevenSegmentText(
        text = timeText,
        color = accent,
        ghostColor = colors.timerGhost,
        contentDescription = "$label $timeText"
      )
      Spacer(Modifier.height(8.dp))
      EvaStatusChip(
        status = when {
          alert -> EvaStatus.CRITICAL
          running -> EvaStatus.NOMINAL
          else -> EvaStatus.STANDBY
        },
        label = when {
          alert -> "TIME EXPIRED"
          running -> "COUNTING"
          else -> "PAUSED"
        }
      )
    }
  }
}

/** Full-width alarm banner. */
@Composable
fun EvaAlertBanner(
  message: String,
  modifier: Modifier = Modifier,
  japanese: String? = "警告"
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(colors.alert)
      .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = "▲",
      style = typography.data,
      color = colors.onAlert,
      fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.width(8.dp))
    Text(
      text = message.uppercase(),
      style = typography.label,
      color = colors.onAlert,
      modifier = Modifier.weight(1f)
    )
    if (japanese != null) {
      Text(
        text = japanese,
        style = typography.label,
        color = colors.onAlert
      )
    }
  }
}

/** Mode selector: bordered segments, selected one filled orange. */
@Composable
fun EvaSegmentedControl(
  options: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Row(
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, colors.line)
  ) {
    options.forEachIndexed { index, option ->
      val selected = index == selectedIndex
      Box(
        modifier = Modifier
          .weight(1f)
          .background(
            when {
              selected && enabled -> colors.primary
              selected -> colors.panelAlt
              else -> colors.panel
            }
          )
          .heightIn(min = 48.dp)
          .clickable(enabled = enabled) { onSelect(index) }
          .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = option.uppercase(),
          style = typography.label,
          color = when {
            selected && enabled -> colors.onPrimary
            enabled -> colors.textSecondary
            else -> colors.textDisabled
          }
        )
      }
      if (index < options.lastIndex) {
        Box(
          modifier = Modifier
            .width(1.dp)
            .height(48.dp)
            .background(colors.line)
        )
      }
    }
  }
}

/** No-signal empty state with optional action. */
@Composable
fun EvaEmptyState(
  message: String,
  modifier: Modifier = Modifier,
  title: String = "NO SIGNAL // 信号なし",
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(colors.panel)
      .border(1.dp, colors.line)
      .padding(horizontal = 16.dp, vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = title,
      style = typography.headline,
      color = colors.textDisabled,
      textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(8.dp))
    Text(
      text = message,
      style = typography.bodySmall,
      color = colors.textSecondary,
      textAlign = TextAlign.Center
    )
    if (actionLabel != null && onAction != null) {
      Spacer(Modifier.height(16.dp))
      EvaButton(text = actionLabel, onClick = onAction)
    }
  }
}

@Preview(showBackground = true, backgroundColor = 0xFF050505, widthDp = 411)
@Composable
private fun EvaComponentsPreview() {
  EvaTheme {
    Column(
      modifier = Modifier
        .background(EvaTheme.colors.background)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      EvaPanel(
        header = {
          EvaPanelHeader(
            title = "Session Telemetry",
            japanese = "セッション情報",
            code = "SEC-01",
            status = EvaStatus.NOMINAL
          )
        }
      ) {
        TelemetryBar(
          fraction = 0.65f,
          label = "Synchro Ratio",
          japanese = "同期率"
        )
      }
      EvaTimerDisplay(timeText = "01:30")
      EvaAlertBanner(message = "Rest complete - next set")
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        EvaButton(text = "Start", onClick = {})
        EvaButton(text = "Abort", onClick = {}, kind = EvaButtonKind.DANGER)
        EvaButton(text = "Standby", onClick = {}, enabled = false)
      }
    }
  }
}
