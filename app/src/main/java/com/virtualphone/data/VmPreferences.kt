package com.virtualphone.data

import android.content.Context
import android.content.SharedPreferences

class VmPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isRootEnabled(): Boolean = prefs.getBoolean(KEY_ROOT, true)
    fun setRootEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ROOT, enabled).apply()
    }

    fun isInternetEnabled(): Boolean = prefs.getBoolean(KEY_INTERNET, true)
    fun setInternetEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_INTERNET, enabled).apply()
    }

    fun isClipboardSharingEnabled(): Boolean = prefs.getBoolean(KEY_CLIPBOARD_SHARING, false)
    fun setClipboardSharingEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CLIPBOARD_SHARING, enabled).apply()
    }

    fun isAudioSensorEnabled(): Boolean = prefs.getBoolean(KEY_AUDIO_SENSOR, false)
    fun setAudioSensorEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUDIO_SENSOR, enabled).apply()
    }

    fun getRamMb(): Int = prefs.getInt(KEY_RAM_MB, DEFAULT_RAM_MB)
    fun setRamMb(ramMb: Int) {
        prefs.edit().putInt(KEY_RAM_MB, ramMb).apply()
    }

    fun getGuestImagePath(): String = prefs.getString(KEY_GUEST_IMAGE_PATH, "") ?: ""
    fun setGuestImagePath(path: String) {
        prefs.edit().putString(KEY_GUEST_IMAGE_PATH, path).apply()
    }

    companion object {
        private const val PREFS_NAME = "os_ck_vm_prefs"
        private const val KEY_ROOT = "setting_root_enabled"
        private const val KEY_INTERNET = "setting_internet_enabled"
        private const val KEY_CLIPBOARD_SHARING = "setting_clipboard_sharing_enabled"
        private const val KEY_AUDIO_SENSOR = "setting_audio_sensor_enabled"
        private const val KEY_RAM_MB = "setting_ram_mb"
        private const val KEY_GUEST_IMAGE_PATH = "guest_image_path"
        private const val DEFAULT_RAM_MB = 2048
    }
}
