package com.wojciechadamski.walkfinder.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun HomeScreen(onNavigateToMap: (Float) -> Unit) {
    var selectedGoalTab by remember { mutableIntStateOf(0) }
    var sliderValue by remember { mutableFloatStateOf(30f) }
    var preferGreenery by remember { mutableStateOf(true) }
    var preferPOIs by remember { mutableStateOf(false) }

    val goalTabs = listOf("Czas (min)", "Dystans (km)", "Kroki")

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Walk Finder", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            TabRow(selectedTabIndex = selectedGoalTab) {
                goalTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedGoalTab == index,
                        onClick = {
                            selectedGoalTab = index
                            sliderValue = if (index == 1) 5f else if (index == 2) 5000f else 30f
                        },
                        text = { Text(title) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = formatSliderValue(selectedGoalTab, sliderValue),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                valueRange = getSliderRange(selectedGoalTab),
                steps = getSliderSteps(selectedGoalTab)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Co ma priorytet na trasie?",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = preferGreenery,
                    onClick = { preferGreenery = !preferGreenery },
                    label = { Text("🌳 Tereny zielone") }
                )
                FilterChip(
                    selected = preferPOIs,
                    onClick = { preferPOIs = !preferPOIs },
                    label = { Text("🏛️ Ciekawe miejsca") }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    // Przeliczamy wszystko na kilometry!
                    val distanceInKm = when (selectedGoalTab) {
                        0 -> (sliderValue / 60f) * 5f       // Czas: (min / 60) * 5 km/h
                        1 -> sliderValue                    // Dystans: wprost z suwaka
                        2 -> (sliderValue * 0.75f) / 1000f  // Kroki: krok to ok. 0.75m
                        else -> 4.0
                    }
                    onNavigateToMap(distanceInKm.toFloat())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Wyznacz trasę", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

fun getSliderRange(tabIndex: Int): ClosedFloatingPointRange<Float> {
    return when (tabIndex) {
        0 -> 10f..180f
        1 -> 1f..20f
        2 -> 1000f..20000f
        else -> 0f..100f
    }
}

fun getSliderSteps(tabIndex: Int): Int {
    return when (tabIndex) {
        0 -> 16
        1 -> 38
        2 -> 18
        else -> 0
    }
}

fun formatSliderValue(tabIndex: Int, value: Float): String {
    return when (tabIndex) {
        0 -> "${value.roundToInt()} min"
        1 -> String.format("%.1f km", value)
        2 -> "${value.roundToInt()} kroków"
        else -> ""
    }
}