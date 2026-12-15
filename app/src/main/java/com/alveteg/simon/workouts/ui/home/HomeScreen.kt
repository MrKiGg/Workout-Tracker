package com.alveteg.simon.workouts.ui.home

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.alveteg.simon.workouts.ui.SessionWrapper
import com.alveteg.simon.workouts.ui.eva.EvaButton
import com.alveteg.simon.workouts.ui.eva.EvaEmptyState
import com.alveteg.simon.workouts.ui.eva.EvaPanel
import com.alveteg.simon.workouts.ui.eva.EvaPanelHeader
import com.alveteg.simon.workouts.ui.eva.EvaStatus
import com.alveteg.simon.workouts.ui.eva.EvaStatusChip
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import com.alveteg.simon.workouts.ui.eva.TelemetryBar
import com.alveteg.simon.workouts.ui.home.components.SessionCard
import com.alveteg.simon.workouts.utils.UiEvent
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun HomeScreen(
  onNavigate: (UiEvent.Navigate) -> Unit,
  sharedTransitionScope: SharedTransitionScope,
  animatedVisibilityScope: AnimatedVisibilityScope,
  viewModel: HomeViewModel = hiltViewModel()
) {
  val sessions by viewModel.sessions.collectAsState()
  val tagline by viewModel.tagline.collectAsState()
  val greeting = viewModel.greeting
  val weeklySessions by viewModel.sessionsThisWeek.collectAsState()
  val weeklyTarget by viewModel.weeklyTarget.collectAsState()

  LaunchedEffect(true) {
    viewModel.uiEvent.collect { event ->
      when (event) {
        is UiEvent.Navigate -> onNavigate(event)
        else -> Unit
      }
    }
  }

  with(sharedTransitionScope) {
    HomeContent(
      greeting = greeting,
      tagline = tagline,
      sessions = sessions,
      weeklySessions = weeklySessions,
      weeklyTarget = weeklyTarget,
      todayLabel = viewModel.todayLabel,
      onOpenSettings = { viewModel.onEvent(HomeEvent.OpenSettings) },
      onNewSession = { viewModel.onEvent(HomeEvent.NewSession) },
      onSessionClick = { viewModel.onEvent(HomeEvent.SessionClicked(it)) },
      onRepeatSession = { viewModel.onEvent(HomeEvent.RepeatSession(it)) },
      sessionCardModifier = { session ->
        Modifier.sharedBounds(
          sharedContentState = rememberSharedContentState(key = "session-${session.session.sessionId}"),
          animatedVisibilityScope = animatedVisibilityScope
        )
      },
      sessionDateModifier = { session ->
        Modifier.sharedElement(
          sharedContentState = rememberSharedContentState(key = "session-date-${session.session.sessionId}"),
          animatedVisibilityScope = animatedVisibilityScope
        )
      },
      sessionTitleModifier = { session ->
        Modifier.sharedBounds(
          sharedContentState = rememberSharedContentState(key = "session-title-${session.session.sessionId}"),
          animatedVisibilityScope = animatedVisibilityScope,
        )
      }
    )
  }
}

/**
 * Eva Home: technical header, weekly telemetry with a real SYNCHRO RATIO
 * ([weeklySessions] started this week vs the user's [weeklyTarget]
 * preference), session log and START SESSION action.
 */
