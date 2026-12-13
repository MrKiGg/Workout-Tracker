package com.alveteg.simon.workouts.ui.eva

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Visual catalog of the Eva design system with realistic training data.
 * Captured by EvaCatalogScreenshotTest; not part of the app navigation.
 * Split in two pages so each fits one screenshot without scrolling.
 */
@Composable
fun EvaCatalogPage1(modifier: Modifier = Modifier) {
  EvaTheme {
    val colors = EvaTheme.colors
    val typography = EvaTheme.typography
    Column(
      modifier = modifier
        .fillMaxSize()
        .background(colors.background)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Text(
        text = "EVA DESIGN SYSTEM",
        style = typography.display,
        color = colors.primary
      )
      Text(
        text = "ORIGINAL THEME // 設計目録",
        style = typography.label,
        color = colors.textSecondary
      )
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
          fraction = 0.75f,
          label = "Weekly Synchro Ratio",
          japanese = "週間同期率"
        )
        Spacer(Modifier.height(10.dp))
        TelemetryBar(
          fraction = 0.4f,
          label = "Session Volume",
          japanese = "総負荷",
          alert = false
        )
      }
      EvaTimerDisplay(timeText = "01:30")
      EvaAlertBanner(message = "Rest complete - next set")
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        EvaStatusChip(status = EvaStatus.NOMINAL)
        EvaStatusChip(status = EvaStatus.ALERT)
        EvaStatusChip(status = EvaStatus.CRITICAL)
        EvaStatusChip(status = EvaStatus.STANDBY)
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        EvaButton(text = "Start Session", onClick = {})
        EvaButton(
          text = "Abort",
          onClick = {},
          kind = EvaButtonKind.DANGER
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        EvaButton(
          text = "History",
          onClick = {},
          kind = EvaButtonKind.SECONDARY
        )
        EvaButton(text = "Standby", onClick = {}, enabled = false)
      }
    }
  }
}

@Composable
fun EvaCatalogPage2(modifier: Modifier = Modifier) {
  EvaTheme {
    val colors = EvaTheme.colors
    var weight by remember { mutableStateOf("82.5") }
    var reps by remember { mutableIntStateOf(8) }
    var set1Done by remember { mutableStateOf(true) }
    var set2Done by remember { mutableStateOf(false) }
    var unitIndex by remember { mutableIntStateOf(0) }
    Column(
      modifier = modifier
        .fillMaxSize()
        .background(colors.background)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      EvaPanel(
        header = {
          EvaPanelHeader(
            title = "Set Entry",
            japanese = "セット入力",
            code = "SEC-02",
            status = EvaStatus.ALERT
          )
        }
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          EvaNumberField(
            value = weight,
            onValueChange = { weight = it },
            label = "Load",
            unit = "KG",
            modifier = Modifier.weight(1f)
          )
          EvaStepper(
            value = reps.toString(),
            onDecrement = { if (reps > 0) reps-- },
            onIncrement = { reps++ },
            label = "Reps // 回数"
          )
        }
        Spacer(Modifier.height(12.dp))
        EvaSegmentedControl(
          options = listOf("KG", "LB"),
          selectedIndex = unitIndex,
          onSelect = { unitIndex = it }
        )
      }
      EvaChecklistRow(
        title = "Set 1 - Bench Press",
        detail = "10 REPS x 60 KG // RPE 7",
        checked = set1Done,
        onCheckedChange = { set1Done = it }
      )
      EvaChecklistRow(
        title = "Set 2 - Bench Press",
        detail = "8 REPS x 70 KG // RPE 8",
        checked = set2Done,
        onCheckedChange = { set2Done = it }
      )
      EvaDataTable(
        headers = listOf("Exercise", "Sets", "Top Set", "Volume"),
        rows = listOf(
          listOf("BENCH PRESS", "3", "80 KG", "1840"),
          listOf("OVERHEAD PRESS", "2", "22.5 KG", "470"),
          listOf("INCLINE DB PRESS", "3", "30 KG", "1260")
        ),
        columnWeights = listOf(2f, 0.7f, 1.1f, 1f)
      )
      EvaEmptyState(
        message = "No sessions recorded in this sector.",
        actionLabel = "New Session",
        onAction = {}
      )
    }
  }
}

@Preview(showBackground = true, backgroundColor = 0xFF050505, widthDp = 411, heightDp = 891)
@Composable
private fun EvaCatalogPage1Preview() {
  EvaCatalogPage1()
}

@Preview(showBackground = true, backgroundColor = 0xFF050505, widthDp = 411, heightDp = 891)
@Composable
private fun EvaCatalogPage2Preview() {
  EvaCatalogPage2()
}
