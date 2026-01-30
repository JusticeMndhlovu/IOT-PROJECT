package com.example.iotandmachinelearningmonitoringapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iotandmachinelearningmonitoringapp.data.*
import com.example.iotandmachinelearningmonitoringapp.repository.SensorRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(private val repository: SensorRepository) : ViewModel() {
    
    private val _selectedZone = MutableStateFlow(repository.zones.first())
    val selectedZone: StateFlow<Zone> = _selectedZone
    
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn
    
    private val _latestReading = MutableStateFlow<SensorReading?>(null)
    val latestReading: StateFlow<SensorReading?> = _latestReading
    
    val zones = repository.zones
    val currentAlerts = repository.currentAlerts
    val aiPredictions = repository.aiPredictions
    
    val zoneReadings = selectedZone.flatMapLatest { zone ->
        repository.getReadingsForZone(zone.id)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    init {
        startDataGeneration()
    }
    
    fun login() {
        _isLoggedIn.value = true
    }
    
    fun selectZone(zone: Zone) {
        _selectedZone.value = zone
    }
    
    private fun startDataGeneration() {
        viewModelScope.launch {
            while (true) {
                if (_isLoggedIn.value) {
                    zones.forEach { zone ->
                        val reading = repository.generateRandomReading(zone)
                        if (zone == _selectedZone.value) {
                            _latestReading.value = reading
                        }
                    }
                }
                delay(7000) // Generate data every 7 seconds
            }
        }
    }
    
    fun getSensorStatus(value: Float, type: String): SensorStatus {
        return repository.getSensorStatus(value, type)
    }
    
    fun dismissAlert(alertId: String) {
        repository.dismissAlert(alertId)
    }
}