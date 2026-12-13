package com.alveteg.simon.workouts.ui.exercisepicker

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.alveteg.simon.workouts.db.Equipment
import com.alveteg.simon.workouts.db.MuscleGroup
import com.alveteg.simon.workouts.db.entities.Exercise
import com.alveteg.simon.workouts.db.entities.ExerciseWithSessionCount
import com.alveteg.simon.workouts.ui.eva.EvaButton
import com.alveteg.simon.workouts.ui.eva.EvaEmptyState
import com.alveteg.simon.workouts.ui.eva.EvaStatus
import com.alveteg.simon.workouts.ui.eva.EvaStatusChip
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import com.alveteg.simon.workouts.ui.exercisepicker.components.ExerciseCard
import com.alveteg.simon.workouts.ui.exercisepicker.components.FilterSection
import com.alveteg.simon.workouts.ui.session.components.ExerciseBottomSheet
import com.alveteg.simon.workouts.utils.Event
import com.alveteg.simon.workouts.utils.UiEvent

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun ExercisePickerScreen(
  navController: NavController,
  sharedTransitionScope: SharedTransitionScope,
  animatedVisibilityScope: AnimatedVisibilityScope,
  viewModel: PickerViewModel = hiltViewModel()
) {
  val exercises by viewModel.filteredExercises.collectAsState()
  val selectedExercises by viewModel.selectedExercises.collectAsState()
  val muscleFilter by viewModel.muscleFilter.collectAsState()
  val equipmentFilter by viewModel.equipmentFilter.collectAsState()
  val filterSelected by viewModel.filterSelected.collectAsState()
  val searchText by viewModel.searchText.collectAsState()

  val uriHandler = LocalUriHandler.current
  val filterActive = equipmentFilter.isNotEmpty() || muscleFilter.isNotEmpty()
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography

  LaunchedEffect(Unit) {
    viewModel.uiEvent.collect { event ->
      when (event) {
        is UiEvent.OpenWebsite -> {
          uriHandler.openUri(event.url)
        }

        else -> Unit
      }
    }
  }

  var openFilterSheet by rememberSaveable { mutableStateOf(false) }
  var openExerciseBottomSheet by rememberSaveable { mutableStateOf<Exercise?>(null) }
  var skipPartiallyExpanded by rememberSaveable { mutableStateOf(false) }
  val filterSheetState =
    rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)
  val exerciseBottomSheetState =
    rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)

  if (openFilterSheet) {
    ModalBottomSheet(
      sheetState = filterSheetState,
      onDismissRequest = { openFilterSheet = false },
      shape = RectangleShape,
      containerColor = colors.panel,
      contentColor = colors.textPrimary,
      contentWindowInsets = { WindowInsets(0, 8, 0, 8) },
      dragHandle = {}
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(width = 4.dp, height = 22.dp)
              .background(colors.primary)
          )
          Spacer(Modifier.width(8.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "FILTER // 絞込",
              style = typography.title,
              color = colors.textPrimary
            )
            Text(
              text = if (filterActive) {
                "${muscleFilter.size + equipmentFilter.size} ACTIVE // 適用中"
              } else {
                "NO FILTERS ACTIVE // 未適用"
              },
              style = typography.caption,
              color = colors.textSecondary
            )
          }
          Box(
            modifier = Modifier
              .size(48.dp)
              .border(1.dp, if (filterActive) colors.primary else colors.line)
              .clickable(enabled = filterActive) {
                viewModel.onEvent(PickerEvent.DeselectFilters)
              },
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Clear filter selection",
              tint = if (filterActive) colors.primary else colors.textDisabled
            )
          }
        }
        FilterSection(
          title = "Muscle Group",
          japanese = "筋群",
          filterOptions = MuscleGroup.getAllMuscleGroups().sorted(),
          onFilterClicked = { viewModel.onEvent(PickerEvent.ToggleSelectMuscle(it)) },
          selectedFilterOptions = muscleFilter
        )
        FilterSection(
          title = "Equipment",
          japanese = "器具",
          filterOptions = Equipment.getAllEquipment().sorted(),
          onFilterClicked = { viewModel.onEvent(PickerEvent.ToggleSelectEquipment(it)) },
          selectedFilterOptions = equipmentFilter
        )
        EvaButton(
          text = "Close // 閉じる",
          onClick = { openFilterSheet = false },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
        )
        Spacer(Modifier.height(8.dp))
      }
    }
  }

  if (openExerciseBottomSheet != null) {
    val exercise = remember(exercises, openExerciseBottomSheet) {
      exercises.find { it.exercise.id == openExerciseBottomSheet?.id }!!
    }
    ExerciseBottomSheet(
      exercise = exercise.exercise,
      onDismissRequest = { openExerciseBottomSheet = null },
      getSetHistory = viewModel::getHistoryForExercise,
      onEvent = viewModel::onEvent,
      sheetState = exerciseBottomSheetState,
    )
  }

  with(sharedTransitionScope) {
    ExercisePickerContent(
      exercises = exercises,
      selectedExercises = selectedExercises,
      muscleFilter = muscleFilter,
      equipmentFilter = equipmentFilter,
      filterSelected = filterSelected,
      searchText = searchText,
      onEvent = viewModel::onEvent,
      onOpenFilterSheet = { openFilterSheet = true },
      onExerciseLongClick = { openExerciseBottomSheet = it },
      onConfirmSelection = {
        viewModel.onEvent(PickerEvent.AddExercises)
        navController.popBackStack()
      },
      scaffoldModifier = Modifier.sharedBounds(
        sharedContentState = sharedTransitionScope.rememberSharedContentState(key = "exercisePicker"),
        animatedVisibilityScope = animatedVisibilityScope,
        clipInOverlayDuringTransition = OverlayClip(
          clipShape = MaterialTheme.shapes.large
        )
      )
    )
  }
}

