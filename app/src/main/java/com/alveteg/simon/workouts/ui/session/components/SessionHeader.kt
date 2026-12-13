package com.alveteg.simon.workouts.ui.session.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alveteg.simon.workouts.ui.SessionWrapper
import com.alveteg.simon.workouts.ui.TimerState
import com.alveteg.simon.workouts.ui.eva.EvaStatus
import com.alveteg.simon.workouts.ui.eva.EvaStatusChip
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import com.alveteg.simon.workouts.ui.home.components.SessionDate
import com.alveteg.simon.workouts.utils.ScaleAndSlideHorizontallyVisibility
import com.alveteg.simon.workouts.utils.ScaleVisibility
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Eva session header: operation code + date, muscle-group title, ACTIVE /
 * SESSION CLOSED status, and the existing actions (terminate/lock/edit,
 * delete, timer visibility, start/end time) as bordered Eva controls.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SessionHeader(
  sessionWrapper: SessionWrapper,
  screenUnlocked: Boolean,
  muscleGroups: List<String>,
  onDeleteSession: () -> Unit,
  onEndTime: () -> Unit,
  onStartTime: () -> Unit,
  onToggleEdit: () -> Unit,
  timerState: TimerState,
  timerVisible: Boolean,
  onTimerButtonClick: () -> Unit,
  dateModifier: Modifier = Modifier,
  titleModifier: Modifier = Modifier,
  modifier: Modifier = Modifier
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val session = sessionWrapper.session
  val isActive = session.end == null

  val muscleTitle = muscleGroups.firstOrNull()?.uppercase(Locale.ENGLISH) ?: "SESSION"
  val muscleSubtitle = muscleGroups.drop(1).take(3)
    .joinToString(", ") { it.uppercase(Locale.ENGLISH) }
  val dateLabel = session.start.format(
    DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH)
  )
  val durationLabel = session.end?.let { end ->
    val minutes = Duration.between(session.start, end).toMinutes()
    if (minutes >= 0) "$minutes MIN" else null
  }
  val codeLabel = listOfNotNull(
    "OP-${session.sessionId.toString().padStart(3, '0')}",
    dateLabel,
    durationLabel
  ).joinToString(" // ")

  val iconScale = remember { Animatable(1f) }
  val iconRotation = remember { Animatable(0f) }
  val motionSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
  val coroutineScope = rememberCoroutineScope()

  fun triggerShakeAnimation() {
    coroutineScope.launch {
      iconScale.animateTo(1.05f, animationSpec = motionSpec)
      iconScale.animateTo(1f, animationSpec = motionSpec)
    }
    coroutineScope.launch {
      iconRotation.animateTo(0f, animationSpec = keyframes {
        durationMillis = 200
        5f at 50
        -10f at 150
        0f at 200
      })
    }
  }

  LaunchedEffect(screenUnlocked) {
    iconScale.animateTo(targetValue = 1.02f, animationSpec = motionSpec)
    iconScale.animateTo(1f, animationSpec = motionSpec)
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(top = 12.dp, bottom = 4.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(width = 4.dp, height = 52.dp)
          .background(colors.primary)
      )
      Spacer(Modifier.width(10.dp))
      SessionDate(session = session, modifier = dateModifier)
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = muscleTitle,
          style = typography.headline,
          color = colors.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          autoSize = TextAutoSize.StepBased(
            maxFontSize = typography.headline.fontSize,
            minFontSize = 12.sp
          ),
          modifier = titleModifier
        )
        Text(
          text = if (muscleSubtitle.isNotEmpty()) {
            "訓練 // $muscleSubtitle"
          } else {
            "訓練記録"
          },
          style = typography.caption,
          color = colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        EvaStatusChip(
          status = if (isActive) EvaStatus.ALERT else EvaStatus.NOMINAL,
          label = if (isActive) "ACTIVE // 進行中" else "SESSION CLOSED // 終了"
        )
      }
      Spacer(Modifier.width(8.dp))
      Text(
        text = codeLabel,
        style = typography.dataSmall,
        color = colors.textDisabled,
        fontWeight = FontWeight.Bold
      )
    }
    Spacer(Modifier.height(12.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      HeaderActionButton(
        icon = if (screenUnlocked) Icons.Default.Check else Icons.Default.Edit,
        label = when {
          isActive -> "TERMINATE"
          screenUnlocked -> "LOCK"
          else -> "EDIT"
        },
        contentDescription = "Toggle edit mode.",
        primary = isActive,
        modifier = Modifier
          .weight(1.5f)
          .scale(iconScale.value)
          .rotate(iconRotation.value),
        onClick = onToggleEdit
      )
      ScaleAndSlideHorizontallyVisibility(visible = screenUnlocked) {
        HeaderActionButton(
          icon = Icons.Outlined.Delete,
          label = null,
          contentDescription = "Delete session.",
          danger = true,
          modifier = Modifier.width(48.dp),
          onClick = onDeleteSession
        )
      }
      ScaleVisibility(visible = screenUnlocked) {
        HeaderActionButton(
          icon = Icons.Outlined.Timer,
          label = null,
          contentDescription = "Toggle visibility of timer.",
          highlighted = timerVisible || timerState.running,
          modifier = Modifier.width(48.dp),
          onClick = onTimerButtonClick
        )
      }
      TimeCard(
        label = "START",
        time = session.start,
        modifier = Modifier.weight(1f),
        onClick = {
          if (screenUnlocked) onStartTime() else triggerShakeAnimation()
        }
      )
      TimeCard(
        label = "END",
        time = session.end,
        modifier = Modifier.weight(1f),
        onClick = {
          if (screenUnlocked) onEndTime() else triggerShakeAnimation()
        }
      )
    }
    Spacer(Modifier.height(10.dp))
    HorizontalDivider(color = colors.line, thickness = 1.dp)
  }
}

@Composable
private fun HeaderActionButton(
  icon: ImageVector,
  label: String?,
  contentDescription: String,
  modifier: Modifier = Modifier,
  primary: Boolean = false,
  danger: Boolean = false,
  highlighted: Boolean = false,
  onClick: () -> Unit
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val container = when {
    primary -> colors.primary
    highlighted -> colors.panelAlt
    else -> colors.panel
  }
  val content = when {
    primary -> colors.onPrimary
    danger -> colors.alert
    highlighted -> colors.primaryBright
    else -> colors.primary
  }
  val borderColor = when {
    primary -> colors.primary
    danger -> colors.alert
    highlighted -> colors.primary
    else -> colors.line
  }
  Row(
    modifier = modifier
      .height(48.dp)
      .background(container)
      .border(1.dp, borderColor)
      .clickable { onClick() }
      .padding(horizontal = 8.dp),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = content,
      modifier = Modifier.size(20.dp)
    )
    if (label != null) {
      Spacer(Modifier.width(6.dp))
      Text(
        text = label,
        style = typography.caption,
        color = content,
        maxLines = 1
      )
    }
  }
}

@Composable
fun TimeCard(
  label: String,
  time: LocalDateTime?,
  modifier: Modifier = Modifier,
  onClick: () -> Unit = {}
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val timeString = time?.format(
    DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
  ) ?: "--:--"
  Column(
    modifier = modifier
      .height(48.dp)
      .background(colors.panel)
      .border(1.dp, colors.line)
      .clickable { onClick() }
      .padding(horizontal = 8.dp, vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Text(
      text = label,
      style = typography.caption,
      color = colors.textSecondary
    )
    Text(
      text = timeString,
      style = typography.data,
      color = if (time != null) colors.primaryBright else colors.textDisabled,
      fontWeight = FontWeight.Bold
    )
  }
}
