package com.example.test.data.download

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector

enum class AchievementType(val title: String) {
    STREAK("Streaks"),
    MILESTONE("Milestones"),
    CUT("Cut"),
    BULK("Bulk"),
    MAINTAIN("Maintain")
}


data class AchievementTemplate(
    val id: String,
    val type: AchievementType,
    val title: String,
    val description: String,
    val targetProgress: Int,
    val icon: ImageVector
)

// 2. The live UI state (combines static definition with dynamic progress)
data class Achievement(
    val template: AchievementTemplate,
    val currentProgress: Int
) {
    val id get() = template.id
    val type get() = template.type
    val title get() = template.title
    val description get() = template.description
    val targetProgress get() = template.targetProgress
    val icon get() = template.icon

    val isUnlocked: Boolean get() = currentProgress >= targetProgress
    val progressFraction: Float get() = (currentProgress.toFloat() / targetProgress).coerceIn(0f, 1f)
}


object AchievementDefinitions {
    val ALL: List<AchievementTemplate> = listOf(

        // --- STREAKS ---
        AchievementTemplate(
            id = "food_streak_3",
            type = AchievementType.STREAK,
            title = "Consistent Eater",
            description = "Log your meals 3 days in a row.",
            targetProgress = 3,
            icon = Icons.Default.LocalFireDepartment
        ),
        AchievementTemplate(
            id = "food_streak_7",
            type = AchievementType.STREAK,
            title = "Disciplined Eater",
            description = "Log your meals 7 days in a row.",
            targetProgress = 7,
            icon = Icons.Default.LocalFireDepartment
        ),
        AchievementTemplate(
            id = "food_streak_14",
            type = AchievementType.STREAK,
            title = "Enthusiastic Eater",
            description = "Log your meals 14 days in a row.",
            targetProgress = 14,
            icon = Icons.Default.LocalFireDepartment
        ),
        AchievementTemplate(
            id = "food_streak_28",
            type = AchievementType.STREAK,
            title = "Obsessed Eater",
            description = "Log your meals 28 days in a row.",
            targetProgress = 28,
            icon = Icons.Default.LocalFireDepartment
        ),
        AchievementTemplate(
            id = "food_streak_60",
            type = AchievementType.STREAK,
            title = "Devoted Eater",
            description = "Log your meals 60 days in a row.",
            targetProgress = 60,
            icon = Icons.Default.LocalFireDepartment
        ),
        AchievementTemplate(
            id = "food_streak_120",
            type = AchievementType.STREAK,
            title = "Legendary Eater",
            description = "Log your meals 120 days in a row.",
            targetProgress = 120,
            icon = Icons.Default.LocalFireDepartment
        ),

        // --- STREAKS: WORKOUTS ---
        AchievementTemplate(
            id = "workout_streak_2",
            type = AchievementType.STREAK,
            title = "Consistency",
            description = "Complete at least 1 workout for 2 weeks in a row.",
            targetProgress = 2,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "workout_streak_4",
            type = AchievementType.STREAK,
            title = "Disciplined",
            description = "Complete at least 1 workout for 4 weeks in a row.",
            targetProgress = 4,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "workout_streak_8",
            type = AchievementType.STREAK,
            title = "Enthusiastic",
            description = "Complete at least 1 workout for 8 weeks in a row.",
            targetProgress = 8,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "workout_streak_12",
            type = AchievementType.STREAK,
            title = "Obsessed",
            description = "Complete at least 1 workout for 12 weeks in a row.",
            targetProgress = 12,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "workout_streak_16",
            type = AchievementType.STREAK,
            title = "Addicted",
            description = "Complete at least 1 workout for 16 weeks in a row.",
            targetProgress = 16,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "workout_streak_20",
            type = AchievementType.STREAK,
            title = "Unstoppable",
            description = "Complete at least 1 workout for 20 weeks in a row.",
            targetProgress = 20,
            icon = Icons.Default.FitnessCenter
        ),

        // --- MILESTONES: FOOD ---
        AchievementTemplate(
            id = "total_food_50",
            type = AchievementType.MILESTONE,
            title = "Dietitian",
            description = "Log 50 meals in total.",
            targetProgress = 50,
            icon = Icons.Default.Restaurant
        ),
        AchievementTemplate(
            id = "total_food_100",
            type = AchievementType.MILESTONE,
            title = "Meal Master",
            description = "Log 100 meals in total.",
            targetProgress = 100,
            icon = Icons.Default.Restaurant
        ),
        AchievementTemplate(
            id = "total_food_250",
            type = AchievementType.MILESTONE,
            title = "Food Connoisseur",
            description = "Log 250 meals in total.",
            targetProgress = 250,
            icon = Icons.Default.Restaurant
        ),
        AchievementTemplate(
            id = "total_food_500",
            type = AchievementType.MILESTONE,
            title = "Kitchen Veteran",
            description = "Log 500 meals in total.",
            targetProgress = 500,
            icon = Icons.Default.Restaurant
        ),
        AchievementTemplate(
            id = "total_food_1000",
            type = AchievementType.MILESTONE,
            title = "Nutrition Guru",
            description = "Log 1,000 meals in total.",
            targetProgress = 1000,
            icon = Icons.Default.Restaurant
        ),
        AchievementTemplate(
            id = "total_food_2000",
            type = AchievementType.MILESTONE,
            title = "Food Legend",
            description = "Log 2,000 meals in total.",
            targetProgress = 2000,
            icon = Icons.Default.Restaurant
        ),

        // --- MILESTONES: WORKOUTS (TOTAL SETS) ---
        AchievementTemplate(
            id = "total_sets_100",
            type = AchievementType.MILESTONE,
            title = "Volume King",
            description = "Complete 100 total sets.",
            targetProgress = 100,
            icon = Icons.Default.EmojiEvents
        ),
        AchievementTemplate(
            id = "total_sets_250",
            type = AchievementType.MILESTONE,
            title = "Set Collector",
            description = "Complete 250 total sets.",
            targetProgress = 250,
            icon = Icons.Default.EmojiEvents
        ),
        AchievementTemplate(
            id = "total_sets_500",
            type = AchievementType.MILESTONE,
            title = "Iron Worker",
            description = "Complete 500 total sets.",
            targetProgress = 500,
            icon = Icons.Default.EmojiEvents
        ),
        AchievementTemplate(
            id = "total_sets_1000",
            type = AchievementType.MILESTONE,
            title = "Volume Titan",
            description = "Complete 1,000 total sets.",
            targetProgress = 1000,
            icon = Icons.Default.EmojiEvents
        ),
        AchievementTemplate(
            id = "total_sets_2500",
            type = AchievementType.MILESTONE,
            title = "Set Machine",
            description = "Complete 2,500 total sets.",
            targetProgress = 2500,
            icon = Icons.Default.EmojiEvents
        ),
        AchievementTemplate(
            id = "total_sets_5000",
            type = AchievementType.MILESTONE,
            title = "Legend of Volume",
            description = "Complete 5,000 total sets.",
            targetProgress = 5000,
            icon = Icons.Default.EmojiEvents
        ),

        // --- CUT ---
        AchievementTemplate(
            id = "cut_days_3",
            type = AchievementType.CUT,
            title = "Cut Starter",
            description = "Log food on 3 days during a cut.",
            targetProgress = 3,
            icon = Icons.AutoMirrored.Filled.TrendingDown
        ),
        AchievementTemplate(
            id = "cut_days_7",
            type = AchievementType.CUT,
            title = "Cut Logger",
            description = "Log food on 7 days during a cut.",
            targetProgress = 7,
            icon = Icons.AutoMirrored.Filled.TrendingDown
        ),
        AchievementTemplate(
            id = "cut_days_14",
            type = AchievementType.CUT,
            title = "Cut Regular",
            description = "Log food on 14 days during a cut.",
            targetProgress = 14,
            icon = Icons.AutoMirrored.Filled.TrendingDown
        ),
        AchievementTemplate(
            id = "cut_days_30",
            type = AchievementType.CUT,
            title = "Cut Veteran",
            description = "Log food on 30 days during a cut.",
            targetProgress = 30,
            icon = Icons.AutoMirrored.Filled.TrendingDown
        ),
        AchievementTemplate(
            id = "cut_days_60",
            type = AchievementType.CUT,
            title = "Cut Master",
            description = "Log food on 60 days during a cut.",
            targetProgress = 60,
            icon = Icons.AutoMirrored.Filled.TrendingDown
        ),
        AchievementTemplate(
            id = "cut_workouts_2",
            type = AchievementType.CUT,
            title = "Cut Beginner",
            description = "Complete workouts on 2 days during a cut.",
            targetProgress = 2,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "cut_workouts_4",
            type = AchievementType.CUT,
            title = "Cut Mover",
            description = "Complete workouts on 4 days during a cut.",
            targetProgress = 4,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "cut_workouts_7",
            type = AchievementType.CUT,
            title = "Cut Athlete",
            description = "Complete workouts on 7 days during a cut.",
            targetProgress = 7,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "cut_workouts_14",
            type = AchievementType.CUT,
            title = "Cut Machine",
            description = "Complete workouts on 14 days during a cut.",
            targetProgress = 14,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "cut_weight_1",
            type = AchievementType.CUT,
            title = "Down 1kg",
            description = "Lose 1kg during a cut.",
            targetProgress = 1,
            icon = Icons.AutoMirrored.Filled.TrendingDown
        ),
        AchievementTemplate(
            id = "cut_weight_3",
            type = AchievementType.CUT,
            title = "Down 3kg",
            description = "Lose 3kg during a cut.",
            targetProgress = 3,
            icon = Icons.AutoMirrored.Filled.TrendingDown
        ),
        AchievementTemplate(
            id = "cut_weight_5",
            type = AchievementType.CUT,
            title = "Down 5kg",
            description = "Lose 5kg during a cut.",
            targetProgress = 5,
            icon = Icons.AutoMirrored.Filled.TrendingDown
        ),

        // --- BULK ---
        AchievementTemplate(
            id = "bulk_days_3",
            type = AchievementType.BULK,
            title = "Bulk Starter",
            description = "Log food on 3 days during a bulk.",
            targetProgress = 3,
            icon = Icons.AutoMirrored.Filled.TrendingUp
        ),
        AchievementTemplate(
            id = "bulk_days_7",
            type = AchievementType.BULK,
            title = "Bulk Logger",
            description = "Log food on 7 days during a bulk.",
            targetProgress = 7,
            icon = Icons.AutoMirrored.Filled.TrendingUp
        ),
        AchievementTemplate(
            id = "bulk_days_14",
            type = AchievementType.BULK,
            title = "Bulk Regular",
            description = "Log food on 14 days during a bulk.",
            targetProgress = 14,
            icon = Icons.AutoMirrored.Filled.TrendingUp
        ),
        AchievementTemplate(
            id = "bulk_days_30",
            type = AchievementType.BULK,
            title = "Bulk Veteran",
            description = "Log food on 30 days during a bulk.",
            targetProgress = 30,
            icon = Icons.AutoMirrored.Filled.TrendingUp
        ),
        AchievementTemplate(
            id = "bulk_days_60",
            type = AchievementType.BULK,
            title = "Bulk Master",
            description = "Log food on 60 days during a bulk.",
            targetProgress = 60,
            icon = Icons.AutoMirrored.Filled.TrendingUp
        ),
        AchievementTemplate(
            id = "bulk_workouts_2",
            type = AchievementType.BULK,
            title = "Bulk Beginner",
            description = "Complete workouts on 2 days during a bulk.",
            targetProgress = 2,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "bulk_workouts_4",
            type = AchievementType.BULK,
            title = "Bulk Mover",
            description = "Complete workouts on 4 days during a bulk.",
            targetProgress = 4,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "bulk_workouts_7",
            type = AchievementType.BULK,
            title = "Bulk Athlete",
            description = "Complete workouts on 7 days during a bulk.",
            targetProgress = 7,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "bulk_workouts_14",
            type = AchievementType.BULK,
            title = "Bulk Machine",
            description = "Complete workouts on 14 days during a bulk.",
            targetProgress = 14,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "bulk_weight_1",
            type = AchievementType.BULK,
            title = "Up 1kg",
            description = "Gain 1kg during a bulk.",
            targetProgress = 1,
            icon = Icons.AutoMirrored.Filled.TrendingUp
        ),
        AchievementTemplate(
            id = "bulk_weight_3",
            type = AchievementType.BULK,
            title = "Up 3kg",
            description = "Gain 3kg during a bulk.",
            targetProgress = 3,
            icon = Icons.AutoMirrored.Filled.TrendingUp
        ),
        AchievementTemplate(
            id = "bulk_weight_5",
            type = AchievementType.BULK,
            title = "Up 5kg",
            description = "Gain 5kg during a bulk.",
            targetProgress = 5,
            icon = Icons.AutoMirrored.Filled.TrendingUp
        ),

        // --- MAINTAIN ---
        AchievementTemplate(
            id = "maintain_days_3",
            type = AchievementType.MAINTAIN,
            title = "Maintain Starter",
            description = "Log food on 3 days during maintenance.",
            targetProgress = 3,
            icon = Icons.Default.Balance
        ),
        AchievementTemplate(
            id = "maintain_days_7",
            type = AchievementType.MAINTAIN,
            title = "Steady Logger",
            description = "Log food on 7 days during maintenance.",
            targetProgress = 7,
            icon = Icons.Default.Balance
        ),
        AchievementTemplate(
            id = "maintain_days_14",
            type = AchievementType.MAINTAIN,
            title = "Maintain Regular",
            description = "Log food on 14 days during maintenance.",
            targetProgress = 14,
            icon = Icons.Default.Balance
        ),
        AchievementTemplate(
            id = "maintain_days_30",
            type = AchievementType.MAINTAIN,
            title = "Steady Logger Pro",
            description = "Log food on 30 days during maintenance.",
            targetProgress = 30,
            icon = Icons.Default.Balance
        ),
        AchievementTemplate(
            id = "maintain_days_60",
            type = AchievementType.MAINTAIN,
            title = "Maintain Master",
            description = "Log food on 60 days during maintenance.",
            targetProgress = 60,
            icon = Icons.Default.Balance
        ),
        AchievementTemplate(
            id = "maintain_streak_14",
            type = AchievementType.MAINTAIN,
            title = "Balanced",
            description = "Log food 14 days in a row while maintaining.",
            targetProgress = 14,
            icon = Icons.Default.Balance
        ),
        AchievementTemplate(
            id = "maintain_weigh_7",
            type = AchievementType.MAINTAIN,
            title = "Scale Watcher",
            description = "Log your weight on 7 days during maintenance.",
            targetProgress = 7,
            icon = Icons.Default.Balance
        ),
        AchievementTemplate(
            id = "maintain_workouts_2",
            type = AchievementType.MAINTAIN,
            title = "Maintain Beginner",
            description = "Complete workouts on 2 days during maintenance.",
            targetProgress = 2,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "maintain_workouts_7",
            type = AchievementType.MAINTAIN,
            title = "Maintain Athlete",
            description = "Complete workouts on 7 days during maintenance.",
            targetProgress = 7,
            icon = Icons.Default.FitnessCenter
        ),
        AchievementTemplate(
            id = "maintain_workouts_14",
            type = AchievementType.MAINTAIN,
            title = "Maintain Machine",
            description = "Complete workouts on 14 days during maintenance.",
            targetProgress = 14,
            icon = Icons.Default.FitnessCenter
        )
    )
}