package com.example.test

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RunCircle
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalDining
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.RunCircle
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.SportsGymnastics
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.TextUnit
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination


@Composable
fun BotNavBar(
    navController: NavController,
    currentRoute: String?
) {

    val baseRoute = currentRoute?.substringBefore('?')

    NavigationBar {
        val items = listOf(
            NavigationItem(
//                route = "HomePage",
                route = "GoalHomePage",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                label = "Home"
//                ,iconSize = 24.sp
            ),
            NavigationItem(
                route = "LogWorkout",
                selectedIcon = Icons.Filled.RunCircle,
                unselectedIcon = Icons.Outlined.RunCircle,
                label = "Workouts"
//                ,iconSize = 22.sp
            ),
            NavigationItem(
                route = "FoodLog",
                selectedIcon = Icons.Filled.Scale,
                unselectedIcon = Icons.Outlined.Scale,
                label = "Nutrition"
//                ,iconSize = 20.sp
            )
        )

        items.forEach { item ->
            val selected = baseRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        // Pop up to the start destination to avoid stacking
                        popUpTo(
//                            navController.graph.startDestinationId
                            navController.graph.findStartDestination().id
                        ) {
                            saveState = true
                            inclusive = false
                        }
                        // Avoid multiple copies of the same destination
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
//                        restoreState = true
                        restoreState = item.route != "GoalHomePage"
                    }

                },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon
                        else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(item.label)
                }
            )
        }
    }
}

data class NavigationItem(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String
)