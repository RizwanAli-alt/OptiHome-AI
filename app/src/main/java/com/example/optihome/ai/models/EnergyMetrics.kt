package com.example.optihome.ai.models

data class EnergyMetrics(
    val totalPower: Float, // Watts
    val totalCurrent: Float, // Amps
    val averageVoltage: Float, // Volts
    val dailyConsumption: Float, // kWh
    val monthlyCost: Float, // Currency
    val peakHour: Int?,
    val recommendedSavings: Float
)