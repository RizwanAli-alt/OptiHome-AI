package com.example.optihome.ai.ml.models

import com.example.optihome.ai.ml.TFLiteManager
import timber.log.Timber
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Peak Hour Detection Model
 * SRS: AI-FR-02
 */
@Singleton
class PeakHourDetector @Inject constructor(
    private val tfLiteManager: TFLiteManager
) {

    init {
        tfLiteManager.initializePeakHourModel()
    }

    /**
     * Detect if current time is a peak hour
     */
    fun isPeakHour(
        currentHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        dayOfWeek: Int = Calendar.getInstance().get(Calendar.DAY_OF_WEEK),
        predictedConsumption: Float,
        temperature: Float
    ): PeakHourResult {
        return try {
            val probability = tfLiteManager.detectPeakHour(
                hour = currentHour,
                dayOfWeek = dayOfWeek,
                predictedConsumption = predictedConsumption,
                temperature = temperature
            )

            val isPeak = probability > 0.7f // Threshold from SRS

            PeakHourResult.Success(
                isPeakHour = isPeak,
                probability = probability,
                recommendedAction = if (isPeak) "Consider shifting load to off-peak hours" else null
            )

        } catch (e: Exception) {
            Timber.e(e, "Peak hour detection failed")
            PeakHourResult.Error("Detection failed: ${e.message}")
        }
    }

    /**
     * Get peak hours for the next 24 hours
     */
    fun getPeakHoursForDay(
        predictions: List<Float>,
        temperatures: List<Float>
    ): List<PeakHourInfo> {
        val calendar = Calendar.getInstance()
        val peakHours = mutableListOf<PeakHourInfo>()

        for (hour in 0..23) {
            calendar.set(Calendar.HOUR_OF_DAY, hour)
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

            val predictedConsumption = predictions.getOrElse(hour) { 0f }
            val temperature = temperatures.getOrElse(hour) { 25f }

            val result = isPeakHour(hour, dayOfWeek, predictedConsumption, temperature)

            if (result is PeakHourResult.Success && result.isPeakHour) {
                peakHours.add(
                    PeakHourInfo(
                        hour = hour,
                        probability = result.probability,
                        expectedConsumption = predictedConsumption
                    )
                )
            }
        }

        return peakHours
    }

    /**
     * Get optimal load shifting recommendations
     */
    fun getLoadShiftingRecommendations(peakHours: List<PeakHourInfo>): List<String> {
        val recommendations = mutableListOf<String>()

        if (peakHours.isNotEmpty()) {
            recommendations.add("Peak hours detected: ${peakHours.joinToString { "${it.hour}:00" }}")

            // Suggest off-peak hours (typically 11 PM - 6 AM)
            val offPeakHours = (23 downTo 0).filter { hour ->
                peakHours.none { it.hour == hour }
            }.take(4) // Suggest 4 off-peak hours

            if (offPeakHours.isNotEmpty()) {
                recommendations.add("Consider running appliances during: ${offPeakHours.joinToString { "${it}:00" }}")
            }
        }

        return recommendations
    }
}

/**
 * Peak hour detection result
 */
sealed class PeakHourResult {
    data class Success(
        val isPeakHour: Boolean,
        val probability: Float,
        val recommendedAction: String? = null
    ) : PeakHourResult()

    data class Error(val message: String) : PeakHourResult()
}

/**
 * Peak hour information
 */
data class PeakHourInfo(
    val hour: Int,
    val probability: Float,
    val expectedConsumption: Float
)