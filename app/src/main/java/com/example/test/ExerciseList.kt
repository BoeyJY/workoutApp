package com.example.test


import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.test.data.ExerciseViewModel
import com.example.test.data.*
import com.example.test.data.NutrtionData.FoodUiState
import kotlinx.coroutines.flow.toList
import java.net.URLEncoder
import java.util.Calendar

@Composable
fun ExerciseList(
    viewModel: ExerciseViewModel = viewModel(),
    date: String,
    navController: NavController
) {
    // 1. Collect the PagingData flow into a LazyPagingItems object.
    // This automatically triggers the DB query for page 1 (first 20).

    var isSearching by remember { mutableStateOf(false) }
    val searchText by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    val muscleFilter by viewModel.muscleFilter.collectAsStateWithLifecycle()
    val muscleList by viewModel.muscleList.collectAsStateWithLifecycle()

    //    val exercises = viewModel.exercisesPaged.collectAsLazyPagingItems()
//    val exercises = key(muscleFilter) {
//        viewModel.exercisesPaged.collectAsLazyPagingItems()
//    }

    BackHandler(enabled = muscleFilter.isNotEmpty()) {
        viewModel.setMuscleFilter("")
    }

    Scaffold(
        topBar = {
            searchTopBar(
                title = "Exercises",
                isSearching = isSearching,
                searchText = searchText,
                onSearchTextChanged = { query ->
                    viewModel.searchExerciseByName(query)
                },

                onSearchClick = {
                    isSearching = true
                },

                onSearchCancel = {
                    isSearching = false
                    viewModel.searchExerciseByName("")
                },
                onBackClick = dropUnlessResumed{
                    if (muscleFilter.isNotEmpty()){
                        viewModel.setMuscleFilter("")
                    }
                    else {
                        navController.popBackStack()
                    }
                },
                actions = {
                    TopBarIcon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create Exercise",
                        onClick = dropUnlessResumed {navController.navigate("UserExerciseAdd") }
                    )
                }
            )
        }
    ) { paddingValues ->
        AnimatedContent(
            targetState = muscleFilter,
            modifier = Modifier.padding(paddingValues),
            label = "muscle_filter",
            transitionSpec = {
                val TRANSITION_TIME = 500
                val goingDeeper = targetState.isNotEmpty()
                val spec = tween<IntOffset>(TRANSITION_TIME)
                val enter = slideInHorizontally(spec) { if (goingDeeper) it else -it } + fadeIn(tween(TRANSITION_TIME))
                val exit  = slideOutHorizontally(spec) { if (goingDeeper) -it else it } + fadeOut(tween(TRANSITION_TIME))
                enter togetherWith exit
            }
        ){ filter ->
        if(filter == ""
//            muscleFilter == ""
//            !isSearching
            ) {
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if(
//                        muscleFilter == ""
                        !isSearching
                        ){
                        items(
                            muscleList
                        ){ muscle ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clickable(onClick = {
                                        viewModel.setMuscleFilter(muscle)
                                    })
                            ) {
                                Text(
                                    text = muscle.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                )
                            }
                        }
                    }
                    else{
                            items(searchResults) { exercise ->

                                ExerciseRow(
                                    exercise = exercise,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    date,
                                    navController
                                )
                            }

                    }
                }
            }
        }
        else {
            val exercises = remember(filter) { viewModel.exercisesFor(filter) }
                .collectAsLazyPagingItems()

            LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isSearching) {
                            items(
                                count = exercises.itemCount,
                                key = { index -> exercises[index]?.id ?: index }
                            ) { index ->
                                val exercise = exercises[index]
                                exercise?.let {
                                    ExerciseRow(
                                        exercise = it,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                        date,
                                        navController
                                    )
                                }
                            }
                        } else {
                            items(searchResults) { exercise ->

                                ExerciseRow(
                                    exercise = exercise,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    date,
                                    navController
                                )
                            }
                        }
                    }
            }
        }
    }
}

@Composable
fun ExerciseRow(
    exercise: Exercise,
    modifier: Modifier = Modifier,
    date: String,
    navController: NavController
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                IconButton(
                    onClick = dropUnlessResumed{
                        val encodedName = URLEncoder.encode(exercise.name, "UTF-8")
                        navController.navigate("ExerciseAdd/${date}/${encodedName}")
                    }, modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Exercise"
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = dropUnlessResumed{
                        navController.navigate("ExerciseDetails/${exercise.id}")
                    }, modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Exercise Information"
                    )
                }
            }
        }
    }
}


