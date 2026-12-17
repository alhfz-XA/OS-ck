package com.virtualphone.resources

import android.app.ActivityManager
import android.content.Context
import android.os.Build

class HardwareManager(private val context: Context) {

    fun getTotalRamMb(): Int {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        return (memoryInfo.totalMem / (1024L * 1024L)).toInt()
    }

    fun getAvailableRamMb(): Int {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        return (memoryInfo.availMem / (1024L * 1024L)).toInt()
    }

    fun getCpuCoreCount(): Int {
        return Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    }

    fun getRecommendedGuestCores(): Int {
        val totalCores = getCpuCoreCount()
        return when {
            totalCores >= 8 -> 4
            totalCores >= 4 -> 2
            else -> 1
        }
    }

    fun isArm64Device(): Boolean {
        return Build.SUPPORTED_ABIS.any { it.equals("arm64-v8a", ignoreCase = true) }
    }
}
