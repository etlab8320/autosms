package com.etlab.autosms

import android.content.Context
import android.content.SharedPreferences

class AutoSmsPreferences(context: Context) {

    companion object {
        private const val PREF_NAME = "autosms_prefs"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_MESSAGE = "message"
        private const val KEY_WHITELIST = "whitelist"
        const val DEFAULT_MESSAGE = "지금 통화 어려워요, 잠시 후 연락드릴게요"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isEnabled(): Boolean = prefs.getBoolean(KEY_ENABLED, false)

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun getMessage(): String = prefs.getString(KEY_MESSAGE, DEFAULT_MESSAGE) ?: DEFAULT_MESSAGE

    fun setMessage(message: String) {
        prefs.edit().putString(KEY_MESSAGE, message).apply()
    }

    fun getWhitelist(): Set<String> = prefs.getStringSet(KEY_WHITELIST, emptySet()) ?: emptySet()

    fun setWhitelist(numbers: Set<String>) {
        prefs.edit().putStringSet(KEY_WHITELIST, numbers).apply()
    }

    fun addToWhitelist(number: String) {
        val current = getWhitelist().toMutableSet()
        current.add(normalizeNumber(number))
        setWhitelist(current)
    }

    fun removeFromWhitelist(number: String) {
        val current = getWhitelist().toMutableSet()
        current.remove(normalizeNumber(number))
        setWhitelist(current)
    }

    fun isWhitelisted(number: String): Boolean {
        val normalized = normalizeNumber(number)
        return getWhitelist().any { normalizeNumber(it) == normalized }
    }

    private fun normalizeNumber(number: String): String {
        return number.replace(Regex("[^0-9+]"), "")
    }
}
