package com.example.optihome.ai.domain.usecases.ai

import com.example.optihome.ai.data.local.dao.EnergyDataDao
import com.example.optihome.ai.data.local.dao.AIPredictionDao
import com.example.optihome.ai.data.local.entities.AIPrediction
import com.example.optihome.ai.models.NetworkResult
import com.example.optihome.ai.ml.TFLiteManager
import com.example.optihome.ai.ml.preprocessing.DataPreprocessor
import com.example.optihome.ai.utils.Constants
import timber.log.Timber
import javax.inject.Inject

/**
 * Predict Energy Use Case
 * SRS: AI-FR-01
 */
class PredictEnergyUseCase @Inject constructor(
    private val energyDataDao: EnergyDataDao,
    private val aiPredictionDao: AIPredictionDao,
    private val tfLiteManager: TFLiteManager,
    private val dataPreprocessor: DataPreprocessor
) {

    suspend operator fun invoke(userId: Long, deviceId: Long): NetworkResult<List<AIPrediction>> {
        return try {
            val startTime = System.currentTimeMillis()

            // Get 7 days of historical data
            val sevenDaysAgo = startTime - (Constants.AI_MIN_HISTORICAL_DAYS * 24 * 60 * 60 * 1000L)
            val historicalData = energyDataDao.getEnergyDataForDevices(
                deviceIds = listOf(deviceId),
                startTime = sevenDaysAgo,
                endTime = startTime
            )

            if (historicalData.size < Constants.LSTM_INPUT_WINDOW_HOURS) {
                return NetworkResult.Error("Insufficient historical data. Need at least ${Constants.AI_MIN_HISTORICAL_DAYS} days.")
            }

            // Prepare input data
            val inputData = dataPreprocessor.prepareForLSTM(historicalData)
                ?: return NetworkResult.Error("Failed to prepare input data")

            // Run prediction
            val predictions = tfLiteManager.predictEnergyConsumption(inputData)
                ?: return NetworkResult.Error("AI prediction failed")

            // Create prediction entities
            val aiPredictions = mutableListOf<AIPrediction>()
            val currentTime = System.currentTimeMillis()

            predictions.forEachIndexed { index, predictedConsumption ->
                val predictionTimestamp = currentTime + (index * 60 * 60 * 1000L) // Each hour

                aiPredictions.add(
                    AIPrediction(
                        userId = userId,
                        predictionTimestamp = predictionTimestamp,
                        predictedConsumption = dataPreprocessor.denormalizeValue(
                            predictedConsumption, 0f, 1000f
                        ),
                        confidenceScore = calculateConfidence(predictions, index),
                        modelVersion = "LSTM_v1.0"
                    )
                )
            }

            // Save predictions
            aiPredictionDao.insertPredictions(aiPredictions)

            val inferenceTime = System.currentTimeMillis() - startTime
            Timber.d("Energy prediction completed in ${inferenceTime}ms")

            NetworkResult.Success(aiPredictions)

        } catch (e: Exception) {
            Timber.e(e, "Energy prediction use case failed")
            NetworkResult.Error("Prediction failed: ${e.message}")
        }
    }

    private fun calculateConfidence(predictions: FloatArray, index: Int): Float {
        // Simple confidence calculation based on prediction variance
        val mean = predictions.average().toFloat()
        val variance = predictions.sumOf { (it - mean) * (it - mean).toDouble() }.toFloat()

        return (1f - (variance / mean.coerceAtLeast(0.1f))).coerceIn(0f, 1f)
    }
}
