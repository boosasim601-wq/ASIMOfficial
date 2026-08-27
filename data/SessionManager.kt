package com.asimofficial.gameutility.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SessionManager(
    context: Context
) {

    companion object {
        private const val FILE_NAME =
            "asim_official_secure_session"

        private const val KEY_LOGGED_IN =
            "logged_in"

        private const val KEY_REDEEM_CODE =
            "redeem_code"
    }

    private val masterKey =
        MasterKey.Builder(context)
            .setKeyScheme(
                MasterKey.KeyScheme.AES256_GCM
            )
            .build()

    private val preferences =
        EncryptedSharedPreferences.create(
            context,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

    fun isLoggedIn(): Boolean {
        return preferences.getBoolean(
            KEY_LOGGED_IN,
            false
        )
    }

    fun saveSession(code: String) {
        preferences.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_REDEEM_CODE, code)
            .apply()
    }

    fun getRedeemCode(): String? {
        return preferences.getString(
            KEY_REDEEM_CODE,
            null
        )
    }

    fun clearSession() {
        preferences.edit()
            .clear()
            .apply()
    }
}