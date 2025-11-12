package com.example.optihome.ai.presentation.ui.devices


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.optihome.ai.data.local.entities.Device
import com.example.optihome.ai.repository.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class DeviceUiState(
    val devices: List<Device> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedDevice: Device? = null,
    val isDiscovering: Boolean = false,
    val discoveredDevices: List<DiscoveredDevice> = emptyList()
)

data class DiscoveredDevice(
    val id: String = "",
    val name: String,
    val ipAddress: String,
    val macAddress: String,
    val deviceType: String = "",
    val room: String = ""
)

@HiltViewModel
class DeviceViewModel @Inject constructor(
    private val deviceRepository: DeviceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeviceUiState())
    val uiState: StateFlow<DeviceUiState> = _uiState.asStateFlow()

    init {
        loadDevices()
    }

    /**
     * Load all devices for current user
     */
    private fun loadDevices() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            deviceRepository.getDevicesByUser(userId = getCurrentUserId())
                .collect { devices ->
                    _uiState.value = _uiState.value.copy(
                        devices = devices,
                        isLoading = false
                    )
                }
        }
    }

    /**
     * Discover devices via mDNS
     * SRS: IOT-FR-01
     */
    fun discoverDevices() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDiscovering = true)

            try {
                val discovered: List<com.example.optihome.ai.repository.DiscoveredDevice> = deviceRepository.discoverDevices()
                // Convert repository DiscoveredDevice to UI DiscoveredDevice
                val uiDevices = discovered.map { repoDevice ->
                    DiscoveredDevice(
                        name = repoDevice.name,
                        ipAddress = repoDevice.ipAddress,
                        macAddress = repoDevice.macAddress
                    )
                }
                _uiState.value = _uiState.value.copy(
                    discoveredDevices = uiDevices,
                    isDiscovering = false
                )
                Timber.d("Discovered ${discovered.size} devices")
            } catch (e: Exception) {
                Timber.e(e, "Device discovery failed")
                _uiState.value = _uiState.value.copy(
                    isDiscovering = false,
                    errorMessage = "Discovery failed: ${e.message}"
                )
            }
        }
    }

    /**
     * Add device to database
     */
    fun addDevice(device: Device) {
        viewModelScope.launch {
            try {
                deviceRepository.addDevice(device)
                Timber.d("Device added: ${device.deviceName}")
            } catch (e: Exception) {
                Timber.e(e, "Failed to add device")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to add device: ${e.message}"
                )
            }
        }
    }

    /**
     * Control device (turn on/off, adjust PWM)
     * SRS: AUTO-FR-02
     */
    fun controlDevice(deviceId: Long, action: DeviceAction) {
        viewModelScope.launch {
            try {
                when (action) {
                    is DeviceAction.TurnOn -> {
                        deviceRepository.sendCommand(deviceId, "ON")
                    }
                    is DeviceAction.TurnOff -> {
                        deviceRepository.sendCommand(deviceId, "OFF")
                    }
                    is DeviceAction.SetPWM -> {
                        deviceRepository.sendPwmCommand(deviceId, action.value)
                    }
                }
                Timber.d("Device command sent: $action")
            } catch (e: Exception) {
                Timber.e(e, "Device control failed")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Control failed: ${e.message}"
                )
            }
        }
    }

    private fun getCurrentUserId(): Long {
        // TODO: Get from shared preferences or session manager
        return 1L
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

sealed class DeviceAction {
    object TurnOn : DeviceAction()
    object TurnOff : DeviceAction()
    data class SetPWM(val value: Int) : DeviceAction()
}