package com.virtualphone.host

import androidx.lifecycle.ViewModel
import com.virtualphone.data.SettingsRepository
import com.virtualphone.data.VmSettings
import com.virtualphone.resources.CompatibilityChecker

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val compatibilityChecker: CompatibilityChecker
) : ViewModel() {

    fun getCurrentSettings(): VmSettings {
        val current = settingsRepository.loadSettings()
        // Pastikan RAM tersimpan masih dalam batas aman perangkat saat ini
        val safeRamMb = if (compatibilityChecker.isRamOptionSupported(current.ramMb)) {
            current.ramMb
        } else {
            compatibilityChecker.getRecommendedRamMb()
        }
        return if (safeRamMb != current.ramMb) {
            current.copy(ramMb = safeRamMb).also { settingsRepository.saveSettings(it) }
        } else {
            current
        }
    }

    fun toggleRoot() {
        val current = getCurrentSettings()
        settingsRepository.saveSettings(current.copy(rootEnabled = !current.rootEnabled))
    }

    fun toggleInternet() {
        val current = getCurrentSettings()
        settingsRepository.saveSettings(current.copy(internetEnabled = !current.internetEnabled))
    }

    fun toggleClipboardSharing() {
        val current = getCurrentSettings()
        settingsRepository.saveSettings(
            current.copy(clipboardSharingEnabled = !current.clipboardSharingEnabled)
        )
    }

    fun toggleAudioSensor() {
        val current = getCurrentSettings()
        settingsRepository.saveSettings(
            current.copy(audioSensorEnabled = !current.audioSensorEnabled)
        )
    }

    fun setRamMb(ramMb: Int) {
        if (!compatibilityChecker.isRamOptionSupported(ramMb)) return
        val current = getCurrentSettings()
        settingsRepository.saveSettings(current.copy(ramMb = ramMb))
    }

    fun setGuestImagePath(path: String) {
        val current = getCurrentSettings()
        settingsRepository.saveSettings(current.copy(guestImagePath = path))
    }

    fun isRamOptionSupported(ramMb: Int): Boolean {
        return compatibilityChecker.isRamOptionSupported(ramMb)
    }
}
