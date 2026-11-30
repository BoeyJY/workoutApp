package com.example.test.data.download

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector

enum class AchievementType(val title: String) {
    STREAK("Streaks"),
    MILESTONE("Milestones")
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
    // Convenience properties so your UI code doesn't need to change!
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
            id = "workout_streak_2",
            type = AchievementType.STREAK,
            title = "Consistency",
            description = "Complete at least 1 workout for 2 weeks in a row.",
            targetProgress = 2,
            icon = Icons.Default.FitnessCenter
//            ,
//            iconRes = R.drawable.ic_dumbbell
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

        // --- MILESTONES ---
        AchievementTemplate(
            id = "total_food_50",
            type = AchievementType.MILESTONE,
            title = "Dietitian",
            description = "Log 50 meals in total.",
            targetProgress = 50,
            icon = Icons.Default.Restaurant
        ),
        AchievementTemplate(
            id = "total_sets_100",
            type = AchievementType.MILESTONE,
            title = "Volume King",
            description = "Complete 100 total sets.",
            targetProgress = 100,
            icon = Icons.Default.EmojiEvents
        )
    )
}