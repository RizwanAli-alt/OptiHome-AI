package com.example.optihome.ai.ml.preprocessing

import com.example.optihome.ai.data.local.entities.EnergyData
import com.example.optihome.ai.utils.Constants
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataPreprocessor @Inject constructor() {

    fun prepareForLSTM(historicalData: List<EnergyData>): FloatArray? {
        return try {
            if (historicalData.size < Constants.LSTM_INPUT_WINDOW_HOURS) {
                Timber.w("Insufficient data for LSTM. Need ${Constants.LSTM_INPUT_WINDOW_HOURS}, got ${historicalData.size}")
                return null
            }

            val features = 5 // power, temperature, humidity, motion, hour
            val inputData = FloatArray(Constants.LSTM_INPUT_WINDOW_HOURS * features)

            historicalData.takeLast(Constants.LSTM_INPUT_WINDOW_HOURS).forEachIndexed { index, data ->
                val baseIndex = index * features

                // Normalize features
                inputData[baseIndex] = normalizeValue(data.power, 0f, 1000f) // Assume max 1000W
                inputData[baseIndex + 1] = normalizeValue(data.temperature ?: 25f, 0f, 50f)
                inputData[baseIndex + 2] = normalizeValue(data.humidity ?: 50f, 0f, 100f)
                inputData[baseIndex + 3] = if (data.motionDetected == true) 1f else 0f

                // Hour of day (0-23)
                val hour = getHourFromTimestamp(data.timestamp)
                inputData[baseIndex + 4] = normalizeValue(hour.toFloat(), 0f, 24f)
            }

            inputData

        } catch (e: Exception) {
            Timber.e(e, "Failed to prepare data for LSTM")
            null
        }
    }

    fun prepareForAnomalyDetection(recentData: List<EnergyData>): FloatArray? {
        return try {
            if (recentData.isEmpty()) return null

            // Use last 24 data points (2 hours at 5-second intervals)
            val dataPoints = recentData.takeLast(24)
            val features = FloatArray(dataPoints.size)

            dataPoints.forEachIndexed { index, data ->
                features[index] = normalizeValue(data.power, 0f, 1000f)
            }

            features

        } catch (e: Exception) {
            Timber.e(e, "Failed to prepare data for anomaly detection")
            null
        }
    }

    private fun normalizeValue(value: Float, min: Float, max: Float): Float {
        return (value - min) / (max - min).coerceAtLeast(0.001f)
    }


    fun denormalizeValue(normalizedValue: Float, min: Float, max: Float): Float {
        return normalizedValue * (max - min) + min
    }


    fun getHourFromTimestamp(timestamp: Long): Int {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return calendar.get(java.util.Calendar.HOUR_OF_DAY)
    }


    fun getDayOfWeekFromTimestamp(timestamp: Long): Int {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return calendar.get(java.util.Calendar.DAY_OF_WEEK)
    }


    fun calculateMovingAverage(data: List<Float>, windowSize: Int): List<Float> {
        if (data.size < windowSize) return data

        return data.windowed(windowSize, 1) { window ->
            window.average().toFloat()
        }
    }


    fun calculateStdDev(data: List<Float>): Float {
        if (data.isEmpty()) return 0f

        val mean = data.average().toFloat()
        val variance = data.sumOf { (it - mean) * (it - mean).toDouble() } / data.size
        return kotlin.math.sqrt(variance).toFloat()
    }
}