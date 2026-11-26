package com.example.mapboxtestapp.data.local

import android.content.Context
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties

/**
 * Stores the JWT between app launches.
 *
 * The token is encrypted with an AES/GCM key that lives in the Android Keystore, so the
 * ciphertext in SharedPreferences is useless on its own (backup extraction / rooted
 * filesystem reads). The decrypted copy is kept in memory to keep the OkHttp interceptor
 * off the main thread-safe prefs path on every request.
 */
class TokenStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var cachedToken: String? = null

    @Volatile
    private var loaded = false

    /** Returns the stored token, or `null` when the user is signed out. */
    fun token(): String? {
        if (!loaded) load()
        return cachedToken
    }

    fun save(token: String) {
        // Update memory first: even if disk encryption fails the current session works.
        cachedToken = token
        loaded = true

        runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val payload = cipher.iv + cipher.doFinal(token.toByteArray(Charsets.UTF_8))
            prefs.edit()
                .putString(KEY_CIPHERTEXT, Base64.encodeToString(payload, Base64.NO_WRAP))
                .apply()
        }
    }

    fun clear() {
        cachedToken = null
        loaded = true
        prefs.edit()
            .remove(KEY_CIPHERTEXT)
            .remove(KEY_PROFILE_EDITED)
            .apply()
    }

    /**
     * Marks that the cached profile has personal-info changes the backend does not know
     * about yet (there is no `PATCH /api/me` endpoint). While set, `/api/me` refreshes
     * keep the locally edited name/bio/phone/avatar instead of overwriting them.
     */
    fun markProfileEdited() {
        prefs.edit().putBoolean(KEY_PROFILE_EDITED, true).apply()
    }

    fun hasProfileEdits(): Boolean = prefs.getBoolean(KEY_PROFILE_EDITED, false)

    private fun load() {
        loaded = true
        cachedToken = runCatching {
            val encoded = prefs.getString(KEY_CIPHERTEXT, null) ?: return
            val payload = Base64.decode(encoded, Base64.NO_WRAP)
            val iv = payload.copyOfRange(0, IV_LENGTH_BYTES)
            val ciphertext = payload.copyOfRange(IV_LENGTH_BYTES, payload.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        }.getOrNull()
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val PREFS_NAME = "spoonshare_session"
        const val KEY_CIPHERTEXT = "token_ciphertext"
        const val KEY_PROFILE_EDITED = "profile_edited_locally"
        const val KEY_ALIAS = "spoonshare_token_key"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_LENGTH_BYTES = 12
        const val TAG_LENGTH_BITS = 128
    }
}
