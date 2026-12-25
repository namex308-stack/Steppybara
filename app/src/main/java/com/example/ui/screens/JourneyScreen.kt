package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.content.CopyDeck
import com.example.core.AppLanguage
import com.example.core.CapyPose
import com.example.core.DailyStepsEntry
import com.example.core.StepEngine
import com.example.ui.components.GoalProgressBar
import com.example.ui.components.PreviewModeBanner
import com.example.ui.components.SecondaryPillButton
import com.example.ui.components.SoftCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StepStreakChartCard
import com.example.ui.theme.SteppyColors
import com.example.viewmodel.MainUiState
import com.example.viewmodel.SharePayload
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

@Composable
fun JourneyScreen(
    state: MainUiState,
    onOpenShare: (SharePayload) -> Unit = {},
    onExitPreview: () -> Unit = {}
) {
    val lang = state.profile.language
    val s = CopyDeck.strings(lang)
    val today = remember { LocalDate.now() }
    val currentMonth = remember(today) { YearMonth.from(today) }
    val locale = if (lang == AppLanguage.AR) Locale.forLanguageTag("ar-EG-u-nu-latn") else Locale.US

    var displayedMonth by remember { mutableStateOf(currentMonth) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(today) }

    val entryMap = remember(state.dailyEntries) {
        state.dailyEntries.associateBy { it.dateKey }
    }
    val monthDays = StepEngine.lastNDays(state.dailyEntries, 30, state.profile.goal, today).reversed()
    val weekTotal = StepEngine.weekTotal(state.dailyEntries, today)
    val bestDay = StepEngine.bestDaySteps(state.dailyEntries)
    val goalDays = StepEngine.countGoalDays(state.dailyEntries)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SteppyColors.Cream),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = s.journeyTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = SteppyColors.Ink
                )
                if (state.preview.enabled) {
                    Spacer(Modifier.height(10.dp))
                    PreviewModeBanner(
                        label = s.previewModeBanner,
                        exitLabel = s.previewExitBtn,
                        onExit = onExitPreview
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            // 2x2 Summary Stat Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = s.statThisWeek,
                        value = StepEngine.formatNumber(weekTotal),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = s.statBestDay,
                        value = StepEngine.formatNumber(bestDay),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = s.statLifetime,
                        value = StepEngine.formatNumber(state.displayLifetimeSteps),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = s.statGoalDays,
                        value = StepEngine.formatNumber(goalDays),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Interactive Weekly & Monthly Step Streak Graph
            item {
                Spacer(Modifier.height(6.dp))
                StepStreakChartCard(
                    allEntries = state.dailyEntries,
                    defaultGoal = state.profile.goal,
                    today = today,
                    lang = lang,
                    locale = locale,
                    onSelectDate = { date ->
                        selectedDate = date
                        displayedMonth = YearMonth.from(date)
                    }
                )
            }

            // Interactive Monthly Calendar Heatmap
            item {
                Spacer(Modifier.height(6.dp))
                MonthlyHeatmapCard(
                    title = s.journeyCalendarTitle,
                    month = displayedMonth,
                    canGoNext = displayedMonth.isBefore(currentMonth),
                    showTodayJump = displayedMonth != currentMonth || selectedDate != today,
                    todayLabel = s.journeyTodayBtn,
                    prevMonthDesc = s.prevMonthDesc,
                    nextMonthDesc = s.nextMonthDesc,
                    today = today,
                    selectedDate = selectedDate,
                    entryMap = entryMap,
                    defaultGoal = state.profile.goal,
                    locale = locale,
                    legendQuiet = s.journeyLegendQuiet,
                    legendGoal = s.journeyLegendGoal,
                    onJumpToToday = {
                        displayedMonth = currentMonth
                        selectedDate = today
                    },
                    onPrevMonth = { displayedMonth = displayedMonth.minusMonths(1) },
                    onNextMonth = {
                        if (displayedMonth.isBefore(currentMonth)) {
                            displayedMonth = displayedMonth.plusMonths(1)
                        }
                    },
                    onSelectDate = { date ->
                        selectedDate = if (selectedDate == date) null else date
                    }
                )
            }

            // Expandable Day Detail Card
            item {
                val activeDate = selectedDate
                AnimatedVisibility(
                    visible = activeDate != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    if (activeDate != null) {
                        val key = StepEngine.toLocalDateKey(activeDate)
                        val entry = entryMap[key] ?: DailyStepsEntry(
                            dateKey = key,
                            steps = 0,
                            goal = state.profile.goal
                        )
                        SelectedDayDetailCard(
                            date = activeDate,
                            entry = entry,
                            locale = locale,
                            stepsUnit = s.stepsUnit,
                            goalHitLabel = s.goalHitLabel,
                            strollLabel = s.journeyStrollLabel,
                            quietLabel = s.quietDayLabel,
                            shareLabel = s.journeyShareDayBtn,
                            onShareDay = {
                                val pose = when {
                                    entry.goal > 0 && entry.steps >= entry.goal -> CapyPose.FLEX
                                    entry.steps > 0 -> CapyPose.WALK
                                    else -> CapyPose.LYING_LEAF
                                }
                                onOpenShare(
                                    SharePayload(
                                        steps = entry.steps,
                                        headlineOverride = CopyDeck.format(
                                            s.shareHeadline,
                                            mapOf(
                                                "name" to state.profile.petName,
                                                "steps" to StepEngine.formatNumber(entry.steps)
                                            )
                                        ),
                                        pose = pose
                                    )
                                )
                            }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = s.journeyHistory,
                    style = MaterialTheme.typography.titleLarge,
                    color = SteppyColors.Ink
                )
            }

            items(monthDays, key = { it.dateKey }) { day ->
                DailyRow(
                    entry = day,
                    locale = locale,
                    quietLabel = s.quietDayLabel,
                    goalHitLabel = s.goalHitLabel,
                    stepsUnit = s.stepsUnit,
                    onClick = {
                        runCatching { StepEngine.parseLocalDateKey(day.dateKey) }.getOrNull()?.let { date ->
                            selectedDate = date
                            displayedMonth = YearMonth.from(date)
                        }
                    }
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun MonthlyHeatmapCard(
    title: String,
    month: YearMonth,
    canGoNext: Boolean,
    showTodayJump: Boolean,
    todayLabel: String,
    prevMonthDesc: String,
    nextMonthDesc: String,
    today: LocalDate,
    selectedDate: LocalDate?,
    entryMap: Map<String, DailyStepsEntry>,
    defaultGoal: Int,
    locale: Locale,
    legendQuiet: String,
    legendGoal: String,
    onJumpToToday: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit
) {
    val monthFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMMM yyyy", locale) }
    val firstDayOfWeek = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val weekHeaders = remember(firstDayOfWeek, locale) {
        (0..6).map { offset ->
            val dow = firstDayOfWeek.plus(offset.toLong())
            dow.getDisplayName(java.time.format.TextStyle.NARROW, locale)
        }
    }

    val firstOfMonth = month.atDay(1)
    val leadingBlanks = (firstOfMonth.dayOfWeek.value - firstDayOfWeek.value + 7) % 7
    val totalDays = month.lengthOfMonth()
    val totalCells = ((leadingBlanks + totalDays + 6) / 7) * 7
    val weeksCount = totalCells / 7

    SoftCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = SteppyColors.Ink
                    )
                    Text(
                        text = month.format(monthFormatter),
                        style = MaterialTheme.typography.labelMedium,
                        color = SteppyColors.Muted
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showTodayJump) {
                        OutlinedButton(
                            onClick = onJumpToToday,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, SteppyColors.CreamDeep),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("heatmap_today_button")
                        ) {
                            Text(
                                text = todayLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = SteppyColors.Ink
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    IconButton(
                        onClick = onPrevMonth,
                        modifier = Modifier.testTag("heatmap_prev_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = prevMonthDesc,
                            tint = SteppyColors.Ink
                        )
                    }
                    IconButton(
                        onClick = onNextMonth,
                        enabled = canGoNext,
                        modifier = Modifier.testTag("heatmap_next_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = nextMonthDesc,
                            tint = if (canGoNext) SteppyColors.Ink else SteppyColors.NeutralBar
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Weekday header row
            Row(modifier = Modifier.fillMaxWidth()) {
                weekHeaders.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = SteppyColors.Muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Calendar grid
            for (week in 0 until weeksCount) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = week * 7 + col
                        val dayOfMonth = cellIndex - leadingBlanks + 1
                        if (dayOfMonth in 1..totalDays) {
                            val date = month.atDay(dayOfMonth)
                            val dateKey = StepEngine.toLocalDateKey(date)
                            val entry = entryMap[dateKey]
                            val steps = entry?.steps ?: 0
                            val goal = (entry?.goal ?: defaultGoal).coerceAtLeast(1)
                            val ratio = steps.toFloat() / goal.toFloat()
                            val isSelected = selectedDate == date
                            val isToday = date == today
                            val isFuture = date.isAfter(today)

                            val fillColor = when {
                                isFuture -> Color.Transparent
                                steps == 0 -> SteppyColors.CreamSurface
                                ratio < 0.5f -> SteppyColors.GoldLight
                                ratio < 1f -> SteppyColors.GreenLight
                                else -> SteppyColors.Green
                            }
                            val textColor = when {
                                isFuture -> SteppyColors.NeutralBar
                                ratio >= 1f -> Color.White
                                else -> SteppyColors.Ink
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .padding(vertical = 2.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(fillColor)
                                    .then(
                                        when {
                                            isSelected -> Modifier.border(2.dp, SteppyColors.Ink, RoundedCornerShape(10.dp))
                                            isToday -> Modifier.border(1.5.dp, SteppyColors.Gold, RoundedCornerShape(10.dp))
                                            else -> Modifier
                                        }
                                    )
                                    .clickable(enabled = !isFuture) { onSelectDate(date) }
                                    .testTag("heatmap_day_$dateKey"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%d", dayOfMonth),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = textColor,
                                    fontWeight = if (isToday || isSelected || ratio >= 1f) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).height(48.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 4-tier warm legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = legendQuiet,
                    style = MaterialTheme.typography.labelSmall,
                    color = SteppyColors.Muted
                )
                Spacer(Modifier.width(6.dp))
                listOf(
                    SteppyColors.CreamSurface,
                    SteppyColors.GoldLight,
                    SteppyColors.GreenLight,
                    SteppyColors.Green
                ).forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(swatch)
                            .border(0.5.dp, SteppyColors.CreamDeep, RoundedCornerShape(3.dp))
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Spacer(Modifier.width(2.dp))
                Text(
                    text = legendGoal,
                    style = MaterialTheme.typography.labelSmall,
                    color = SteppyColors.Muted
                )
            }
        }
    }
}

@Composable
private fun SelectedDayDetailCard(
    date: LocalDate,
    entry: DailyStepsEntry,
    locale: Locale,
    stepsUnit: String,
    goalHitLabel: String,
    strollLabel: String,
    quietLabel: String,
    shareLabel: String,
    onShareDay: () -> Unit
) {
    val dateLabel = date.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", locale))
    val hitGoal = entry.goal > 0 && entry.steps >= entry.goal
    val progress = if (entry.goal > 0) (entry.steps.toFloat() / entry.goal.toFloat()).coerceIn(0f, 1f) else 0f

    val statusText = when {
        hitGoal -> goalHitLabel
        entry.steps > 0 -> strollLabel
        else -> quietLabel
    }
    val statusColor = when {
        hitGoal -> SteppyColors.Green
        entry.steps > 0 -> SteppyColors.Gold
        else -> SteppyColors.Muted
    }
    val statusIcon = when {
        hitGoal -> Icons.Filled.CheckCircle
        entry.steps > 0 -> Icons.Outlined.Park
        else -> Icons.Outlined.Nightlight
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journey_day_detail_card"),
        shape = RoundedCornerShape(22.dp),
        color = SteppyColors.CardWhite,
        border = BorderStroke(1.5.dp, SteppyColors.Gold.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = SteppyColors.Ink,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    label = statusText,
                    accentColor = statusColor,
                    icon = statusIcon
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = StepEngine.formatNumber(entry.steps),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SteppyColors.Ink,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$stepsUnit / ${StepEngine.formatNumber(entry.goal)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SteppyColors.Muted,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            GoalProgressBar(
                progress = progress,
                height = 8.dp,
                fillColor = if (hitGoal) SteppyColors.Green else SteppyColors.Gold
            )
            Spacer(Modifier.height(14.dp))
            SecondaryPillButton(
                text = shareLabel,
                onClick = onShareDay,
                modifier = Modifier.fillMaxWidth(),
                testTag = "journey_share_day_button"
            )
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    SoftCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = SteppyColors.Muted
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = SteppyColors.Ink,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DailyRow(
    entry: DailyStepsEntry,
    locale: Locale,
    quietLabel: String,
    goalHitLabel: String,
    stepsUnit: String,
    onClick: () -> Unit
) {
    val parsed = runCatching { StepEngine.parseLocalDateKey(entry.dateKey) }.getOrNull()
    val dateLabel = parsed?.format(DateTimeFormatter.ofPattern("EEE, MMM d", locale)) ?: entry.dateKey
    val hitGoal = entry.goal > 0 && entry.steps >= entry.goal
    val progress = if (entry.goal > 0) (entry.steps.toFloat() / entry.goal.toFloat()).coerceIn(0f, 1f) else 0f

    SoftCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = SteppyColors.Ink
                    )
                    if (hitGoal) {
                        Spacer(Modifier.size(6.dp))
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = goalHitLabel,
                            tint = SteppyColors.Green,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = if (entry.steps == 0) quietLabel else "${StepEngine.formatNumber(entry.steps)} $stepsUnit",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (entry.steps == 0) SteppyColors.Muted else SteppyColors.Ink,
                    fontWeight = if (hitGoal) FontWeight.SemiBold else FontWeight.Normal
                )
            }
            if (entry.steps > 0) {
                Spacer(Modifier.height(8.dp))
                GoalProgressBar(
                    progress = progress,
                    height = 6.dp,
                    fillColor = if (hitGoal) SteppyColors.Green else SteppyColors.Gold.copy(alpha = 0.8f)
                )
            }
        }
    }
}
