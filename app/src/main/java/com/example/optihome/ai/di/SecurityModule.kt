package com.example.optihome.ai.di

import android.content.Context
import com.example.optihome.ai.security.BiometricManager
import com.example.optihome.ai.security.EncryptionHelper
import com.example.optihome.ai.security.KeystoreManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideEncryptionHelper(keystoreManager: KeystoreManager): EncryptionHelper {
        return EncryptionHelper(keystoreManager)
    }

    @Provides
    @Singleton
    fun provideKeystoreManager(): KeystoreManager {
        return KeystoreManager()
    }

    @Provides
    @Singleton
    fun provideBiometricManager(@ApplicationContext context: Context): BiometricManager {
        return BiometricManager(context)
    }
}