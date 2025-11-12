package com.example.optihome.ai.di

import android.content.Context
import com.example.optihome.ai.ml.TFLiteManager
import com.example.optihome.ai.ml.preprocessing.DataPreprocessor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MLModule {

    @Provides
    @Singleton
    fun provideTFLiteManager(@ApplicationContext context: Context): TFLiteManager {
        val manager = TFLiteManager(context)
        // Initialize models
        manager.initializeLSTMModel()
        manager.initializePeakHourModel()
        manager.initializeAnomalyModel()
        return manager
    }

    @Provides
    @Singleton
    fun provideDataPreprocessor(): DataPreprocessor {
        return DataPreprocessor()
    }
}