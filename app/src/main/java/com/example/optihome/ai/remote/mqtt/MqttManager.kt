package com.example.optihome.ai.remote.mqtt

import android.content.Context
import com.example.optihome.ai.utils.Constants
import org.eclipse.paho.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.*
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * MQTT Manager - Handles MQTT communication with ESP32 hub and ESP8266 nodes
 * SRS: IOT-FR-02
 */
@Singleton
class MqttManager @Inject constructor(
    private val context: Context,
    private val messageHandler: MqttMessageHandler
) {
    private var mqttClient: MqttAndroidClient? = null
    private var isConnected = false
    private val subscribedTopics = mutableSetOf<String>()

    /**
     * Connect to MQTT broker (ESP32 hub)
     */
    fun connect(brokerUrl: String = "tcp://192.168.1.100:1883", clientId: String = "android_client"): Boolean {
        return try {
            if (isConnected) {
                Timber.d("Already connected to MQTT broker")
                return true
            }

            mqttClient = MqttAndroidClient(context, brokerUrl, clientId).apply {
                setCallback(object : MqttCallbackExtended {
                    override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                        Timber.d("MQTT Connected: $serverURI (reconnect: $reconnect)")
                        this@MqttManager.isConnected = true
                        onConnectionEstablished()
                    }

                    override fun connectionLost(cause: Throwable?) {
                        Timber.w(cause, "MQTT Connection lost")
                        this@MqttManager.isConnected = false
                        onConnectionLost()
                    }

                    override fun messageArrived(topic: String?, message: MqttMessage?) {
                        topic?.let { t ->
                            message?.let { m ->
                                messageHandler.handleMessage(t, m)
                            }
                        }
                    }

                    override fun deliveryComplete(token: IMqttDeliveryToken?) {
                        Timber.d("Message delivery complete")
                    }
                })
            }

            val options = MqttConnectOptions().apply {
                setAutomaticReconnect(true)
                setCleanSession(false)
                connectionTimeout = Constants.MQTT_CONNECTION_TIMEOUT_SECONDS
                keepAliveInterval = Constants.MQTT_KEEPALIVE_SECONDS
                userName = null // No auth for local network
                password = null
            }

            mqttClient?.connect(options, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Timber.d("MQTT Connect success")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Timber.e(exception, "MQTT Connect failed")
                    this@MqttManager.isConnected = false
                }
            })

            true
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize MQTT client")
            false
        }
    }

    /**
     * Disconnect from MQTT broker
     */
    fun disconnect() {
        try {
            mqttClient?.disconnect(null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Timber.d("MQTT Disconnected successfully")
                    this@MqttManager.isConnected = false
                    subscribedTopics.clear()
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Timber.e(exception, "MQTT Disconnect failed")
                }
            })
        } catch (e: Exception) {
            Timber.e(e, "Error disconnecting MQTT")
        }
    }

    /**
     * Publish message to topic
     */
    fun publish(topic: String, payload: String, qos: Int = Constants.MQTT_QOS_LEVEL): Boolean {
        return try {
            if (!isConnected) {
                Timber.w("Cannot publish: MQTT not connected")
                return false
            }

            val message = MqttMessage(payload.toByteArray()).apply {
                setQos(qos)
                setRetained(false)
            }

            mqttClient?.publish(topic, message, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Timber.d("Published to $topic: $payload")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Timber.e(exception, "Failed to publish to $topic")
                }
            })

            true
        } catch (e: Exception) {
            Timber.e(e, "Error publishing message")
            false
        }
    }

    /**
     * Subscribe to topic
     */
    fun subscribe(topic: String, qos: Int = Constants.MQTT_QOS_LEVEL): Boolean {
        return try {
            if (!isConnected) {
                Timber.w("Cannot subscribe: MQTT not connected")
                return false
            }

            if (subscribedTopics.contains(topic)) {
                Timber.d("Already subscribed to $topic")
                return true
            }

            mqttClient?.subscribe(topic, qos, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    subscribedTopics.add(topic)
                    Timber.d("Subscribed to $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Timber.e(exception, "Failed to subscribe to $topic")
                }
            })

            true
        } catch (e: Exception) {
            Timber.e(e, "Error subscribing to topic")
            false
        }
    }

    /**
     * Unsubscribe from topic
     */
    fun unsubscribe(topic: String): Boolean {
        return try {
            if (!isConnected) {
                Timber.w("Cannot unsubscribe: MQTT not connected")
                return false
            }

            mqttClient?.unsubscribe(topic, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    subscribedTopics.remove(topic)
                    Timber.d("Unsubscribed from $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Timber.e(exception, "Failed to unsubscribe from $topic")
                }
            })

            true
        } catch (e: Exception) {
            Timber.e(e, "Error unsubscribing from topic")
            false
        }
    }

    /**
     * Check connection status
     */
    fun isConnected(): Boolean = isConnected

    /**
     * Get subscribed topics
     */
    fun getSubscribedTopics(): Set<String> = subscribedTopics.toSet()

    /**
     * Called when connection is established
     */
    private fun onConnectionEstablished() {
        // Subscribe to system topics
        subscribe("home/status/#") // Device status updates
        subscribe("home/sensor/#") // Sensor data
        subscribe("home/heartbeat/#") // Device heartbeats
        Timber.d("MQTT connection established, subscribed to system topics")
    }

    /**
     * Called when connection is lost
     */
    private fun onConnectionLost() {
        subscribedTopics.clear()
        Timber.w("MQTT connection lost, cleared subscriptions")
    }
}