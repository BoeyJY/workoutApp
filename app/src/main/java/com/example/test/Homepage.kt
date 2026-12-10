package com.example.test

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle.Companion.Fill
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.room.Room
import com.example.test.data.MuscleSetCount
import com.example.test.data.NutrtionData.Food
import com.example.test.data.NutrtionData.WeightLog
import com.example.test.data.WeeklyVolume
import com.example.test.data.download.DashboardState
import com.example.test.data.download.DownloadViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.columnModel
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.ColumnCartesianLayer.ColumnProvider.Companion.series
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.pie.PieSize.Outer.Companion.Fill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.math.sqrt


@Composable
fun HomePage(viewModel: DownloadViewModel = viewModel(),
             navController: NavController) {


    Scaffold(
        topBar = {
            topBar(actions = {
                TopBarIcon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = "Calculate Goals",
                    onClick = dropUnlessResumed { navController.navigate("MacroCalc") }
                )
            })
        },
        bottomBar = {
            BotNavBar(
                navController = navController,
                currentRoute = "HomePage"
            )
        }
    )
    { innerPadding ->


//        val macros by viewModel.dailyMacros.collectAsStateWithLifecycle()
        val state by viewModel.dashboard.collectAsStateWithLifecycle()
        val pagerItems = listOf(
            MacroCardData("Calories", state.macros.cal,     2_000f, Color(0xFF7EC8D3)),
            MacroCardData("Carbs",    state.macros.carb,    250f,   Color(0xFFFF9800)),
            MacroCardData("Protein",  state.macros.protein, 160f,   Color(0xFF4CAF50)),
            MacroCardData("Fat",      state.macros.fat,     80f,    Color(0xFF2196F3))
        )

        val recent by viewModel.recentWeights.collectAsStateWithLifecycle()
        val latest by viewModel.latestWeight.collectAsStateWithLifecycle()


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
        ) {

            // Header


                Text(
                    text = "Hello!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Time to improve yourself!",
                fontSize = 16.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Main card

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { SwipeableMacroCards(pagerItems) }
                item { ExerciseChartsRow(state) }
                item { WeightCard(
                    weights = recent,
                    latest = latest,
                    onSubmitWeight = { viewModel.logWeight(it) }
                )}
            }


            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Quick Actions",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick action cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                QuickActionCard(
                    title = "Action 1",
                    modifier = Modifier.weight(1f)
                )

                QuickActionCard(
                    title = "Action 2",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                QuickActionCard(
                    title = "Action 3",
                    modifier = Modifier.weight(1f)
                )

                QuickActionCard(
                    title = "Action 4",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }



    val ready = viewModel.dbReady
    LaunchedEffect(viewModel) {
        if (ready == null) {
            viewModel.dbReady()
        }
    }

    val downloadState by viewModel.downloadState
        .collectAsStateWithLifecycle()

    var showDialog = viewModel.showDialog

    if (showDialog
//        && downloadState != DownloadViewModel.DownloadState.Success
        && ready == false) {
        AlertDialog(
            onDismissRequest = {
                viewModel.dismissDialog()
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.ArrowCircleDown,
                    contentDescription = "Download Resources",
                    tint = MaterialTheme.colorScheme.surfaceVariant
                )
            },
            title = {
                Text("Resources needs to be downloaded?")
            },
            text = {
                when (val state = downloadState) {
                    DownloadViewModel.DownloadState.NotStarted -> {
                        Text(
                            "Click continue to begin the download"
                        )
                    }
                    DownloadViewModel.DownloadState.Downloading -> {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text("Downloading database...")
                    }
                    DownloadViewModel.DownloadState.Success -> {

                        Text("Download complete!")
                    }
                    is DownloadViewModel.DownloadState.Error -> {
                        Text(
                            "Download failed: ${state.message}"
                        )
                    }
                }
            },
            confirmButton = {
                when (downloadState) {
                    DownloadViewModel.DownloadState.NotStarted,
                    is DownloadViewModel.DownloadState.Error -> {
                        TextButton(
                            onClick = {
                                viewModel.refreshExercisesFromNetwork()
                            }
                        ) {
                            Text(
                                if (downloadState is DownloadViewModel.DownloadState.Error)
                                    "Retry"
                                else
                                    "Download", color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    DownloadViewModel.DownloadState.Downloading -> {
                        // No button while downloading.
                    }

                    DownloadViewModel.DownloadState.Success -> {
                        Button(
                            onClick = {
                                viewModel.dismissDialog()
                            }
                        ) {
                            Text("Done")
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissDialog() }
                ) {
                    Text("Cancel", color = AlertDialogDefaults.textContentColor)
                }
            }
        )
    }
}

@Composable
fun QuickActionCard(
    title: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = title,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
        }
    }
}


data class MacroCardData(
    val label: String,
    val current: Float,
    val goal: Float,
    val color: Color
)

@Composable
fun SwipeableMacroCards(items: List<MacroCardData>) {


    val pagerState = rememberPagerState { items.size }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Pager + Manual Buttons
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp), // Space for buttons
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) { page ->
                val macro = items[page]
                SemiCircleMacroCard(macro)
            }

            // Left Button
            if (pagerState.currentPage > 0) {
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous")
                }
            }

            // Right Button
            if (pagerState.currentPage < items.size - 1) {
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next")
                }
            }
        }

        // Dot Indicator
        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(items.size) { iteration ->
                val color = if (pagerState.currentPage == iteration) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
                Box(
                    modifier = Modifier
                        .padding(2.dp)
                        .size(if (pagerState.currentPage == iteration) 10.dp else 8.dp)
                        .background(color, shape = androidx.compose.foundation.shape.CircleShape)
                )
            }
        }
    }
}


