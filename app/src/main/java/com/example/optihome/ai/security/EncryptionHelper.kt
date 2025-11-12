package com.example.optihome.ai.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.example.optihome.ai.utils.Constants
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton
import at.favre.lib.crypto.bcrypt.BCrypt

/**
 * Encryption Helper - Handles password hashing and data encryption
 * SRS: SEC-FR-01
 */
@Singleton
class EncryptionHelper @Inject constructor(
    private val keystoreManager: KeystoreManager
) {

    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply {
        load(null)
    }

    /**
     * Hash password using bcrypt
     */
    fun hashPassword(password: String): String {
        return BCrypt.withDefaults().hashToString(Constants.PASSWORD_HASH_ROUNDS, password.toCharArray())
    }

    /**
     * Verify password against hash
     */
    fun verifyPassword(password: String, hash: String): Boolean {
        return BCrypt.verifyer().verify(password.toCharArray(), hash).verified
    }

    /**
     * Encrypt data using AES-256-GCM
     */
    fun encryptData(data: String): Pair<ByteArray, ByteArray> {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val secretKey = getOrCreateSecretKey()

        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val encryptedData = cipher.doFinal(data.toByteArray(Charsets.UTF_8))
        val iv = cipher.iv

        return Pair(encryptedData, iv)
    }

    /**
     * Decrypt data using AES-256-GCM
     */
    fun decryptData(encryptedData: ByteArray, iv: ByteArray): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val secretKey = getOrCreateSecretKey()

        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)

        val decryptedData = cipher.doFinal(encryptedData)
        return String(decryptedData, Charsets.UTF_8)
    }

    /**
     * Get database passphrase from Keystore
     */
    fun getDatabasePassphrase(): CharArray {
        val keyAlias = "optihome_db_key"

        // Try to get existing key
        keyStore.getKey(keyAlias, null)?.let {
            return "optihome_secure_key_2024".toCharArray() // In production, derive from key
        }

        // Create new key for database encryption
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val keyGenParameterSpec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(false)
            .build()

        keyGenerator.init(keyGenParameterSpec)
        return "optihome_secure_key_2024".toCharArray() // In production, derive from key
    }

    /**
     * Get or create AES secret key
     */
    private fun getOrCreateSecretKey(): SecretKey {
        val keyAlias = "optihome_aes_key"

        // Try to get existing key
        keyStore.getKey(keyAlias, null)?.let {
            return it as SecretKey
        }

        // Create new key
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val keyGenParameterSpec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(false)
            .build()

        keyGenerator.init(keyGenParameterSpec)
        return keyGenerator.generateKey()
    }
}