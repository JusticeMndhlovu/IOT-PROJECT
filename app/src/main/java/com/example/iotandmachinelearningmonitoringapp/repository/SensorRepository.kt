package com.example.iotandmachinelearningmonitoringapp.repository

import com.example.iotandmachinelearningmonitoringapp.data.Alert
import com.example.iotandmachinelearningmonitoringapp.data.AlertType
import com.example.iotandmachinelearningmonitoringapp.data.SensorDao
import com.example.iotandmachinelearningmonitoringapp.data.SensorReading
import com.example.iotandmachinelearningmonitoringapp.data.SensorStatus
import com.example.iotandmachinelearningmonitoringapp.data.Zone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.random.Random

class SensorRepository(private val sensorDao: SensorDao) {
    
    private val _currentAlerts = MutableStateFlow<List<Alert>>(emptyList())
    val currentAlerts: StateFlow<List<Alert>> = _currentAlerts
    
    private val _aiPredictions = MutableStateFlow<List<String>>(emptyList())
    val aiPredictions: StateFlow<List<String>> = _aiPredictions
    
    val zones = listOf(
        Zone("zone1", "North Field", "Main crop area"),
        Zone("zone2", "South Field", "Secondary crop area"),
        Zone("zone3", "Greenhouse", "Controlled environment")
    )
    
    fun getAllReadings(): Flow<List<SensorReading>> = sensorDao.getAllReadings()
    
    fun getReadingsForZone(zoneId: String): Flow<List<SensorReading>> = 
        sensorDao.getReadingsForZone(zoneId)
    
    suspend fun generateRandomReading(zone: Zone): SensorReading {
        val soilMoisture = Random.nextFloat() * 80f + 10f // 10-90%
        val temperature = Random.nextFloat() * 30f + 15f  // 15-45°C
        val humidity = Random.nextFloat() * 75f + 20f     // 20-95%
        
        val reading = SensorReading(
            zoneId = zone.id,
            zoneName = zone.name,
            soilMoisture = soilMoisture,
            temperature = temperature,
            humidity = humidity
        )
        
        sensorDao.insertReading(reading)
        checkForAlerts(reading)
        generateAIPredictions(reading)
        
        return reading
    }
    
    private fun checkForAlerts(reading: SensorReading) {
        val alerts = mutableListOf<Alert>()
        
        if (reading.soilMoisture < 30f) {
            alerts.add(Alert(
                zoneId = reading.zoneId,
                zoneName = reading.zoneName,
                type = AlertType.IRRIGATION_NEEDED,
                message = "Irrigation needed in ${reading.zoneName} - Soil moisture: ${reading.soilMoisture.toInt()}%"
            ))
        }
        
        if (reading.temperature > 40f) {
            alerts.add(Alert(
                zoneId = reading.zoneId,
                zoneName = reading.zoneName,
                type = AlertType.HEAT_STRESS,
                message = "Heat stress alert in ${reading.zoneName} - Temperature: ${reading.temperature.toInt()}°C"
            ))
        }
        
        if (reading.humidity < 25f) {
            alerts.add(Alert(
                zoneId = reading.zoneId,
                zoneName = reading.zoneName,
                type = AlertType.DRY_CONDITION,
                message = "Dry condition warning in ${reading.zoneName} - Humidity: ${reading.humidity.toInt()}%"
            ))
        }
        
        if (alerts.isNotEmpty()) {
            _currentAlerts.value = _currentAlerts.value + alerts
        }
    }
    
    private fun generateAIPredictions(reading: SensorReading) {
        val predictions = mutableListOf<String>()
        
        if (reading.soilMoisture < 25f) {
            predictions.add("AI Prediction: Water needed soon in ${reading.zoneName}")
        }
        
        if (reading.temperature > 38f) {
            predictions.add("AI Prediction: Heat stress likely in ${reading.zoneName}")
        }
        
        if (reading.soilMoisture > 70f && reading.humidity > 80f) {
            predictions.add("AI Prediction: Optimal growing conditions in ${reading.zoneName}")
        }
        
        _aiPredictions.value = predictions
    }
    
    fun getSensorStatus(value: Float, type: String): SensorStatus {
        return when (type) {
            "soilMoisture" -> when {
                value < 30f -> SensorStatus.CRITICAL
                value < 50f -> SensorStatus.WARNING
                else -> SensorStatus.NORMAL
            }
            "temperature" -> when {
                value > 40f -> SensorStatus.CRITICAL
                value > 35f -> SensorStatus.WARNING
                else -> SensorStatus.NORMAL
            }
            "humidity" -> when {
                value < 25f -> SensorStatus.CRITICAL
                value < 40f -> SensorStatus.WARNING
                else -> SensorStatus.NORMAL
            }
            else -> SensorStatus.NORMAL
        }
    }

    fun dismissAlert(alertId: String) {
        _currentAlerts.value = _currentAlerts.value.filter { it.id != alertId }
    }
}