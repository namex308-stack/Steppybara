package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.content.CopyDeck
import com.example.core.AppLanguage
import com.example.core.CheerTone
import com.example.core.NameValidator
import com.example.core.NotificationPrefs
import com.example.core.StepEngine
import com.example.core.WalkTime
import com.example.feedback.SteppyFeedback
import com.example.health.HealthConnectStepsProvider
import com.example.health.HealthSdkStatus
import com.example.notifications.ReminderScheduler
import com.example.ui.components.PillButton
import com.example.ui.components.SecondaryPillButton
import com.example.ui.components.SoftCard
import com.example.ui.theme.SteppyColors
import com.example.viewmodel.MainUiState
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeGoal: (Int) -> Unit,
    onChangePetName: (String) -> NameValidator.ValidationResult,
    onChangeTone: (CheerTone) -> Unit,
    onChangeNotifPrefs: (NotificationPrefs) -> Unit,
    onChangeSoundEnabled: (Boolean) -> Unit = {},
    onChangeHapticsEnabled: (Boolean) -> Unit = {},
    onTogglePreviewMode: (Boolean) -> Unit = {},
    onSetPreviewPreset: (steps: Int, delta5Min: Int) -> Unit = { _, _ -> },
    onSetPreviewStage: (Int) -> Unit = {},
    onRerunQuiz: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val lang = state.profile.language
    val s = CopyDeck.strings(lang)

    var nameField by remember(state.profile.petName) { mutableStateOf(state.profile.petName) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var customGoalText by remember(state.profile.goal) { mutableStateOf(state.profile.goal.toString()) }
    var showTimePicker by remember { mutableStateOf(false) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onChangeNotifPrefs(state.notificationPrefs.copy(enabled = true))
        }
    }

    val testNotifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val sent = ReminderScheduler.sendTestNotification(
                context,
                state.profile.petName,
                lang,
                state.profile.tone
            )
            if (sent) {
                scope.launch { snackbarHostState.showSnackbar(s.testNotifSentFeedback) }
            }
        }
    }

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SteppyColors.Cream)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = s.backBtn,
                        tint = SteppyColors.Ink
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = s.settingsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = SteppyColors.Ink
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Language
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(s.settingLanguage, style = MaterialTheme.typography.titleMedium, color = SteppyColors.Ink)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = lang == AppLanguage.EN,
                                onClick = { onChangeLanguage(AppLanguage.EN) },
                                label = { Text("English") },
                                colors = chipColors(),
                                modifier = Modifier.testTag("settings_lang_en")
                            )
                            FilterChip(
                                selected = lang == AppLanguage.AR,
                                onClick = { onChangeLanguage(AppLanguage.AR) },
                                label = { Text("العربية") },
                                colors = chipColors(),
                                modifier = Modifier.testTag("settings_lang_ar")
                            )
                        }
                    }
                }

                // Pet name
                val submitPetName: () -> Unit = {
                    focusManager.clearFocus()
                    when (onChangePetName(nameField)) {
                        is NameValidator.ValidationResult.Valid -> {
                            nameError = null
                            SteppyFeedback.playSoftPop(context)
                            scope.launch { snackbarHostState.showSnackbar(s.savedFeedback) }
                        }
                        NameValidator.ValidationResult.Empty -> nameError = s.nameErrEmpty
                        NameValidator.ValidationResult.TooLong -> nameError = s.nameErrTooLong
                        NameValidator.ValidationResult.InvalidCharacters -> nameError = s.nameErrChars
                    }
                }
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(s.settingPetName, style = MaterialTheme.typography.titleMedium, color = SteppyColors.Ink)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = nameField,
                                onValueChange = {
                                    nameField = it
                                    nameError = null
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { submitPetName() }),
                                isError = nameError != null,
                                supportingText = { if (nameError != null) Text(nameError!!) },
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SteppyColors.Cream,
                                    unfocusedContainerColor = SteppyColors.Cream,
                                    focusedBorderColor = SteppyColors.Pill,
                                    unfocusedBorderColor = SteppyColors.CreamDeep
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            PillButton(
                                text = s.saveBtn,
                                onClick = submitPetName,
                                testTag = "settings_save_name_button"
                            )
                        }
                    }
                }

                // Daily step goal
                val submitCustomGoal: () -> Unit = {
                    focusManager.clearFocus()
                    val parsed = customGoalText.toIntOrNull() ?: state.profile.goal
                    val clamped = parsed.coerceIn(1_000, 30_000)
                    customGoalText = clamped.toString()
                    onChangeGoal(clamped)
                    SteppyFeedback.playSoftPop(context)
                    val msg = if (parsed != clamped) {
                        CopyDeck.format(
                            s.goalClampedFeedback,
                            mapOf("goal" to StepEngine.formatNumber(clamped))
                        )
                    } else {
                        s.savedFeedback
                    }
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(s.settingDailyGoal, style = MaterialTheme.typography.titleMedium, color = SteppyColors.Ink)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(4000, 6000, 8000, 10000).forEach { goalVal ->
                                FilterChip(
                                    selected = state.profile.goal == goalVal,
                                    onClick = {
                                        focusManager.clearFocus()
                                        customGoalText = goalVal.toString()
                                        onChangeGoal(goalVal)
                                        SteppyFeedback.playSoftPop(context)
                                        scope.launch { snackbarHostState.showSnackbar(s.savedFeedback) }
                                    },
                                    label = { Text(StepEngine.formatNumber(goalVal)) },
                                    colors = chipColors()
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = customGoalText,
                                onValueChange = { raw ->
                                    customGoalText = raw.filter { it.isDigit() }.take(5)
                                },
                                label = { Text(s.settingCustomGoal) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { submitCustomGoal() }),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SteppyColors.Cream,
                                    unfocusedContainerColor = SteppyColors.Cream,
                                    focusedBorderColor = SteppyColors.Pill,
                                    unfocusedBorderColor = SteppyColors.CreamDeep
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            PillButton(
                                text = s.saveBtn,
                                onClick = submitCustomGoal,
                                testTag = "settings_save_goal_button"
                            )
                        }
                    }
                }

                // Tone & Notifications
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(s.settingTone, style = MaterialTheme.typography.titleMedium, color = SteppyColors.Ink)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CheerTone.entries.forEach { tone ->
                                FilterChip(
                                    selected = state.profile.tone == tone,
                                    onClick = { onChangeTone(tone) },
                                    label = { Text(CopyDeck.toneLabel(tone, lang)) },
                                    colors = chipColors()
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = SteppyColors.CreamDeep)
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = s.settingNotifications,
                                style = MaterialTheme.typography.titleMedium,
                                color = SteppyColors.Ink,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = state.notificationPrefs.enabled && state.profile.tone != CheerTone.QUIET,
                                enabled = state.profile.tone != CheerTone.QUIET,
                                onCheckedChange = { wantOn ->
                                    if (wantOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onChangeNotifPrefs(state.notificationPrefs.copy(enabled = wantOn))
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = SteppyColors.PillContent,
                                    checkedTrackColor = SteppyColors.Green
                                )
                            )
                        }
                        if (state.notificationPrefs.enabled && state.profile.tone != CheerTone.QUIET) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = s.settingNotifTime,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SteppyColors.Muted
                                    )
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "%02d:%02d",
                                            state.notificationPrefs.hour,
                                            state.notificationPrefs.minute
                                        ),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = SteppyColors.Ink,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("settings_notif_time_value")
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showTimePicker = true },
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, SteppyColors.CreamDeep),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_pick_time_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = SteppyColors.Ink,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = s.settingPickTimeBtn,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SteppyColors.Ink
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                WalkTime.entries.forEach { wt ->
                                    val selected = state.notificationPrefs.hour == wt.defaultHour &&
                                        state.notificationPrefs.minute == wt.defaultMinute
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onChangeNotifPrefs(
                                                state.notificationPrefs.copy(
                                                    hour = wt.defaultHour,
                                                    minute = wt.defaultMinute
                                                )
                                            )
                                        },
                                        label = {
                                            Text(String.format(Locale.US, "%02d:%02d", wt.defaultHour, wt.defaultMinute))
                                        },
                                        colors = chipColors()
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            SecondaryPillButton(
                                text = s.settingTestNotifBtn,
                                onClick = {
                                    val needsPerm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    if (needsPerm) {
                                        testNotifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        val sent = ReminderScheduler.sendTestNotification(
                                            context,
                                            state.profile.petName,
                                            lang,
                                            state.profile.tone
                                        )
                                        if (sent) {
                                            scope.launch { snackbarHostState.showSnackbar(s.testNotifSentFeedback) }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "settings_test_notif_button"
                            )
                        }
                    }
                }

                // Sound & Haptics
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = s.settingSoundAndHaptics,
                            style = MaterialTheme.typography.titleMedium,
                            color = SteppyColors.Ink
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MusicNote,
                                    contentDescription = null,
                                    tint = if (state.soundEnabled) SteppyColors.Green else SteppyColors.Muted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = s.settingSoundToggle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = SteppyColors.Ink
                                )
                            }
                            Switch(
                                checked = state.soundEnabled,
                                onCheckedChange = onChangeSoundEnabled,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = SteppyColors.PillContent,
                                    checkedTrackColor = SteppyColors.Green
                                ),
                                modifier = Modifier.testTag("settings_sound_switch")
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Vibration,
                                    contentDescription = null,
                                    tint = if (state.hapticsEnabled) SteppyColors.Green else SteppyColors.Muted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = s.settingHapticsToggle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = SteppyColors.Ink
                                )
                            }
                            Switch(
                                checked = state.hapticsEnabled,
                                onCheckedChange = onChangeHapticsEnabled,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = SteppyColors.PillContent,
                                    checkedTrackColor = SteppyColors.Green
                                ),
                                modifier = Modifier.testTag("settings_haptics_switch")
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        SecondaryPillButton(
                            text = s.settingTestChimeBtn,
                            onClick = {
                                SteppyFeedback.playMilestoneChime(context)
                                scope.launch { snackbarHostState.showSnackbar(s.chimePlayedFeedback) }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "settings_test_chime_button"
                        )
                    }
                }

                // Clearly labeled Preview Mode (ephemeral sample override)
                SoftCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (state.preview.enabled) SteppyColors.GoldLight.copy(alpha = 0.5f) else SteppyColors.CardWhite
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Visibility,
                                    contentDescription = null,
                                    tint = if (state.preview.enabled) SteppyColors.Gold else SteppyColors.Ink,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = s.settingPreviewMode,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SteppyColors.Ink
                                )
                            }
                            Switch(
                                checked = state.preview.enabled,
                                onCheckedChange = onTogglePreviewMode,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = SteppyColors.PillContent,
                                    checkedTrackColor = SteppyColors.Gold
                                ),
                                modifier = Modifier.testTag("settings_preview_switch")
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = s.settingPreviewDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = SteppyColors.Muted
                        )

                        AnimatedVisibility(
                            visible = state.preview.enabled,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = s.previewPoseLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SteppyColors.Ink
                                )
                                Spacer(Modifier.height(6.dp))
                                val walkSteps = ((state.profile.goal * 0.45f).toInt()).coerceAtLeast(1000)
                                val zoomSteps = ((state.profile.goal * 0.70f).toInt()).coerceAtLeast(2000)
                                val presets = listOf(
                                    Triple("chillin", s.statusStill, 0 to 0),
                                    Triple("walking", s.statusWalkingMotion, walkSteps to 0),
                                    Triple("zoomin", s.statusRunningMotion, zoomSteps to 60),
                                    Triple("goal", s.statusGoalDone, state.profile.goal to 0)
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    presets.forEach { (key, label, pair) ->
                                        val isSelected = state.preview.todaySteps == pair.first &&
                                            state.preview.delta5Min == pair.second
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { onSetPreviewPreset(pair.first, pair.second) },
                                            label = { Text(label) },
                                            colors = chipColors(),
                                            modifier = Modifier.testTag("preview_preset_$key")
                                        )
                                    }
                                }

                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = s.previewStageLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SteppyColors.Ink
                                )
                                Spacer(Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    (1..8).forEach { stageNum ->
                                        FilterChip(
                                            selected = state.preview.stageNumber == stageNum,
                                            onClick = { onSetPreviewStage(stageNum) },
                                            label = { Text(String.format(Locale.US, "%d", stageNum)) },
                                            colors = chipColors(),
                                            modifier = Modifier.testTag("preview_stage_$stageNum")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Actions list
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SettingsActionRow(
                            icon = Icons.Outlined.Replay,
                            label = s.settingRerunQuiz,
                            onClick = onRerunQuiz
                        )
                        HorizontalDivider(color = SteppyColors.CreamDeep)
                        SettingsActionRow(
                            icon = Icons.Outlined.PrivacyTip,
                            label = s.settingPrivacy,
                            onClick = { onOpenPrivacy() }
                        )
                        HorizontalDivider(color = SteppyColors.CreamDeep)
                        SettingsActionRow(
                            icon = Icons.Outlined.Info,
                            label = s.settingAbout,
                            onClick = { onOpenAbout() }
                        )
                    }
                }

                // Quick link to Health Connect system settings with live status indicator
                val (hcStatusText, hcStatusDot) = when {
                    state.sdkStatus == HealthSdkStatus.AVAILABLE && state.hasHealthPermission ->
                        s.hcStatusConnected to SteppyColors.Green
                    state.sdkStatus == HealthSdkStatus.AVAILABLE ->
                        s.hcStatusPermissionOff to SteppyColors.Gold
                    state.sdkStatus == HealthSdkStatus.UPDATE_REQUIRED ->
                        s.hcStatusUpdateNeeded to SteppyColors.Gold
                    else -> s.hcStatusUnavailable to SteppyColors.Muted
                }
                SoftCard(
                    onClick = {
                        if (state.sdkStatus == HealthSdkStatus.UPDATE_REQUIRED) {
                            HealthConnectStepsProvider.openPlayStoreForHealthConnect(context)
                        } else {
                            HealthConnectStepsProvider.openHealthConnectSettings(context)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_health_connect_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.settingHealthConnect,
                                style = MaterialTheme.typography.titleMedium,
                                color = SteppyColors.Ink
                            )
                            Spacer(Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(hcStatusDot)
                                )
                                Text(
                                    text = hcStatusText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SteppyColors.Muted
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (state.sdkStatus == HealthSdkStatus.UPDATE_REQUIRED) {
                                s.installHealthConnectBtn
                            } else {
                                s.openSettingsBtn
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = SteppyColors.Green
                        )
                    }
                }

                Text(
                    text = "${s.brand} · ${s.settingVersion}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SteppyColors.Muted,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 12.dp)
                )
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = state.notificationPrefs.hour,
            initialMinute = state.notificationPrefs.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = SteppyColors.CardWhite,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = SteppyColors.Green
                )
            },
            title = {
                Text(
                    text = s.settingNotifTime,
                    style = MaterialTheme.typography.titleLarge,
                    color = SteppyColors.Ink
                )
            },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(
                        state = pickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = SteppyColors.CreamSurface,
                            selectorColor = SteppyColors.Green,
                            timeSelectorSelectedContainerColor = SteppyColors.GoldLight,
                            timeSelectorSelectedContentColor = SteppyColors.Ink,
                            timeSelectorUnselectedContainerColor = SteppyColors.Cream,
                            timeSelectorUnselectedContentColor = SteppyColors.Muted
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onChangeNotifPrefs(
                            state.notificationPrefs.copy(
                                hour = pickerState.hour,
                                minute = pickerState.minute
                            )
                        )
                        showTimePicker = false
                        scope.launch { snackbarHostState.showSnackbar(s.savedFeedback) }
                    },
                    modifier = Modifier.testTag("time_picker_confirm_button")
                ) {
                    Text(s.saveBtn, color = SteppyColors.Green, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(s.cancelBtn, color = SteppyColors.Muted)
                }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SteppyColors.Ink,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = SteppyColors.Ink
        )
    }
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    containerColor = SteppyColors.Cream,
    selectedContainerColor = SteppyColors.Pill,
    selectedLabelColor = SteppyColors.PillContent
)
