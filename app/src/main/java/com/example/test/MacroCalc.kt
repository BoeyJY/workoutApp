package com.example.test


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
//    val currentStep = when (vm.step) {
//        GoalStep.Details -> 1
//        GoalStep.Target -> 2
//        GoalStep.Summary -> 3
//    }
    val progress = when (vm.step) {
        GoalStep.Manual -> 2f / 3f
        GoalStep.Details -> 1f / 3f
        GoalStep.Target -> 2f / 3f
        GoalStep.Summary -> 3f / 3f
        else -> 0f
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(
                        when (vm.step) {
                            GoalStep.Choice -> "Your Plan"
                            GoalStep.Manual -> "Edit Targets"
                            else -> "Personalize Your Plan"
                        }
                    ) },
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
            if (vm.step != GoalStep.Choice && vm.step != GoalStep.Loading) {
                BottomAppBar {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Hide Back button on step 1
                        if (vm.canGoBack) {
                            TextButton(onClick = { vm.back() }) {
                                Text("Back")
                            }
                        } else {
                            Spacer(Modifier.width(48.dp)) // Keeps button alignment
                        }

                        Button(
                            onClick = {
                                when (vm.step) {
                                    GoalStep.Manual -> vm.saveManual()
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
                                Text(when (vm.step) {
                                    GoalStep.Manual -> "Save"
                                    GoalStep.Summary -> "Done"
                                    else -> "Next"
                                })
                            }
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
                GoalStep.Loading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                GoalStep.Choice ->

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "How would you like to update your plan?",
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 32.dp, bottom = 16.dp)
                        )

                        Card(
                            onClick = { vm.chooseManual() },
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Edit current plan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Manually adjust macros",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Card(
                            onClick = { vm.chooseRecalculate() },
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Recalculate", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Recalculate from scratch",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                GoalStep.Manual -> ManualStep(form, vm::updateForm, vm.existingGoal)
                GoalStep.Details -> DetailsStep(form, vm::updateForm)
                GoalStep.Target -> TargetStep(form, vm::updateForm)
                GoalStep.Summary -> SummaryStep(vm.calculatedGoal)
            }
        }
    }
}
@Composable
private fun ManualStep(form: GoalForm,
                       update: ((GoalForm) -> GoalForm) -> Unit,
                       existingGoal: UserGoal?) {
    val cal = form.editCalories.toFloatOrNull() ?: 0f
    val pPct = form.editProteinPct.toFloatOrNull() ?: 0f
    val cPct = form.editCarbsPct.toFloatOrNull() ?: 0f
    val fPct = form.editFatPct.toFloatOrNull() ?: 0f
    val totalPct = pPct + cPct + fPct
    Text("Edit your targets", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

    existingGoal?.goalType?.let { type ->
        val label = when (type) {
            "LOSS" -> "You're editing your Cut plan."
            "GAIN" -> "You're editing your Bulk plan."
            "MAINTAIN" -> "You're editing your Maintain plan."
            else -> null
        }
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    OutlinedTextField(
        value = form.editCalories,
        onValueChange = { update { f -> f.copy(editCalories = it) } },
        label = { Text("Calories") },
        suffix = { Text("kcal") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )

    val maintenance = existingGoal?.maintenanceCalories
    val goalType = existingGoal?.goalType

    val warning: String? = when {
        cal <= 0f || maintenance == null || goalType == null -> null

        goalType == "LOSS" && cal > maintenance ->
            "You're above your maintenance (${maintenance.toInt()} kcal) — this is a surplus, not a cut. " +
                    "Your cut target was ${existingGoal.calories?.toInt()} kcal."

        goalType == "GAIN" && cal < maintenance ->
            "You're below your maintenance (${maintenance.toInt()} kcal) — this is a deficit, not a bulk. " +
                    "Your bulk target was ${existingGoal.calories?.toInt()} kcal."

        goalType == "MAINTAIN" && kotlin.math.abs(cal - maintenance) > maintenance * 0.10f ->
            "This is more than 10% away from your maintenance (${maintenance.toInt()} kcal)."

        else -> null
    }
    if (warning != null) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Text(
                text = warning,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(12.dp)
            )
        }
    }


        Text("Macro Split", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text(
        "Percentages must total 100%",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Protein",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.width(80.dp)
                )
                OutlinedTextField(
                    value = form.editProteinPct,
                    onValueChange = { update { f -> f.copy(editProteinPct = it) } },
                    suffix = { Text("%") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = "≈ ${(cal * pPct / 100f / 4f).toInt()} g",  // live preview of grams
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 80.dp, top = 2.dp)
            )
        }

        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Carbs",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF9800),
                    modifier = Modifier.width(80.dp)
                )
                OutlinedTextField(
                    value = form.editCarbsPct,
                    onValueChange = { update { f -> f.copy(editCarbsPct = it) } },
                    suffix = { Text("%") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = "≈ ${(cal * cPct / 100f / 4f).toInt()} g",  // live preview of grams
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 80.dp, top = 2.dp)
            )
        }

        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Fat",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2196F3),
                    modifier = Modifier.width(80.dp)
                )
                OutlinedTextField(
                    value = form.editFatPct,
                    onValueChange = { update { f -> f.copy(editFatPct = it) } },
                    suffix = { Text("%") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = "≈ ${(cal * fPct / 100f / 9f).toInt()} g",  // live preview of grams
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 80.dp, top = 2.dp)
            )
        }


    Text(
        text = "Total: ${String.format("%.1f", totalPct)}%",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = if (kotlin.math.abs(totalPct - 100f) < 0.01f) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.error
    )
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

        val planMode = when {
            diff > 1f -> "Cut"
            diff < -1f -> "Bulk"
            else -> "Maintain"
        }
        val planColor = when (planMode) {
            "Cut" -> MaterialTheme.colorScheme.primaryContainer
            "Bulk" -> MaterialTheme.colorScheme.tertiaryContainer
            else -> MaterialTheme.colorScheme.secondaryContainer
        }

        Spacer(Modifier.height(16.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("This plan is a ", style = MaterialTheme.typography.bodyMedium)
                    Surface(shape = RoundedCornerShape(50), color = planColor) {
                        Text(
                            text = planMode,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
//                    text = "To reach this goal, you need to ${if (diff > 0) "lose" else "gain"} ${String.format("%.2f", ratePerWeek)} kg per week.",
                    text = when {
                        diff > 1f -> "To reach this goal, you need to lose ${String.format("%.2f", ratePerWeek)} kg per week."
                        diff < -1f -> "To reach this goal, you need to gain ${String.format("%.2f", ratePerWeek)} kg per week."
                        else -> "You'll be maintaining your current weight."
                    },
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

    goal.goalType?.let { type ->
        val label = when (type) {
            "LOSS" -> "Cut"
            "GAIN" -> "Bulk"
            "MAINTAIN" -> "Maintain"
            else -> null
        }
        if (label != null) {
            Text(
                text = "Plan type: $label",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    val intro = if (goal.mode == "AUTO_TDEE") {
        "We've calculated your daily targets based on your details and goals."
    } else {
        "Your updated targets are ready."
    }
    Text(text = intro, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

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