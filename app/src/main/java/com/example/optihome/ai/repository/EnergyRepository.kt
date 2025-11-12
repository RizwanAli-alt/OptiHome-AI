package com.example.optihome.ai.repository

import com.example.optihome.ai.data.local.dao.DeviceDao
import com.example.optihome.ai.data.local.dao.EnergyDataDao
import com.example.optihome.ai.data.local.dao.NotificationDao
import com.example.optihome.ai.data.local.entities.EnergyData
import com.example.optihome.ai.data.local.entities.Notification
import com.example.optihome.ai.models.NetworkResult
import com.example.optihome.ai.utils.Constants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class EnergyRepository @Inject constructor(
    private val energyDataDao: EnergyDataDao,
    private val deviceDao: DeviceDao,
    private val notificationDao: NotificationDao
) {

    /**
     * Get real-time energy data - SRS EM-FR-01
     */
    fun getRealTimeData(deviceId: Long): Flow<EnergyData?> {
        return energyDataDao.getEnergyDataForDevice(
            deviceId = deviceId,
            startTime = System.currentTimeMillis() - 60000, // Last minute
            endTime = System.currentTimeMillis()
        ).map { it.firstOrNull() }
    }

    /**
     * Insert energy data reading
     */
    suspend fun insertEnergyData(
        deviceId: Long,
        voltage: Float,
        current: Float,
        power: Float,
        temperature: Float? = null,
        humidity: Float? = null,
        motion: Boolean = false,
        timestamp: Long = System.currentTimeMillis()
    ): NetworkResult<Long> {
        return try {
            val energyData = EnergyData(
                deviceId = deviceId,
                timestamp = timestamp,
                voltage = voltage,
                current = current,
                power = power,
                temperature = temperature,
                humidity = humidity,
                motionDetected = motion
            )

            // Validate data
            if (!isValidReading(energyData)) {
                Timber.w("Invalid energy reading: $energyData")
                return NetworkResult.Error("Invalid sensor reading")
            }

            val id = energyDataDao.insertEnergyData(energyData)

            // Check for anomaly
            checkAndNotifyAnomaly(energyData)

            NetworkResult.Success(id)
        } catch (e: Exception) {
            Timber.e(e, "Failed to insert energy data")
            NetworkResult.Error("Failed to insert data: ${e.message}")
        }
    }

    /**
     * Validate sensor reading - SRS Section 6.3
     */
    private fun isValidReading(data: EnergyData): Boolean {
        return data.current <= Constants.CURRENT_MAX_THRESHOLD_AMPS &&
                data.voltage >= Constants.VOLTAGE_MIN_THRESHOLD_VOLTS &&
                data.voltage <= Constants.VOLTAGE_MAX_THRESHOLD_VOLTS &&
                data.power >= 0
    }

    /**
     * Get historical energy data
     */
    suspend fun getHistoricalData(
        deviceId: Long,
        startTime: Long,
        endTime: Long
    ): List<EnergyData> {
        return try {
            energyDataDao.getEnergyDataForDevices(
                deviceIds = listOf(deviceId),
                startTime = startTime,
                endTime = endTime
            )
        } catch (e: Exception) {
            Timber.e(e, "Failed to get historical data")
            emptyList()
        }
    }

    /**
     * Get aggregated data for multiple devices
     */
    suspend fun getAggregatedData(
        deviceIds: List<Long>,
        startTime: Long,
        endTime: Long
    ): List<EnergyData> {
        return try {
            energyDataDao.getEnergyDataForDevices(deviceIds, startTime, endTime)
        } catch (e: Exception) {
            Timber.e(e, "Failed to get aggregated data")
            emptyList()
        }
    }

    /**
     * Calculate total energy consumption in kWh
     */
    suspend fun getTotalEnergyConsumption(
        deviceId: Long,
        startTime: Long,
        endTime: Long
    ): Float {
        return try {
            energyDataDao.getTotalEnergy(deviceId, startTime, endTime) ?: 0f
        } catch (e: Exception) {
            Timber.e(e, "Failed to calculate energy consumption")
            0f
        }
    }

    /**
     * Get average power consumption
     */
    suspend fun getAveragePower(
        deviceId: Long,
        startTime: Long,
        endTime: Long
    ): Float {
        return try {
            energyDataDao.getAveragePower(deviceId, startTime, endTime) ?: 0f
        } catch (e: Exception) {
            Timber.e(e, "Failed to calculate average power")
            0f
        }
    }

    /**
     * Detect anomaly - SRS EM-FR-02
     */
    suspend fun detectAnomaly(deviceId: Long): Boolean {
        return try {
            // Get current power
            val latest = energyDataDao.getLatestEnergyData(deviceId) ?: return false

            // Calculate 7-day baseline
            val sevenDaysAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
            val avgPower = getAveragePower(deviceId, sevenDaysAgo, System.currentTimeMillis())

            if (avgPower == 0f) return false

            // Check deviation
            val deviation = abs(latest.power - avgPower) / avgPower * 100

            deviation > Constants.ANOMALY_DEVIATION_THRESHOLD_PERCENT

        } catch (e: Exception) {
            Timber.e(e, "Anomaly detection failed")
            false
        }
    }

    /**
     * Check and notify if anomaly detected
     */
    private suspend fun checkAndNotifyAnomaly(energyData: EnergyData) {
        try {
            if (detectAnomaly(energyData.deviceId)) {
                val device = deviceDao.getDeviceById(energyData.deviceId) ?: return

                // Create notification
                val notification = Notification(
                    userId = device.userId,
                    title = "Energy Anomaly Detected",
                    message = "${device.deviceName} is consuming ${energyData.power}W, which is unusually high.",
                    priority = Constants.NOTIFICATION_PRIORITY_HIGH,
                    category = "ANOMALY",
                    isActionable = true,
                    actionJson = """{"actions": ["VIEW_DETAILS", "TURN_OFF"]}""",
                    relatedDeviceId = energyData.deviceId
                )

                notificationDao.insertNotification(notification)
                Timber.w("Anomaly notification sent for device: ${device.deviceName}")
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to check anomaly")
        }
    }

    /**
     * Export energy data - SRS Table 8
     */
    suspend fun exportData(
        userId: Long,
        startTime: Long,
        endTime: Long,
        format: String
    ): NetworkResult<String> {
        return try {
            // Get all user devices
            val devices = deviceDao.getDevicesByUser(userId)
            val deviceIds = mutableListOf<Long>()

            devices.collect { deviceIds.addAll(it.map { device -> device.id }) }

            // Get all energy data
            val data = getAggregatedData(deviceIds, startTime, endTime)

            val exportedData = when (format) {
                Constants.EXPORT_FORMAT_CSV -> exportToCsv(data)
                Constants.EXPORT_FORMAT_JSON -> exportToJson(data)
                else -> return NetworkResult.Error("Unsupported format")
            }

            NetworkResult.Success(exportedData)

        } catch (e: Exception) {
            Timber.e(e, "Data export failed")
            NetworkResult.Error("Export failed: ${e.message}")
        }
    }

    private fun exportToCsv(data: List<EnergyData>): String {
        val header = "timestamp,device_id,voltage,current,power,temperature,humidity\n"
        val rows = data.joinToString("\n") {
            "${it.timestamp},${it.deviceId},${it.voltage},${it.current},${it.power},${it.temperature},${it.humidity}"
        }
        return header + rows
    }

    private fun exportToJson(data: List<EnergyData>): String {
        return kotlinx.serialization.json.Json.encodeToString(
            kotlinx.serialization.builtins.ListSerializer(
                kotlinx.serialization.serializer()
            ),
            data
        )
    }

    /**
     * Cleanup old raw data - SRS Section 4.9
     */
    suspend fun cleanupOldData() {
        try {
            val cutoffTime = System.currentTimeMillis() -
                    (Constants.RAW_DATA_RETENTION_DAYS * 24 * 60 * 60 * 1000L)

            energyDataDao.deleteOldRawData(cutoffTime)
            Timber.d("Old energy data cleaned up")
        } catch (e: Exception) {
            Timber.e(e, "Failed to cleanup old data")
        }
    }
}