/**
 * Eva exercise picker: SELECT EXERCISE header with selection counter,
 * console search, filter access with active-filter chips, technical
 * exercise rows and a full-width CONFIRM action. Selection, search,
 * filters and long-press detail behave exactly as before.
 */
@Composable
fun ExercisePickerContent(
  exercises: List<ExerciseWithSessionCount>,
  selectedExercises: List<Exercise>,
  muscleFilter: List<String>,
  equipmentFilter: List<String>,
  filterSelected: Boolean,
  searchText: String,
  onEvent: (Event) -> Unit,
  onOpenFilterSheet: () -> Unit,
  onExerciseLongClick: (Exercise) -> Unit,
  onConfirmSelection: () -> Unit,
  scaffoldModifier: Modifier = Modifier
) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val controller = LocalSoftwareKeyboardController.current
  val activeFilters = muscleFilter + equipmentFilter
  val filterActive = activeFilters.isNotEmpty()

  val lazyListState = rememberLazyListState()

  LaunchedEffect(muscleFilter, equipmentFilter, searchText, filterSelected) {
    lazyListState.scrollToItem(0)
  }

  Scaffold(
    modifier = scaffoldModifier,
    containerColor = colors.background,
    topBar = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(colors.background)
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(width = 4.dp, height = 30.dp)
              .background(colors.primary)
          )
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "SELECT EXERCISE",
              style = typography.headline,
              color = colors.textPrimary,
              maxLines = 1
            )
            Text(
              text = "種目選択 // ${exercises.size} ENTRIES",
              style = typography.caption,
              color = colors.textSecondary
            )
          }
          EvaStatusChip(
            status = if (selectedExercises.isNotEmpty()) {
              EvaStatus.ALERT
            } else {
              EvaStatus.STANDBY
            },
            label = "${selectedExercises.size} SELECTED"
          )
        }

        OutlinedTextField(
          value = searchText,
          onValueChange = { onEvent(PickerEvent.UpdateSearchText(it)) },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          shape = RectangleShape,
          textStyle = typography.data.copy(color = colors.textPrimary),
          placeholder = {
            Text(
              text = "SEARCH // 検索",
              style = typography.data,
              color = colors.textDisabled
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Default.Search,
              contentDescription = null,
              tint = colors.primary
            )
          },
          trailingIcon = if (searchText.isNotEmpty()) {
            {
              IconButton(
                onClick = { onEvent(PickerEvent.UpdateSearchText("")) },
                modifier = Modifier.size(48.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Clear,
                  contentDescription = "Clear search.",
                  tint = colors.textSecondary
                )
              }
            }
          } else {
            null
          },
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.line,
            cursorColor = colors.primaryBright,
            focusedContainerColor = colors.panel,
            unfocusedContainerColor = colors.panel
          )
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .background(if (filterActive) colors.panelAlt else colors.panel)
              .border(1.dp, if (filterActive) colors.primary else colors.line)
              .clickable { onOpenFilterSheet() }
              .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.FilterList,
                contentDescription = null,
                tint = if (filterActive) colors.primary else colors.textSecondary,
                modifier = Modifier.size(18.dp)
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = if (filterActive) {
                  "FILTER // 絞込 · ${activeFilters.size}"
                } else {
                  "FILTER // 絞込"
                },
                style = typography.label,
                color = if (filterActive) colors.primary else colors.textSecondary
              )
            }
          }
          Box(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .background(if (filterSelected) colors.primary else colors.panel)
              .border(1.dp, if (filterSelected) colors.primary else colors.line)
              .clickable(enabled = selectedExercises.isNotEmpty()) {
                onEvent(PickerEvent.FilterSelected)
              }
              .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "SELECTED ONLY // ${selectedExercises.size}",
              style = typography.label,
              color = when {
                filterSelected -> colors.onPrimary
                selectedExercises.isNotEmpty() -> colors.textSecondary
                else -> colors.textDisabled
              }
            )
          }
        }

        if (filterActive) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            muscleFilter.forEach { muscle ->
              ActiveFilterChip(label = muscle) {
                onEvent(PickerEvent.ToggleSelectMuscle(muscle))
              }
            }
            equipmentFilter.forEach { equipment ->
              ActiveFilterChip(label = equipment) {
                onEvent(PickerEvent.ToggleSelectEquipment(equipment))
              }
            }
          }
        }
      }
    },
    bottomBar = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(colors.background)
          .padding(horizontal = 16.dp, vertical = 12.dp)
      ) {
        EvaButton(
          text = if (selectedExercises.isNotEmpty()) {
            "Confirm // 決定 · ${selectedExercises.size} selected"
          } else {
            "Confirm // 決定"
          },
          onClick = {
            controller?.hide()
            onConfirmSelection()
          },
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
        )
      }
    }
  ) { innerPadding ->
    if (exercises.isEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 16.dp, vertical = 12.dp)
      ) {
        EvaEmptyState(
          title = "NO MATCH // 該当なし",
          message = when {
            searchText.isNotBlank() -> "No exercise matches \"$searchText\" in this sector."
            filterActive -> "No exercise matches the active filters."
            filterSelected -> "No exercises selected yet."
            else -> "No exercises recorded in this sector."
          },
          actionLabel = when {
            searchText.isNotBlank() -> "Clear search // 消去"
            filterActive -> "Clear filters // 消去"
            else -> null
          },
          onAction = when {
            searchText.isNotBlank() -> {
              { onEvent(PickerEvent.UpdateSearchText("")) }
            }
            filterActive -> {
              { onEvent(PickerEvent.DeselectFilters) }
            }
            else -> null
          }
        )
      }
    } else {
      LazyColumn(
        state = lazyListState,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        items(exercises, key = { it.exercise.id }) {
          val selected = selectedExercises.contains(it.exercise)
          ExerciseCard(
            exerciseWithSessionCount = it,
            selected = selected,
            modifier = Modifier.animateItem(),
            onLongClick = { onExerciseLongClick(it.exercise) }
          ) {
            onEvent(PickerEvent.ToggleSelectExercise(it.exercise))
          }
        }
      }
    }
  }
}

/** Removable active-filter chip; tapping toggles that filter off. */
@Composable
private fun ActiveFilterChip(label: String, onRemove: () -> Unit) {
  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  Row(
    modifier = Modifier
      .heightIn(min = 48.dp)
      .background(colors.panelAlt)
      .border(1.dp, colors.primary)
      .clickable { onRemove() }
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = label.uppercase(),
      style = typography.label,
      color = colors.primary
    )
    Spacer(Modifier.width(8.dp))
    Icon(
      imageVector = Icons.Default.Clear,
      contentDescription = "Remove $label filter",
      tint = colors.primary,
      modifier = Modifier.size(16.dp)
    )
  }
}
