package com.example.optihome.ai.data.local.entities

data class HourlyAggregate(
    val hour: String,
    val avg_power: Float?,
    val avg_voltage: Float?,
    val avg_current: Float?
)