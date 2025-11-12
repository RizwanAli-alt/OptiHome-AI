package com.example.optihome.ai.models


data class DeviceState(
    val deviceId: Long,
    val deviceName: String,
    val room: String,
    val isOnline: Boolean,
    val currentState: String,
    val pwmValue: Int?,
    val powerConsumption: Float,
    val lastUpdate: Long
)