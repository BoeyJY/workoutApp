package com.example.test

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CommentBank
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import com.example.test.data.ExerciseViewModel
import java.time.LocalDate

data class DayCategory(val date: String, val primaryMuscles: String)

@Composable
fun CalendarScreen(viewModel: ExerciseViewModel = viewModel(),
                   navController: NavController,
                   navDate: String? = null,
                   copy: Boolean = false){

    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    var popUpDate by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentMonth) {
        viewModel.setCalendarMonth(currentMonth)
    }
    val categoriesByDay by viewModel.categoriesByDay.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            topBar(if (!copy){"Calendar"} else{"Choose a date to copy"},
                onBackClick = dropUnlessResumed{
                navController.popBackStack()})
        }
    ) {
        innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline
                    ),
                color = MaterialTheme.colorScheme.primaryContainer,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick =  { currentMonth = currentMonth.minusMonths(1) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous Month"
                        )
                    }

                    Text(
                        text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = {currentMonth = currentMonth.plusMonths(1) }
                        , modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next Month"
                        )
                    }
                }
            }
            val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .border(1.dp, Color.Black)
            ) {
                daysOfWeek.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .wrapContentHeight(Alignment.CenterVertically),
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            CalendarGrid(
                currentMonth = currentMonth,
                categoriesByDay = categoriesByDay,
                onDateClick = { dateString ->
                    viewModel.calendarClicked(dateString)
                    popUpDate = dateString
                })
            if (popUpDate != null) {
                DatePopupDialog(
                    date = popUpDate!!,
                    viewModel = viewModel,
                    onDismiss = { popUpDate = null },
                    navDate = navDate,
                    copy = copy,
//                    onNavigateToDetails = {
//                        // Dismiss popup and navigate
//                        popUpDate = null
////                        onNavigateToDetails(it)
//                    },
                    navController
                )
            }
        }



    }

}

@Composable
fun DatePopupDialog(
    date: String,
    viewModel: ExerciseViewModel,
    onDismiss: () -> Unit,
    navDate: String?,
    copy: Boolean,
//    onNavigateToDetails: (String) -> Unit,
    navController: NavController
) {
    // Observe the 'sets' state from your ViewModel
    val sets = viewModel.sets
    val cards = sets.groupBy { it.name }
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp), // Fixed height so the LazyColumn knows how much space it has
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // --- HEADER ---
                Text(
                    text = "Exercises for $date",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // --- LAZY COLUMN BODY ---
                LazyColumn(
                    modifier = Modifier
                        .weight(1f) // Takes up all remaining space above the buttons
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (sets.isEmpty()) {
                        item {
                            Text(
                                text = "No exercises logged for this day.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    } else {
                        // Assuming 'dailyExerciseCard' has fields like exerciseName, weight, reps
                        items(cards.toList()) {(name, set) ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    set.forEach { set ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CommentBank,
                                                contentDescription = if (set.comment.isNullOrEmpty()) null else "Has comment",
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .padding(end = 6.dp),
                                                tint = if (set.comment.isNullOrEmpty()) {
                                                    Color.Transparent
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                }

                                            )

                                            // Weight
                                            Text(
                                                text = "${set.weight} kg",
                                                modifier = Modifier.weight(1f)
                                            )

                                            // Reps
                                            Text(
                                                text = "${set.reps} reps",
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }                                    // Add comment display if available in your data class
                                }
                            }
                        }
                    }
                }

                // --- BUTTONS BENEATH THE LIST ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if(copy && !navDate.isNullOrEmpty()) {
                            if(viewModel.isCopying){
                                CircularProgressIndicator()
                            } else {
                                TextButton(onClick = onDismiss) {
                                    Text("Close")
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Button(onClick = dropUnlessResumed{

                                    viewModel.copyPreviousWorkout(sets, navDate) {

                                        navController.navigate("LogWorkout?navDate=$navDate"){
                                            popUpTo("HomePage") { inclusive = false }
                                        }
                                        onDismiss()

                                    }
                                }) {
                                    Text("Copy to today")
                                }
                            }
                        } else {
                            TextButton(onClick = onDismiss) {
                                Text("Close")
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(onClick = dropUnlessResumed{

                                navController.navigate("LogWorkout?navDate=$date")
                                onDismiss()
                            }) {
                                Text("Full Details")
                            }
                        }


                    }
                }

        }
    }
}

