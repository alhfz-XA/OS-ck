package com.virtualphone.guest

import android.content.Context
import com.virtualphone.utils.Constants
import java.io.File

class GuestStorageManager(private val context: Context) {

    fun getImagesDir(): File {
        return File(context.filesDir, Constants.GUEST_IMAGES_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    fun getSharedDir(): File {
        return File(context.filesDir, Constants.SHARED_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    fun listInstalledImages(): List<File> {
        val dir = getImagesDir()
        if (!dir.exists()) return emptyList()
        return dir.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    fun deleteImage(path: String): Boolean {
        val file = File(path)
        return file.exists() && file.delete()
    }

    fun getAvailableBytes(): Long {
        return getImagesDir().usableSpace
    }
}
