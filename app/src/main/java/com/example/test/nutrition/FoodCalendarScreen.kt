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
import com.example.test.data.NutrtionData.NutritionViewModel
import java.time.LocalDate
import com.example.test.nutrition.MacroBar

//data class DayCategory(val date: String, val primaryMuscles: String)

@Composable
fun FoodCalendarScreen(viewModel: NutritionViewModel = viewModel(),
                       navController: NavController,
                       navDate: String? = null){

    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    var popUpDate by remember { mutableStateOf<String?>(null) }

    val foodLogDates by viewModel.foodLogDates.collectAsStateWithLifecycle()
    LaunchedEffect(currentMonth) {
        viewModel.setCalendarMonth(currentMonth)
    }

    Scaffold(
        topBar = {
            topBar("Calendar",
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

            FoodCalendarGrid(
                currentMonth = currentMonth,
                foodLogDates = foodLogDates,
                onDateClick = { dateString ->
                    viewModel.calendarClicked(dateString)
                    popUpDate = dateString
                })
            if (popUpDate != null) {
                FoodDatePopupDialog(
                    date = popUpDate!!,
                    viewModel = viewModel,
                    onDismiss = { popUpDate = null },
                    navDate = navDate,
                    navController = navController
                )
            }
        }



    }

}

@Composable
fun FoodDatePopupDialog(
    date: String,
    viewModel: NutritionViewModel,
    onDismiss: () -> Unit,
    navDate: String?,
    navController: NavController
) {
    val macrosEntry by viewModel.calendarMacros.collectAsStateWithLifecycle()
    val goal by viewModel.activeGoal.collectAsStateWithLifecycle()

    val macros = macrosEntry?.takeIf { it.first == date }?.second
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp),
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
                    text = "Food Log for $date",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (macros == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    MacroBar(
                        name = "Calories",
                        current = macros.cal,
                        goal = goal?.calories,
                        color = Color(0xFF7EC8D3)
                    )
                    Spacer(Modifier.height(12.dp))
                    MacroBar(
                        name = "Protein",
                        current = macros.protein,
                        goal = goal?.proteinG,
                        color = Color(0xFF4CAF50)
                    )
                    Spacer(Modifier.height(12.dp))
                    MacroBar(
                        name = "Carbs",
                        current = macros.carb,
                        goal = goal?.carbsG,
                        color = Color(0xFFFF9800)
                    )
                    Spacer(Modifier.height(12.dp))
                    MacroBar(
                        name = "Fat",
                        current = macros.fat,
                        goal = goal?.fatG,
                        color = Color(0xFF2196F3)
                    )
                }


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {

                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(onClick = dropUnlessResumed {

                        navController.navigate("FoodLog?navDate=$date")
                        onDismiss()
                    }) {
                        Text("Full Details")
                    }


                }
            }
        }

    }
}


@Composable
fun FoodCalendarGrid(currentMonth: YearMonth,
                     foodLogDates: Set<String> = emptySet(),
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
                    val hasFoodLog = dateStr in foodLogDates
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
                            if (hasFoodLog) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 6.dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }

                        }
                    }
                }
            }
        }
    }
}
