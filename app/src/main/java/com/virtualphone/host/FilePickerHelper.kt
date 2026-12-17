package com.virtualphone.host

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.result.ActivityResultLauncher

class FilePickerHelper(private val context: Context) {

    fun openOsFilePicker(launcher: ActivityResultLauncher<Array<String>>) {
        // Menggunakan wildcard agar file .img, .zip, atau ROM kustom selalu bisa dipilih
        val mimeTypes = arrayOf(
            "application/octet-stream",
            "application/zip",
            "application/x-zip-compressed",
            "application/x-raw-disk-image",
            "*/*"
        )
        launcher.launch(mimeTypes)
    }

    fun getFileName(uri: Uri): String {
        var displayName = "guest_os.img"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) {
                    displayName = cursor.getString(index) ?: displayName
                }
            }
        }
        return displayName
    }

    fun getFileSize(uri: Uri): Long {
        var size = 0L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (index >= 0) {
                    size = cursor.getLong(index)
                }
            }
        }
        return size
    }
}
