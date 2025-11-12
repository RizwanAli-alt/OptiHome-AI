package com.example.optihome.ai.di

import com.example.optihome.ai.data.local.dao.EnergyDataDao
import com.example.optihome.ai.data.local.dao.AIPredictionDao
import com.example.optihome.ai.ml.TFLiteManager
import com.example.optihome.ai.ml.preprocessing.DataPreprocessor
import com.example.optihome.ai.domain.usecases.ai.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun providePredictEnergyUseCase(
        energyDataDao: EnergyDataDao,
        aiPredictionDao: AIPredictionDao,
        tfLiteManager: TFLiteManager,
        dataPreprocessor: DataPreprocessor
    ): PredictEnergyUseCase {
        return PredictEnergyUseCase(
            energyDataDao,
            aiPredictionDao,
            tfLiteManager,
            dataPreprocessor
        )
    }

    @Provides
    @Singleton
    fun provideDetectPeakHoursUseCase(
        aiPredictionDao: AIPredictionDao,
        tfLiteManager: TFLiteManager,
        dataPreprocessor: DataPreprocessor
    ): DetectPeakHoursUseCase {
        return DetectPeakHoursUseCase(
            aiPredictionDao,
            tfLiteManager,
            dataPreprocessor
        )
    }

    @Provides
    @Singleton
    fun provideGenerateRecommendationsUseCase(
        aiPredictionDao: AIPredictionDao
    ): GenerateRecommendationsUseCase {
        return GenerateRecommendationsUseCase(aiPredictionDao)
    }
}