@Composable
fun HomeContent(
  greeting: String,
  tagline: String,
  sessions: List<SessionWrapper>,
  onOpenSettings: () -> Unit,
  onNewSession: () -> Unit,
  onSessionClick: (SessionWrapper) -> Unit,
  onRepeatSession: (SessionWrapper) -> Unit = {},
  weeklySessions: Int = 0,
  weeklyTarget: Float = 0f,
  todayLabel: String = "",
  sessionCardModifier: @Composable (SessionWrapper) -> Modifier = { Modifier },
  sessionDateModifier: @Composable (SessionWrapper) -> Modifier = { Modifier },
  sessionTitleModifier: @Composable (SessionWrapper) -> Modifier = { Modifier }
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val hasActiveSession = sessions.any { it.session.end == null }

  Scaffold(
    containerColor = colors.background,
    topBar = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(colors.background)
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(width = 4.dp, height = 34.dp)
              .background(colors.primary)
          )
          Spacer(Modifier.size(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "TRAINING LOG",
              style = typography.headline,
              color = colors.textPrimary
            )
            Text(
              text = "訓練記録 // ${greeting.uppercase(Locale.ENGLISH)}",
              style = typography.caption,
              color = colors.textSecondary
            )
          }
          Column(horizontalAlignment = Alignment.End) {
            if (todayLabel.isNotEmpty()) {
              Text(
                text = todayLabel,
                style = typography.dataSmall,
                color = colors.textSecondary
              )
              Spacer(Modifier.height(4.dp))
            }
            EvaStatusChip(
              status = if (hasActiveSession) EvaStatus.ALERT else EvaStatus.NOMINAL,
              label = if (hasActiveSession) "ACTIVE" else "NOMINAL"
            )
          }
          Spacer(Modifier.size(8.dp))
          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
              .size(40.dp)
              .border(1.dp, colors.line)
          ) {
            Icon(
              Icons.Default.Settings,
              contentDescription = "Settings",
              tint = colors.primary
            )
          }
        }
        if (tagline.isNotEmpty()) {
          Spacer(Modifier.height(8.dp))
          Text(
            text = tagline.uppercase(Locale.ENGLISH),
            style = typography.caption,
            color = colors.textDisabled
          )
        }
      }
    }
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .background(colors.background)
        .padding(horizontal = 16.dp),
      contentPadding = innerPadding,
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      item {
        WeeklyTelemetryPanel(
          weeklySessions = weeklySessions,
          weeklyTarget = weeklyTarget,
          totalSessions = sessions.size,
          lastSessionLabel = sessions.firstOrNull()?.let { wrapper ->
            wrapper.session.start.format(
              DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.ENGLISH)
            )
          }
        )
      }
      item {
        EvaButton(
          text = "START SESSION // 開始",
          onClick = onNewSession,
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
        )
      }
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "SESSION LOG // 記録",
            style = typography.label,
            color = colors.primary,
            modifier = Modifier.weight(1f)
          )
          Text(
            text = "${sessions.size} ENTRIES",
            style = typography.dataSmall,
            color = colors.textSecondary
          )
        }
      }
      if (sessions.isEmpty()) {
        item {
          EvaEmptyState(
            message = "No sessions recorded in this sector.",
            actionLabel = "START SESSION // 開始",
            onAction = onNewSession
          )
        }
      } else {
        items(
          items = sessions,
          key = { it.session.sessionId }
        ) { session ->
          SessionCard(
            modifier = sessionCardModifier(session),
            dateModifier = sessionDateModifier(session),
            titleModifier = sessionTitleModifier(session),
            sessionWrapper = session,
            onRepeat = { onRepeatSession(session) }
          ) {
            onSessionClick(session)
          }
        }
      }
      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun WeeklyTelemetryPanel(
  weeklySessions: Int,
  weeklyTarget: Float,
  totalSessions: Int,
  lastSessionLabel: String?
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val hasTarget = weeklyTarget > 0f
  val targetLabel = if (hasTarget) {
    if (weeklyTarget % 1f == 0f) weeklyTarget.roundToInt().toString()
    else weeklyTarget.toString()
  } else {
    "--"
  }

  EvaPanel(
    modifier = Modifier.fillMaxWidth(),
    header = {
      EvaPanelHeader(
        title = "WEEKLY TELEMETRY",
        japanese = "週間記録",
        code = "TARGET $targetLabel/WK"
      )
    }
  ) {
    if (hasTarget) {
      TelemetryBar(
        fraction = weeklySessions / weeklyTarget,
        label = "SYNCHRO RATIO",
        japanese = "同期率"
      )
      Spacer(Modifier.height(12.dp))
    }
    Row(modifier = Modifier.fillMaxWidth()) {
      TelemetryReading(
        label = "THIS WEEK",
        value = if (hasTarget) "$weeklySessions / $targetLabel" else weeklySessions.toString(),
        modifier = Modifier.weight(1f)
      )
      TelemetryReading(
        label = "TOTAL",
        value = totalSessions.toString(),
        modifier = Modifier.weight(1f)
      )
      TelemetryReading(
        label = "LAST SESSION",
        value = lastSessionLabel ?: "--",
        modifier = Modifier.weight(1.4f)
      )
    }
    if (!hasTarget) {
      Spacer(Modifier.height(8.dp))
      Text(
        text = "NO WEEKLY TARGET SET // 目標未設定",
        style = typography.caption,
        color = colors.textDisabled
      )
    }
  }
}

@Composable
private fun TelemetryReading(
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Column(modifier = modifier) {
    Text(
      text = label,
      style = typography.caption,
      color = colors.textSecondary
    )
    Spacer(Modifier.height(2.dp))
    Text(
      text = value,
      style = typography.data,
      color = colors.primaryBright,
      fontWeight = FontWeight.Bold
    )
  }
}
