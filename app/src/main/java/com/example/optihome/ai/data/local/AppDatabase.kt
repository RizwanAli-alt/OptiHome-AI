package com.example.optihome.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory
import com.example.optihome.ai.data.local.dao.*
import com.example.optihome.ai.data.local.entities.*
import com.example.optihome.ai.utils.Constants
import androidx.room.migration.Migration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        Device::class,
        EnergyData::class,
        AutomationRule::class,
        AuditLog::class,
        AIPrediction::class,
        Notification::class,
        SystemHealthMetrics::class
    ],
    version = Constants.DATABASE_VERSION,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    // DAOs
    abstract fun userDao(): UserDao
    abstract fun deviceDao(): DeviceDao
    abstract fun energyDataDao(): EnergyDataDao
    abstract fun automationRuleDao(): AutomationRuleDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun aiPredictionDao(): AIPredictionDao
    abstract fun notificationDao(): NotificationDao
    abstract fun systemHealthDao(): SystemHealthDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(
            context: Context,
            passphrase: CharArray,
            scope: CoroutineScope
        ): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = buildDatabase(context, passphrase, scope)
                INSTANCE = instance
                instance
            }
        }

        private fun buildDatabase(
            context: Context,
            passphrase: CharArray,
            scope: CoroutineScope
        ): AppDatabase {
            // Create SQLCipher support factory with AES-256 encryption
            val factory = SupportFactory(SQLiteDatabase.getBytes(passphrase))

            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                Constants.DATABASE_NAME
            )
                .openHelperFactory(factory) // Enable encryption
                .addCallback(DatabaseCallback(scope))
                .addMigrations() // Add migrations here when needed
                .fallbackToDestructiveMigration() // Only for development
                .build()
        }

        fun clearInstance() {
            INSTANCE = null
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    // Create indexes for performance
                    createIndexes(database)
                }
            }
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    // Perform maintenance tasks
                    performMaintenance(database)
                }
            }
        }

        private suspend fun createIndexes(database: AppDatabase) {
            // Energy data indexes for time-series queries
            database.openHelper.writableDatabase.execSQL(
                "CREATE INDEX IF NOT EXISTS idx_energy_data_device_timestamp " +
                        "ON energy_data(device_id, timestamp DESC)"
            )

            database.openHelper.writableDatabase.execSQL(
                "CREATE INDEX IF NOT EXISTS idx_audit_logs_timestamp " +
                        "ON audit_logs(timestamp DESC)"
            )

            database.openHelper.writableDatabase.execSQL(
                "CREATE INDEX IF NOT EXISTS idx_notifications_user_timestamp " +
                        "ON notifications(user_id, timestamp DESC)"
            )
        }

        private suspend fun performMaintenance(database: AppDatabase) {
            val currentTime = System.currentTimeMillis()

            val rawDataCutoff = currentTime - (Constants.RAW_DATA_RETENTION_DAYS * 24 * 60 * 60 * 1000L)
            database.energyDataDao().deleteOldRawData(rawDataCutoff)

            val auditLogCutoff = currentTime - (Constants.AUDIT_LOG_RETENTION_DAYS * 24 * 60 * 60 * 1000L)
            database.auditLogDao().deleteOldLogs(auditLogCutoff)

            val notificationCutoff = currentTime - (Constants.NOTIFICATION_RETENTION_DAYS * 24 * 60 * 60 * 1000L)
            database.notificationDao().deleteOldNotifications(notificationCutoff)

            database.aiPredictionDao().deleteOldPredictions(notificationCutoff)

            database.openHelper.writableDatabase.execSQL("VACUUM")
        }
    }
}

object DatabaseMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            }
    }
}