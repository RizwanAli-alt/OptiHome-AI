package com.example.optihome.ai.models

sealed class PredictionResult {
    data class Success(
        val predictions: List<Float>,
        val confidence: Float,
        val timestamp: Long
    ) : PredictionResult()

    data class Error(val message: String) : PredictionResult()
}