package com.example.iotandmachinelearningmonitoringapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorDao {
    @Query("SELECT * FROM sensor_readings ORDER BY timestamp DESC")
    fun getAllReadings(): Flow<List<SensorReading>>

    @Query("SELECT * FROM sensor_readings WHERE zoneId = :zoneId ORDER BY timestamp DESC LIMIT 50")
    fun getReadingsForZone(zoneId: String): Flow<List<SensorReading>>

    @Query("SELECT * FROM sensor_readings WHERE zoneId = :zoneId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestReadingForZone(zoneId: String): SensorReading?

    @Insert
    suspend fun insertReading(reading: SensorReading)

    @Query("DELETE FROM sensor_readings WHERE timestamp < :cutoffTime")
    suspend fun deleteOldReadings(cutoffTime: Long)
}