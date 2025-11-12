package com.example.optihome.ai.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ColumnInfo

@Entity(
    tableName = "system_health_metrics",
    indices = [Index(value = ["timestamp"])]
)
data class SystemHealthMetrics(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "total_devices")
    val totalDevices: Int,

    @ColumnInfo(name = "online_devices")
    val onlineDevices: Int,

    @ColumnInfo(name = "total_energy_consumption")
    val totalEnergyConsumption: Float, // Watts

    @ColumnInfo(name = "mqtt_messages_per_second")
    val mqttMessagesPerSecond: Int,

    @ColumnInfo(name = "database_size_mb")
    val databaseSizeMb: Float,

    @ColumnInfo(name = "ai_model_accuracy")
    val aiModelAccuracy: Float? = null,

    @ColumnInfo(name = "active_automation_rules")
    val activeAutomationRules: Int,

    @ColumnInfo(name = "error_count")
    val errorCount: Int = 0,

    @ColumnInfo(name = "warning_count")
    val warningCount: Int = 0
)
