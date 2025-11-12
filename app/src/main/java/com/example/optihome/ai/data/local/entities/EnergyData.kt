package com.example.optihome.ai.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ForeignKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "energy_data",
    indices = [
        Index(value = ["device_id", "timestamp"]),
        Index(value = ["timestamp"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Device::class,
            parentColumns = ["id"],
            childColumns = ["device_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class EnergyData(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "device_id")
    val deviceId: Long,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long,

    @ColumnInfo(name = "voltage")
    val voltage: Float, // Volts

    @ColumnInfo(name = "current")
    val current: Float, // Amperes

    @ColumnInfo(name = "power")
    val power: Float, // Watts

    @ColumnInfo(name = "temperature")
    val temperature: Float? = null, // Celsius (from DHT22)

    @ColumnInfo(name = "humidity")
    val humidity: Float? = null, // Percentage (from DHT22)

    @ColumnInfo(name = "motion_detected")
    val motionDetected: Boolean? = null, // From PIR sensor

    @ColumnInfo(name = "is_aggregated")
    val isAggregated: Boolean = false, // True for hourly/daily aggregates

    @ColumnInfo(name = "aggregation_type")
    val aggregationType: String? = null // HOURLY, DAILY, MONTHLY
)
