package com.virtualphone.data

data class VmSettings(
    val rootEnabled: Boolean = true,              // Settings 1: default ON (hijau)
    val internetEnabled: Boolean = true,          // Settings 2: default ON (hijau)
    val clipboardSharingEnabled: Boolean = false, // Settings 3: default OFF (merah)
    val audioSensorEnabled: Boolean = false,      // Settings 4: default OFF (hitam)
    val ramMb: Int = 2048,                        // Settings 5: default 2GB (OPTION 2)
    val guestImagePath: String = ""
)

class SettingsRepository(private val preferences: VmPreferences) {

    fun loadSettings(): VmSettings {
        return VmSettings(
            rootEnabled = preferences.isRootEnabled(),
            internetEnabled = preferences.isInternetEnabled(),
            clipboardSharingEnabled = preferences.isClipboardSharingEnabled(),
            audioSensorEnabled = preferences.isAudioSensorEnabled(),
            ramMb = preferences.getRamMb(),
            guestImagePath = preferences.getGuestImagePath()
        )
    }

    fun saveSettings(settings: VmSettings) {
        preferences.setRootEnabled(settings.rootEnabled)
        preferences.setInternetEnabled(settings.internetEnabled)
        preferences.setClipboardSharingEnabled(settings.clipboardSharingEnabled)
        preferences.setAudioSensorEnabled(settings.audioSensorEnabled)
        preferences.setRamMb(settings.ramMb)
        preferences.setGuestImagePath(settings.guestImagePath)
    }
}
