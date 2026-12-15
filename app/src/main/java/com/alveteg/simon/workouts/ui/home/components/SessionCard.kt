package com.alveteg.simon.workouts.ui.home.components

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.alveteg.simon.workouts.db.MuscleGroup
import com.alveteg.simon.workouts.db.entities.Session
import com.alveteg.simon.workouts.ui.SessionWrapper
import com.alveteg.simon.workouts.ui.eva.EvaStatus
import com.alveteg.simon.workouts.ui.eva.EvaStatusChip
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import java.time.Duration
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Eva session-log entry: mono date block, muscle-group title, real
 * duration/start time and a COMPLETED / IN PROGRESS status chip derived
 * from [Session.end] (null = still in progress). When [onRepeat] is
 * given, a REPEAT action under the entry starts a new session copying
 * this one's structure; tapping it does not open this session.
 */
@Composable
fun SessionCard(
  sessionWrapper: SessionWrapper,
  modifier: Modifier = Modifier,
  dateModifier: Modifier = Modifier,
  titleModifier: Modifier = Modifier,
  onRepeat: (() -> Unit)? = null,
  onClick: () -> Unit
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val session = sessionWrapper.session
  val muscleGroups = sessionWrapper.muscleGroups
  val muscleTitle = if (muscleGroups.isNotEmpty()) {
    muscleGroups[0].uppercase(Locale.ENGLISH)
  } else {
    "UNTITLED SESSION"
  }
  val muscleSubtitle = muscleGroups.drop(1).take(3)
    .joinToString(", ") { it.uppercase(Locale.ENGLISH) }
  val inProgress = session.end == null
  val startTime = session.start.format(
    DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
  )
  val durationLabel = session.end?.let { end ->
    val minutes = Duration.between(session.start, end).toMinutes()
    if (minutes >= 0) "$minutes MIN" else null
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(if (inProgress) colors.panelAlt else colors.panel)
      .border(1.dp, if (inProgress) colors.primary else colors.line)
  ) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(width = 4.dp, height = 40.dp)
        .background(if (inProgress) colors.primaryBright else colors.line)
    )
    Spacer(Modifier.width(12.dp))
    SessionDate(session, dateModifier)
    Spacer(Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = muscleTitle,
        style = typography.title,
        color = colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = titleModifier
      )
      if (muscleSubtitle.isNotEmpty()) {
        Text(
          text = muscleSubtitle,
          style = typography.caption,
          color = colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      Spacer(Modifier.height(2.dp))
      Text(
        text = listOfNotNull(
          "OP-${session.sessionId.toString().padStart(3, '0')}",
          startTime,
          durationLabel
        ).joinToString(" // "),
        style = typography.dataSmall,
        color = colors.textDisabled,
        fontWeight = FontWeight.Bold
      )
    }
    Spacer(Modifier.width(8.dp))
    EvaStatusChip(
      status = if (inProgress) EvaStatus.ALERT else EvaStatus.NOMINAL,
      label = if (inProgress) "IN PROGRESS" else "COMPLETED"
    )
  }
  if (onRepeat != null) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
      horizontalArrangement = Arrangement.End
    ) {
      Box(
        modifier = Modifier
          .height(40.dp)
          .border(1.dp, colors.primary)
          .clickable { onRepeat() }
          .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "REPEAT // 繰返",
          style = typography.label,
          color = colors.primary,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
  }
}

@Preview(showBackground = true, backgroundColor = 0xFF050505, widthDp = 411)
@Composable
fun SessionCardPreview() {
  EvaTheme {
    Column(
      modifier = Modifier
        .background(EvaTheme.colors.background)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      SessionCard(
        SessionWrapper(
          session = Session(sessionId = 7L, end = null),
          muscleGroups = listOf(
            MuscleGroup.BACK, MuscleGroup.HIPS, MuscleGroup.CALVES,
            MuscleGroup.CHEST, MuscleGroup.HAMSTRINGS
          )
        ),
        onRepeat = {},
        onClick = {}
      )
    }
  }
}
