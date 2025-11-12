package com.example.optihome.ai.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.inject.Singleton

/**
 * Android Keystore Manager for secure key storage
 * SRS: SEC-FR-01
 */
@Singleton
class KeystoreManager {

    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply {
        load(null)
    }

    private val keyAlias = "optihome_master_key"

    /**
     * Get or create a secret key for encryption
     */
    fun getOrCreateSecretKey(): SecretKey {
        return keyStore.getKey(keyAlias, null) as? SecretKey ?: createSecretKey()
    }

    /**
     * Create a new secret key in Android Keystore
     */
    private fun createSecretKey(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val keyGenParameterSpec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        keyGenerator.init(keyGenParameterSpec)
        return keyGenerator.generateKey()
    }

    /**
     * Check if key exists
     */
    fun hasKey(): Boolean {
        return keyStore.containsAlias(keyAlias)
    }

    /**
     * Delete the key (for testing or reset)
     */
    fun deleteKey() {
        keyStore.deleteEntry(keyAlias)
    }
}