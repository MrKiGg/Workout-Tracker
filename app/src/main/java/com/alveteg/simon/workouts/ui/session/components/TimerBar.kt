package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.timer.toTimerString
import com.alveteg.simon.workouts.ui.TimerState
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import com.alveteg.simon.workouts.ui.eva.EvaTimerDisplay
import com.alveteg.simon.workouts.ui.eva.TelemetryBar
import com.alveteg.simon.workouts.ui.session.SessionEvent
import com.alveteg.simon.workouts.utils.Event

/**
 * Eva rest timer: ACTIVE TIME REMAINING countdown, segmented energy bar
 * draining with the remaining fraction, red alert in the final 10 seconds.
 * Controls are exactly the ones the timer service already supports:
 * -15s, +15s, reset and pause/resume.
 */
@Composable
fun TimerBar(
  modifier: Modifier = Modifier,
  timerState: TimerState,
  onEvent: (Event) -> Unit
) {
  val colors = EvaTheme.colors
  val timerTime = timerState.time
  val timerRunning = timerState.running
  val timerMaxTime = timerState.maxTime
  val timerTimeText =
    if (timerTime > 0L) timerTime.toTimerString() else timerMaxTime.toTimerString()
  val alert = timerRunning && timerTime in 1..10_000L
  val fraction = if (timerMaxTime > 0L) {
    (timerTime.toFloat() / timerMaxTime.toFloat()).coerceIn(0f, 1f)
  } else {
    0f
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(colors.background)
      .border(1.dp, if (alert) colors.alert else colors.line)
      .padding(8.dp)
  ) {
    EvaTimerDisplay(
      timeText = timerTimeText,
      alert = alert,
      running = timerRunning
    )
    if (timerMaxTime > 0L) {
      Spacer(Modifier.height(8.dp))
      TelemetryBar(
        fraction = fraction,
        segments = 20,
        alert = alert
      )
    }
    Spacer(Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      TimerControlButton(
        icon = Icons.Filled.Remove,
        label = "15S",
        contentDescription = "Decrease time by 15 seconds",
        modifier = Modifier.weight(1f)
      ) { onEvent(SessionEvent.TimerDecreased) }
      TimerControlButton(
        icon = Icons.Filled.Add,
        label = "15S",
        contentDescription = "Increase time by 15 seconds",
        modifier = Modifier.weight(1f)
      ) { onEvent(SessionEvent.TimerIncreased) }
      TimerControlButton(
        icon = Icons.Filled.Refresh,
        label = "RESET",
        contentDescription = "Reset timer",
        modifier = Modifier.weight(1f)
      ) { onEvent(SessionEvent.TimerReset) }
      TimerControlButton(
        icon = if (timerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
        label = if (timerRunning) "PAUSE" else "START",
        contentDescription = if (timerRunning) "Pause timer" else "Start timer",
        primary = true,
        alert = alert,
        modifier = Modifier.weight(1.4f)
      ) { onEvent(SessionEvent.TimerToggled) }
    }
  }
}

@Composable
private fun TimerControlButton(
  icon: ImageVector,
  label: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
  primary: Boolean = false,
  alert: Boolean = false,
  onClick: () -> Unit
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val container = when {
    primary && alert -> colors.alert
    primary -> colors.primary
    else -> colors.panelAlt
  }
  val content = when {
    primary && alert -> colors.onAlert
    primary -> colors.onPrimary
    else -> colors.primary
  }
  Row(
    modifier = modifier
      .height(48.dp)
      .background(container)
      .border(1.dp, if (primary) container else colors.line)
      .clickable { onClick() }
      .padding(horizontal = 6.dp),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = content,
      modifier = Modifier.size(20.dp)
    )
    Spacer(Modifier.width(4.dp))
    Text(
      text = label,
      style = typography.caption,
      color = content
    )
  }
}
