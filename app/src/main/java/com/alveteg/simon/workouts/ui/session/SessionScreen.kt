package com.alveteg.simon.workouts.ui.session

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.alveteg.simon.workouts.timer.TimerService
import com.alveteg.simon.workouts.timer.sendTimerAction
import com.alveteg.simon.workouts.ui.ExerciseWrapper
import com.alveteg.simon.workouts.ui.SessionWrapper
import com.alveteg.simon.workouts.ui.SetWrapper
import com.alveteg.simon.workouts.ui.TimerState
import com.alveteg.simon.workouts.ui.datetimedialog.MaterialDialog
import com.alveteg.simon.workouts.ui.eva.EvaEmptyState
import com.alveteg.simon.workouts.ui.eva.EvaPanel
import com.alveteg.simon.workouts.ui.eva.EvaPanelHeader
import com.alveteg.simon.workouts.ui.eva.EvaStatus
import com.alveteg.simon.workouts.ui.eva.EvaTheme
import com.alveteg.simon.workouts.ui.eva.TelemetryBar
import com.alveteg.simon.workouts.ui.datetimedialog.rememberMaterialDialogState
import com.alveteg.simon.workouts.ui.datetimedialog.time.timepicker
import com.alveteg.simon.workouts.ui.session.components.DeletionAlertDialog
import com.alveteg.simon.workouts.ui.session.components.ExerciseBottomSheet
import com.alveteg.simon.workouts.ui.session.components.ExerciseCard
import com.alveteg.simon.workouts.ui.session.components.SessionHeader
import com.alveteg.simon.workouts.ui.session.components.SetBottomSheet
import com.alveteg.simon.workouts.ui.session.components.TimerBar
import com.alveteg.simon.workouts.ui.session.components.hasRecordedData
import com.alveteg.simon.workouts.ui.session.components.TrashBin
import com.alveteg.simon.workouts.utils.Event
import com.alveteg.simon.workouts.utils.ScaleVisibility
import com.alveteg.simon.workouts.utils.UiEvent
import kotlinx.coroutines.channels.Channel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import timber.log.Timber
import java.time.LocalTime

