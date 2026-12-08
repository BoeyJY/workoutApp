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

@Composable
fun GoalHomePage(viewModel: DownloadViewModel = viewModel(),
                 navController: NavController) {

    val closestAchievement by viewModel.closestAchievement.collectAsStateWithLifecycle()
    val streaks by viewModel.streakState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            topBar("Home")
        },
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
                .padding(20.dp)
        ) {

            // Header


            Text(
                text = "Hello! 👋",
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

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 16.dp, horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ){
                item {
                    StreaksCard(
                        streakState = streaks,
                        onFoodClick = { /* TODO: Navigate to Food Calendar */ },
                        onExerciseClick = { /* TODO: Navigate to Workout Calendar */ }
                    )
                }

                item {
                    AchievementPreviewCard(
                        achievement = closestAchievement,
                        onClick = { navController.navigate("AchievementScreen") }
                    )
                }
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