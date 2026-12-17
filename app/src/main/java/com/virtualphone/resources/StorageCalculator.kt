package com.virtualphone.resources

import android.content.Context
import android.os.StatFs

class StorageCalculator(private val context: Context) {

    fun getAvailableInternalStorageMb(): Long {
        val statFs = StatFs(context.filesDir.absolutePath)
        val availableBytes = statFs.availableBlocksLong * statFs.blockSizeLong
        return availableBytes / (1024L * 1024L)
    }

    fun getTotalInternalStorageMb(): Long {
        val statFs = StatFs(context.filesDir.absolutePath)
        val totalBytes = statFs.blockCountLong * statFs.blockSizeLong
        return totalBytes / (1024L * 1024L)
    }

    fun hasEnoughSpaceForImage(requiredBytes: Long, safetyBufferMb: Long = 512L): Boolean {
        val availableBytes = getAvailableInternalStorageMb() * 1024L * 1024L
        val bufferBytes = safetyBufferMb * 1024L * 1024L
        return availableBytes > (requiredBytes + bufferBytes)
    }
}
