package com.example.test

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.test.data.download.Achievement
import com.example.test.data.download.DownloadViewModel
import com.example.test.data.download.StreakState
import java.time.LocalDate
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.dropUnlessResumed
import com.example.test.data.NutrtionData.WeightLog
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.marker.rememberDefaultCartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.component.LineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import java.time.format.DateTimeFormatter

@Composable
fun GoalHomePage(viewModel: DownloadViewModel = viewModel(),
                 navController: NavController) {

    val closestAchievement by viewModel.closestAchievement.collectAsStateWithLifecycle()
    val streaks by viewModel.streakState.collectAsStateWithLifecycle()

    val recent by viewModel.recentWeights.collectAsStateWithLifecycle()
    val latest by viewModel.latestWeight.collectAsStateWithLifecycle()

    val goal by viewModel.activeGoal.collectAsStateWithLifecycle()

    Scaffold(
//        topBar = {
//            topBar(actions = {
//                TopBarIcon(
//                    imageVector = if (goal != null) Icons.Default.Edit
//                    else Icons.Default.Calculate,
//                    contentDescription = if (goal != null) "Edit Goals"
//                    else "Calculate Goals",
//                    onClick = dropUnlessResumed { navController.navigate("MacroCalc") }
//                )
//            })
//        },
        bottomBar = {
            BotNavBar(
                navController = navController,
                currentRoute = "GoalHomePage"
            )
        }
    )
    { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(10.dp)
        ) {

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Hello!",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Time to improve yourself!",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }

                TopBarIcon(
                    imageVector = if (goal != null) Icons.Default.Edit
                    else Icons.Default.Calculate,
                    contentDescription = if (goal != null) "Edit Goals"
                    else "Calculate Goals",
                    onClick = dropUnlessResumed { navController.navigate("MacroCalc") }
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 16.dp, horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ){
                item {
                    StreaksCard(
                        streakState = streaks,
                        onFoodClick = { navController.navigate(("FoodCalendarScreen")) },
                        onExerciseClick = { navController.navigate(("CalendarScreen")) }
                    )
                }

                item {
                    AchievementPreviewCard(
                        achievement = closestAchievement,
                        onClick = { navController.navigate("AchievementScreen") }
                    )
                }

                item { GoalWeightCard(
                    weights = recent,
                    latest = latest,
                    targetWeight = goal?.targetWeight,
                    targetDate = goal?.targetDate?.let { LocalDate.parse(it) },
                    onSubmitWeight = { viewModel.logWeight(it) }
                )}
            }
        }
    }
}

