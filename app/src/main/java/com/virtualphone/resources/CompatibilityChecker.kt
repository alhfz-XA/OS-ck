package com.virtualphone.resources

class CompatibilityChecker(
    private val hardwareManager: HardwareManager,
    private val ramCalculator: RamCalculator,
    private val storageCalculator: StorageCalculator
) {

    fun isRamOptionSupported(ramMb: Int): Boolean {
        return ramCalculator.getSupportedOptions().contains(ramMb)
    }

    fun getRecommendedRamMb(): Int {
        return ramCalculator.getDefaultOrSafeRamMb()
    }

    fun getMaxSafeGuestRamMb(): Int {
        return ramCalculator.getMaxSafeGuestRamMb()
    }

    fun canRunGuestOs(): Boolean {
        return hardwareManager.isArm64Device() &&
            storageCalculator.getAvailableInternalStorageMb() >= 1024L
    }

    fun getIncompatibilityReason(): String? {
        if (!hardwareManager.isArm64Device()) {
            return "Perangkat host bukan arsitektur arm64-v8a."
        }
        if (storageCalculator.getAvailableInternalStorageMb() < 1024L) {
            return "Ruang penyimpanan internal tersisa kurang dari 1GB."
        }
        return null
    }
}
