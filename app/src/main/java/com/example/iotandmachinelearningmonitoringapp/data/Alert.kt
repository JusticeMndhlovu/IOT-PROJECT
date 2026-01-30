package com.example.iotandmachinelearningmonitoringapp.data

import java.util.UUID

data class Alert(
    val id: String = UUID.randomUUID().toString(),
    val zoneId: String,
    val zoneName: String,
    val type: AlertType,
    val message: String
)

enum class AlertType {
    IRRIGATION_NEEDED,
    HEAT_STRESS,
    DRY_CONDITION,
    HIGH_HUMIDITY
}