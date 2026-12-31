package com.example.test.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.filled.Home
//import androidx.compose.material.icons.filled.Person
//import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLocale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.test.BotNavBar
import com.example.test.TopBarIcon
//import com.example.test.data.NutrtionData.DbState
import com.example.test.data.NutrtionData.NutritionViewModel
import com.example.test.topBar
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun FoodLog(viewModel: NutritionViewModel = viewModel(),
            navDate: String? = null,
            navController: NavController) {

    val configuration = LocalConfiguration.current
    val locale = configuration.locales[0]

    val selectedDate = viewModel.logFoodDate


    var lastAppliedNavDate by rememberSaveable { mutableStateOf<String?>(null) }
    val dishes = viewModel.dishes
    val dailyMacros = viewModel.dailyMacros

    val goal by viewModel.activeGoal.collectAsStateWithLifecycle()

    LaunchedEffect(navDate) {
        if (navDate != null && navDate != selectedDate && navDate != lastAppliedNavDate) {
            println("log Food navDate not working")
            viewModel.updateLogFoodDate(navDate)
            lastAppliedNavDate = navDate
        }
    }

    LaunchedEffect(selectedDate) {
        viewModel.getLoggedFoodsByDate(selectedDate)
    }

    val cards = dishes.groupBy { it.category }

    val date = remember(selectedDate) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        Calendar.getInstance().apply {
            time = sdf.parse(selectedDate) ?: Date()
        }
    }

    Scaffold(
//        topBar = {
//            topBar(
//                leftIcon = {
//                    TopBarIcon(
//                        imageVector = Icons.Default.CalendarMonth,
//                        contentDescription = "Calendar",
//                        onClick = dropUnlessResumed{ navController.navigate("FoodCalendarScreen") }
//                    )
//                },
//                actions = {
//                    TopBarIcon(
//                        imageVector = Icons.Default.Add,
//                        contentDescription = "Add Exercise",
//                        onClick = dropUnlessResumed{
//                            val date = SimpleDateFormat(
//                                "yyyy-MM-dd"
//                            ).format(date.time)
//                            navController.navigate("FoodList/$date")
//                        }
//                    )
//                })
//        },
        bottomBar = {
            BotNavBar(
                navController = navController,
                currentRoute = "FoodLog?navDate={navDate}"
            )
        }
    ) { innerPadding ->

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

                    TopBarIcon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Calendar",
                        onClick = dropUnlessResumed{ navController.navigate("FoodCalendarScreen") }
                    )

                    IconButton(
                        onClick = {
                            val newCal = (date.clone() as Calendar).apply {
                                add(Calendar.DAY_OF_MONTH, -1)
                            }
                            val newDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(newCal.time)
                            viewModel.updateLogFoodDate(newDateStr)
                        }, modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous day"
                        )
                    }

                    Text(
                        text = SimpleDateFormat(
//                            "EEEE, MMM d",
                            "EEE, MMM d",
                            locale
                        ).format(date.time),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = {
                            val newCal = (date.clone() as Calendar).apply {
                                add(Calendar.DAY_OF_MONTH, 1)
                            }
                            val newDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(newCal.time)
                            viewModel.updateLogFoodDate(newDateStr)
                        }, modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next day"
                        )
                    }

                    TopBarIcon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Exercise",
                        onClick = dropUnlessResumed{
                            val date = SimpleDateFormat(
                                "yyyy-MM-dd"
                            ).format(date.time)
                            navController.navigate("FoodList/$date")
                        }
                    )
                }
            }
            // -------------------------
            // Macro section
            // -------------------------


            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth().padding(end = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Macros",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(
                        onClick = dropUnlessResumed { navController.navigate("MacroCalc") },
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(22.dp)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .background(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp)
                            )
                    ){
                        Icon(
                            imageVector = if (goal != null) Icons.Default.Edit
                            else Icons.Default.Calculate,
                            contentDescription = if (goal != null) "Edit Goals"
                            else "Calculate Goals",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                MacroBar(
                    name = "Calories",
                    current = dailyMacros.cal,
                    goal = goal?.calories,
                    color = Color(0xFF7EC8D3)
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // Protein
                MacroBar(
                    name = "Protein",
                    current = dailyMacros.protein,
                    goal = goal?.proteinG,
                    color = Color(0xFF4CAF50)
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // Carbohydrates
                MacroBar(
                    name = "Carbs",
                    current = dailyMacros.carb,
                    goal = goal?.carbsG,
                    color = Color(0xFFFF9800)
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // Fat
                MacroBar(
                    name = "Fat",
                    current = dailyMacros.fat,
                    goal = goal?.fatG,
                    color = Color(0xFF2196F3)
                )
            }

            // -------------------------
            // Food logging section
            // -------------------------
            val meals = listOf("Breakfast", "Lunch", "Dinner", "Other")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    ) {
                    val date = SimpleDateFormat(
                        "yyyy-MM-dd"
                    ).format(date.time)
                    meals.forEach{ meal ->
                        item(key = meal) {
                            Category(date, meal, navController)
                        }
                        val dishesInMeal = cards[meal].orEmpty()
                        if (dishesInMeal.isNotEmpty()){
                            items(dishesInMeal.toList()){ dish ->
                                Surface(
                                    onClick = dropUnlessResumed{
                                        navController.navigate(
                                            "foodAdd/${dish.Date}/${dish.foodId}/${dish.category}?loggedId=${dish.id}")
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RectangleShape
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Text(dish.name,style = MaterialTheme.typography.titleMedium)

                                        Text("${dish.weight}g  ${dish.kcal}kcal",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
//                Button(
//                    onClick = dropUnlessResumed {
//                        val date = SimpleDateFormat(
//                            "yyyy-MM-dd"
//                        ).format(date.time)
//                        navController.navigate("FoodList/$date")
//                    },
//                    modifier = Modifier
//                        .align(Alignment.BottomEnd)
//                        .padding(16.dp)
//                        .size(64.dp),
//                    shape = CircleShape
//                ) {
//                    Text(
//                        text = "+",
//                        fontSize = 28.sp
//                    )
//                }
            }
        }
    }
}

@Composable
fun Category(
    date: String,
    title: String,
    navController: NavController
){
    Surface(
        modifier = Modifier.fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.medium
            ),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            IconButton(onClick = dropUnlessResumed{
                        navController.navigate("FoodList/${date}?category=$title")
                 }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add to $title")
            }
        }
    }
}

@Composable
fun MacroBar(
    name: String,
    current: Float? = 0F,
    goal: Float?,
    color: Color
) {
    val currentVal = current ?: 0F
    val goalVal = goal ?: 0F

    val barColor = if (goal != null && currentVal > goalVal) {
        Color(0xFFFF000D)
    } else {
        color
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = name,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${String.format(LocalLocale.current.platformLocale, "%.1f",currentVal)} / " +
                        "${String.format(LocalLocale.current.platformLocale, "%.1f", goalVal)}g"
            )
        }

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        LinearProgressIndicator(
            progress = {
                if (goal == null || goalVal <= 0F) {
                    0f
                } else {
                    (currentVal / goalVal).coerceIn(0f, 1f)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

