package com.example.optihome.ai

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.optihome.ai.utils.Constants
import dagger.hilt.android.HiltAndroidApp
import net.sqlcipher.BuildConfig
import timber.log.Timber

/**
 * Application class
 * SRS: App initialization, notification channels, logging
 */
@HiltAndroidApp
class OptiHomeApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            // Production logging (optional: Crashlytics, etc.)
            Timber.plant(ProductionTree())
        }

        Timber.d("OptiHome AI Application Started")

        // Create notification channels
        createNotificationChannels()

        // Initialize background services if needed
        initializeServices()
    }

    /**
     * Create notification channels for Android O+
     * SRS: NOTIF-FR-01
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    Constants.NOTIFICATION_CHANNEL_ID,
                    Constants.NOTIFICATION_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Energy alerts and device notifications"
                    enableVibration(true)
                    enableLights(true)
                },

                NotificationChannel(
                    "energy_anomaly",
                    "Energy Anomalies",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Critical energy consumption alerts"
                },

                NotificationChannel(
                    "device_status",
                    "Device Status",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Device online/offline notifications"
                },

                NotificationChannel(
                    "ai_recommendations",
                    "AI Recommendations",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Energy saving suggestions"
                }
            )

            val notificationManager = getSystemService(NotificationManager::class.java)
            channels.forEach { channel ->
                notificationManager.createNotificationChannel(channel)
            }

            Timber.d("Notification channels created")
        }
    }

    /**
     * Initialize background services
     */
    private fun initializeServices() {
        // WorkManager for periodic tasks (data cleanup, AI predictions, etc.)
        // Will be initialized when needed
        Timber.d("Services initialization complete")
    }

    /**
     * Production logging tree
     */
    private class ProductionTree : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            // Log to Crashlytics or other production logging service
            // For now, only log errors and warnings
            if (priority >= android.util.Log.WARN) {
                // TODO: Send to crash reporting service
            }
        }
    }
}
