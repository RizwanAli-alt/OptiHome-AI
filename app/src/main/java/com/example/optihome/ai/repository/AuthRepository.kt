package com.example.optihome.ai.repository

import com.example.optihome.ai.data.local.dao.UserDao
import com.example.optihome.ai.data.local.entities.User
import com.example.optihome.ai.models.NetworkResult
import com.example.optihome.ai.security.EncryptionHelper
import com.example.optihome.ai.utils.Constants
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Authentication Repository - SRS AUTH-FR-01, AUTH-FR-02
 */
@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val encryptionHelper: EncryptionHelper
) {

    /**
     * Register new user
     */
    suspend fun register(email: String, password: String, displayName: String): NetworkResult<User> {
        return try {
            // Validate input
            if (!isValidEmail(email)) {
                return NetworkResult.Error("Invalid email format")
            }
            if (!isValidPassword(password)) {
                return NetworkResult.Error("Password must be at least 8 characters with uppercase, number, and special character")
            }
            if (displayName.length !in 3..30) {
                return NetworkResult.Error("Display name must be 3-30 characters")
            }

            // Check if user exists
            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                return NetworkResult.Error("Email already registered")
            }

            // Hash password
            val passwordHash = encryptionHelper.hashPassword(password)

            // Create user
            val user = User(
                email = email,
                passwordHash = passwordHash,
                displayName = displayName
            )

            val userId = userDao.insertUser(user)
            val savedUser = userDao.getUserById(userId)!!

            Timber.d("User registered successfully: $email")
            NetworkResult.Success(savedUser)

        } catch (e: Exception) {
            Timber.e(e, "Registration failed")
            NetworkResult.Error("Registration failed: ${e.message}")
        }
    }

    /**
     * Login with email and password
     */
    suspend fun login(email: String, password: String): NetworkResult<User> {
        return try {
            val user = userDao.getUserByEmail(email)
                ?: return NetworkResult.Error("Invalid email or password")

            // Check if account is locked
            val currentTime = System.currentTimeMillis()
            if (user.accountLockedUntil != null && currentTime < user.accountLockedUntil) {
                return NetworkResult.Error("Account temporarily locked due to failed login attempts")
            }

            // Verify password
            if (!encryptionHelper.verifyPassword(password, user.passwordHash)) {
                // Increment failed attempts
                val newAttempts = user.failedLoginAttempts + 1
                val lockUntil = if (newAttempts >= Constants.MAX_LOGIN_ATTEMPTS) {
                    currentTime + (Constants.ACCOUNT_LOCK_DURATION_MINUTES * 60 * 1000L)
                } else null

                userDao.updateLoginAttempts(user.id, newAttempts, lockUntil)
                return NetworkResult.Error("Invalid email or password")
            }

            // Reset failed attempts and update last login
            userDao.updateLoginAttempts(user.id, 0, null)
            userDao.updateLastLogin(user.id, currentTime)

            Timber.d("User logged in successfully: $email")
            NetworkResult.Success(user)

        } catch (e: Exception) {
            Timber.e(e, "Login failed")
            NetworkResult.Error("Login failed: ${e.message}")
        }
    }

    /**
     * Get user by ID
     */
    suspend fun getUserById(userId: Long): User? {
        return try {
            userDao.getUserById(userId)
        } catch (e: Exception) {
            Timber.e(e, "Failed to get user by ID")
            null
        }
    }

    /**
     * Update biometric status
     */
    suspend fun updateBiometricStatus(userId: Long, enabled: Boolean): NetworkResult<Unit> {
        return try {
            userDao.updateBiometricStatus(userId, enabled)
            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to update biometric status")
            NetworkResult.Error("Failed to update biometric settings")
        }
    }

    /**
     * Update electricity rate
     */
    suspend fun updateElectricityRate(userId: Long, rate: Float): NetworkResult<Unit> {
        return try {
            userDao.updateElectricityRate(userId, rate)
            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to update electricity rate")
            NetworkResult.Error("Failed to update electricity rate")
        }
    }

    /**
     * Get user by email (for biometric login)
     */
    suspend fun getUserByEmail(email: String): User? {
        return try {
            userDao.getUserByEmail(email)
        } catch (e: Exception) {
            Timber.e(e, "Failed to get user by email")
            null
        }
    }

    /**
     * Validate email format
     */
    private fun isValidEmail(email: String): Boolean {
        return Constants.EMAIL_REGEX.matches(email)
    }

    /**
     * Validate password strength
     */
    private fun isValidPassword(password: String): Boolean {
        return Constants.PASSWORD_REGEX.matches(password)
    }
}