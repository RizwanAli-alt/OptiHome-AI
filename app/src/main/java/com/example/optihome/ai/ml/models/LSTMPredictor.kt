package com.example.optihome.ai.ml.models

import com.example.optihome.ai.ml.TFLiteManager
import com.example.optihome.ai.models.PredictionResult
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * LSTM-based Energy Consumption Predictor
 * SRS: AI-FR-01
 */
@Singleton
class LSTMPredictor @Inject constructor(
    private val tfLiteManager: TFLiteManager
) {

    init {
        tfLiteManager.initializeLSTMModel()
    }

    /**
     * Predict 24-hour energy consumption
     */
    suspend fun predictEnergyConsumption(
        historicalData: List<Float>,
        temperatureData: List<Float>,
        motionData: List<Float>,
        hourOfDay: Int
    ): PredictionResult {
        return try {
            // Prepare input features (168 hours = 7 days)
            val inputFeatures = prepareInputFeatures(
                historicalData, temperatureData, motionData, hourOfDay
            )

            // Run prediction
            val predictions = tfLiteManager.predictEnergyConsumption(inputFeatures)

            if (predictions != null) {
                PredictionResult.Success(
                    predictions = predictions.toList(),
                    confidence = calculateConfidence(predictions),
                    timestamp = System.currentTimeMillis()
                )
            } else {
                PredictionResult.Error("Prediction failed")
            }

        } catch (e: Exception) {
            Timber.e(e, "LSTM prediction error")
            PredictionResult.Error("Prediction failed: ${e.message}")
        }
    }

    /**
     * Prepare input features for LSTM model
     * Features: power, temperature, motion, hour_of_day
     */
    private fun prepareInputFeatures(
        powerData: List<Float>,
        tempData: List<Float>,
        motionData: List<Float>,
        hourOfDay: Int
    ): FloatArray {
        val features = mutableListOf<Float>()

        // Ensure we have 168 data points (7 days * 24 hours)
        val dataSize = minOf(powerData.size, tempData.size, motionData.size, 168)

        for (i in 0 until dataSize) {
            features.add(powerData.getOrElse(i) { 0f }) // Power consumption
            features.add(tempData.getOrElse(i) { 25f }) // Temperature (default 25°C)
            features.add(motionData.getOrElse(i) { 0f }) // Motion detection
            features.add((hourOfDay + i) % 24 / 24f) // Normalized hour of day
        }

        // Pad with zeros if less than 168 samples
        while (features.size < 168 * 4) {
            features.add(0f)
        }

        return features.take(168 * 4).toFloatArray()
    }

    /**
     * Calculate prediction confidence based on variance
     */
    private fun calculateConfidence(predictions: FloatArray): Float {
        if (predictions.isEmpty()) return 0f

        val mean = predictions.average().toFloat()
        val variance = predictions.map { (it - mean) * (it - mean) }.sum() / predictions.size
        val stdDev = kotlin.math.sqrt(variance.toDouble()).toFloat()

        // Confidence decreases with higher variance
        return (1f - (stdDev / mean).coerceIn(0f, 1f)) * 100f
    }

    /**
     * Get peak consumption hours from predictions
     */
    fun getPeakHours(predictions: List<Float>): List<Int> {
        val threshold = predictions.average() * 1.2 // 20% above average
        return predictions.mapIndexedNotNull { index, value ->
            if (value > threshold) index else null
        }
    }
}