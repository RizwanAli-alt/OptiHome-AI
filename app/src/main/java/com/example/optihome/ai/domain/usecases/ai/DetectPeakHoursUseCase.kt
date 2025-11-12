package com.example.optihome.ai.domain.usecases.ai

import com.example.optihome.ai.data.local.dao.AIPredictionDao
import com.example.optihome.ai.data.local.entities.AIPrediction
import com.example.optihome.ai.models.NetworkResult
import com.example.optihome.ai.ml.TFLiteManager
import com.example.optihome.ai.ml.preprocessing.DataPreprocessor
import com.example.optihome.ai.utils.Constants
import timber.log.Timber
import javax.inject.Inject

class DetectPeakHoursUseCase @Inject constructor(
    private val aiPredictionDao: AIPredictionDao,
    private val tfLiteManager: TFLiteManager,
    private val dataPreprocessor: DataPreprocessor
) {

    suspend operator fun invoke(userId: Long): NetworkResult<List<AIPrediction>> {
        return try {
            // Get today's predictions
            val startOfDay = getStartOfDay(System.currentTimeMillis())
            val endOfDay = startOfDay + (24 * 60 * 60 * 1000L)

            val predictions = aiPredictionDao.getPredictions(userId, startOfDay, endOfDay)

            if (predictions.isEmpty()) {
                return NetworkResult.Error("No predictions available. Run energy prediction first.")
            }

            // Detect peak hours for each prediction
            val updatedPredictions = predictions.map { prediction ->
                val hour = dataPreprocessor.getHourFromTimestamp(prediction.predictionTimestamp) % 24
                val dayOfWeek = dataPreprocessor.getDayOfWeekFromTimestamp(prediction.predictionTimestamp)

                val peakProbability = tfLiteManager.detectPeakHour(
                    hour = hour,
                    dayOfWeek = dayOfWeek,
                    predictedConsumption = prediction.predictedConsumption,
                    temperature = 25f // Default, should be retrieved from sensors
                )

                prediction.copy(
                    isPeakHour = peakProbability > Constants.PEAK_PROBABILITY_THRESHOLD,
                    peakProbability = peakProbability
                )
            }

            // Save updated predictions
            aiPredictionDao.insertPredictions(updatedPredictions)

            NetworkResult.Success(updatedPredictions.filter { it.isPeakHour })

        } catch (e: Exception) {
            Timber.e(e, "Peak hour detection failed")
            NetworkResult.Error("Peak detection failed: ${e.message}")
        }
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