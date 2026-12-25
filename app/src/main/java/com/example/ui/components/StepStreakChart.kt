package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.content.CopyDeck
import com.example.core.AppLanguage
import com.example.core.DailyStepsEntry
import com.example.core.StepEngine
import com.example.feedback.SteppyFeedback
import com.example.ui.theme.SteppyColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class StepChartRange {
    WEEKLY,
    MONTHLY
}

/**
 * Interactive weekly (bar + streak connector) and monthly (smooth Bezier area curve)
 * step streak graph drawn natively with Jetpack Compose Canvas.
 * Keeps STEPPYBARA's calm, zero-guilt tone while celebrating consecutive active goal runs.
 */
@Composable
fun StepStreakChartCard(
    allEntries: List<DailyStepsEntry>,
    defaultGoal: Int,
    today: LocalDate,
    lang: AppLanguage,
    locale: Locale,
    onSelectDate: (LocalDate) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = CopyDeck.strings(lang)

    var range by remember { mutableStateOf(StepChartRange.WEEKLY) }
    val series = remember(allEntries, defaultGoal, today, range) {
        val days = if (range == StepChartRange.WEEKLY) 7 else 30
        StepEngine.lastNDays(allEntries, days, defaultGoal, today)
    }

    var selectedIndex by remember(range, series.size) {
        mutableIntStateOf((series.size - 1).coerceAtLeast(0))
    }
    LaunchedEffect(range, series.size) {
        selectedIndex = (series.size - 1).coerceAtLeast(0)
    }

    val safeIndex = selectedIndex.coerceIn(0, (series.size - 1).coerceAtLeast(0))
    val activeEntry = series.getOrNull(safeIndex)
    val periodTotal = remember(series) { series.sumOf { it.steps.toLong() } }
    val periodAvg = remember(periodTotal, series.size) {
        if (series.isEmpty()) 0L else periodTotal / series.size.toLong()
    }
    val bestRun = remember(allEntries) { StepEngine.longestGoalRun(allEntries) }
    val currentRun = remember(allEntries, today) { StepEngine.currentGoalRun(allEntries, today) }
    val maxScale = remember(series, defaultGoal) {
        val highest = series.maxOfOrNull { maxOf(it.steps, it.goal) } ?: defaultGoal
        (highest * 1.15f).roundToInt().coerceAtLeast(maxOf(defaultGoal, 1000))
    }
    val hasAnySteps = remember(series) { series.any { it.steps > 0 } }
    val goalLineValue = remember(activeEntry, defaultGoal) {
        (activeEntry?.goal ?: defaultGoal).coerceAtLeast(1)
    }

    // Smoothly animate chart bars/curve on range switch or data update
    var appearTarget by remember(range) { mutableStateOf(false) }
    LaunchedEffect(range) { appearTarget = true }
    val revealProgress by animateFloatAsState(
        targetValue = if (appearTarget) 1f else 0.15f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "chart_reveal"
    )

    val dayUnit = { count: Int -> if (count == 1) s.chartDayUnit else s.chartDaysUnit }

    SoftCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("step_streak_chart_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header + Segmented Weekly/Monthly Pill Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.chartTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = SteppyColors.Ink,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${s.chartBestRun}: ${StepEngine.formatNumber(bestRun)} ${dayUnit(bestRun)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SteppyColors.Muted
                    )
                }

                Spacer(Modifier.size(8.dp))

                RangeTogglePill(
                    selected = range,
                    weeklyLabel = s.chartWeekly,
                    monthlyLabel = s.chartMonthly,
                    onSelect = { next ->
                        if (next != range) {
                            SteppyFeedback.playSoftPop(context)
                            range = next
                        }
                    }
                )
            }

            Spacer(Modifier.height(14.dp))

            // 3 compact KPI pills: Total | Avg / day | Active streak run
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChartKpiChip(
                    label = s.chartTotalLabel,
                    value = StepEngine.formatNumber(periodTotal),
                    accent = SteppyColors.Ink,
                    modifier = Modifier.weight(1f)
                )
                ChartKpiChip(
                    label = s.chartAvgLabel,
                    value = StepEngine.formatNumber(periodAvg),
                    accent = SteppyColors.Gold,
                    modifier = Modifier.weight(1f)
                )
                ChartKpiChip(
                    label = s.chartCurrentRun,
                    value = "${StepEngine.formatNumber(currentRun)} ${dayUnit(currentRun)}",
                    accent = if (currentRun > 0) SteppyColors.Green else SteppyColors.Muted,
                    icon = if (currentRun > 0) Icons.Filled.AutoAwesome else Icons.Filled.EmojiEvents,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Interactive tooltip readout synced to tapped/scrubbed index
            if (activeEntry != null) {
                ChartSelectionTooltip(
                    entry = activeEntry,
                    locale = locale,
                    stepsUnit = s.stepsUnit,
                    goalHitLabel = s.goalHitLabel,
                    strollLabel = s.journeyStrollLabel,
                    quietLabel = s.quietDayLabel
                )
            }

            Spacer(Modifier.height(12.dp))

            // Keep time-series Canvas strictly LTR chronological for accurate touch scrub mapping
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Inline goal reference tag right above the chart canvas
                    val goalFraction = (goalLineValue.toFloat() / maxScale.toFloat()).coerceIn(0.05f, 0.95f)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .semantics {
                                contentDescription = "${s.chartTitle}, ${StepEngine.formatNumber(periodTotal)} ${s.stepsUnit}"
                            }
                            .pointerInput(series.size) {
                                fun pickIndex(x: Float) {
                                    if (series.isEmpty()) return
                                    val sidePad = 14.dp.toPx()
                                    val usableW = (size.width - sidePad * 2f).coerceAtLeast(1f)
                                    val norm = ((x - sidePad) / usableW).coerceIn(0f, 1f)
                                    val idx = (norm * (series.size - 1)).roundToInt().coerceIn(0, series.size - 1)
                                    if (idx != selectedIndex) {
                                        selectedIndex = idx
                                        SteppyFeedback.playSoftPop(context)
                                        runCatching { StepEngine.parseLocalDateKey(series[idx].dateKey) }
                                            .getOrNull()
                                            ?.let(onSelectDate)
                                    }
                                }
                                coroutineScope {
                                    launch {
                                        detectTapGestures { offset -> pickIndex(offset.x) }
                                    }
                                    launch {
                                        detectHorizontalDragGestures { change, _ ->
                                            change.consume()
                                            pickIndex(change.position.x)
                                        }
                                    }
                                }
                            }
                            .testTag("step_streak_canvas")
                    ) {
                        val goalBadgeTopPad = ((maxHeight - 36.dp) * (1f - goalFraction).coerceIn(0.04f, 0.88f))
                            .coerceAtLeast(4.dp)
                        val green = SteppyColors.Green
                        val greenLight = SteppyColors.GreenLight
                        val gold = SteppyColors.Gold
                        val creamDeep = SteppyColors.CreamDeep
                        val neutral = SteppyColors.NeutralBar
                        val ink = SteppyColors.Ink

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (series.isEmpty()) return@Canvas
                            val sidePad = 14.dp.toPx()
                            val topPad = 14.dp.toPx()
                            val bottomPad = 10.dp.toPx()
                            val plotW = (size.width - sidePad * 2f).coerceAtLeast(1f)
                            val plotH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                            val baseY = topPad + plotH

                            fun xAt(index: Int): Float =
                                if (series.size == 1) sidePad + plotW / 2f
                                else sidePad + (index.toFloat() / (series.size - 1)) * plotW

                            fun yAt(steps: Int): Float {
                                val ratio = (steps.toFloat() / maxScale.toFloat()).coerceIn(0f, 1f)
                                return baseY - ratio * plotH * revealProgress
                            }

                            fun yForRaw(steps: Int): Float {
                                val ratio = (steps.toFloat() / maxScale.toFloat()).coerceIn(0f, 1f)
                                return baseY - ratio * plotH
                            }

                            // Subtle horizontal reference gridlines (25%, 50%, 75%)
                            listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                                val gy = baseY - plotH * frac
                                drawLine(
                                    color = creamDeep.copy(alpha = 0.6f),
                                    start = Offset(sidePad, gy),
                                    end = Offset(size.width - sidePad, gy),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            // Baseline
                            drawLine(
                                color = creamDeep,
                                start = Offset(sidePad, baseY),
                                end = Offset(size.width - sidePad, baseY),
                                strokeWidth = 1.5.dp.toPx()
                            )

                            // Dashed golden Daily Goal threshold line
                            val goalY = yForRaw(goalLineValue)
                            drawLine(
                                color = gold.copy(alpha = 0.85f),
                                start = Offset(sidePad, goalY),
                                end = Offset(size.width - sidePad, goalY),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )

                            if (range == StepChartRange.WEEKLY) {
                                // Vertical highlight column for selected day
                                val selX = xAt(safeIndex)
                                val barW = (plotW / (series.size * 1.65f)).coerceIn(18.dp.toPx(), 34.dp.toPx())
                                drawRoundRect(
                                    color = gold.copy(alpha = 0.14f),
                                    topLeft = Offset(selX - barW * 0.72f, topPad - 4.dp.toPx()),
                                    size = Size(barW * 1.44f, plotH + 8.dp.toPx()),
                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                                )

                                // Rounded vertical bars
                                series.forEachIndexed { idx, entry ->
                                    val cx = xAt(idx)
                                    val hitGoal = entry.goal > 0 && entry.steps >= entry.goal
                                    val barTop = if (entry.steps == 0) baseY - 6.dp.toPx()
                                    else minOf(yAt(entry.steps), baseY - 8.dp.toPx())
                                    val barH = (baseY - barTop).coerceAtLeast(6.dp.toPx())
                                    val barColor = when {
                                        hitGoal -> green
                                        entry.steps > 0 -> gold.copy(alpha = 0.82f)
                                        else -> neutral
                                    }
                                    drawRoundRect(
                                        color = if (idx == safeIndex) barColor else barColor.copy(alpha = 0.86f),
                                        topLeft = Offset(cx - barW / 2f, barTop),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                                    )
                                }

                                // Connected glowing streak line across consecutive goal-hit days
                                for (i in 0 until series.lastIndex) {
                                    val a = series[i]
                                    val b = series[i + 1]
                                    val aHit = a.goal > 0 && a.steps >= a.goal
                                    val bHit = b.goal > 0 && b.steps >= b.goal
                                    if (aHit && bHit) {
                                        val p1 = Offset(xAt(i), yAt(a.steps))
                                        val p2 = Offset(xAt(i + 1), yAt(b.steps))
                                        drawLine(
                                            color = Color.White,
                                            start = p1,
                                            end = p2,
                                            strokeWidth = 5.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                        drawLine(
                                            color = green,
                                            start = p1,
                                            end = p2,
                                            strokeWidth = 2.6.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }

                                // Node rings on goal-hit days + prominent ring on selected day
                                series.forEachIndexed { idx, entry ->
                                    val hitGoal = entry.goal > 0 && entry.steps >= entry.goal
                                    if (hitGoal || idx == safeIndex) {
                                        val pt = Offset(xAt(idx), if (entry.steps == 0) baseY - 3.dp.toPx() else yAt(entry.steps))
                                        val outerR = if (idx == safeIndex) 7.5.dp.toPx() else 5.dp.toPx()
                                        drawCircle(
                                            color = Color.White,
                                            radius = outerR,
                                            center = pt
                                        )
                                        drawCircle(
                                            color = when {
                                                hitGoal -> green
                                                idx == safeIndex -> ink
                                                else -> gold
                                            },
                                            radius = outerR - 2.dp.toPx(),
                                            center = pt
                                        )
                                    }
                                }
                            } else {
                                // Monthly: smooth cubic Bezier area line chart
                                val points = series.mapIndexed { idx, entry ->
                                    Offset(xAt(idx), yAt(entry.steps))
                                }

                                val linePath = Path().apply {
                                    moveTo(points.first().x, points.first().y)
                                    for (i in 0 until points.lastIndex) {
                                        val curr = points[i]
                                        val next = points[i + 1]
                                        val cx = (curr.x + next.x) / 2f
                                        cubicTo(cx, curr.y, cx, next.y, next.x, next.y)
                                    }
                                }

                                val areaPath = Path().apply {
                                    addPath(linePath)
                                    lineTo(points.last().x, baseY)
                                    lineTo(points.first().x, baseY)
                                    close()
                                }

                                drawPath(
                                    path = areaPath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            green.copy(alpha = 0.28f),
                                            greenLight.copy(alpha = 0.14f),
                                            Color.Transparent
                                        ),
                                        startY = topPad,
                                        endY = baseY
                                    )
                                )

                                // Base smooth curve
                                drawPath(
                                    path = linePath,
                                    color = gold.copy(alpha = 0.85f),
                                    style = Stroke(
                                        width = 2.6.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )

                                // Highlight consecutive goal-hit streak ribbons in bold emerald
                                for (i in 0 until series.lastIndex) {
                                    val aHit = series[i].goal > 0 && series[i].steps >= series[i].goal
                                    val bHit = series[i + 1].goal > 0 && series[i + 1].steps >= series[i + 1].goal
                                    if (aHit && bHit) {
                                        val seg = Path().apply {
                                            val curr = points[i]
                                            val next = points[i + 1]
                                            val cx = (curr.x + next.x) / 2f
                                            moveTo(curr.x, curr.y)
                                            cubicTo(cx, curr.y, cx, next.y, next.x, next.y)
                                        }
                                        drawPath(
                                            path = seg,
                                            color = green,
                                            style = Stroke(
                                                width = 3.6.dp.toPx(),
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round
                                            )
                                        )
                                    }
                                }

                                // Goal-hit dots along curve
                                series.forEachIndexed { idx, entry ->
                                    val hitGoal = entry.goal > 0 && entry.steps >= entry.goal
                                    if (hitGoal) {
                                        drawCircle(color = Color.White, radius = 4.2.dp.toPx(), center = points[idx])
                                        drawCircle(color = green, radius = 2.8.dp.toPx(), center = points[idx])
                                    }
                                }

                                // Vertical scrub crosshair + active marker halo
                                val activePt = points[safeIndex]
                                drawLine(
                                    color = ink.copy(alpha = 0.25f),
                                    start = Offset(activePt.x, topPad),
                                    end = Offset(activePt.x, baseY),
                                    strokeWidth = 1.4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                )
                                drawCircle(
                                    color = green.copy(alpha = 0.20f),
                                    radius = 12.dp.toPx(),
                                    center = activePt
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 7.dp.toPx(),
                                    center = activePt
                                )
                                val activeHit = series[safeIndex].goal > 0 && series[safeIndex].steps >= series[safeIndex].goal
                                drawCircle(
                                    color = if (activeHit) green else if (series[safeIndex].steps > 0) gold else ink,
                                    radius = 4.5.dp.toPx(),
                                    center = activePt
                                )
                            }
                        }

                        // Goal pill label neatly pinned at the right end of the goal line
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SteppyColors.GoldLight.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, SteppyColors.Gold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = goalBadgeTopPad, end = 6.dp)
                        ) {
                            Text(
                                text = "${s.chartGoalLine} ${StepEngine.formatNumber(goalLineValue)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SteppyColors.Ink,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }

                        // Gentle empty state message when no steps recorded yet in this window
                        if (!hasAnySteps) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SteppyColors.CardWhite.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, SteppyColors.CreamDeep),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = s.chartEmptyNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SteppyColors.Muted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Chronological axis tick labels
                    if (range == StepChartRange.WEEKLY) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            series.forEachIndexed { idx, entry ->
                                val parsed = runCatching { StepEngine.parseLocalDateKey(entry.dateKey) }.getOrNull()
                                val label = parsed?.format(DateTimeFormatter.ofPattern("EEEEE", locale)) ?: ""
                                val isSel = idx == safeIndex
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSel) SteppyColors.Ink else SteppyColors.Muted,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        val tickIndices = listOf(0, 7, 14, 21, series.lastIndex).distinct()
                        val tickFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMM d", locale) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            tickIndices.forEach { idx ->
                                val parsed = runCatching { StepEngine.parseLocalDateKey(series[idx].dateKey) }.getOrNull()
                                val label = parsed?.format(tickFormatter) ?: ""
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SteppyColors.Muted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = s.chartScrubHint,
                style = MaterialTheme.typography.labelSmall,
                color = SteppyColors.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RangeTogglePill(
    selected: StepChartRange,
    weeklyLabel: String,
    monthlyLabel: String,
    onSelect: (StepChartRange) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = SteppyColors.CreamSurface,
        border = BorderStroke(1.dp, SteppyColors.CreamDeep)
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            listOf(
                StepChartRange.WEEKLY to weeklyLabel,
                StepChartRange.MONTHLY to monthlyLabel
            ).forEach { (option, label) ->
                val isSelected = selected == option
                val bg by animateColorAsState(
                    targetValue = if (isSelected) SteppyColors.Pill else Color.Transparent,
                    animationSpec = tween(200),
                    label = "toggle_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) SteppyColors.PillContent else SteppyColors.Muted,
                    animationSpec = tween(200),
                    label = "toggle_fg"
                )
                Surface(
                    onClick = { onSelect(option) },
                    shape = RoundedCornerShape(999.dp),
                    color = bg,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(if (option == StepChartRange.WEEKLY) "chart_toggle_weekly" else "chart_toggle_monthly")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = fg,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartKpiChip(
    label: String,
    value: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SteppyColors.CreamSurface)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SteppyColors.Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ChartSelectionTooltip(
    entry: DailyStepsEntry,
    locale: Locale,
    stepsUnit: String,
    goalHitLabel: String,
    strollLabel: String,
    quietLabel: String
) {
    val hitGoal = entry.goal > 0 && entry.steps >= entry.goal

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SteppyColors.CardWhite,
        border = BorderStroke(1.2.dp, if (hitGoal) SteppyColors.Green.copy(alpha = 0.45f) else SteppyColors.CreamDeep),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chart_selection_tooltip")
    ) {
        AnimatedContent(
            targetState = entry,
            transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
            label = "chart_tooltip"
        ) { target ->
            val targetParsed = remember(target.dateKey) {
                runCatching { StepEngine.parseLocalDateKey(target.dateKey) }.getOrNull()
            }
            val targetDateLabel = remember(targetParsed, locale) {
                targetParsed?.format(DateTimeFormatter.ofPattern("EEE, MMM d", locale)) ?: target.dateKey
            }
            val targetPct = if (target.goal > 0) ((target.steps.toFloat() / target.goal.toFloat()) * 100f).roundToInt() else 0
            val targetHit = target.goal > 0 && target.steps >= target.goal
            val targetStatusText = when {
                targetHit -> goalHitLabel
                target.steps > 0 -> strollLabel
                else -> quietLabel
            }
            val targetStatusColor = when {
                targetHit -> SteppyColors.Green
                target.steps > 0 -> SteppyColors.Gold
                else -> SteppyColors.Muted
            }
            val targetStatusIcon = when {
                targetHit -> Icons.Filled.CheckCircle
                target.steps > 0 -> Icons.Outlined.Park
                else -> Icons.Outlined.Nightlight
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = targetDateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = SteppyColors.Muted
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = StepEngine.formatNumber(target.steps),
                            style = MaterialTheme.typography.titleMedium,
                            color = SteppyColors.Ink,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$stepsUnit ($targetPct%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = SteppyColors.Muted,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }
                StatusPill(
                    label = targetStatusText,
                    accentColor = targetStatusColor,
                    icon = targetStatusIcon
                )
            }
        }
    }
}
