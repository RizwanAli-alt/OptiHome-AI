package com.example.optihome.ai.di

import android.content.Context
import com.example.optihome.ai.data.local.AppDatabase
import com.example.optihome.ai.data.local.dao.*
import com.example.optihome.ai.security.EncryptionHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideCoroutineScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        encryptionHelper: EncryptionHelper,
        scope: CoroutineScope
    ): AppDatabase {
        // Get encryption key from Keystore
        val passphrase = encryptionHelper.getDatabasePassphrase()
        return AppDatabase.getDatabase(context, passphrase, scope)
    }

    @Provides
    @Singleton
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    @Singleton
    fun provideDeviceDao(database: AppDatabase): DeviceDao {
        return database.deviceDao()
    }

    @Provides
    @Singleton
    fun provideEnergyDataDao(database: AppDatabase): EnergyDataDao {
        return database.energyDataDao()
    }

    @Provides
    @Singleton
    fun provideAutomationRuleDao(database: AppDatabase): AutomationRuleDao {
        return database.automationRuleDao()
    }

    @Provides
    @Singleton
    fun provideAuditLogDao(database: AppDatabase): AuditLogDao {
        return database.auditLogDao()
    }

    @Provides
    @Singleton
    fun provideAIPredictionDao(database: AppDatabase): AIPredictionDao {
        return database.aiPredictionDao()
    }

    @Provides
    @Singleton
    fun provideNotificationDao(database: AppDatabase): NotificationDao {
        return database.notificationDao()
    }

    @Provides
    @Singleton
    fun provideSystemHealthDao(database: AppDatabase): SystemHealthDao {
        return database.systemHealthDao()
    }
}