@OptIn(
  ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class,
  ExperimentalSharedTransitionApi::class
)
@Composable
fun SessionScreen(
  sharedTransitionScope: SharedTransitionScope,
  animatedVisibilityScope: AnimatedVisibilityScope,
  onNavigate: (UiEvent.Navigate) -> Unit, viewModel: SessionViewModel = hiltViewModel()
) {
  val uriHandler = LocalUriHandler.current
  val context = LocalContext.current

  var openSetBottomSheet by rememberSaveable { mutableStateOf<SetWrapper?>(null) }
  var openExerciseBottomSheet by rememberSaveable { mutableStateOf<ExerciseWrapper?>(null) }

  LaunchedEffect(true) {
    viewModel.uiEvent.collect { event ->
      Timber.d("UiEvent Received: $event")
      when (event) {
        is UiEvent.OpenWebsite -> {
          uriHandler.openUri(event.url)
        }

        is UiEvent.SetCreated -> {
          openSetBottomSheet = event.set
        }

        is UiEvent.Navigate -> onNavigate(event)
        is UiEvent.ToggleTimer -> context.sendTimerAction(TimerService.Actions.TOGGLE)
        is UiEvent.ResetTimer -> context.sendTimerAction(TimerService.Actions.RESET)
        is UiEvent.IncrementTimer -> context.sendTimerAction(TimerService.Actions.INCREMENT)
        is UiEvent.DecrementTimer -> context.sendTimerAction(TimerService.Actions.DECREMENT)
        else -> Unit
      }
    }
  }

  val sessionWrapper by viewModel.session.collectAsState()
  val exercises by viewModel.exercises.collectAsState()
  val muscleGroups by viewModel.muscleGroups.collectAsState()

  var screenUnlocked by remember(sessionWrapper) { mutableStateOf(false) }
  LaunchedEffect(sessionWrapper) {
    screenUnlocked = sessionWrapper.session.end == null
  }

  var timerState by remember { mutableStateOf(TimerState(0L, false, 0L)) }
  var timerVisible by remember { mutableStateOf(false) }
  LaunchedEffect(timerState.running) {
    if (timerState.running) {
      timerVisible = true
    }
  }

  DisposableEffect(context) {
    val receiver = object : BroadcastReceiver() {
      override fun onReceive(context: Context?, intent: Intent?) {
        intent?.let {
          val newTime = it.getLongExtra(TimerService.Intents.Extras.TIME.toString(), 0L)
          val newRunning =
            it.getBooleanExtra(TimerService.Intents.Extras.IS_RUNNING.toString(), false)
          val newMaxTime = it.getLongExtra(TimerService.Intents.Extras.MAX_TIME.toString(), 0L)

          timerState = TimerState(
            time = newTime, running = newRunning, maxTime = newMaxTime
          )
        }
      }
    }
    ContextCompat.registerReceiver(
      context,
      receiver,
      IntentFilter(TimerService.Intents.STATUS.toString()),
      ContextCompat.RECEIVER_NOT_EXPORTED
    )
    context.sendTimerAction(TimerService.Actions.QUERY)

    onDispose {
      context.unregisterReceiver(receiver)
    }
  }

  var deleteSessionDialog by remember { mutableStateOf(false) }
  if (deleteSessionDialog) {
    DeletionAlertDialog(onDismiss = { deleteSessionDialog = false }, onDelete = {
      viewModel.onEvent(SessionEvent.RemoveSession)
      deleteSessionDialog = false
    }, title = {
      Text(text = "DELETE SESSION // 削除")
    }, text = {
      Text(text = "Are you sure you want to delete this session and all of its contents? This action can not be undone.")
    })
  }

  var deleteExerciseDialog by remember { mutableStateOf<ExerciseWrapper?>(null) }
  if (deleteExerciseDialog != null) {
    DeletionAlertDialog(onDismiss = { deleteExerciseDialog = null }, onDelete = {
      deleteExerciseDialog?.let { viewModel.onEvent(SessionEvent.RemoveExercise(it)) }
      deleteExerciseDialog = null
    }, title = {
      Text(text = "DELETE EXERCISE // 削除")
    }, text = {
      Text(text = "Are you sure you want to delete this exercise and all its sets from the session? This action can not be undone.")
    })
  }

  var deleteSetDialog by remember { mutableStateOf(false) }
  if (deleteSetDialog) {
    DeletionAlertDialog(onDismiss = { deleteSetDialog = false }, onDelete = {
      openSetBottomSheet?.set?.let { viewModel.onEvent(SessionEvent.DeleteSet(it)) }
      deleteSetDialog = false
      openSetBottomSheet = null
    }, title = {
      Text(text = "DELETE SET // 削除")
    }, text = {
      Text(text = "Are you sure you want to delete this set? This action can not be undone.")
    })
  }

  val startTimeDialogState = rememberMaterialDialogState()
  val endTimeDialogState = rememberMaterialDialogState()
  MaterialDialog(
    dialogState = startTimeDialogState, buttons = {
      positiveButton("Ok")
      negativeButton("Cancel")
    }) {
    timepicker(
      initialTime = sessionWrapper.session.start.toLocalTime(),
      is24HourClock = true,
      waitForPositiveButton = true,
      title = "Set start time"
    ) { time ->
      viewModel.onEvent(SessionEvent.SetStartTime(time))
    }
  }
  MaterialDialog(
    dialogState = endTimeDialogState, buttons = {
      positiveButton("Ok")
      negativeButton("Cancel")
    }) {
    timepicker(
      initialTime = LocalTime.now(),
      is24HourClock = true,
      waitForPositiveButton = true,
      title = "Set end time"
    ) { time ->
      viewModel.onEvent(SessionEvent.SetEndTime(time))
      screenUnlocked = false
    }
  }

  var skipPartiallyExpanded by rememberSaveable { mutableStateOf(false) }
  val setBottomSheetState =
    rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)
  val exerciseBottomSheetState =
    rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded)

  if (openSetBottomSheet != null) {
    val setWrapper = remember(exercises, openSetBottomSheet) {
      val updatedExerciseWrapper = exercises.find {
        it.exercise.id == openSetBottomSheet?.exerciseWrapper?.exercise?.id
      }
      val updatedSet = updatedExerciseWrapper?.sets?.find {
        it.setId == openSetBottomSheet?.set?.setId
      }
      if (updatedExerciseWrapper != null && updatedSet != null) {
        SetWrapper(set = updatedSet, exerciseWrapper = updatedExerciseWrapper)
      } else {
        openSetBottomSheet!!
      }
    }

    SetBottomSheet(
      setWrapper = setWrapper,
      sheetState = setBottomSheetState,
      onDeleteSet = { deleteSetDialog = true },
      onEvent = viewModel::onEvent,
    ) { openSetBottomSheet = null }
  }

  if (openExerciseBottomSheet != null) {
    val exerciseWrapper = remember(exercises, openExerciseBottomSheet) {
      exercises.find {
        it.sessionExercise.sessionExerciseId == openExerciseBottomSheet?.sessionExercise?.sessionExerciseId
      }!!
    }
    ExerciseBottomSheet(
      exercise = exerciseWrapper.exercise,
      onDismissRequest = { openExerciseBottomSheet = null },
      getSetHistory = viewModel::getHistoryForExercise,
      onEvent = viewModel::onEvent,
      sheetState = exerciseBottomSheetState,
    )
  }

  with(sharedTransitionScope) {
    SessionContent(
      sessionWrapper = sessionWrapper,
      exercises = exercises,
      muscleGroups = muscleGroups,
      screenUnlocked = screenUnlocked,
      timerState = timerState,
      timerVisible = timerVisible,
      onEvent = viewModel::onEvent,
      onDeleteSession = { deleteSessionDialog = true },
      onEndTime = { endTimeDialogState.show() },
      onStartTime = { startTimeDialogState.show() },
      onTimerButtonClick = { timerVisible = !timerVisible },
      onToggleEdit = {
        if (sessionWrapper.session.end == null) {
          endTimeDialogState.show()
        } else {
          screenUnlocked = !screenUnlocked
        }
      },
      onAddExercise = { viewModel.onEvent(SessionEvent.AddExercise) },
      onExerciseClick = { openExerciseBottomSheet = it },
      onSetClicked = { openSetBottomSheet = it },
      onRequestDeleteExercise = { deleteExerciseDialog = it },
      scaffoldModifier = Modifier.sharedBounds(
        sharedContentState = sharedTransitionScope.rememberSharedContentState(key = "session-${sessionWrapper.session.sessionId}"),
        animatedVisibilityScope = animatedVisibilityScope,
        clipInOverlayDuringTransition = OverlayClip(
          clipShape = MaterialTheme.shapes.large
        )
      ),
      fabModifier = Modifier.sharedBounds(
        sharedContentState = sharedTransitionScope.rememberSharedContentState(key = "exercisePicker"),
        animatedVisibilityScope = animatedVisibilityScope,
        enter = fadeIn(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
        exit = fadeOut(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
        clipInOverlayDuringTransition = OverlayClip(
          clipShape = MaterialTheme.shapes.large
        )
      ),
      headerDateModifier = Modifier.sharedElement(
        sharedContentState = sharedTransitionScope.rememberSharedContentState(key = "session-date-${sessionWrapper.session.sessionId}"),
        animatedVisibilityScope = animatedVisibilityScope
      ),
      headerTitleModifier = Modifier.sharedBounds(
        sharedContentState = sharedTransitionScope.rememberSharedContentState(key = "session-title-${sessionWrapper.session.sessionId}"),
        animatedVisibilityScope = animatedVisibilityScope,
      )
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SessionContent(
  sessionWrapper: SessionWrapper,
  exercises: List<ExerciseWrapper>,
  muscleGroups: List<String>,
  screenUnlocked: Boolean,
  timerState: TimerState,
  timerVisible: Boolean,
  onEvent: (Event) -> Unit,
  onDeleteSession: () -> Unit,
  onEndTime: () -> Unit,
  onStartTime: () -> Unit,
  onTimerButtonClick: () -> Unit,
  onToggleEdit: () -> Unit,
  onAddExercise: () -> Unit,
  onExerciseClick: (ExerciseWrapper) -> Unit,
  onSetClicked: (SetWrapper) -> Unit,
  onRequestDeleteExercise: (ExerciseWrapper) -> Unit,
  scaffoldModifier: Modifier = Modifier,
  fabModifier: Modifier = Modifier,
  headerDateModifier: Modifier = Modifier,
  headerTitleModifier: Modifier = Modifier
) {
  val listUpdatedChannel = remember { Channel<Unit>() }
  val hapticFeedback = LocalHapticFeedback.current
  val lazyListState = rememberLazyListState()
  val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { from, to ->
    listUpdatedChannel.tryReceive()
    Timber.d("Reorder exercise ${from.key} to ${to.key}")
    val numberOfItemsAbove = 2
    val fromIndex = from.index - numberOfItemsAbove
    val toIndex = to.index - numberOfItemsAbove
    onEvent(SessionEvent.ReorderExercises(fromIndex, toIndex))
    listUpdatedChannel.receive()
    hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
  }

  LaunchedEffect(exercises) {
    Timber.d("Exercise list: ${exercises.map { it.sessionExercise.sessionExerciseId }}")
    listUpdatedChannel.trySend(Unit)
  }

  var trashBounds by remember { mutableStateOf(Rect.Zero) }
  var isHoveringTrash by remember { mutableStateOf(false) }
  var remainingHeight by remember { mutableStateOf(0.dp) }

  val colors = EvaTheme.colors
  val typography = EvaTheme.typography
  val totalSets = exercises.sumOf { it.sets.size }
  val completedSets = exercises.sumOf { wrapper ->
    wrapper.sets.count { it.hasRecordedData() }
  }

  Scaffold(
    modifier = scaffoldModifier,
    containerColor = colors.background,
    floatingActionButton = {
      ScaleVisibility(visible = screenUnlocked) {
        ExtendedFloatingActionButton(
          modifier = fabModifier,
          onClick = onAddExercise,
          shape = RectangleShape,
          containerColor = colors.primary,
          contentColor = colors.onPrimary
        ) {
          Icon(
            Icons.Default.Add,
            contentDescription = "Add exercise to session.",
          )
          Text(
            text = "ADD EXERCISE // 追加",
            style = typography.label,
            modifier = Modifier.padding(start = 8.dp)
          )
        }
      }
    },
  ) { innerPadding ->
    LazyColumn(
      state = lazyListState,
      modifier = Modifier
        .fillMaxSize()
        .background(colors.background)
        .padding(top = innerPadding.calculateTopPadding())
    ) {
      val verticalSpacing = 6.dp
      val horizontalPadding = 12.dp

      item {
        Column(
          modifier = Modifier.padding(horizontal = horizontalPadding),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        SessionHeader(
          modifier = Modifier,
          dateModifier = headerDateModifier,
          titleModifier = headerTitleModifier,
          sessionWrapper = sessionWrapper,
          screenUnlocked = screenUnlocked,
          muscleGroups = muscleGroups,
          onDeleteSession = onDeleteSession,
          onEndTime = onEndTime,
          onStartTime = onStartTime,
          timerState = timerState,
          timerVisible = timerVisible,
          onTimerButtonClick = onTimerButtonClick,
          onToggleEdit = onToggleEdit)
        if (totalSets > 0) {
          EvaPanel(
            header = {
              EvaPanelHeader(
                title = "Session Progress",
                japanese = "進行度",
                code = "$completedSets/$totalSets SETS",
                status = if (completedSets == totalSets) {
                  EvaStatus.NOMINAL
                } else {
                  EvaStatus.ALERT
                }
              )
            }
          ) {
            TelemetryBar(
              fraction = completedSets.toFloat() / totalSets.toFloat(),
              label = "Sets Complete",
              japanese = "完了"
            )
          }
        }
        }
      }
      stickyHeader {
        if (screenUnlocked && timerVisible) {
          TimerBar(
            modifier = Modifier
              .padding(horizontal = horizontalPadding, vertical = verticalSpacing)
              .animateItem(),
            timerState = timerState,
            onEvent = onEvent
          )
        }
      }
      if (exercises.isEmpty()) {
        item(key = "empty_state") {
          EvaEmptyState(
            message = "NO EXERCISES // 種目なし. Add an exercise to begin the operation.",
            actionLabel = if (screenUnlocked) "ADD EXERCISE // 追加" else null,
            onAction = if (screenUnlocked) onAddExercise else null,
            modifier = Modifier
              .padding(horizontal = horizontalPadding, vertical = verticalSpacing)
          )
        }
      }
      itemsIndexed(
        items = exercises, key = { _, it -> it.sessionExercise.sessionExerciseId }
      ) { exerciseIndex, exercise ->
        ReorderableItem(
          state = reorderableLazyListState,
          key = exercise.sessionExercise.sessionExerciseId
        ) { isDragging ->
          val density = LocalDensity.current
          ExerciseCard(
            modifier = Modifier
              .padding(horizontal = horizontalPadding, vertical = verticalSpacing)
              .longPressDraggableHandle(
                enabled = screenUnlocked,
                onDragStarted = {
                  val viewportH = lazyListState.layoutInfo.viewportSize.height
                  val totalContentH = lazyListState.layoutInfo.visibleItemsInfo
                    .lastOrNull()?.let { it.offset + it.size } ?: 0

                  val gapPx = (viewportH - totalContentH).coerceAtLeast(0)

                  remainingHeight = with(density) { gapPx.toDp() }
                  hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                },
                onDragStopped = {
                  hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureEnd)
                  if (isHoveringTrash) {
                    onRequestDeleteExercise(exercise)
                  }
                  isHoveringTrash = false
                },
              )
              .onGloballyPositioned { coords ->
                if (isDragging) {
                  val itemBounds = coords.boundsInRoot()
                  isHoveringTrash = trashBounds.contains(coords.boundsInRoot().center)
                }
              },
            exerciseWrapper = exercise,
            editable = screenUnlocked,
            index = exerciseIndex,
            onEvent = onEvent,
            onClick = onExerciseClick,
            onSetClicked = onSetClicked)
        }
      }
      item(key = "trash_can") {
        TrashBin(
          availableHeight = remainingHeight,
          highlighted = isHoveringTrash,
          visible = reorderableLazyListState.isAnyItemDragging
        ) { trashBounds = it.boundsInRoot() }
      }
      item {
        Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding()))
      }
    }
}
}