@Composable
fun SemiCircleMacroCard(data: MacroCardData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = data.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Custom Semi-Circle Gauge
            val progress = (data.current / data.goal).coerceIn(0f, 1f)
            val backgroundColor = data.color.copy(alpha = 0.2f)

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                Canvas(modifier = Modifier.size(200.dp, 100.dp)) {
                    val strokeWidth = 12.dp.toPx()
                    // Background Arc
                    drawArc(
                        color = backgroundColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                        size = Size(size.width - strokeWidth, size.height * 2 - strokeWidth),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    // Progress Arc
                    drawArc(
                        color = data.color,
                        startAngle = 180f,
                        sweepAngle = 180f * progress,
                        useCenter = false,
                        topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                        size = Size(size.width - strokeWidth, size.height * 2 - strokeWidth),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                // Text overlay
                Text(
                    text = "${data.current.toInt()} / ${data.goal.toInt()}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 40.dp) // Adjust for arc
                )
            }
        }
    }
}


@Composable
fun ExerciseChartsRow(state: DashboardState) {
    val cardWidth = LocalConfiguration.current.screenWidthDp.dp - 64.dp

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        flingBehavior = rememberSnapFlingBehavior(lazyListState = rememberLazyListState()),
    ) {
        item {
            WeeklyVolumeCard(
                data = state.weeklyVolume,
                modifier = Modifier.width(cardWidth)
            )
        }
        item {
            MuscleDonutCard(
                data = state.muscleSets,
                modifier = Modifier.width(cardWidth)
            )
        }
    }
}

