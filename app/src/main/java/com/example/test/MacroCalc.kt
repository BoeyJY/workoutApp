package com.example.test

//import android.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.test.data.MacroCalcData.GoalStep
import com.example.test.data.MacroCalcData.GoalForm
import com.example.test.data.MacroCalcData.MacroCalcViewModel
import com.example.test.data.MacroCalcData.SaveState
import com.example.test.data.NutrtionData.UserGoal
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MacroCalc(
    onFinish: () -> Unit,
    onCancel: () -> Unit,
    vm: MacroCalcViewModel = viewModel()
) {
    val form = vm.form
    val currentStep = when (vm.step) {
        GoalStep.Details -> 1
        GoalStep.Target -> 2
        GoalStep.Summary -> 3
    }
    val progress = currentStep / 3f

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Personalize Your Plan") },
                    actions = {
                        if (vm.step != GoalStep.Summary) {
                            IconButton(onClick = onCancel) {
                                Icon(Icons.Default.Close, contentDescription = "Cancel")
                            }
                        }
                    }
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        bottomBar = {
            BottomAppBar {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Hide Back button on step 1
                    if (vm.step == GoalStep.Target) {
                        TextButton(onClick = { vm.back() }) {
                            Text("Back")
                        }
                    } else {
                        Spacer(Modifier.width(48.dp)) // Keeps button alignment
                    }

                    Button(
                        onClick = {
                            when (vm.step) {
                                GoalStep.Summary -> onFinish() // <-- Exit the flow
                                GoalStep.Target -> vm.save()    // <-- Calculate & move to summary
                                else -> vm.next()
                            }
                        },
                        enabled = vm.canGoNext && vm.saveState !is SaveState.Saving
                    ) {
                        if (vm.saveState is SaveState.Saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(if (vm.isLastStep) "Done" else "Next")
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (vm.step) {
                GoalStep.Details -> DetailsStep(form, vm::updateForm)
                GoalStep.Target -> TargetStep(form, vm::updateForm)
                GoalStep.Summary -> SummaryStep(vm.calculatedGoal)
            }
        }
    }
}

@Composable
private fun DetailsStep(form: GoalForm, update: ((GoalForm) -> GoalForm) -> Unit) {
    Text("Tell us about yourself", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = form.currentWeight,
            onValueChange = { update { f -> f.copy(currentWeight = it) } },
            label = { Text("Weight (kg)") },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
        OutlinedTextField(
            value = form.heightCm,
            onValueChange = { update { f -> f.copy(heightCm = it) } },
            label = { Text("Height (cm)") },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }

    OutlinedTextField(
        value = form.age,
        onValueChange = { update { f -> f.copy(age = it) } },
        label = { Text("Age") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )

    Text("Sex", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = form.sex == "Male",
            onClick = { update { f -> f.copy(sex = "Male") } },
            label = { Text("Male") }
        )
        FilterChip(
            selected = form.sex == "Female",
            onClick = { update { f -> f.copy(sex = "Female") } },
            label = { Text("Female") }
        )
    }

    Text("Activity Level", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
    listOf("Sedentary", "Light", "Moderate", "Active", "Very Active").forEach { level ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { update { f -> f.copy(activityLevel = level) } }
        ) {
            RadioButton(
                selected = form.activityLevel == level,
                onClick = { update { f -> f.copy(activityLevel = level) } }
            )
            Text(level)
        }
    }
}

@Composable
private fun TargetStep(form: GoalForm, update: ((GoalForm) -> GoalForm) -> Unit) {
    Text("What's your goal?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

    OutlinedTextField(
        value = form.targetWeight,
        onValueChange = { update { f -> f.copy(targetWeight = it) } },
        label = { Text("Target Weight (kg)") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )

    OutlinedTextField(
        value = form.timeframeWeeks,
        onValueChange = { update { f -> f.copy(timeframeWeeks = it) } },
        label = { Text("Timeframe (Weeks)") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )

    // Dynamic Feedback
    val current = form.currentWeight.toFloatOrNull() ?: 0f
    val target = form.targetWeight.toFloatOrNull() ?: 0f
    val weeks = form.timeframeWeeks.toIntOrNull() ?: 1

    if (current > 0f && target > 0f && weeks > 0) {
        val diff = current - target
        val ratePerWeek = kotlin.math.abs(diff / weeks)

        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = "To reach this goal, you need to ${if (diff > 0) "lose" else "gain"} ${String.format("%.2f", ratePerWeek)} kg per week.",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (ratePerWeek > 1.0f) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Note: A rate of change over 1kg/week can be aggressive. We'll cap your calories at a safe minimum.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStep(goal: UserGoal?) {
    if (goal == null) return

    Text(
        text = "We've calculated your daily targets based on your details and goals.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    // Calories Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Daily Calories", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${goal.calories?.toInt()} kcal",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    Spacer(Modifier.height(8.dp))
    Text("Macro Breakdown", style = MaterialTheme.typography.titleMedium)

    // Macros Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MacroSummaryCard(
            title = "Protein",
            grams = goal.proteinG ?: 0f,
            color = Color(0xFF4CAF50),
            modifier = Modifier.weight(1f)
        )
        MacroSummaryCard(
            title = "Carbs",
            grams = goal.carbsG ?: 0f,
            color = Color(0xFFFF9800),
            modifier = Modifier.weight(1f)
        )
        MacroSummaryCard(
            title = "Fat",
            grams = goal.fatG ?: 0f,
            color = Color(0xFF2196F3),
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(16.dp))

    // Optional: Reassurance text
//    Text(
//        text = "You can always adjust these targets later in settings.",
//        style = MaterialTheme.typography.bodySmall,
//        color = MaterialTheme.colorScheme.onSurfaceVariant,
//        textAlign = TextAlign.Center,
//        modifier = Modifier.fillMaxWidth()
//    )
}

@Composable
private fun MacroSummaryCard(title: String, grams: Float, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = color)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${grams.toInt()}g",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}