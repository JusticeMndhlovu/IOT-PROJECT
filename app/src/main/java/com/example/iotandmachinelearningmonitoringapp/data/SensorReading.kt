package com.example.iotandmachinelearningmonitoringapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.random.Random

@Entity(tableName = "sensor_readings")
data class SensorReading(
    @PrimaryKey
    val timestamp: Long = System.currentTimeMillis(),
    val zoneId: String,
    val zoneName: String,
    val soilMoisture: Float,
    val temperature: Float,
    val humidity: Float
) {
    companion object {
        fun generateRandom(): SensorReading {
            val zones = listOf("A", "B", "C")
            val zoneId = zones.random()
            return SensorReading(
                zoneId = zoneId,
                zoneName = "Zone $zoneId",
                soilMoisture = Random.nextFloat() * 100,
                temperature = Random.nextFloat() * 50,
                humidity = Random.nextFloat() * 100
            )
        }
    }
}