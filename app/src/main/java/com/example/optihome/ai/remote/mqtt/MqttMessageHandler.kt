package com.example.optihome.ai.remote.mqtt

import com.example.optihome.ai.repository.DeviceRepository
import com.example.optihome.ai.repository.EnergyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.eclipse.paho.client.mqttv3.MqttMessage
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * MQTT Message Handler - Processes incoming MQTT messages
 * SRS: EM-FR-01, IOT-FR-02
 */
@Singleton
class MqttMessageHandler @Inject constructor(
    private val deviceRepository: DeviceRepository?,
    private val energyRepository: EnergyRepository
) {

    private val scope = CoroutineScope(Dispatchers.IO)

    /**
     * Handle incoming MQTT message
     */
    fun handleMessage(topic: String, message: MqttMessage) {
        scope.launch {
            try {
                val payload = String(message.payload)
                Timber.d("Received MQTT message - Topic: $topic, Payload: $payload")

                when {
                    topic.startsWith("home/sensor/") -> handleSensorData(topic, payload)
                    topic.startsWith("home/status/") -> handleDeviceStatus(topic, payload)
                    topic.startsWith("home/heartbeat/") -> handleHeartbeat(topic, payload)
                    topic.startsWith("home/control/") -> handleControlAck(topic, payload)
                    else -> Timber.w("Unknown topic: $topic")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error processing MQTT message")
            }
        }
    }

    /**
     * Handle sensor data messages
     * Topic format: home/sensor/{room}/{device}
     */
    private suspend fun handleSensorData(topic: String, payload: String) {
        try {
            val topicParts = topic.split("/")
            if (topicParts.size < 4) return

            val room = topicParts[2]
            val deviceId = topicParts[3]

            // Parse JSON payload
            val jsonElement = Json.parseToJsonElement(payload)
            val data = jsonElement.jsonObject

            val voltage = data["voltage"]?.jsonPrimitive?.content?.toFloatOrNull() ?: 0f
            val current = data["current"]?.jsonPrimitive?.content?.toFloatOrNull() ?: 0f
            val power = data["power"]?.jsonPrimitive?.content?.toFloatOrNull() ?: 0f
            val temperature = data["temperature"]?.jsonPrimitive?.content?.toFloatOrNull()
            val humidity = data["humidity"]?.jsonPrimitive?.content?.toFloatOrNull()
            val motion = data["motion"]?.jsonPrimitive?.content?.toString()?.toBoolean() ?: false
            val timestamp = data["timestamp"]?.jsonPrimitive?.content?.toLongOrNull()
                ?: System.currentTimeMillis()

            // Find device by room and deviceId
            val device = deviceRepository?.getDeviceById(deviceId.toLongOrNull() ?: 0)
            if (device == null) {
                Timber.w("Device not found for sensor data: $deviceId")
                return
            }

            // Store energy data
            energyRepository.insertEnergyData(
                deviceId = device.id,
                voltage = voltage,
                current = current,
                power = power,
                temperature = temperature,
                humidity = humidity,
                motion = motion,
                timestamp = timestamp
            )

            Timber.d("Sensor data stored for device: ${device.deviceName}")

        } catch (e: Exception) {
            Timber.e(e, "Error processing sensor data")
        }
    }

    /**
     * Handle device status messages
     * Topic format: home/status/{room}/{device}
     */
    private suspend fun handleDeviceStatus(topic: String, payload: String) {
        try {
            val topicParts = topic.split("/")
            if (topicParts.size < 4) return

            val room = topicParts[2]
            val deviceId = topicParts[3]

            val jsonElement = Json.parseToJsonElement(payload)
            val data = jsonElement.jsonObject

            val status = data["status"]?.jsonPrimitive?.content
            val pwmValue = data["pwm"]?.jsonPrimitive?.content?.toIntOrNull()
            val timestamp = data["timestamp"]?.jsonPrimitive?.content?.toLongOrNull()
                ?: System.currentTimeMillis()

            val device = deviceRepository?.getDeviceById(deviceId.toLongOrNull() ?: 0)
            if (device == null) {
                Timber.w("Device not found for status update: $deviceId")
                return
            }

            // Update device status
            when (status) {
                "ONLINE" -> deviceRepository?.updateDeviceHeartbeat(device.id)
                "OFFLINE" -> {
                    // Device reported offline
                    Timber.w("Device reported offline: ${device.deviceName}")
                }
            }

            // Update PWM if provided
            pwmValue?.let {
                deviceRepository?.sendPwmCommand(device.id, it)
            }

            Timber.d("Device status updated: ${device.deviceName} - $status")

        } catch (e: Exception) {
            Timber.e(e, "Error processing device status")
        }
    }

    /**
     * Handle heartbeat messages
     * Topic format: home/heartbeat/{room}/{device}
     */
    private suspend fun handleHeartbeat(topic: String, payload: String) {
        try {
            val topicParts = topic.split("/")
            if (topicParts.size < 4) return

            val deviceId = topicParts[3].toLongOrNull() ?: return

            // Update device heartbeat
            deviceRepository?.updateDeviceHeartbeat(deviceId)

            Timber.v("Heartbeat received from device: $deviceId")

        } catch (e: Exception) {
            Timber.e(e, "Error processing heartbeat")
        }
    }

    /**
     * Handle control command acknowledgments
     * Topic format: home/control/{room}/{device}
     */
    private suspend fun handleControlAck(topic: String, payload: String) {
        try {
            val topicParts = topic.split("/")
            if (topicParts.size < 4) return

            val deviceId = topicParts[3].toLongOrNull() ?: return

            val jsonElement = Json.parseToJsonElement(payload)
            val data = jsonElement.jsonObject

            val ack = data["ack"]?.jsonPrimitive?.content?.toBoolean() ?: false
            val error = data["error"]?.jsonPrimitive?.content

            if (ack) {
                Timber.d("Control command acknowledged by device: $deviceId")
            } else {
                Timber.w("Control command failed for device $deviceId: $error")
            }

        } catch (e: Exception) {
            Timber.e(e, "Error processing control acknowledgment")
        }
    }
}