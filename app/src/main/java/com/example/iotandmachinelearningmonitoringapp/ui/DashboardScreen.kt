package com.example.iotandmachinelearningmonitoringapp.ui

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.iotandmachinelearningmonitoringapp.data.Alert
import com.example.iotandmachinelearningmonitoringapp.data.AlertType
import com.example.iotandmachinelearningmonitoringapp.data.SensorReading
import com.example.iotandmachinelearningmonitoringapp.data.Zone
import com.example.iotandmachinelearningmonitoringapp.ui.navigation.Screen
import com.example.iotandmachinelearningmonitoringapp.utils.NotificationHelper
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.random.Random

private fun generateAiInsights(zone: Zone, reading: SensorReading): Pair<List<String>, List<String>> {
    val predictions = mutableListOf<String>()
    val recommendations = mutableListOf<String>()

    // Logic for Greenhouse (vegetables)
    if (zone.name.contains("Greenhouse")) {
        if (reading.soilMoisture < 40f) {
            predictions.add("Stunted vegetable growth in ${zone.name} due to water stress.")
            recommendations.add("Activate irrigation system for ${zone.name}.")
        } else if (reading.soilMoisture > 80f) {
            predictions.add("Risk of root rot in ${zone.name} due to overwatering.")
            recommendations.add("Reduce irrigation frequency for ${zone.name}.")
        }

        if (reading.temperature > 28f) {
            predictions.add("Risk of bolting in leafy greens in ${zone.name}.")
            recommendations.add("Increase ventilation to lower temperature in ${zone.name}.")
        } else if (reading.temperature < 15f) {
            predictions.add("Slow growth in ${zone.name} due to low temperatures.")
            recommendations.add("Increase heating in ${zone.name}.")
        }

        if (reading.humidity > 85f) {
            predictions.add("High probability of fungal diseases in ${zone.name}.")
            recommendations.add("Decrease humidity in ${zone.name} by improving air circulation.")
        } else if (reading.humidity < 40f) {
            predictions.add("Dry air in ${zone.name} may stress plants.")
            recommendations.add("Use misters to increase humidity in ${zone.name}.")
        }
    }

    // Logic for Field (corn)
    if (zone.name.contains("Field")) {
        if (reading.soilMoisture < 35f) {
            predictions.add("Corn yield may be reduced in ${zone.name} due to drought conditions.")
            recommendations.add("Check and run pivot irrigation for ${zone.name}.")
        } else if (reading.soilMoisture > 75f) {
            predictions.add("Waterlogging in ${zone.name} can lead to nitrogen loss.")
            recommendations.add("Ensure proper drainage in ${zone.name}.")
        }

        if (reading.temperature > 32f) {
            predictions.add("${zone.name} is experiencing heat stress, which can affect pollination.")
            recommendations.add("Ensure irrigation is running in ${zone.name} during peak heat.")
        } else if (reading.temperature < 12f) {
            predictions.add("Delayed germination and slow growth in ${zone.name} due to cold soil.")
            recommendations.add("Consider delaying planting until soil temperatures rise in ${zone.name}.")
        }
    }

    // Logic for Orchard (apples)
    if (zone.name.contains("Orchard")) {
        if (reading.temperature < 10f) {
            predictions.add("Frost damage possible on apple blossoms in ${zone.name}.")
            recommendations.add("Activate frost protection systems for ${zone.name}.")
        }
        if (reading.humidity > 80f && reading.temperature > 15f) {
            predictions.add("Conditions are favorable for apple scab development in ${zone.name}.")
            recommendations.add("Consider a preventative fungicide spray for ${zone.name}.")
        }
        if (reading.soilMoisture < 30f) {
            predictions.add("Reduced fruit size in ${zone.name} due to water deficit.")
            recommendations.add("Increase drip irrigation duration for ${zone.name}.")
        }
    }

    // Generic predictions and recommendations
    if (predictions.isEmpty()) {
        predictions.add("Conditions are optimal in ${zone.name}. No immediate threats detected.")
    }

    if (recommendations.isEmpty()) {
        recommendations.add("Continue standard monitoring procedures for ${zone.name}.")
    }

    return Pair(predictions, recommendations)
}

