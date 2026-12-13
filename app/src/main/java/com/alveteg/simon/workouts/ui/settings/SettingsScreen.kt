package com.alveteg.simon.workouts.ui.settings

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alveteg.simon.workouts.db.ResistanceUnit
import com.alveteg.simon.workouts.ui.eva.EvaButton
import com.alveteg.simon.workouts.ui.eva.EvaButtonKind
import com.alveteg.simon.workouts.ui.eva.EvaStatus
import com.alveteg.simon.workouts.ui.eva.EvaStatusChip
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import com.alveteg.simon.workouts.ui.settings.components.InfoBox
import com.alveteg.simon.workouts.ui.settings.components.SegmentedInput
import com.alveteg.simon.workouts.ui.settings.components.SettingsSection
import com.alveteg.simon.workouts.ui.settings.components.StepperInput
import com.alveteg.simon.workouts.ui.theme.AppTheme
import com.alveteg.simon.workouts.utils.Routes
import com.alveteg.simon.workouts.utils.UiEvent
import java.time.LocalDateTime
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
  onNavigate: (UiEvent.Navigate) -> Unit,
  viewModel: SettingsViewModel = hiltViewModel()
) {
  val mContext = LocalContext.current
  val exportLauncher = rememberLauncherForActivityResult(
    contract = CreateDocument("application/octet-stream")
  ) { uri ->
    uri?.let { viewModel.exportDatabase(mContext, it) }
  }

  val importLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    uri?.let { viewModel.importDatabase(mContext, it) }
  }

  val targetFrequency by viewModel.targetFrequency.collectAsStateWithLifecycle()
  val secondaryWeight by viewModel.secondaryMuscleWeight.collectAsStateWithLifecycle()
  val resistanceUnit by viewModel.resistanceUnit.collectAsStateWithLifecycle()
  val appTheme by viewModel.appTheme.collectAsStateWithLifecycle()
  val useDynamicColor by viewModel.useDynamicColor.collectAsStateWithLifecycle()

  LaunchedEffect(key1 = true) {
    viewModel.uiEvent.collect { event ->
      when (event) {
        else -> Unit
      }
    }
  }

  SettingsContent(
    targetFrequency = targetFrequency,
    secondaryWeight = secondaryWeight,
    resistanceUnit = resistanceUnit,
    appTheme = appTheme,
    useDynamicColor = useDynamicColor,
    onBack = { onNavigate(UiEvent.Navigate(Routes.HOME, popBackStack = true)) },
    onResistanceUnitChange = { viewModel.onResistanceUnitChange(it) },
    onTargetFrequencyChange = { viewModel.onTargetFrequencyChange(it) },
    onSecondaryMuscleWeightChange = { viewModel.onSecondaryMuscleWeightChange(it) },
    onThemeChange = { viewModel.onThemeChange(it) },
    onDynamicColorChange = { viewModel.onDynamicColorChange(it) },
    onExportDatabase = { exportLauncher.launch("workout_backup_${LocalDateTime.now()}.db") },
    onImportDatabase = { importLauncher.launch(arrayOf("*/*")) },
    onOpenNotificationSettings = {
      val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, mContext.packageName)
      }
      mContext.startActivity(intent)
    }
  )
}

/**
 * Eva settings: SYSTEM CONFIG header and telemetry panels for training,
 * units, display, data, notifications and about. Theme/dynamic-color
 * preferences are still stored but not applied (Eva Original is fixed),
 * so those controls are shown disabled with a LOCKED readout.
 */
