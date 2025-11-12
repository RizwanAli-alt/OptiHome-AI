package com.example.optihome.ai.presentation.ui.energy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.optihome.ai.data.local.entities.EnergyData
import com.example.optihome.ai.repository.EnergyRepository
import com.example.optihome.ai.presentation.ui.components.EnergyChartPoint
import com.example.optihome.ai.presentation.ui.components.TimeRange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class EnergyUiState(
    val totalPower: Float = 0f,
    val dailyConsumption: Float = 0f,
    val monthlyCost: Float = 0f,
    val devices: List<com.example.optihome.ai.data.local.entities.Device> = emptyList(),
    val selectedDeviceId: Long? = null,
    val deviceMetrics: Map<Long, DeviceEnergyMetrics> = emptyMap(),
    val chartData: List<EnergyChartPoint> = emptyList(),
    val selectedTimeRange: TimeRange = TimeRange.DAY_1,
    val anomalies: List<EnergyAnomaly> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class DeviceEnergyMetrics(
    val power: Float = 0f,
    val dailyConsumption: Float = 0f,
    val voltage: Float = 0f,
    val current: Float = 0f
)

data class EnergyAnomaly(
    val id: Long,
    val deviceId: Long,
    val title: String,
    val description: String,
    val timestamp: Long,
    val severity: String
)

@HiltViewModel
class EnergyViewModel @Inject constructor(
    private val energyRepository: EnergyRepository,
    private val deviceRepository: com.example.optihome.ai.repository.DeviceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EnergyUiState())
    val uiState: StateFlow<EnergyUiState> = _uiState.asStateFlow()

    init {
        loadDevices()
        loadEnergyMetrics()
    }

    private fun loadDevices() {
        viewModelScope.launch {
            deviceRepository.getDevicesByUser(getCurrentUserId())
                .collect { devices ->
                    _uiState.value = _uiState.value.copy(devices = devices)
                    if (_uiState.value.selectedDeviceId == null && devices.isNotEmpty()) {
                        selectDevice(devices.first().id)
                    }
                }
        }
    }

    private fun loadEnergyMetrics() {
        viewModelScope.launch {
            val deviceIds = _uiState.value.devices.map { it.id }
            val now = System.currentTimeMillis()
            val startOfDay = now - (24 * 60 * 60 * 1000L)
            val startOfMonth = now - (30 * 24 * 60 * 60 * 1000L)

            // Calculate total power across all devices
            val totalPower = deviceIds.sumOf { deviceId ->
                energyRepository.getAveragePower(deviceId, now - 60000, now).toDouble()
            }.toFloat()

            // Calculate daily consumption
            val dailyConsumption = deviceIds.sumOf { deviceId ->
                energyRepository.getTotalEnergyConsumption(deviceId, startOfDay, now).toDouble()
            }.toFloat()

            // Calculate monthly cost
            val monthlyConsumption = deviceIds.sumOf { deviceId ->
                energyRepository.getTotalEnergyConsumption(deviceId, startOfMonth, now).toDouble()
            }.toFloat()
            val monthlyCost = monthlyConsumption * 0.15f // Default rate

            _uiState.value = _uiState.value.copy(
                totalPower = totalPower,
                dailyConsumption = dailyConsumption,
                monthlyCost = monthlyCost
            )

            // Load device-specific metrics
            loadDeviceMetrics()
        }
    }

    private suspend fun loadDeviceMetrics() {
        val deviceIds = _uiState.value.devices.map { it.id }
        val now = System.currentTimeMillis()
        val startOfDay = now - (24 * 60 * 60 * 1000L)

        val metrics = mutableMapOf<Long, DeviceEnergyMetrics>()
        deviceIds.forEach { deviceId ->
            val power = energyRepository.getAveragePower(deviceId, now - 60000, now)
            val dailyConsumption = energyRepository.getTotalEnergyConsumption(deviceId, startOfDay, now)
            val latest = energyRepository.getHistoricalData(deviceId, now - 60000, now).firstOrNull()

            metrics[deviceId] = DeviceEnergyMetrics(
                power = power,
                dailyConsumption = dailyConsumption,
                voltage = latest?.voltage ?: 0f,
                current = latest?.current ?: 0f
            )
        }

        _uiState.value = _uiState.value.copy(deviceMetrics = metrics)
    }

    fun selectDevice(deviceId: Long) {
        _uiState.value = _uiState.value.copy(selectedDeviceId = deviceId)
        loadChartData()
    }

    fun setTimeRange(timeRange: TimeRange) {
        _uiState.value = _uiState.value.copy(selectedTimeRange = timeRange)
        loadChartData()
    }

    private fun loadChartData() {
        val deviceId = _uiState.value.selectedDeviceId ?: return
        val timeRange = _uiState.value.selectedTimeRange

        val endTime = System.currentTimeMillis()
        val startTime = when (timeRange) {
            TimeRange.HOUR_1 -> endTime - (60 * 60 * 1000L)
            TimeRange.DAY_1 -> endTime - (24 * 60 * 60 * 1000L)
            TimeRange.WEEK_1 -> endTime - (7 * 24 * 60 * 60 * 1000L)
            TimeRange.MONTH_1 -> endTime - (30 * 24 * 60 * 60 * 1000L)
        }

        viewModelScope.launch {
            try {
                val data = energyRepository.getHistoricalData(deviceId, startTime, endTime)
                val chartData = data.map {
                    EnergyChartPoint(
                        timestamp = it.timestamp,
                        power = it.power
                    )
                }
                _uiState.value = _uiState.value.copy(chartData = chartData)
            } catch (e: Exception) {
                Timber.e(e, "Failed to load chart data")
            }
        }
    }

    fun exportData() {
        // TODO: Implement data export
        Timber.d("Export data requested")
    }

    private fun getCurrentUserId(): Long = 1L // TODO: Get from session
}