private fun getHistoricalData(zone: Zone): Triple<List<Entry>, List<Entry>, List<Entry>> {
    val soilMoistureEntries = mutableListOf<Entry>()
    val temperatureEntries = mutableListOf<Entry>()
    val humidityEntries = mutableListOf<Entry>()

    val baseMoisture = when {
        zone.name.contains("Greenhouse") -> 50.0
        zone.name.contains("Field") -> 40.0
        zone.name.contains("Orchard") -> 45.0
        else -> 40.0
    }

    val baseTemperature = when {
        zone.name.contains("Greenhouse") -> 22.0
        zone.name.contains("Field") -> 25.0
        zone.name.contains("Orchard") -> 18.0
        else -> 20.0
    }

    val baseHumidity = when {
        zone.name.contains("Greenhouse") -> 70.0
        zone.name.contains("Field") -> 60.0
        zone.name.contains("Orchard") -> 65.0
        else -> 60.0
    }

    for (i in 0 until 10) {
        soilMoistureEntries.add(Entry(i.toFloat(), Random.nextDouble(baseMoisture - 10, baseMoisture + 10).toFloat()))
        temperatureEntries.add(Entry(i.toFloat(), Random.nextDouble(baseTemperature - 5, baseTemperature + 5).toFloat()))
        humidityEntries.add(Entry(i.toFloat(), Random.nextDouble(baseHumidity - 15, baseHumidity + 15).toFloat()))
    }

    return Triple(soilMoistureEntries, temperatureEntries, humidityEntries)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    context: Context = LocalContext.current
) {
    val notificationHelper = remember { NotificationHelper(context) }
    val zones = remember {
        listOf(
            Zone("1", "Greenhouse 1", "A greenhouse for growing vegetables"),
            Zone("2", "Greenhouse 2", "A greenhouse for growing tomatoes"),
            Zone("3", "Field A", "A field for growing corn"),
            Zone("4", "Field B", "A field for growing wheat"),
            Zone("5", "Orchard", "An orchard for growing apples"),
            Zone("6", "Berry Patch", "A patch for growing strawberries")
        )
    }
    var selectedZone by remember { mutableStateOf(zones.first()) }
    var latestReading by remember(selectedZone) {
        mutableStateOf(
            SensorReading(
                zoneId = selectedZone.id,
                zoneName = selectedZone.name,
                soilMoisture = 55f,
                temperature = 23f,
                humidity = 65f
            )
        )
    }
    var alerts by remember { mutableStateOf(emptyList<Alert>()) }
    var aiPredictions by remember { mutableStateOf(emptyList<String>()) }
    var recommendations by remember { mutableStateOf(emptyList<String>()) }
    var historicalData by remember(selectedZone) { mutableStateOf(getHistoricalData(selectedZone)) }

    LaunchedEffect(latestReading) {
        val (preds, recs) = generateAiInsights(selectedZone, latestReading)
        aiPredictions = preds
        recommendations = recs

        val newAlerts = mutableListOf<Alert>()
        if (latestReading.soilMoisture < 30f) {
            val newAlert = Alert(
                id = UUID.randomUUID().toString(),
                zoneId = selectedZone.id,
                zoneName = selectedZone.name,
                type = AlertType.IRRIGATION_NEEDED,
                message = "Critical low water level in ${selectedZone.name}."
            )
            newAlerts.add(newAlert)
            notificationHelper.showNotification("New Alert: Irrigation Needed", newAlert.message)
        }

        if (latestReading.temperature > 35f) {
            val newAlert = Alert(
                id = UUID.randomUUID().toString(),
                zoneId = selectedZone.id,
                zoneName = selectedZone.name,
                type = AlertType.HEAT_STRESS,
                message = "Critical heat stress in ${selectedZone.name}."
            )
            newAlerts.add(newAlert)
            notificationHelper.showNotification("New Alert: Heat Stress", newAlert.message)
        }

        if (latestReading.humidity < 25f) {
            val newAlert = Alert(
                id = UUID.randomUUID().toString(),
                zoneId = selectedZone.id,
                zoneName = selectedZone.name,
                type = AlertType.DRY_CONDITION,
                message = "Critically dry conditions in ${selectedZone.name}."
            )
            newAlerts.add(newAlert)
            notificationHelper.showNotification("New Alert: Dry Condition", newAlert.message)
        }

        if (latestReading.humidity > 85f) {
            val newAlert = Alert(
                id = UUID.randomUUID().toString(),
                zoneId = selectedZone.id,
                zoneName = selectedZone.name,
                type = AlertType.HIGH_HUMIDITY,
                message = "High humidity in ${selectedZone.name}, risk of fungal diseases."
            )
            newAlerts.add(newAlert)
            notificationHelper.showNotification("New Alert: High Humidity", newAlert.message)
        }
        alerts = newAlerts
    }

    LaunchedEffect(selectedZone) {
        while (true) {
            delay(600000) // 10 minutes
            latestReading = SensorReading(
                zoneId = selectedZone.id,
                zoneName = selectedZone.name,
                soilMoisture = Random.nextDouble(20.0, 80.0).toFloat(),
                temperature = Random.nextDouble(10.0, 40.0).toFloat(),
                humidity = Random.nextDouble(20.0, 90.0).toFloat()
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Farm Monitor Dashboard",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    IconButton(onClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Dashboard.route) {
                                inclusive = true
                            }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            }
        }

        // Zone Selector
        item {
            ZoneSelector(
                zones = zones,
                selectedZone = selectedZone,
                onZoneSelected = { newZone ->
                    selectedZone = newZone
                    historicalData = getHistoricalData(newZone)
                }
            )
        }

        // Current Readings
        item {
            SensorReadingsCard(
                reading = latestReading,
                onRefresh = {
                    latestReading = SensorReading(
                        zoneId = selectedZone.id,
                        zoneName = selectedZone.name,
                        soilMoisture = 55f,
                        temperature = 23f,
                        humidity = 65f
                    )
                }
            )
        }

        // Historical Data
        item {
            HistoricalDataCard(historicalData)
        }

        // Alerts
        if (alerts.isNotEmpty()) {
            item {
                AlertsSection(
                    alerts = alerts,
                    onDismissAlert = { alertId ->
                        alerts = alerts.filter { it.id != alertId }
                    }
                )
            }
        }

        // AI Predictions
        if (aiPredictions.isNotEmpty()) {
            item {
                AIPredictionsSection(predictions = aiPredictions)
            }
        }

        // Recommendations
        if (recommendations.isNotEmpty()) {
            item {
                RecommendationsSection(recommendations = recommendations)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZoneSelector(
    zones: List<Zone>,
    selectedZone: Zone,
    onZoneSelected: (Zone) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Select Zone",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(zones) { zone ->
                FilterChip(
                    onClick = { onZoneSelected(zone) },
                    label = { Text(zone.name) },
                    selected = zone.id == selectedZone.id
                )
            }
        }
    }
}