@Composable
fun WeeklyVolumeCard(data: List<WeeklyVolume>, modifier: Modifier = Modifier) {
    val modelProducer = remember { CartesianChartModelProducer() }

    // Convert weekKey -> display label. We use weekStart for formatting.
    val labels = remember(data) { data.map { it.weekStart } }
    val totals = remember(data) { data.map { it.volume } }

    val step: Double = remember(data) {
        val maxVol = data.maxOfOrNull { it.volume } ?: 0f
        calculateStep(0f, maxVol, targetIntervals = 4).toDouble()
    }

    LaunchedEffect(data) {
        if (data.isEmpty()) return@LaunchedEffect
        modelProducer.runTransaction {
            columnModel {
                series(y = totals)
            }
        }
    }

    // Last-week delta, e.g. "+8%"
    val delta = remember(data) {
        if (data.size < 2 || data[data.size - 2].volume == 0f) null
        else ((data.last().volume - data[data.size - 2].volume) / data[data.size - 2].volume * 100)
    }

    Card(modifier = modifier, elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Weekly Volume", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${data.lastOrNull()?.volume?.toInt() ?: 0} kg",
                        fontWeight = FontWeight.Bold
                    )
                    delta?.let {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${if (it >= 0) "+" else ""}${it.toInt()}%",
                            color = if (it >= 0) Color(0xFF4CAF50) else Color(0xFFE57373),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (data.isEmpty()) {
                EmptyChartPlaceholder("No workouts yet — log your first set!")
            } else {
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberColumnCartesianLayer(
                            columnProvider = series(
                                    rememberLineComponent(
                                    fill = Fill(MaterialTheme.colorScheme.primary),
                                    thickness = 20.dp  // adjust bar width
                                )
                            )
                        ),
                        startAxis = VerticalAxis.rememberStart(
                            label = rememberAxisLabelComponent(
                                style = TextStyle(color = MaterialTheme.colorScheme.onSurface)
                            ),
                            itemPlacer = remember { VerticalAxis.ItemPlacer.step({ step }) }
                        ),
                        bottomAxis = HorizontalAxis.rememberBottom(
                            label = rememberAxisLabelComponent(
                                style = TextStyle(color = MaterialTheme.colorScheme.onSurface)
                            ),
                            valueFormatter = remember {
                                CartesianValueFormatter { _, value, _ ->
                                    labels.getOrNull(value.toInt())
                                        ?.let {
                                            LocalDate.parse(it)
                                                .format(DateTimeFormatter.ofPattern("d MMM"))
                                        }
                                        ?: ""
                                }
                            },
                            itemPlacer = remember {
                                HorizontalAxis.ItemPlacer.aligned(spacing = { 1 })
                            }
                        ),
                    ),
                    modelProducer = modelProducer,
                    scrollState = rememberVicoScrollState(scrollEnabled = false),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }
        }
    }
}

private data class DonutSegment(
    val label: String,
    val count: Int,
    val fraction: Float,
    val startAngle: Float,   // 0° = 12 o'clock, clockwise
    val sweepAngle: Float,
    val color: Color,
)

@Composable
fun MuscleDonutCard(
    data: List<MuscleSetCount>,
    modifier: Modifier = Modifier,
    donutSize: Dp = 180.dp,
    strokeWidth: Dp = 24.dp,
) {
    val palette = remember {
        listOf(
            Color(0xFFE57373), Color(0xFF64B5F6), Color(0xFF81C784),
            Color(0xFFFFB74D), Color(0xFFBA68C8), Color(0xFF4DD0E1),
            Color(0xFFA1887F), Color(0xFF9575CD), Color(0xFF90A4AE),
            Color(0xFFF06292), Color(0xFF7986CB), Color(0xFF4DB6AC),
        )
    }

    val totalSets = remember(data) { data.sumOf { it.setCount } }

    val segments = remember(data, totalSets) {
        if (totalSets == 0) return@remember emptyList()
        var cursor = 0f
        data.mapIndexed { i, item ->
            val sweep = item.setCount.toFloat() / totalSets * 360f
            DonutSegment(
                label = item.muscle,
                count = item.setCount,
                fraction = item.setCount.toFloat() / totalSets,
                startAngle = cursor,
                sweepAngle = sweep,
                color = palette[i % palette.size],
            ).also { cursor += sweep }
        }
    }

    var pressedIndex by remember { mutableStateOf<Int?>(null) }
    val pressed = segments.getOrNull(pressedIndex ?: -1)

    Card(modifier = modifier, elevation = CardDefaults.cardElevation(2.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "This Week · Muscle Balance",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))

            if (segments.isEmpty()) {
                Box(
                    Modifier.height(donutSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "No sets logged this week yet",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                DonutBody(
                    segments = segments,
                    pressedIndex = pressedIndex,
                    pressed = pressed,
                    totalSets = totalSets,
                    donutSize = donutSize,
                    strokeWidth = strokeWidth,
                    onPressChange = { pressedIndex = it },
                )
            }
        }
    }
}

