package com.virtualphone.resources

class RamCalculator(private val hardwareManager: HardwareManager) {

    companion object {
        const val MIN_HOST_RESERVE_MB = 1536
        const val MAX_GUEST_RAM_RATIO = 0.60
        const val RAM_OPTION_1_MB = 1024 // 1 GB
        const val RAM_OPTION_2_MB = 2048 // 2 GB (default)
        const val RAM_OPTION_3_MB = 4096 // 4 GB
        const val RAM_OPTION_4_MB = 8192 // 8 GB
    }

    fun getMaxSafeGuestRamMb(): Int {
        val totalRamMb = hardwareManager.getTotalRamMb()
        val byReserve = (totalRamMb - MIN_HOST_RESERVE_MB).coerceAtLeast(RAM_OPTION_1_MB)
        val byRatio = (totalRamMb * MAX_GUEST_RAM_RATIO).toInt().coerceAtLeast(RAM_OPTION_1_MB)
        return minOf(byReserve, byRatio)
    }

    fun getSupportedOptions(): List<Int> {
        val maxSafe = getMaxSafeGuestRamMb()
        return listOf(
            RAM_OPTION_1_MB,
            RAM_OPTION_2_MB,
            RAM_OPTION_3_MB,
            RAM_OPTION_4_MB
        ).filter { it <= maxSafe }.ifEmpty { listOf(RAM_OPTION_1_MB) }
    }

    fun getDefaultOrSafeRamMb(): Int {
        val supported = getSupportedOptions()
        return if (supported.contains(RAM_OPTION_2_MB)) {
            RAM_OPTION_2_MB
        } else {
            supported.first()
        }
    }
}
