package com.example.optihome.ai.domain.usecases.ai

import com.example.optihome.ai.data.local.dao.AIPredictionDao
import com.example.optihome.ai.data.local.entities.AIPrediction
import com.example.optihome.ai.models.NetworkResult
import timber.log.Timber
import javax.inject.Inject

/**
 * Generate Recommendations Use Case
 */
class GenerateRecommendationsUseCase @Inject constructor(
    private val aiPredictionDao: AIPredictionDao
) {

    suspend operator fun invoke(userId: Long): NetworkResult<List<String>> {
        return try {
            val startOfDay = getStartOfDay(System.currentTimeMillis())
            val endOfDay = startOfDay + (24 * 60 * 60 * 1000L)

            val predictions = aiPredictionDao.getPredictions(userId, startOfDay, endOfDay)
            val peakHours = predictions.filter { it.isPeakHour }

            val recommendations = mutableListOf<String>()

            if (peakHours.isNotEmpty()) {
                recommendations.add("⚡ Peak hours detected: ${formatPeakHours(peakHours)}. Consider shifting high-power tasks to off-peak hours.")
            }

            // Calculate potential savings
            val peakConsumption = peakHours.sumOf { it.predictedConsumption.toDouble() }
            val offPeakConsumption = predictions.filter { !it.isPeakHour }.sumOf { it.predictedConsumption.toDouble() }

            if (peakConsumption > offPeakConsumption * 0.3) {
                recommendations.add("💰 You could save up to 15% on energy costs by shifting ${(peakConsumption / 1000).toInt()}kWh from peak to off-peak hours.")
            }

            // Check for idle devices (low but constant consumption)
            val avgConsumption = predictions.map { it.predictedConsumption }.average()
            if (avgConsumption < 50 && avgConsumption > 5) {
                recommendations.add("🔌 Phantom load detected. Turn off idle devices to save energy.")
            }

            NetworkResult.Success(recommendations)

        } catch (e: Exception) {
            Timber.e(e, "Recommendation generation failed")
            NetworkResult.Error("Failed to generate recommendations: ${e.message}")
        }
    }

    private fun formatPeakHours(peakHours: List<AIPrediction>): String {
        return peakHours.map {
            val hour = (it.predictionTimestamp / (60 * 60 * 1000)) % 24
            "${hour}:00"
        }.take(3).joinToString(", ")
    }

    private fun getStartOfDay(timestamp: Long): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}