@Composable
fun SettingsContent(
  targetFrequency: Float,
  secondaryWeight: Float,
  resistanceUnit: ResistanceUnit,
  appTheme: AppTheme,
  useDynamicColor: Boolean,
  onBack: () -> Unit,
  onResistanceUnitChange: (ResistanceUnit) -> Unit,
  onTargetFrequencyChange: (Float) -> Unit,
  onSecondaryMuscleWeightChange: (Float) -> Unit,
  onThemeChange: (AppTheme) -> Unit,
  onDynamicColorChange: (Boolean) -> Unit,
  onExportDatabase: () -> Unit,
  onImportDatabase: () -> Unit,
  onOpenNotificationSettings: () -> Unit
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography

  Scaffold(
    containerColor = colors.background,
    topBar = {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(colors.background)
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .border(1.dp, colors.line)
            .background(colors.panel)
            .clickable { onBack() },
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Go back.",
            tint = colors.primary
          )
        }
        Spacer(Modifier.width(12.dp))
        Box(
          modifier = Modifier
            .size(width = 4.dp, height = 30.dp)
            .background(colors.primary)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "SYSTEM CONFIG",
            style = typography.headline,
            color = colors.textPrimary,
            maxLines = 1
          )
          Text(
            text = "設定 // OPERATOR PREFERENCES",
            style = typography.caption,
            color = colors.textSecondary
          )
        }
        EvaStatusChip(status = EvaStatus.NOMINAL)
      }
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      SettingsSection(
        title = "Training",
        japanese = "訓練",
        code = "CFG-01"
      ) {
        StepperInput(
          label = "Target Frequency // 目標",
          description = "Sessions per week you aim to complete. Drives the SYNCHRO RATIO on Home; 0 disables the ratio.",
          value = targetFrequency.roundToInt().toString(),
          unit = "/WK",
          onDecrement = {
            onTargetFrequencyChange(
              (targetFrequency.roundToInt() - 1).coerceIn(0, 7).toFloat()
            )
          },
          onIncrement = {
            onTargetFrequencyChange(
              (targetFrequency.roundToInt() + 1).coerceIn(0, 7).toFloat()
            )
          }
        )
        StepperInput(
          label = "Secondary Muscle Weight // 副筋",
          description = "Importance of secondary muscles relative to primary muscles when calculating muscle usage. Default 0.2.",
          value = "%.1f".format(Locale.US, secondaryWeight),
          onDecrement = {
            onSecondaryMuscleWeightChange(
              ((secondaryWeight * 10).roundToInt() - 1).coerceIn(0, 10) / 10f
            )
          },
          onIncrement = {
            onSecondaryMuscleWeightChange(
              ((secondaryWeight * 10).roundToInt() + 1).coerceIn(0, 10) / 10f
            )
          }
        )
      }

      SettingsSection(
        title = "Units",
        japanese = "単位",
        code = "CFG-02"
      ) {
        SegmentedInput(
          label = "Resistance Unit // 重量単位",
          description = "Unit displayed for weights.",
          options = ResistanceUnit.entries,
          selectedOption = resistanceUnit,
          onOptionSelect = onResistanceUnitChange,
          labelProvider = { it.label.uppercase() }
        )
      }

      SettingsSection(
        title = "Display",
        japanese = "表示",
        code = "CFG-03",
        status = EvaStatus.STANDBY
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(colors.panelAlt)
            .border(1.dp, colors.line)
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "EVA ORIGINAL LOCKED // 固定",
            style = typography.label,
            color = colors.primaryBright,
            modifier = Modifier.weight(1f)
          )
          EvaStatusChip(status = EvaStatus.STANDBY, label = "STANDBY")
        }
        SegmentedInput(
          label = "App Theme // テーマ",
          description = "Stored for later; the Eva Original theme is currently fixed.",
          options = AppTheme.entries,
          selectedOption = appTheme,
          onOptionSelect = onThemeChange,
          labelProvider = { it.label },
          enabled = false
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          SegmentedInput(
            label = "Color Palette // 配色",
            description = "Stored for later; dynamic color is not applied while Eva Original is locked.",
            options = listOf(false, true),
            selectedOption = useDynamicColor,
            onOptionSelect = onDynamicColorChange,
            labelProvider = { if (it) "Dynamic" else "Eva" },
            enabled = false
          )
        }
      }

      SettingsSection(
        title = "Data",
        japanese = "データ",
        code = "CFG-04"
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          EvaButton(
            text = "Export // 出力",
            onClick = onExportDatabase,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 52.dp)
          )
          EvaButton(
            text = "Import // 入力",
            onClick = onImportDatabase,
            kind = EvaButtonKind.SECONDARY,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 52.dp)
          )
        }
        InfoBox(
          text = "WARNING // 警告 — Importing a backup replaces all existing data and cannot be undone. Export a backup first if you are not sure."
        )
      }

      SettingsSection(
        title = "Notifications",
        japanese = "通知",
        code = "CFG-05"
      ) {
        EvaButton(
          text = "Notification Settings // 通知設定",
          onClick = onOpenNotificationSettings,
          kind = EvaButtonKind.SECONDARY,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
        )
      }

      SettingsSection(
        title = "About",
        japanese = "情報",
        code = "CFG-06"
      ) {
        AboutLine(
          label = "BASE SYSTEM",
          value = "Workout Tracker by simonalveteg (github.com/simonalveteg/Workout-Tracker)"
        )
        AboutLine(
          label = "DESIGN LANGUAGE",
          value = "Evangelion UI by ff.bio (MIT), recreated natively in Jetpack Compose"
        )
        AboutLine(
          label = "TYPEFACES",
          value = "Archivo, Archivo Black and JetBrains Mono (SIL OFL 1.1)"
        )
        Text(
          text = "Unofficial fan project. Not affiliated with, endorsed by, or connected to the Evangelion franchise or its rights holders. No official logos or artwork are used.",
          style = typography.bodySmall,
          color = colors.textSecondary
        )
      }

      Spacer(Modifier.height(12.dp))
    }
  }
}

@Composable
private fun AboutLine(label: String, value: String) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Column {
    Text(
      text = label,
      style = typography.caption,
      color = colors.primary
    )
    Text(
      text = value,
      style = typography.bodySmall,
      color = colors.textPrimary
    )
  }
}