@Composable
fun AchievementPreviewCard(
    achievement: Achievement?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (achievement == null) return // Loading state

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Circular Progress with Icon inside
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(64.dp)
            ) {
                // Background ring
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    strokeWidth = 6.dp
                )
                // Actual progress ring
                CircularProgressIndicator(
                    progress = { achievement.progressFraction },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 6.dp,
                    strokeCap = StrokeCap.Round
                )
                // Icon
                Icon(
                    imageVector = achievement.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 2. Text Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Next up: ${achievement.title}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Progress text (e.g., "7 / 10")
                Text(
                    text = "${achievement.currentProgress.coerceAtMost(achievement.targetProgress)} / ${achievement.targetProgress}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // 3. Chevron right to indicate it's clickable
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "View Achievements",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun StreaksCard(
    streakState: StreakState,
    onFoodClick: () -> Unit,
    onExerciseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentWeekDays = remember {
        val startOfWeek = LocalDate.now()
            .with(java.time.temporal.TemporalAdjusters.previousOrSame
                (java.time.DayOfWeek.MONDAY))
        (0..6).map { startOfWeek.plusDays(it.toLong()) }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Food Streak Row
            StreakRow(
                title = "Food Log",
                streakCount = streakState.foodStreak,
                loggedDays = streakState.foodDaysThisWeek,
                currentWeekDays = currentWeekDays,
                streakUnit = "Days",
                onClick = onFoodClick
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            // Exercise Streak Row
            StreakRow(
                title = "Workouts",
                streakCount = streakState.exerciseStreak,
                loggedDays = streakState.exerciseDaysThisWeek,
                currentWeekDays = currentWeekDays,
                streakUnit = "Weeks",
                onClick = onExerciseClick
            )
        }
    }
}


@Composable
private fun StreakRow(
    title: String,
    streakCount: Int,
    loggedDays: Set<LocalDate>,
    currentWeekDays: List<LocalDate>,
    streakUnit: String,
    onClick: () -> Unit
) {
    val isActive = streakCount > 0
    val activeColor = Color(0xFFFF7043) // Deep Orange for fire
    val inactiveColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(8.dp) // Slight padding inside the clickable area
    ) {
        // --- TOP ROW: Icon & Text ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                tint = if (isActive) activeColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$streakCount $streakUnit",
                    style = MaterialTheme.typography.titleLarge, // Made slightly larger since it has space now
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- BOTTOM ROW: Days of the Week ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val today = LocalDate.now()

            currentWeekDays.forEach { date ->
                val isLogged = loggedDays.contains(date)
                val isToday = date == today

                // Circle Background
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (isLogged) activeColor else inactiveColor)
                        .then(
                            if (isToday) {
                                Modifier.border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = date.dayOfWeek.name.take(2),
                        fontSize = 11.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (isLogged) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}


@Composable
fun GoalWeightCard(
    weights: List<WeightLog>,           // ordered DESC (newest first)
    latest: WeightLog?,
    targetWeight: Float?,
    targetDate: LocalDate?,
    onSubmitWeight: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val chartPoints = remember(weights) {
        weights.sortedBy { it.date }     // Vico needs oldest → newest
            .map { LocalDate.parse(it.date) to it.weight }
    }

    val delta = remember(chartPoints) {
        if (chartPoints.size < 2) null
        else {
            val newest = chartPoints.last().second
            val cutoff = chartPoints.last().first.minusDays(7)
            val weekAgo = chartPoints.lastOrNull { it.first <= cutoff }?.second
            if (weekAgo == null) null else newest - weekAgo
        }
    }

    Card(modifier = modifier, elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp)) {
            // ── Header ────────────────────────────────────────────────
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Body Weight", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = latest?.let { "${it.weight} kg" } ?: "—",
                        fontWeight = FontWeight.Bold
                    )
                    delta?.let {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${if (it >= 0) "+" else ""}${String.format("%.1f", it)} kg",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (it <= 0) Color(0xFF4CAF50) else Color(0xFFE57373)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Chart ─────────────────────────────────────────────────
            if (chartPoints.isEmpty()) {
                Box(
                    Modifier.fillMaxWidth().height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Log your first weight below",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                WeightLineChart(points = chartPoints,
                    targetWeight = targetWeight,
                    targetDate = targetDate,
                    Modifier.fillMaxWidth().height(180.dp))
            }

            Spacer(Modifier.height(12.dp))

            // ── Input ─────────────────────────────────────────────────
            WeightInputRow(
                todayWeight = latest?.takeIf { it.date ==  LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) },
                onSubmit = onSubmitWeight
            )
        }
    }
}


@Composable
private fun WeightInputRow(
    todayWeight: WeightLog?,
    onSubmit: (Float) -> Unit,
) {
    var input by rememberSaveable { mutableStateOf(todayWeight?.weight?.toString() ?: "") }
    var isError by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current

    // Pre-fill once when today's weight arrives from the Flow (without clobbering typing)
    LaunchedEffect(todayWeight?.date) {
        if (input.isBlank() && todayWeight != null) {
            input = todayWeight.weight.toString()
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it.filter { c -> c.isDigit() || c == '.' }
                isError = false
            },
            label = { Text("Today's weight") },
            suffix = { Text("kg") },
            singleLine = true,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Button(
            onClick = {
                focus.clearFocus()
                val parsed = input.toFloatOrNull()
                if (parsed == null || parsed !in 20f..300f) {
                    isError = true
                } else {
                    onSubmit(parsed)
                }
            },
            enabled = input.isNotBlank() && input.toFloatOrNull() != todayWeight?.weight,
        ) { Text("Save") }
    }
}

@Composable
private fun WeightLineChart(
    points: List<Pair<LocalDate, Float>>,
    targetWeight: Float?,
    targetDate: LocalDate?,
    modifier: Modifier = Modifier,
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    val labelComponent = rememberAxisLabelComponent(
        style = TextStyle(color = Color.Black)
    )

    val startX = remember(points) { points.first().first.toEpochDay().toFloat() }
    val latestLogX = remember(points) { points.last().first.toEpochDay().toFloat() }
    val targetDateX = remember(targetDate) { targetDate?.toEpochDay()?.toFloat() }

    // The chart ends at whichever is later: the target date or the latest log
    val endX = remember(latestLogX, targetDateX) {
        if (targetDateX != null) maxOf(latestLogX, targetDateX) else latestLogX
    }

    LaunchedEffect(points, targetWeight, targetDate) {
        if (points.isEmpty()) return@LaunchedEffect
        modelProducer.runTransaction {
            lineModel {
                series(
                    x = points.map { it.first.toEpochDay().toFloat() },
                    y = points.map { it.second }
                )
                if (targetWeight != null && targetDate != null) {
                    series(
                        x = listOf(startX, endX),
                        y = listOf(targetWeight, targetWeight)
                    )
                }
            }
        }
    }

    val targetDateMarker = rememberDefaultCartesianMarker(
        // Hide the label by making the text transparent
        label = rememberTextComponent(style = TextStyle(color = Color.Transparent)),

        // Use a solid, thin, semi-transparent line for the guideline
        guideline = rememberLineComponent(
            fill = Fill(Color(0xFF4CAF50).copy(alpha = 0.5f)), // 50% opacity green
            thickness = 1.dp
        )
    )
    
    val allYValues = remember(points, targetWeight) {
        val values = points.map { it.second }.toMutableList()
        if (targetWeight != null) values.add(targetWeight)
        values
    }

    // 2. Enforce a minimum Y-axis range (4kg total, so ±2kg from the center)
    // This prevents the chart from zooming in too much on daily fluctuations
    val (minY, maxY) = remember(allYValues) {
        val minW = allYValues.minOrNull() ?: 0f
        val maxW = allYValues.maxOrNull() ?: 0f
        val center = (minW + maxW) / 2f
        val halfRange = maxOf((maxW - minW) / 2f, 2f) // 2f = 2kg radius

        (center - halfRange) to (center + halfRange)
    }

    // 3. Calculate a readable step based on the forced range
    val step = remember(minY, maxY) {
        calculateStep(minY, maxY, targetIntervals = 5)
    }

    // 4. Set the exact bounds for Vico
    val rangeProvider = remember(minY, maxY, step) {
        CartesianLayerRangeProvider.fixed(
            minX = (startX - 1).toDouble(),
            maxX = (endX + 1).toDouble(),
            minY = minY.toDouble(),
            maxY = maxY.toDouble()
        )
    }

    val actualLine = LineCartesianLayer.Line(
        fill = LineCartesianLayer.LineFill.single(Fill(Color(0xFF2196F3))),
        stroke = LineCartesianLayer.LineStroke.Continuous(thickness = 2.dp)
    )

    val targetLine = LineCartesianLayer.Line(
        fill = LineCartesianLayer.LineFill.single(Fill(Color(0xFF4CAF50))),
        stroke = LineCartesianLayer.LineStroke.Dashed(thickness = 4.dp,
            dashLength = 4.dp,
            gapLength = 4.dp)
    )

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(rangeProvider = rangeProvider,
                lineProvider = LineCartesianLayer.LineProvider.series(
                    actualLine,
                    targetLine
                    )
                ),
            startAxis = VerticalAxis.rememberStart(
                title = { "kg" },
                label = labelComponent,
                itemPlacer = remember(step) {
                    VerticalAxis.ItemPlacer.step({ step.toDouble() })
                }
            ),
            bottomAxis = HorizontalAxis.rememberBottom(
                label = labelComponent,
                itemPlacer = remember { HorizontalAxis.ItemPlacer.extremes() },
                valueFormatter = remember {
                    CartesianValueFormatter { _, value, _ ->
                        LocalDate.ofEpochDay(value.toLong())
                            .format(DateTimeFormatter.ofPattern("d MMM"))
                    }
                }
            ),
            persistentMarkers = {
                if (targetDateX != null) {
                    targetDateMarker at targetDateX
                }
            }
        ),
        modelProducer = modelProducer,
        scrollState = rememberVicoScrollState(scrollEnabled = false),
        modifier = modifier
    )
}
