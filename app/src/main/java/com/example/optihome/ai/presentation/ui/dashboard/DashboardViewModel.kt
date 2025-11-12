package com.example.optihome.ai.presentation.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.optihome.ai.data.local.entities.Device
import com.example.optihome.ai.repository.DeviceRepository
import com.example.optihome.ai.repository.EnergyRepository
import com.example.optihome.ai.domain.usecases.ai.GenerateRecommendationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class DashboardUiState(
    val totalPower: Float = 0f,
    val dailyConsumption: Float = 0f,
    val monthlyCost: Float = 0f,
    val devices: List<Device> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val deviceRepository: DeviceRepository,
    private val energyRepository: EnergyRepository,
    private val recommendationsUseCase: GenerateRecommendationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // Load devices
            deviceRepository.getDevicesByUser(getCurrentUserId())
                .collect { devices ->
                    _uiState.value = _uiState.value.copy(
                        devices = devices,
                        isLoading = false
                    )
                }

            // Load energy metrics
            loadEnergyMetrics()

            // Load AI recommendations
            loadRecommendations()
        }
    }

    private suspend fun loadEnergyMetrics() {
        val deviceIds = _uiState.value.devices.map { it.id }
        val now = System.currentTimeMillis()
        val startOfDay = now - (24 * 60 * 60 * 1000L)
        val startOfMonth = now - (30 * 24 * 60 * 60 * 1000L) // Approximate month

        // Calculate total current power across all devices
        val totalPower = deviceIds.sumOf { deviceId ->
            energyRepository.getAveragePower(deviceId, now - 60000, now).toDouble() // Last minute average
        }.toFloat()

        // Calculate daily consumption
        val dailyConsumption = deviceIds.sumOf { deviceId ->
            energyRepository.getTotalEnergyConsumption(deviceId, startOfDay, now).toDouble()
        }.toFloat()

        // Calculate monthly cost (using default rate of $0.15/kWh)
        val monthlyConsumption = deviceIds.sumOf { deviceId ->
            energyRepository.getTotalEnergyConsumption(deviceId, startOfMonth, now).toDouble()
        }.toFloat()
        val monthlyCost = monthlyConsumption * 0.15f

        _uiState.value = _uiState.value.copy(
            totalPower = totalPower,
            dailyConsumption = dailyConsumption,
            monthlyCost = monthlyCost
        )
    }

    private suspend fun loadRecommendations() {
        when (val result = recommendationsUseCase(getCurrentUserId())) {
            is com.example.optihome.ai.models.NetworkResult.Success -> {
                _uiState.value = _uiState.value.copy(recommendations = result.data)
            }
            else -> {
                Timber.w("Failed to load recommendations")
            }
        }
    }

    fun toggleDevice(deviceId: Long) {
        viewModelScope.launch {
            try {
                // Get device current state and toggle
                val device = deviceRepository.getDeviceById(deviceId)
                if (device != null) {
                    val newState = !device.isOnline // Toggle based on online status for now
                    deviceRepository.sendCommand(deviceId, if (newState) "ON" else "OFF")
                    Timber.d("Toggle device: $deviceId to ${if (newState) "ON" else "OFF"}")
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to toggle device: $deviceId")
            }
        }
    }

    private fun getCurrentUserId(): Long = 1L // TODO: Get from session
}
