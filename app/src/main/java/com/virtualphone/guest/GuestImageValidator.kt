package com.virtualphone.guest

import java.io.File

class GuestImageValidator {

    private val supportedDiskExtensions = listOf(".img", ".qcow2", ".iso", ".bin", ".rom")

    fun isSupportedExtension(fileName: String): Boolean {
        val lower = fileName.lowercase()
        return lower.endsWith(".zip") || supportedDiskExtensions.any { lower.endsWith(it) }
    }

    fun isDiskImageExtension(fileName: String): Boolean {
        val lower = fileName.lowercase()
        return supportedDiskExtensions.any { lower.endsWith(it) }
    }

    fun isValidImageFile(file: File): Boolean {
        if (!file.exists() || !file.isFile) return false
        // Minimal ukuran non-kosong agar tidak salah membaca file rusak/0 byte
        return file.length() > 1024L && isDiskImageExtension(file.name)
    }
}
