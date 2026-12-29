package com.example.workfolk.core.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SessionManager(
    context: Context,
    isTesting: Boolean = false
) {

    private val sessionFile = File(
        context.applicationContext.noBackupFilesDir,
        if (isTesting) {
            "workfolk_test_session"
        } else {
            "workfolk_session"
        }
    )

    private val keyAlias = if (isTesting) {
        "workfolk_test_session_key"
    } else {
        "workfolk_session_key"
    }
    private fun getSecretKey(): SecretKey {

        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val existingKey = keyStore.getKey(keyAlias, null)

        if (existingKey is SecretKey) {
            return existingKey
        }

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val specification = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .setKeySize(256)
            .build()

        generator.init(specification)

        return generator.generateKey()
    }

    @Synchronized
    fun saveSession(
        token: String,
        userId: String,
        name: String,
        role: String
    ) {

        val session = JSONObject().apply {
            put("token", token)
            put("userId", userId)
            put("name", name)
            put("role", role)
        }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")

        cipher.init(
            Cipher.ENCRYPT_MODE,
            getSecretKey()
        )

        val encrypted = cipher.doFinal(
            session.toString().toByteArray(Charsets.UTF_8)
        )

        sessionFile.writeBytes(cipher.iv + encrypted)
    }

    @Synchronized
    private fun getSession(): JSONObject? {

        if (!sessionFile.exists()) {
            return null
        }

        return try {

            val bytes = sessionFile.readBytes()

            if (bytes.size <= 12) {
                return null
            }

            val iv = bytes.copyOfRange(0, 12)
            val encrypted = bytes.copyOfRange(12, bytes.size)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")

            cipher.init(
                Cipher.DECRYPT_MODE,
                getSecretKey(),
                GCMParameterSpec(128, iv)
            )

            val decrypted = cipher.doFinal(encrypted)

            JSONObject(String(decrypted, Charsets.UTF_8))

        } catch (e: Exception) {
            null
        }
    }

    fun getToken(): String? {
        return getSession()?.optString("token")
    }

    fun getUserId(): String? {
        return getSession()?.optString("userId")
    }

    fun getUserName(): String? {
        return getSession()?.optString("name")
    }

    fun getRole(): String? {
        return getSession()?.optString("role")
    }

    fun isLoggedIn(): Boolean {
        return !getToken().isNullOrBlank()
    }

    fun isClient(): Boolean {
        return getRole() == "CLIENT"
    }

    fun isFreelancer(): Boolean {
        return getRole() == "FREELANCER"
    }

    @Synchronized
    fun clearSession() {
        if (sessionFile.exists()) {
            check(sessionFile.delete()) {
                "Gagal menghapus sesi"
            }
        }
    }
}