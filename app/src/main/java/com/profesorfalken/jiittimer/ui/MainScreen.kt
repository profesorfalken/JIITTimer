package com.profesorfalken.jiittimer.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.profesorfalken.jiittimer.R
import com.profesorfalken.jiittimer.model.TimeFormat
import com.profesorfalken.jiittimer.model.UserSettings
import com.profesorfalken.jiittimer.model.WorkoutProgram
import com.profesorfalken.jiittimer.timer.IntervalType
import com.profesorfalken.jiittimer.timer.TimerState
import com.profesorfalken.jiittimer.timer.TimerStatus

@Composable
fun JiitTimerAppScreen(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val setupStateHolder = rememberSaveableStateHolder()
    val scope = rememberCoroutineScope()
    val notificationSettingsIntent = remember(context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                "package:${context.packageName}".toUri(),
            )
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showRenameDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }

    val startWorkout = rememberStartWorkoutAction(
        onStart = viewModel::startWorkout,
        onPermissionDenied = {
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = context.getString(R.string.notifications_disabled),
                    actionLabel = context.getString(R.string.open_settings),
                    duration = SnackbarDuration.Long,
                )
                if (result == SnackbarResult.ActionPerformed) {
                    runCatching { context.startActivity(notificationSettingsIntent) }
                }
            }
        },
    )

    KeepScreenOn(state.timer.status == TimerStatus.Running)

    LaunchedEffect(viewModel, context) {
        viewModel.events.collect { event ->
            val message = when (event) {
                UiEvent.CannotDeleteLastProgram -> context.getString(R.string.cannot_delete_last_program)
                UiEvent.ServiceStartFailed -> context.getString(R.string.service_start_failed)
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.isLoading -> LoadingScreen()
                state.timer.status == TimerStatus.Idle -> setupStateHolder.SaveableStateProvider("setup") {
                    SetupScreen(
                        state = state,
                        onSelectProgram = viewModel::selectProgram,
                        onAdjust = viewModel::adjust,
                        onAddProgram = { showAddDialog = true },
                        onRenameProgram = { showRenameDialog = true },
                        onDeleteProgram = { showDeleteDialog = true },
                        onSettings = { showSettingsDialog = true },
                        onStart = startWorkout,
                    )
                }
                else -> TimerScreen(
                    state = state.timer,
                    program = state.selectedProgram,
                    onPause = viewModel::pauseWorkout,
                    onResume = viewModel::resumeWorkout,
                    onSkip = viewModel::skipInterval,
                    onStop = viewModel::stopWorkout,
                    onRepeat = viewModel::repeatWorkout,
                )
            }
        }
    }

    val selected = state.selectedProgram
    if (showAddDialog) {
        ProgramNameDialog(
            title = stringResource(R.string.add_program),
            initialName = "",
            confirmLabel = stringResource(R.string.create),
            existingNames = state.programs.map { it.name },
            onDismiss = { showAddDialog = false },
            onConfirm = { name ->
                viewModel.addProgram(name)
                showAddDialog = false
            },
        )
    }

    if (showRenameDialog && selected != null) {
        ProgramNameDialog(
            title = stringResource(R.string.rename_program),
            initialName = selected.name,
            confirmLabel = stringResource(R.string.save),
            existingNames = state.programs.filterNot { it.id == selected.id }.map { it.name },
            onDismiss = { showRenameDialog = false },
            onConfirm = { name ->
                viewModel.renameSelectedProgram(name)
                showRenameDialog = false
            },
        )
    }

    if (showDeleteDialog && selected != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_program)) },
            text = { Text(stringResource(R.string.delete_program_confirmation, selected.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSelectedProgram()
                        showDeleteDialog = false
                    },
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            settings = state.settings,
            onSoundChange = viewModel::setSoundEnabled,
            onVibrationChange = viewModel::setVibrationEnabled,
            onPreviewCue = viewModel::previewCue,
            onDismiss = { showSettingsDialog = false },
        )
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.loading_programs),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SetupScreen(
    state: MainUiState,
    onSelectProgram: (String) -> Unit,
    onAdjust: (ProgramField, Int) -> Unit,
    onAddProgram: () -> Unit,
    onRenameProgram: () -> Unit,
    onDeleteProgram: () -> Unit,
    onSettings: () -> Unit,
    onStart: () -> Unit,
) {
    val program = state.selectedProgram ?: return

    var prepareExpanded by rememberSaveable(program.id) { mutableStateOf(false) }
    var workExpanded by rememberSaveable(program.id) { mutableStateOf(false) }
    var restExpanded by rememberSaveable(program.id) { mutableStateOf(false) }
    var cyclesExpanded by rememberSaveable(program.id) { mutableStateOf(false) }
    var cooldownExpanded by rememberSaveable(program.id) { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val wide = maxWidth >= 700.dp

        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProgramHeader(
                    program = program,
                    programs = state.programs,
                    onSelectProgram = onSelectProgram,
                    onAddProgram = onAddProgram,
                    onRenameProgram = onRenameProgram,
                    onDeleteProgram = onDeleteProgram,
                    onSettings = onSettings,
                )

                WorkoutSettingsHeader()

            val cards: @Composable (Modifier) -> Unit = { modifier ->
                Column(
                    modifier = modifier,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TimeStepperCard(
                        label = stringResource(R.string.prepare),
                        seconds = program.prepareSeconds,
                        minimum = WorkoutProgram.MIN_PREPARE,
                        maximum = WorkoutProgram.MAX_PREPARE,
                        accent = MaterialTheme.colorScheme.tertiary,
                        expanded = prepareExpanded,
                        toggleTag = "toggle_prepare",
                        onToggle = { prepareExpanded = !prepareExpanded },
                        onDecrease = { onAdjust(ProgramField.Prepare, -1) },
                        onIncrease = { onAdjust(ProgramField.Prepare, 1) },
                    )
                    TimeStepperCard(
                        label = stringResource(R.string.work),
                        seconds = program.workSeconds,
                        minimum = WorkoutProgram.MIN_WORK,
                        maximum = WorkoutProgram.MAX_WORK,
                        accent = MaterialTheme.colorScheme.primary,
                        expanded = workExpanded,
                        toggleTag = "toggle_work",
                        onToggle = { workExpanded = !workExpanded },
                        onDecrease = { onAdjust(ProgramField.Work, -1) },
                        onIncrease = { onAdjust(ProgramField.Work, 1) },
                    )
                    TimeStepperCard(
                        label = stringResource(R.string.rest),
                        seconds = program.restSeconds,
                        minimum = WorkoutProgram.MIN_REST,
                        maximum = WorkoutProgram.MAX_REST,
                        accent = MaterialTheme.colorScheme.secondary,
                        expanded = restExpanded,
                        toggleTag = "toggle_rest",
                        onToggle = { restExpanded = !restExpanded },
                        onDecrease = { onAdjust(ProgramField.Rest, -1) },
                        onIncrease = { onAdjust(ProgramField.Rest, 1) },
                    )
                }
            }

            val rightCards: @Composable (Modifier) -> Unit = { modifier ->
                Column(
                    modifier = modifier,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CycleStepperCard(
                        cycles = program.cycles,
                        expanded = cyclesExpanded,
                        toggleTag = "toggle_cycles",
                        onToggle = { cyclesExpanded = !cyclesExpanded },
                        onDecrease = { onAdjust(ProgramField.Cycles, -1) },
                        onIncrease = { onAdjust(ProgramField.Cycles, 1) },
                    )
                    TimeStepperCard(
                        label = stringResource(R.string.cool_down),
                        seconds = program.cooldownSeconds,
                        minimum = WorkoutProgram.MIN_COOLDOWN,
                        maximum = WorkoutProgram.MAX_COOLDOWN,
                        accent = MaterialTheme.colorScheme.secondary,
                        expanded = cooldownExpanded,
                        toggleTag = "toggle_cooldown",
                        onToggle = { cooldownExpanded = !cooldownExpanded },
                        onDecrease = { onAdjust(ProgramField.Cooldown, -1) },
                        onIncrease = { onAdjust(ProgramField.Cooldown, 1) },
                    )
                }
            }

                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        cards(Modifier.weight(1f))
                        rightCards(Modifier.weight(1f))
                    }
                } else {
                    cards(Modifier.fillMaxWidth())
                    rightCards(Modifier.fillMaxWidth())
                }

                Text(
                    text = stringResource(R.string.local_data_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                )
            }

            Surface(
                tonalElevation = 2.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.total_session).uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = TimeFormat.clock(program.totalSeconds.toLong()),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = programSummary(program),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .weight(1.2f)
                                .padding(start = 12.dp),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = onStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .testTag("start_workout"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.start_workout),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgramHeader(
    program: WorkoutProgram,
    programs: List<WorkoutProgram>,
    onSelectProgram: (String) -> Unit,
    onAddProgram: () -> Unit,
    onRenameProgram: () -> Unit,
    onDeleteProgram: () -> Unit,
    onSettings: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var actionsExpanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = colors.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(start = 20.dp, top = 14.dp, end = 12.dp, bottom = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.active_program).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onPrimary,
            )
            Spacer(Modifier.height(2.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(onClickLabel = stringResource(R.string.choose_program)) { expanded = true }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = program.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = stringResource(R.string.choose_program),
                        tint = colors.onPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    programs.forEach { candidate ->
                        DropdownMenuItem(
                            text = { Text(candidate.name) },
                            onClick = {
                                onSelectProgram(candidate.id)
                                expanded = false
                            },
                            leadingIcon = {
                                if (candidate.id == program.id) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                    )
                                }
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.manage_programs),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimary,
                    modifier = Modifier.weight(1f),
                )
                HeaderActionButton(
                    icon = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.settings),
                    modifier = Modifier.testTag("settings"),
                    onClick = onSettings,
                )
                HeaderActionButton(
                    icon = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_program),
                    modifier = Modifier.testTag("add_program"),
                    onClick = onAddProgram,
                )
                Box {
                    HeaderActionButton(
                        icon = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.more_options),
                        modifier = Modifier.testTag("program_menu"),
                        onClick = { actionsExpanded = true },
                    )
                    DropdownMenu(
                        expanded = actionsExpanded,
                        onDismissRequest = { actionsExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.rename_program)) },
                            onClick = {
                                actionsExpanded = false
                                onRenameProgram()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete_program)) },
                            onClick = {
                                actionsExpanded = false
                                onDeleteProgram()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(48.dp),
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = colors.onPrimary,
            disabledContentColor = colors.onPrimary.copy(alpha = 0.32f),
        ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun WorkoutSettingsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 2.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        ) {
            Icon(
                imageVector = Icons.Filled.Tune,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(9.dp)
                    .size(20.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = stringResource(R.string.workout_settings),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.workout_settings_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TimeStepperCard(
    label: String,
    seconds: Int,
    minimum: Int,
    maximum: Int,
    accent: Color,
    expanded: Boolean,
    toggleTag: String,
    onToggle: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    val toggleDescription = stringResource(
        if (expanded) R.string.collapse_section else R.string.expand_section,
        label,
    )
    val expandedState = stringResource(if (expanded) R.string.expanded else R.string.collapsed)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.14f)),
    ) {
        Column(
            modifier = Modifier.padding(
                start = 16.dp,
                top = if (expanded) 16.dp else 10.dp,
                end = 12.dp,
                bottom = if (expanded) 16.dp else 10.dp,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(toggleTag)
                    .clickable(
                        onClickLabel = toggleDescription,
                        onClick = onToggle,
                    )
                    .semantics { stateDescription = expandedState },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    modifier = Modifier.weight(1f),
                )
                if (!expanded) {
                    Text(
                        text = if (seconds == 0) {
                            stringResource(R.string.off)
                        } else {
                            TimeFormat.clock(seconds.toLong())
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = toggleDescription,
                    tint = accent,
                )
            }
            if (expanded) {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = TimeFormat.clock(seconds.toLong()),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StepperButton(
                            isIncrease = false,
                            enabled = seconds > minimum,
                            label = label,
                            accent = accent,
                            onClick = onDecrease,
                        )
                        StepperButton(
                            isIncrease = true,
                            enabled = seconds < maximum,
                            label = label,
                            accent = accent,
                            onClick = onIncrease,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CycleStepperCard(
    cycles: Int,
    expanded: Boolean,
    toggleTag: String,
    onToggle: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(R.string.cycles)
    val toggleDescription = stringResource(
        if (expanded) R.string.collapse_section else R.string.expand_section,
        label,
    )
    val expandedState = stringResource(if (expanded) R.string.expanded else R.string.collapsed)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer.copy(alpha = 0.55f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(
                start = 16.dp,
                top = if (expanded) 16.dp else 10.dp,
                end = 12.dp,
                bottom = if (expanded) 16.dp else 10.dp,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(toggleTag)
                    .clickable(
                        onClickLabel = toggleDescription,
                        onClick = onToggle,
                    )
                    .semantics { stateDescription = expandedState },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                if (!expanded) {
                    Text(
                        text = cycles.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = toggleDescription,
                    tint = colors.primary,
                )
            }
            if (expanded) {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = cycles.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StepperButton(
                            isIncrease = false,
                            enabled = cycles > WorkoutProgram.MIN_CYCLES,
                            label = label,
                            accent = colors.primary,
                            onClick = onDecrease,
                        )
                        StepperButton(
                            isIncrease = true,
                            enabled = cycles < WorkoutProgram.MAX_CYCLES,
                            label = label,
                            accent = colors.primary,
                            onClick = onIncrease,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperButton(
    isIncrease: Boolean,
    enabled: Boolean,
    label: String,
    accent: Color,
    onClick: () -> Unit,
) {
    val description = if (isIncrease) {
        stringResource(R.string.increase_value, label)
    } else {
        stringResource(R.string.decrease_value, label)
    }
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(48.dp),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = accent.copy(alpha = 0.18f),
            contentColor = accent,
        ),
    ) {
        Icon(
            imageVector = if (isIncrease) Icons.Filled.Add else Icons.Filled.Remove,
            contentDescription = description,
        )
    }
}

@Composable
private fun programSummary(program: WorkoutProgram): String {
    val parts = buildList {
        add(pluralStringResource(R.plurals.rounds_count, program.cycles, program.cycles))
        add(
            if (program.restSeconds > 0) {
                stringResource(
                    R.string.summary_work_rest,
                    program.workSeconds,
                    program.restSeconds,
                )
            } else {
                stringResource(R.string.summary_work_only, program.workSeconds)
            },
        )
        if (program.prepareSeconds > 0) {
            add(stringResource(R.string.summary_prepare, program.prepareSeconds))
        }
        if (program.cooldownSeconds > 0) {
            add(
                stringResource(
                    R.string.summary_cooldown,
                    TimeFormat.clock(program.cooldownSeconds.toLong()),
                ),
            )
        }
    }
    return parts.joinToString(" · ")
}

@Composable
private fun TimerScreen(
    state: TimerState,
    program: WorkoutProgram?,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSkip: () -> Unit,
    onStop: () -> Unit,
    onRepeat: () -> Unit,
) {
    var showStopConfirmation by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.status) {
        if (state.status != TimerStatus.Running && state.status != TimerStatus.Paused) {
            showStopConfirmation = false
        }
    }

    if (state.status == TimerStatus.Finished) {
        FinishedScreen(
            state = state,
            programName = program?.name ?: state.programName,
            onDone = onStop,
            onRepeat = onRepeat,
        )
        return
    }

    val accent = intervalColor(state.interval?.type)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("timer_screen"),
    ) {
        val landscape = maxWidth > maxHeight && maxWidth >= 600.dp
        val compact = maxHeight < 520.dp
        val baseTimeSize = when {
            landscape -> 64f
            compact -> 60f
            else -> 88f
        }
        val fontScale = LocalDensity.current.fontScale
        val availableWidth = (maxWidth.value - if (landscape) 0f else 40f).coerceAtLeast(240f)
        // Keep the countdown inside the available width even with large system fonts.
        val timeSize = minOf(baseTimeSize, availableWidth / 4.0f / fontScale)
            .coerceAtLeast(36f)
            .sp

        if (landscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                TimerDisplay(
                    state = state,
                    accent = accent,
                    timeSize = timeSize,
                    modifier = Modifier
                        .weight(1.1f)
                        .verticalScroll(rememberScrollState()),
                )
                TimerControls(
                    state = state,
                    accent = accent,
                    onPause = onPause,
                    onResume = onResume,
                    onSkip = onSkip,
                    onStop = { showStopConfirmation = true },
                    modifier = Modifier.weight(0.9f),
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    TimerDisplay(
                        state = state,
                        accent = accent,
                        timeSize = timeSize,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(if (compact) 16.dp else 32.dp))
                }
                TimerControls(
                    state = state,
                    accent = accent,
                    onPause = onPause,
                    onResume = onResume,
                    onSkip = onSkip,
                    onStop = { showStopConfirmation = true },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (showStopConfirmation) {
        AlertDialog(
            onDismissRequest = { showStopConfirmation = false },
            title = { Text(stringResource(R.string.stop_workout_title)) },
            text = { Text(stringResource(R.string.stop_workout_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showStopConfirmation = false
                        onStop()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier.testTag("confirm_stop"),
                ) {
                    Text(stringResource(R.string.stop))
                }
            },
            dismissButton = {
                TextButton(onClick = { showStopConfirmation = false }) {
                    Text(stringResource(R.string.keep_going))
                }
            },
        )
    }
}

@Composable
private fun TimerDisplay(
    state: TimerState,
    accent: Color,
    timeSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
) {
    val paused = state.status == TimerStatus.Paused
    val displayColor = if (paused) accent.copy(alpha = 0.45f) else accent

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = state.programName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = if (paused) 0.08f else 0.16f),
        ) {
            Text(
                text = if (paused) {
                    stringResource(
                        R.string.paused_interval,
                        intervalLabel(state.interval?.type),
                    ).uppercase()
                } else {
                    intervalLabel(state.interval?.type).uppercase()
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (paused) accent.copy(alpha = 0.65f) else accent,
                modifier = Modifier
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Spacer(Modifier.height(8.dp))
        val remainingDescription = pluralStringResource(
            R.plurals.timer_remaining_seconds,
            state.remainingSeconds.toInt(),
            state.remainingSeconds,
        )
        Text(
            text = TimeFormat.clock(state.remainingSeconds),
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = timeSize,
                lineHeight = timeSize * 1.05f,
            ),
            fontWeight = FontWeight.Bold,
            color = displayColor,
            maxLines = 1,
            modifier = Modifier.semantics {
                contentDescription = remainingDescription
            },
        )
        if (state.currentCycle != null) {
            Text(
                text = stringResource(
                    R.string.round_progress,
                    state.currentCycle ?: 0,
                    state.totalCycles,
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        Spacer(Modifier.height(12.dp))
        TimerProgressBar(
            progress = state.intervalProgress,
            color = if (paused) accent.copy(alpha = 0.35f) else accent,
            trackColor = accent.copy(alpha = if (paused) 0.08f else 0.16f),
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(
                    R.string.total_remaining,
                    TimeFormat.clock(state.totalRemainingSeconds),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = when {
                    paused -> stringResource(R.string.paused)
                    state.interval?.type == IntervalType.Rest -> stringResource(R.string.rest_interval)
                    state.interval?.type == IntervalType.Cooldown -> stringResource(R.string.cooldown_interval)
                    state.interval?.type == IntervalType.Prepare -> stringResource(R.string.prepare_interval_status)
                    else -> stringResource(R.string.work_in_progress)
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = accent,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = nextIntervalText(state),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun TimerProgressBar(
    progress: Float,
    color: Color,
    trackColor: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
            .background(trackColor)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    progress.coerceIn(0f, 1f),
                    0f..1f,
                )
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(color),
        )
    }
}

@Composable
private fun TimerControls(
    state: TimerState,
    accent: Color,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSkip: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val paused = state.status == TimerStatus.Paused

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = { if (paused) onResume() else onPause() },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .testTag("pause_resume"),
        ) {
            Icon(
                imageVector = if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(if (paused) R.string.resume else R.string.pause),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onSkip,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .testTag("skip"),
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = null,
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.skip))
            }
            OutlinedButton(
                onClick = onStop,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .testTag("stop_workout"),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.65f),
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = null,
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.stop))
            }
        }
        if (paused) {
            Text(
                text = stringResource(R.string.paused_hint),
                style = MaterialTheme.typography.bodySmall,
                color = accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun FinishedScreen(
    state: TimerState,
    programName: String,
    onDone: () -> Unit,
    onRepeat: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag("finished_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(80.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.workout_complete),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = programName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = TimeFormat.clock(state.completedDurationMs / 1000L),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.total_duration),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp),
        ) {
            Text(
                text = stringResource(R.string.done),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onRepeat,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
        ) {
            Icon(imageVector = Icons.Filled.Repeat, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.repeat_workout))
        }
    }
}

@Composable
private fun SettingsDialog(
    settings: UserSettings,
    onSoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onPreviewCue: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.settings_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                SettingRow(
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    title = stringResource(R.string.sound),
                    checked = settings.soundEnabled,
                    onCheckedChange = onSoundChange,
                    modifier = Modifier.testTag("sound_switch"),
                )
                HorizontalDivider()
                SettingRow(
                    icon = Icons.Filled.Vibration,
                    title = stringResource(R.string.vibration),
                    checked = settings.vibrationEnabled,
                    onCheckedChange = onVibrationChange,
                    modifier = Modifier.testTag("vibration_switch"),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onPreviewCue,
                    enabled = settings.soundEnabled || settings.vibrationEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preview_cue"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.test_cue))
                }
                if (!settings.soundEnabled && !settings.vibrationEnabled) {
                    Text(
                        text = stringResource(R.string.test_cue_disabled),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
    )
}

@Composable
private fun SettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun ProgramNameDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    existingNames: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var error by remember { mutableStateOf<String?>(null) }
    val requiredError = stringResource(R.string.program_name_required)
    val duplicateError = stringResource(R.string.program_name_duplicate)

    fun submit() {
        val trimmed = name.trim()
        error = when {
            trimmed.isEmpty() -> requiredError
            existingNames.any { it.equals(trimmed, ignoreCase = true) } -> duplicateError
            else -> null
        }
        if (error == null) onConfirm(trimmed)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it.take(WorkoutProgram.MAX_NAME_LENGTH)
                    error = null
                },
                label = { Text(stringResource(R.string.program_name_label)) },
                singleLine = true,
                isError = error != null,
                supportingText = {
                    error?.let { Text(it) }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("program_name_input"),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { submit() },
                modifier = Modifier.testTag("confirm_name"),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
private fun rememberStartWorkoutAction(
    onStart: () -> Unit,
    onPermissionDenied: () -> Unit,
): () -> Unit {
    val context = LocalContext.current
    var permissionAsked by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) onPermissionDenied()
    }

    return {
        // Start immediately; the notification permission dialog must not delay
        // the beginning of a workout.
        onStart()

        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED

        if (needsPermission) {
            if (!permissionAsked) {
                permissionAsked = true
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onPermissionDenied()
            }
        }
    }
}

@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    DisposableEffect(enabled, activity) {
        if (enabled) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

@Composable
private fun intervalLabel(type: IntervalType?): String = when (type) {
    IntervalType.Prepare -> stringResource(R.string.interval_prepare)
    IntervalType.Work -> stringResource(R.string.interval_work)
    IntervalType.Rest -> stringResource(R.string.interval_rest)
    IntervalType.Cooldown -> stringResource(R.string.interval_cooldown)
    null -> stringResource(R.string.app_name)
}

@Composable
private fun intervalColor(type: IntervalType?): Color = when (type) {
    IntervalType.Work -> MaterialTheme.colorScheme.primary
    IntervalType.Rest -> MaterialTheme.colorScheme.secondary
    IntervalType.Prepare -> MaterialTheme.colorScheme.tertiary
    IntervalType.Cooldown -> MaterialTheme.colorScheme.secondary
    null -> MaterialTheme.colorScheme.primary
}

@Composable
private fun nextIntervalText(state: TimerState): String {
    val next = state.nextInterval ?: return stringResource(R.string.last_interval)
    return stringResource(
        R.string.next_up,
        intervalLabel(next.type),
        TimeFormat.clock(TimeFormat.ceilingSeconds(next.durationMs)),
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