@Composable
fun SensorReadingsCard(
    reading: SensorReading,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Sensor Data - ${reading.zoneName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium
                )
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            SensorBarChart(reading = reading)
        }
    }
}

@Composable
fun SensorBarChart(
    reading: SensorReading,
    modifier: Modifier = Modifier
) {
    val maxSoilMoisture = 100f
    val maxTemperature = 50f
    val maxHumidity = 100f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        Bar(value = reading.soilMoisture, maxValue = maxSoilMoisture, label = "Moisture", color = Color(0xFF2196F3))
        Bar(value = reading.temperature, maxValue = maxTemperature, label = "Temp", color = Color(0xFFF44336))
        Bar(value = reading.humidity, maxValue = maxHumidity, label = "Humidity", color = Color(0xFF4CAF50))
    }
}

@Composable
fun Bar(
    value: Float,
    maxValue: Float,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val animatedValue by animateFloatAsState(
        targetValue = value,
        animationSpec = tween(durationMillis = 1000),
        label = ""
    )
    val barHeightFraction = (animatedValue / maxValue).coerceIn(0f, 1f)

    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(text = "${value.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .height(100.dp * barHeightFraction)
                .width(50.dp)
                .background(color = color, shape = MaterialTheme.shapes.small)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}


@Composable
fun HistoricalDataCard(historicalData: Triple<List<Entry>, List<Entry>, List<Entry>>, modifier: Modifier = Modifier) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Historical Trends",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                factory = { context ->
                    LineChart(context).apply {
                        description.isEnabled = false
                        isDragEnabled = true
                        setScaleEnabled(true)
                        setPinchZoom(true)
                    }
                },
                update = { chart ->
                    val (soilMoistureEntries, temperatureEntries, humidityEntries) = historicalData

                    val soilMoistureDataSet = LineDataSet(soilMoistureEntries, "Soil Moisture")
                    soilMoistureDataSet.color = Color.Blue.hashCode()
                    soilMoistureDataSet.valueTextColor = Color.Black.hashCode()

                    val temperatureDataSet = LineDataSet(temperatureEntries, "Temperature")
                    temperatureDataSet.color = Color.Red.hashCode()
                    temperatureDataSet.valueTextColor = Color.Black.hashCode()

                    val humidityDataSet = LineDataSet(humidityEntries, "Humidity")
                    humidityDataSet.color = Color.Green.hashCode()
                    humidityDataSet.valueTextColor = Color.Black.hashCode()

                    val lineData = LineData(soilMoistureDataSet, temperatureDataSet, humidityDataSet)
                    chart.data = lineData
                    chart.invalidate()
                }
            )
        }
    }
}

@Composable
fun AlertsSection(
    alerts: List<Alert>,
    onDismissAlert: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Active Alerts",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            alerts.forEach { alert ->
                AlertItem(
                    alert = alert,
                    onDismiss = { onDismissAlert(alert.id) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun AlertItem(
    alert: Alert,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val alertColor = when (alert.type) {
        AlertType.IRRIGATION_NEEDED -> Color(0xFF2196F3)
        AlertType.HEAT_STRESS -> Color(0xFFF44336)
        AlertType.DRY_CONDITION -> Color(0xFFFF9800)
        AlertType.HIGH_HUMIDITY -> Color(0xFF009688)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = alertColor.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = alert.message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )

            TextButton(onClick = onDismiss) {
                Text("Dismiss")
            }
        }
    }
}

@Composable
fun AIPredictionsSection(
    predictions: List<String>,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "AI Predictions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            predictions.forEach { prediction ->
                Text(
                    text = "• $prediction",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun RecommendationsSection(
    recommendations: List<String>,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Recommendations",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            recommendations.forEach { recommendation ->
                Text(
                    text = "• $recommendation",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}