@Composable
fun CalendarGrid(currentMonth: YearMonth,
                 categoriesByDay: Map<String, List<String>> = emptyMap(),
                 onDateClick: (String) -> Unit) {
    // Calculate the offset (how many empty days before the 1st of the month)
    // DayOfWeek.value returns 1 for Monday, 7 for Sunday.
    // Modulo 7 converts this to 1 for Monday and 0 for Sunday
    val firstDayOfMonth = currentMonth.atDay(1)
    val offset = firstDayOfMonth.dayOfWeek.value % 7
    val daysInMonth = currentMonth.lengthOfMonth()

    // We always render 6 rows (42 cells) maximum to ensure the UI height NEVER changes when switching months.
    val totalRows = 6

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight() // Takes up all remaining vertical space on the screen
    ) {
        for (row in 0 until totalRows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) // Each row equally divides the vertical space
            ) {
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col
                    val dayNumber = cellIndex - offset + 1

                    // Check if this cell contains a valid day of the current month
                    val isValidDay = dayNumber in 1..daysInMonth

                    val isToday = isValidDay &&
                            currentMonth.atDay(dayNumber) == LocalDate.now()

                    val dateStr = if (isValidDay) currentMonth.atDay(dayNumber).toString() else ""
                    val categories = categoriesByDay[dateStr].orEmpty()
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .border(0.5.dp, Color.LightGray)
                            .clickable(enabled = isValidDay){
                                if (isValidDay) {
//                                    val clickedDate = currentMonth.atDay(dayNumber).toString()
//                                    onDateClick(clickedDate)

                                    onDateClick(dateStr)
                                }
                            }, // Light inner grid borders
                        contentAlignment = Alignment.Center
                    ) {
                        if (isValidDay) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .then(
                                            if (isToday) {
                                                Modifier.background(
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
                                        text = dayNumber.toString(),
                                        fontSize = 16.sp,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isToday) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            Color.Black
                                        }
                                    )
                                }
                                if (categories.isNotEmpty()) {
                                    Spacer(Modifier.height(2.dp))
                                    CategoryDots(categories,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 2.dp))
                                }

                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryDots(categories: List<String>, modifier: Modifier = Modifier) {
    val maxDots = 5
    val shown = categories.take(maxDots)
    val overflow = categories.size > maxDots

    val topRow = shown.take(3)
    val bottomRow = shown.drop(3)
    val bottomRowPadded: List<String?> = bottomRow.ifEmpty { listOf(null) }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.height(7.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            topRow.forEach { category ->
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(categoryColor(category))
                )
            }
        }
//            categories.take(maxDots).forEach { category ->
//                Box(
//                    modifier = Modifier
//                        .size(5.dp)
//                        .clip(CircleShape)
//                        .background(categoryColor(category))
//                )
//            }
                Row(
//                    modifier = Modifier.height(7.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bottomRowPadded.forEach { category ->
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .then(
                                    if (category != null) Modifier.background(categoryColor(category))
                                    else Modifier
                                )
                        )
                    }
                    if (overflow) {
                        Box(
                            modifier = Modifier.size(7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "…",
                                fontSize = 7.sp,
                                lineHeight = 7.sp,
                                color = Color.Gray,
//                            modifier = Modifier.padding(start = 1.dp)
                            )
                        }
                    }
                }
    }
}

private val categoryPalette = listOf(
    Color(0xFFE53935), // red
    Color(0xFFF4511E), // deep orange
    Color(0xFFFB8C00), // orange
    Color(0xFFFFB300), // amber
    Color(0xFFFDD835), // yellow
    Color(0xFFC0CA33), // lime
    Color(0xFF7CB342), // light green
    Color(0xFF43A047), // green
    Color(0xFF00897B), // teal
    Color(0xFF00ACC1), // cyan
    Color(0xFF039BE5), // light blue
    Color(0xFF1E88E5), // blue
    Color(0xFF3949AB), // indigo
    Color(0xFF5E35B1), // deep purple
    Color(0xFF8E24AA), // purple
    Color(0xFFD53BB5), // pink
    Color(0xFF6D4C41), // brown
    Color(0xFF546E7A), // blue grey
)

private val knownCategoryColors = mapOf(
    "chest"                to categoryPalette[0],
    "shoulders"            to categoryPalette[1],
    "lats"                 to categoryPalette[2],
    "middle back"          to categoryPalette[3],
    "lower back"           to categoryPalette[4],
    "neck"                 to categoryPalette[5],
    "traps"                to categoryPalette[6],
    "triceps"              to categoryPalette[7],
    "biceps"               to categoryPalette[8],
    "forearms"             to categoryPalette[9],
    "abdominals"           to categoryPalette[10],
    "quadriceps"           to categoryPalette[11],
    "glutes"               to categoryPalette[12],
    "hamstrings"           to categoryPalette[13],
    "adductors"            to categoryPalette[14],
    "abductors"            to categoryPalette[15],
    "calves"               to categoryPalette[16],
    "shoulder,triceps"     to categoryPalette[17],
)

private fun categoryColor(category: String): Color =
    knownCategoryColors[category.lowercase()]
        ?: categoryPalette[(category.hashCode() and 0x7FFFFFFF) % categoryPalette.size]