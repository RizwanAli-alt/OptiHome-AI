package com.example.optihome.ai.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ForeignKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "devices",
    indices = [
        Index(value = ["mac_address"], unique = true),
        Index(value = ["user_id"]),
        Index(value = ["room"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Device(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "user_id")
    val userId: Long,

    @ColumnInfo(name = "device_id")
    val deviceId: String, // Unique identifier (e.g., ESP8266_001)

    @ColumnInfo(name = "device_name")
    val deviceName: String, // User-friendly name

    @ColumnInfo(name = "device_type")
    val deviceType: String, // LED, FAN, SENSOR, etc.

    @ColumnInfo(name = "room")
    val room: String,

    @ColumnInfo(name = "mac_address")
    val macAddress: String,

    @ColumnInfo(name = "ip_address")
    val ipAddress: String,

    @ColumnInfo(name = "is_online")
    val isOnline: Boolean = false,

    @ColumnInfo(name = "is_controllable")
    val isControllable: Boolean = true,

    @ColumnInfo(name = "current_state")
    val currentState: String = "OFF",

    @ColumnInfo(name = "supports_pwm")
    val supportsPwm: Boolean = false,

    @ColumnInfo(name = "pwm_value")
    val pwmValue: Int = 0, // 0-100

    @ColumnInfo(name = "last_heartbeat")
    val lastHeartbeat: Long? = null,

    @ColumnInfo(name = "wifi_signal_strength")
    val wifiSignalStrength: Int = 0, // dBm

    @ColumnInfo(name = "firmware_version")
    val firmwareVersion: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)