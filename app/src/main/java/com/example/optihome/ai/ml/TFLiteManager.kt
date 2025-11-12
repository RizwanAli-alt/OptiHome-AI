package com.example.optihome.ai.ml

import android.content.Context
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import timber.log.Timber
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class TFLiteManager @Inject constructor(
    private val context: Context
) {

    private var lstmInterpreter: Interpreter? = null
    private var peakHourInterpreter: Interpreter? = null
    private var anomalyInterpreter: Interpreter? = null

    companion object {
        private const val LSTM_MODEL_FILE = "energy_prediction_lstm.tflite"
        private const val PEAK_HOUR_MODEL_FILE = "peak_hour_detector.tflite"
        private const val ANOMALY_MODEL_FILE = "anomaly_detector.tflite"
    }

    fun initializeLSTMModel() {
        try {
            val options = Interpreter.Options().apply {
                setNumThreads(4)
                setUseNNAPI(true) // Use Android Neural Networks API if available
            }

            val model = FileUtil.loadMappedFile(context, LSTM_MODEL_FILE)
            lstmInterpreter = Interpreter(model, options)

            Timber.d("LSTM model initialized successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize LSTM model")
        }
    }

    fun initializePeakHourModel() {
        try {
            val options = Interpreter.Options().apply {
                setNumThreads(2)
            }

            val model = FileUtil.loadMappedFile(context, PEAK_HOUR_MODEL_FILE)
            peakHourInterpreter = Interpreter(model, options)

            Timber.d("Peak hour model initialized successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize peak hour model")
        }
    }


    fun initializeAnomalyModel() {
        try {
            val options = Interpreter.Options()
            val model = FileUtil.loadMappedFile(context, ANOMALY_MODEL_FILE)
            anomalyInterpreter = Interpreter(model, options)

            Timber.d("Anomaly detection model initialized successfully")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize anomaly detection model")
        }
    }

    fun predictEnergyConsumption(inputData: FloatArray): FloatArray? {
        return try {
            val startTime = System.currentTimeMillis()

            // Prepare input buffer
            val inputBuffer = ByteBuffer.allocateDirect(inputData.size * 4).apply {
                order(ByteOrder.nativeOrder())
                asFloatBuffer().put(inputData)
            }

            // Prepare output buffer (24 hours)
            val outputBuffer = ByteBuffer.allocateDirect(24 * 4).apply {
                order(ByteOrder.nativeOrder())
            }

            // Run inference
            lstmInterpreter?.run(inputBuffer, outputBuffer)

            // Extract results
            outputBuffer.rewind()
            val predictions = FloatArray(24)
            outputBuffer.asFloatBuffer().get(predictions)

            val inferenceTime = System.currentTimeMillis() - startTime
            Timber.d("LSTM inference completed in ${inferenceTime}ms")

            predictions
        } catch (e: Exception) {
            Timber.e(e, "Energy prediction failed")
            null
        }
    }

    fun detectPeakHour(
        hour: Int,
        dayOfWeek: Int,
        predictedConsumption: Float,
        temperature: Float
    ): Float {
        return try {
            val inputData = floatArrayOf(
                hour.toFloat() / 24f,
                dayOfWeek.toFloat() / 7f,
                predictedConsumption,
                temperature / 50f
            )

            val inputBuffer = ByteBuffer.allocateDirect(4 * 4).apply {
                order(ByteOrder.nativeOrder())
                asFloatBuffer().put(inputData)
            }

            val outputBuffer = ByteBuffer.allocateDirect(4).apply {
                order(ByteOrder.nativeOrder())
            }

            peakHourInterpreter?.run(inputBuffer, outputBuffer)

            outputBuffer.rewind()
            val probability = outputBuffer.float

            Timber.d("Peak hour probability: $probability")
            probability

        } catch (e: Exception) {
            Timber.e(e, "Peak hour detection failed")
            0f
        }
    }

    fun detectAnomaly(inputData: FloatArray): Float {
        return try {
            val inputBuffer = ByteBuffer.allocateDirect(inputData.size * 4).apply {
                order(ByteOrder.nativeOrder())
                asFloatBuffer().put(inputData)
            }

            val outputBuffer = ByteBuffer.allocateDirect(inputData.size * 4).apply {
                order(ByteOrder.nativeOrder())
            }

            anomalyInterpreter?.run(inputBuffer, outputBuffer)

            // Calculate reconstruction error
            outputBuffer.rewind()
            val reconstructed = FloatArray(inputData.size)
            outputBuffer.asFloatBuffer().get(reconstructed)

            val error = inputData.zip(reconstructed).sumOf { (original, recon) ->
                ((original - recon) * (original - recon)).toDouble()
            }.toFloat() / inputData.size

            Timber.d("Anomaly score (reconstruction error): $error")
            error

        } catch (e: Exception) {
            Timber.e(e, "Anomaly detection failed")
            0f
        }
    }

    fun close() {
        lstmInterpreter?.close()
        peakHourInterpreter?.close()
        anomalyInterpreter?.close()

        Timber.d("All TFLite interpreters closed")
    }
}