@Composable
private fun DonutBody(
    segments: List<DonutSegment>,
    pressedIndex: Int?,
    pressed: DonutSegment?,
    totalSets: Int,
    donutSize: Dp,
    strokeWidth: Dp,
    onPressChange: (Int?) -> Unit,
) {
    val strokePx = with(androidx.compose.ui.platform.LocalDensity.current) {
        strokeWidth.toPx()
    }

    Box(
        modifier = Modifier
            .size(donutSize)
            .pointerInput(segments, strokePx) {
                detectTapGestures(
                    onPress = { offset ->
                        onPressChange(
                            hitTestSegment(offset, size, segments, strokePx)
                        )
                        tryAwaitRelease()
                        onPressChange(null)
                    }
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val outerRadius = size.minDimension / 2f
            val arcRadius = outerRadius - strokePx / 2f
            val topLeft = Offset(
                (size.width  - arcRadius * 2f) / 2f,
                (size.height - arcRadius * 2f) / 2f,
            )
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)
            val gapDeg = 0.2f

            segments.forEachIndexed { i, seg ->
                val isPressed = pressedIndex == i
                val isDimmed = pressedIndex != null && !isPressed
                drawArc(
                    color = seg.color.copy(alpha = if (isDimmed) 0.3f else 1f),
                    startAngle = seg.startAngle - 90f + gapDeg / 2f,
                    sweepAngle = (seg.sweepAngle - gapDeg).coerceAtLeast(0f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(
                        width = if (isPressed) strokePx * 1.15f else strokePx,
                        cap = StrokeCap.Butt,
                    ),
                )
            }
        }

        // Center text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (pressed != null) {
                Text(
                    text = pressed.label.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "${(pressed.fraction * 100f).roundToInt()}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = pressed.color,
                )
                Text(
                    text = "${pressed.count} sets",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = totalSets.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "total sets",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Hold a segment",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                )
            }
        }
    }
}

/**
 * Converts a touch offset into a segment index.
 * Returns null if the touch is inside the donut hole or outside the ring.
 */
private fun hitTestSegment(
    offset: Offset,
    canvasSize: IntSize,
    segments: List<DonutSegment>,
    strokePx: Float,
): Int? {
    val cx = canvasSize.width / 2f
    val cy = canvasSize.height / 2f
    val dx = offset.x - cx
    val dy = offset.y - cy
    val distance = sqrt(dx * dx + dy * dy)

    val outerRadius = canvasSize.width.coerceAtMost(canvasSize.height) / 2f
    val innerRadius = outerRadius - strokePx
    if (distance < innerRadius || distance > outerRadius) return null

    // atan2 → [-π, π] with 0 at 3 o'clock.
    // Shift to [0, 360) with 0 at 12 o'clock, clockwise.
    val angleRad = atan2(dy.toDouble(), dx.toDouble())
    val angleDeg = ((angleRad * 180.0 / PI + 90.0) % 360.0 + 360.0) % 360.0

    var cursor = 0.0
    segments.forEachIndexed { i, seg ->
        val end = cursor + seg.sweepAngle
        if (angleDeg >= cursor && angleDeg < end) return i
        cursor = end
    }
    return null
}
@Composable
private fun EmptyChartPlaceholder(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun WeightCard(
    weights: List<WeightLog>,           // ordered DESC (newest first)
    latest: WeightLog?,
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
                WeightLineChart(chartPoints, Modifier.fillMaxWidth().height(180.dp))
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
    modifier: Modifier = Modifier,
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    val labelComponent = rememberAxisLabelComponent(
        style = TextStyle(color = Color.Black)
    )

    LaunchedEffect(points) {
        if (points.isEmpty()) return@LaunchedEffect
        modelProducer.runTransaction {
            lineModel {
                series(
                    x = points.map { it.first.toEpochDay().toFloat() },
                    y = points.map { it.second }
                )
            }
        }
    }

    val step = remember(points) {
        val minW = points.minOfOrNull { it.second } ?: return@remember 1F
        val maxW = points.maxOfOrNull { it.second } ?: return@remember 1F
        calculateStep(minW, maxW)
    }

    val rangeProvider = remember(points, step) {
        val minW = points.minOfOrNull { it.second } ?: 0F
        val maxW = points.maxOfOrNull { it.second } ?: 0F
        CartesianLayerRangeProvider.fixed(
            minY = (minW - step).toDouble(),
            maxY = (maxW + step).toDouble()
        )
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(rangeProvider = rangeProvider),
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
        ),
        modelProducer = modelProducer,
        scrollState = rememberVicoScrollState(scrollEnabled = false),
        modifier = modifier
    )
}
