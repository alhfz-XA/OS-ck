package com.virtualphone.engine

import com.virtualphone.data.VmSettings
import com.virtualphone.resources.CompatibilityChecker
import com.virtualphone.resources.HardwareManager
import java.io.File

class VmConfigFactory(
    private val hardwareManager: HardwareManager,
    private val compatibilityChecker: CompatibilityChecker,
    private val qemuDir: File,
    private val sharedDir: File
) {
    fun create(settings: VmSettings): VmConfig {
        val safeRamMb = if (compatibilityChecker.isRamOptionSupported(settings.ramMb)) {
            settings.ramMb
        } else {
            compatibilityChecker.getRecommendedRamMb()
        }

        val cpuCores = hardwareManager.getRecommendedGuestCores()
        val biosFile = File(qemuDir, "bios.bin")

        return VmConfig(
            diskImagePath = settings.guestImagePath,
            biosPath = biosFile.absolutePath,
            ramMb = safeRamMb,
            cpuCores = cpuCores,
            rootEnabled = settings.rootEnabled,
            internetEnabled = settings.internetEnabled,
            clipboardSharingEnabled = settings.clipboardSharingEnabled,
            audioSensorEnabled = settings.audioSensorEnabled,
            vncHost = "127.0.0.1",
            vncPort = 5900,
            sharedFolderPath = if (settings.clipboardSharingEnabled) sharedDir.absolutePath else ""
        )
    }
}
