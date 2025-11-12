package com.example.optihome.ai.di

import android.content.Context
import com.example.optihome.ai.remote.mqtt.MqttManager
import com.example.optihome.ai.remote.mdns.DeviceDiscoveryManager
import com.example.optihome.ai.remote.mqtt.MqttMessageHandler
import com.example.optihome.ai.repository.DeviceRepository
import com.example.optihome.ai.repository.EnergyRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideMqttMessageHandler(
        energyRepository: EnergyRepository
    ): MqttMessageHandler {
        return MqttMessageHandler(null, energyRepository)
    }

    @Provides
    @Singleton
    fun provideMqttManager(
        @ApplicationContext context: Context,
        messageHandler: MqttMessageHandler
    ): MqttManager {
        return MqttManager(context, messageHandler)
    }

    @Provides
    @Singleton
    fun provideDeviceDiscoveryManager(@ApplicationContext context: Context): DeviceDiscoveryManager {
        return DeviceDiscoveryManager(context)
    }
}