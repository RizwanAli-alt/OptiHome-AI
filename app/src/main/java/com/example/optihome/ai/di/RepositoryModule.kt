package com.example.optihome.ai.di

import com.example.optihome.ai.data.local.dao.*
import com.example.optihome.ai.remote.mqtt.MqttManager
import com.example.optihome.ai.remote.mdns.DeviceDiscoveryManager
import com.example.optihome.ai.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        userDao: UserDao,
        encryptionHelper: com.example.optihome.ai.security.EncryptionHelper
    ): AuthRepository {
        return AuthRepository(userDao, encryptionHelper)
    }

    @Provides
    @Singleton
    fun provideDeviceRepository(
        deviceDao: DeviceDao,
        auditLogDao: AuditLogDao,
        mqttManager: MqttManager,
        discoveryManager: DeviceDiscoveryManager
    ): DeviceRepository {
        return DeviceRepository(
            deviceDao,
            auditLogDao,
            mqttManager,
            discoveryManager
        )
    }

    @Provides
    @Singleton
    fun provideEnergyRepository(
        energyDataDao: EnergyDataDao,
        deviceDao: DeviceDao,
        notificationDao: NotificationDao
    ): EnergyRepository {
        return EnergyRepository(
            energyDataDao,
            deviceDao,
            notificationDao
        )
    }

    @Provides
    @Singleton
    fun provideAutomationRepository(
        automationRuleDao: AutomationRuleDao,
        auditLogDao: AuditLogDao,
        deviceRepository: DeviceRepository
    ): AutomationRepository {
        return AutomationRepository(
            automationRuleDao,
            auditLogDao,
            deviceRepository
        )
    }
}