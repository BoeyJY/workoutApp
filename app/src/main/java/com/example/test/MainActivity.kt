package com.example.test

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn

import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Home
//import androidx.compose.material.icons.filled.Person
//import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.test.nutrition.FoodAdd
import com.example.test.nutrition.FoodList
import com.example.test.nutrition.FoodLog
import com.example.test.nutrition.UserFoodAdd
import kotlinx.coroutines.flow.MutableStateFlow
import java.net.URLDecoder

class MainActivity : ComponentActivity() {
    private val pendingRoute = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            intent?.getStringExtra("navigate_to")?.let { route ->
                pendingRoute.value = route
            }
        }

        setContent {
            MaterialTheme {
                MainScreen()
            }
        }
    }
}

// 5 places to change homepages
// the list and set down here, the startDestination in the navHost
// and the BotNavBar.kt navigation item
// and the NotificationHelper.kt weight reminder
private val tabOrder = listOf(
//    "HomePage",
    "GoalHomePage",
    "LogWorkout?navDate={navDate}",
    "FoodLog?navDate={navDate}"
)

private val tabRoute = setOf(
//    "HomePage",
    "GoalHomePage",
    "LogWorkout?navDate={navDate}",
    "FoodLog?navDate={navDate}"
)


@Composable
fun MainScreen() {
    val navController = rememberNavController()

    NotisPermission()

    val SCREEN_TRANSITION_MILLIS = 500

    NavHost(
            navController = navController,
//            startDestination = "HomePage",
            startDestination = "GoalHomePage",
            modifier = Modifier.fillMaxSize()
//                .padding(innerPadding)
            ,
            enterTransition = {
                val from = initialState.destination.route
                val to   = targetState.destination.route
                when {
                    from == null || from == to -> EnterTransition.None
                    (from in tabRoute) != (to in tabRoute) ->
                        scaleIn(tween(SCREEN_TRANSITION_MILLIS), initialScale = 0.9f) +
                                fadeIn(tween(SCREEN_TRANSITION_MILLIS))

                    else -> {
                        val initial = tabOrder.indexOf(from)
                        val target = tabOrder.indexOf(to)
                        if (initial != -1 && target != -1) {
                            if (target > initial) {
                                slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Left,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            } else {
                                slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Right,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            }
                        } else {
                            // Default for non-tab screens
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }
                    }
                }
            },

            exitTransition = {
                val from = initialState.destination.route
                val to   = targetState.destination.route
                when {
                    from == null || from == to -> ExitTransition.None
                    (from in tabRoute) != (to in tabRoute) ->
                        scaleOut(tween(SCREEN_TRANSITION_MILLIS), targetScale = 0.9f) +
                                fadeOut(tween(SCREEN_TRANSITION_MILLIS))

                    else -> {
                        val initial = tabOrder.indexOf(from)
                        val target = tabOrder.indexOf(to)
                        if (initial != -1 && target != -1) {
                            if (target > initial) {
                                slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Left,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            } else {
                                slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Right,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            }
                        } else {
                            // Default for non-tab screens
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }
                    }
                }
            },
            popEnterTransition = {
                val from = initialState.destination.route
                val to   = targetState.destination.route
                when {
                    from == null || from == to -> EnterTransition.None
                    (from in tabRoute) != (to in tabRoute) ->
                        scaleIn(tween(SCREEN_TRANSITION_MILLIS), initialScale = 0.9f) +
                                fadeIn(tween(SCREEN_TRANSITION_MILLIS))

                    else -> {
                        val initial = tabOrder.indexOf(from)
                        val target = tabOrder.indexOf(to)
                        if (initial != -1 && target != -1) {
                            if (target > initial) {
                                slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Left,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            } else {
                                slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Right,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            }
                        } else {
                            // Default for non-tab screens
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }
                    }
                }
            },
            popExitTransition = {
                val from = initialState.destination.route
                val to   = targetState.destination.route
                when {
                    from == null || from == to -> ExitTransition.None
                    (from in tabRoute) != (to in tabRoute) ->
                        scaleOut(tween(SCREEN_TRANSITION_MILLIS), targetScale = 0.9f) +
                                fadeOut(tween(SCREEN_TRANSITION_MILLIS))

                    else -> {
                        val initial = tabOrder.indexOf(from)
                        val target = tabOrder.indexOf(to)
                        if (initial != -1 && target != -1) {
                            if (target > initial) {
                                slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Left,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            } else {
                                slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Right,
                                    tween(SCREEN_TRANSITION_MILLIS)
                                )
                            }
                        } else {
                            // Default for non-tab screens
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(SCREEN_TRANSITION_MILLIS)
                            )
                        }
                    }
                }
            }
        ) {
            composable("HomePage") {
                HomePage(navController = navController)
            }

            composable("GoalHomePage") {
                GoalHomePage( navController = navController)
            }


            composable("AchievementScreen") {
                AchievementScreen( navController = navController)
            }

            composable("FoodCalendarScreen"){
                FoodCalendarScreen(navController = navController)
            }

            composable("MacroCalc") {
                MacroCalc(onFinish = {navController.popBackStack()},
                    onCancel = {navController.popBackStack()}
                )
            }

            composable("LogWorkout?navDate={navDate}",
                arguments = listOf(navArgument("navDate") {
                    nullable = true
                    defaultValue = null })
            )
            {
                backStackEntry ->
                val navDate = backStackEntry.arguments?.getString("navDate")
                LogWorkout(navController = navController, navDate = navDate)
            }

            composable("FoodLog?navDate={navDate}",
                arguments = listOf(navArgument("navDate") {
                nullable = true
                defaultValue = null })
            )
            {
                backStackEntry ->
                val navDate = backStackEntry.arguments?.getString("navDate")
                FoodLog(navController = navController, navDate = navDate)
            }

            composable("FoodList/{date}?category={category}",
                arguments = listOf(navArgument("date") { defaultValue = "" },
                    navArgument("category") {
                        nullable = false
                        defaultValue = "Other" }))
            {
                backStackEntry ->
                val date = backStackEntry.arguments?.getString("date") ?: ""
                val category = backStackEntry.arguments?.getString("category")?: "Other"
                FoodList(date = date, category = category, navController = navController)
            }

            composable ("FoodAdd/{date}/{foodId}/{category}?servingSize={servingSize}&brand={brand}&loggedId={loggedId}",
                arguments = listOf(navArgument("date") { defaultValue = "" },
                        navArgument("foodId") { defaultValue = "" },
                    navArgument("category") { defaultValue = "Other" },
                    navArgument("servingSize") {
                        type = NavType.FloatType
                        defaultValue = 100F },
                    navArgument("brand") {
                        nullable = true
                        defaultValue = null },
                    navArgument("loggedId") {
                        nullable = true
                        defaultValue = null }
                    ))
            {
                backStackEntry ->
                val date = backStackEntry.arguments?.getString("date") ?: ""
                val foodId = backStackEntry.arguments?.getString("foodId") ?: ""
                val category = backStackEntry.arguments?.getString("category") ?: ""
                val servingSize = backStackEntry.arguments?.getFloat("servingSize")?: 100F
                val brand = backStackEntry.arguments?.getString("brand")
                val loggedId = backStackEntry.arguments?.getString("loggedId")
                FoodAdd(date = date,
                    foodId = foodId,
                    category = category,
                    servingSize = servingSize,
                    brand = brand,
                    loggedId = loggedId,
                    navController = navController)
            }

            composable(
                route = "ExerciseList/{date}",
                arguments = listOf(navArgument("date") { defaultValue = "" }))
            {
                backStackEntry ->
                val date = backStackEntry.arguments?.getString("date") ?: ""
                ExerciseList(date = date, navController = navController)
            }

            composable(
                route = "ExerciseDetails/{exerciseID}",
                arguments = listOf(navArgument("exerciseID") { defaultValue = "" })
            ) { backStackEntry ->
                val exerciseID = backStackEntry.arguments?.getString("exerciseID") ?: ""
                ExerciseDetails(exerciseID = exerciseID, navController = navController)
            }

            composable(
                route = "ExerciseAdd/{date}/{exerciseName}",
                arguments = listOf(
                    navArgument("date") { defaultValue = "" },
                    navArgument("exerciseName") { defaultValue = "" })
            ) { backStackEntry ->
                val date = backStackEntry.arguments?.getString("date") ?: ""
                val encodedName = backStackEntry.arguments?.getString("exerciseName") ?: ""
                val exerciseName = URLDecoder.decode(encodedName, "UTF-8")
                ExerciseAdd(
                    date = date,
                    exerciseName = exerciseName,
                    navController = navController
                )
            }

            composable(
                route = "ExerciseGraph/{exerciseId}",
                arguments = listOf(navArgument("exerciseId") { defaultValue = "" })
            ) {
                backStackEntry ->
                val exerciseId = backStackEntry.arguments?.getString("exerciseId") ?: ""
                ExerciseGraph(exerciseId = exerciseId, navController = navController)
            }


            composable(
                route = "CalendarScreen?navDate={navDate}&copy={copy}",
                arguments = listOf(navArgument("navDate") {
                    nullable = true
                    defaultValue = null },
                    navArgument("copy") {
                        type = NavType.BoolType
                        defaultValue = false })
            ){
                backStackEntry ->
                val navDate = backStackEntry.arguments?.getString("navDate")
                val copy = backStackEntry.arguments?.getBoolean("copy")?: false
                CalendarScreen(navController = navController, navDate = navDate, copy = copy)
            }

            composable(
                route = "UserExerciseAdd"
            ){
                UserExerciseAdd(navController = navController)
            }

            composable(
                route = "UserFoodAdd"
            ){
                UserFoodAdd(navController = navController)
            }
        }
    }
//}