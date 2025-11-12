package com.example.optihome.ai.repository

import com.example.optihome.ai.data.local.dao.DeviceDao
import com.example.optihome.ai.data.local.dao.AuditLogDao
import com.example.optihome.ai.data.local.entities.Device
import com.example.optihome.ai.data.local.entities.AuditLog
import com.example.optihome.ai.models.NetworkResult
import com.example.optihome.ai.remote.mqtt.MqttManager
import com.example.optihome.ai.remote.mdns.DeviceDiscoveryManager
import com.example.optihome.ai.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withTimeout
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Singleton
class DeviceRepository @Inject constructor(
    private val deviceDao: DeviceDao,
    private val auditLogDao: AuditLogDao,
    private val mqttManager: MqttManager,
    private val discoveryManager: DeviceDiscoveryManager
) {

    /**
     * Get all devices for a user
     */
    fun getDevicesByUser(userId: Long): Flow<List<Device>> {
        return deviceDao.getDevicesByUser(userId)
    }

    /**
     * Get online devices only
     */
    fun getOnlineDevices(userId: Long): Flow<List<Device>> {
        return deviceDao.getOnlineDevices(userId)
    }

    /**
     * Get devices by room
     */
    fun getDevicesByRoom(userId: Long, room: String): Flow<List<Device>> {
        return deviceDao.getDevicesByRoom(userId, room)
    }

    /**
     * Get device by ID
     */
    suspend fun getDeviceById(deviceId: Long): Device? {
        return deviceDao.getDeviceById(deviceId)
    }

    /**
     * Add new device
     */
    suspend fun addDevice(device: Device): NetworkResult<Long> {
        return try {
            val deviceId = deviceDao.insertDevice(device)

            // Log audit
            auditLogDao.insertLog(
                AuditLog(
                    userId = device.userId,
                    actionType = "DEVICE_ADDED",
                    actionDescription = "Added device: ${device.deviceName}",
                    affectedEntityType = "DEVICE",
                    affectedEntityId = deviceId,
                    outcome = "SUCCESS"
                )
            )

            Timber.d("Device added successfully: ${device.deviceName}")
            NetworkResult.Success(deviceId)
        } catch (e: Exception) {
            Timber.e(e, "Failed to add device")
            NetworkResult.Error("Failed to add device: ${e.message}")
        }
    }

    /**
     * Update device
     */
    suspend fun updateDevice(device: Device): NetworkResult<Unit> {
        return try {
            deviceDao.updateDevice(device)
            Timber.d("Device updated: ${device.deviceName}")
            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to update device")
            NetworkResult.Error("Failed to update device: ${e.message}")
        }
    }

    /**
     * Delete device
     */
    suspend fun deleteDevice(device: Device): NetworkResult<Unit> {
        return try {
            deviceDao.deleteDevice(device)

            // Log audit
            auditLogDao.insertLog(
                AuditLog(
                    userId = device.userId,
                    actionType = "DEVICE_DELETED",
                    actionDescription = "Deleted device: ${device.deviceName}",
                    affectedEntityType = "DEVICE",
                    affectedEntityId = device.id,
                    outcome = "SUCCESS"
                )
            )

            Timber.d("Device deleted: ${device.deviceName}")
            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to delete device")
            NetworkResult.Error("Failed to delete device: ${e.message}")
        }
    }

    /**
     * Discover devices via mDNS - SRS IOT-FR-01
     */
    suspend fun discoverDevices(): List<DiscoveredDevice> {
        return try {
            withTimeout(Constants.DISCOVERY_TIMEOUT_SECONDS * 1000L) {
                discoveryManager.discoverDevices()
            }
        } catch (e: Exception) {
            Timber.e(e, "Device discovery failed")
            emptyList()
        }
    }

    /**
     * Send control command via MQTT - SRS AUTO-FR-02
     */
    suspend fun sendCommand(deviceId: Long, command: String): NetworkResult<Unit> {
        return try {
            val device = deviceDao.getDeviceById(deviceId)
                ?: return NetworkResult.Error("Device not found")

            if (!device.isOnline) {
                return NetworkResult.Error("Device is offline")
            }

            // Build MQTT topic: home/control/{room}/{device}
            val topic = "home/control/${device.room}/${device.deviceId}"

            // Build command JSON
            val commandJson = buildJsonObject {
                put("action", command)
                put("timestamp", System.currentTimeMillis())
            }.toString()

            // Publish via MQTT with QoS 1
            mqttManager.publish(topic, commandJson, Constants.MQTT_QOS_LEVEL)

            // Update device state
            deviceDao.updateDeviceState(
                deviceId = deviceId,
                state = command,
                timestamp = System.currentTimeMillis()
            )

            // Log audit
            auditLogDao.insertLog(
                AuditLog(
                    userId = device.userId,
                    actionType = "DEVICE_CONTROL",
                    actionDescription = "Sent command '$command' to ${device.deviceName}",
                    affectedEntityType = "DEVICE",
                    affectedEntityId = deviceId,
                    outcome = "SUCCESS"
                )
            )

            Timber.d("Command sent to device: $command")
            NetworkResult.Success(Unit)

        } catch (e: Exception) {
            Timber.e(e, "Failed to send command")
            NetworkResult.Error("Failed to send command: ${e.message}")
        }
    }

    /**
     * Send PWM command for dimming/speed control
     */
    suspend fun sendPwmCommand(deviceId: Long, pwmValue: Int): NetworkResult<Unit> {
        return try {
            if (pwmValue !in Constants.PWM_MIN_VALUE..Constants.PWM_MAX_VALUE) {
                return NetworkResult.Error("PWM value must be between 0-100")
            }

            val device = deviceDao.getDeviceById(deviceId)
                ?: return NetworkResult.Error("Device not found")

            if (!device.supportsPwm) {
                return NetworkResult.Error("Device does not support PWM control")
            }

            val topic = "home/control/${device.room}/${device.deviceId}"
            val commandJson = buildJsonObject {
                put("action", "SET_PWM")
                put("value", pwmValue)
                put("timestamp", System.currentTimeMillis())
            }.toString()

            mqttManager.publish(topic, commandJson, Constants.MQTT_QOS_LEVEL)

            deviceDao.updateDevicePwm(deviceId, pwmValue, System.currentTimeMillis())

            Timber.d("PWM command sent: $pwmValue")
            NetworkResult.Success(Unit)

        } catch (e: Exception) {
            Timber.e(e, "Failed to send PWM command")
            NetworkResult.Error("Failed to send PWM command: ${e.message}")
        }
    }

    /**
     * Update device online status based on heartbeat
     */
    suspend fun updateDeviceHeartbeat(deviceId: Long) {
        try {
            val currentTime = System.currentTimeMillis()
            deviceDao.updateDeviceStatus(deviceId, true, currentTime)
        } catch (e: Exception) {
            Timber.e(e, "Failed to update heartbeat")
        }
    }

    /**
     * Check for offline devices (missed heartbeats)
     */
    suspend fun checkOfflineDevices(userId: Long) {
        try {
            val devices = deviceDao.getDevicesByUser(userId)

            devices.collect { deviceList ->
                val currentTime = System.currentTimeMillis()
                val offlineThreshold = Constants.DEVICE_OFFLINE_THRESHOLD_SECONDS * 1000L

                deviceList.forEach { device ->
                    val lastHeartbeat = device.lastHeartbeat ?: 0
                    if (currentTime - lastHeartbeat > offlineThreshold && device.isOnline) {
                        deviceDao.updateDeviceStatus(device.id, false, currentTime)
                        Timber.w("Device went offline: ${device.deviceName}")
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to check offline devices")
        }
    }
}

/**
 * Discovered device model
 */
data class DiscoveredDevice(
    val name: String,
    val ipAddress: String,
    val macAddress: String,
    val deviceType: String = "UNKNOWN"
)