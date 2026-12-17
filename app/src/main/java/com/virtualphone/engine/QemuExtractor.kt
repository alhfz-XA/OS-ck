package com.virtualphone.engine

import android.content.Context
import com.virtualphone.utils.Constants
import com.virtualphone.utils.Logger
import java.io.File
import java.io.FileOutputStream

class QemuExtractor(private val context: Context) {

    val qemuDir: File
        get() = File(context.filesDir, Constants.QEMU_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    val qemuBinary: File
        get() = File(qemuDir, Constants.QEMU_BINARY_NAME)

    val biosFile: File
        get() = File(qemuDir, Constants.QEMU_BIOS_NAME)

    fun extractIfNeeded(): Result<File> {
        return try {
            val targetDir = qemuDir
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }

            if (!qemuBinary.exists() || qemuBinary.length() == 0L) {
                copyAssetToFile(
                    assetPath = "${Constants.QEMU_ASSETS_PATH}/${Constants.QEMU_BINARY_NAME}",
                    destFile = qemuBinary
                )
            }

            if (!biosFile.exists() || biosFile.length() == 0L) {
                copyAssetToFile(
                    assetPath = "${Constants.QEMU_ASSETS_PATH}/${Constants.QEMU_BIOS_NAME}",
                    destFile = biosFile
                )
            }

            // Berikan izin eksekusi (chmod +x) pada biner qemu-system-aarch64
            makeExecutable(qemuBinary)

            if (!qemuBinary.canExecute()) {
                return Result.failure(
                    IllegalStateException(
                        "Biner QEMU tidak bisa dieksekusi. Pastikan file ada di assets/qemu/ dan chmod +x berhasil."
                    )
                )
            }

            Logger.i("QemuExtractor", "QEMU siap di: ${qemuBinary.absolutePath}")
            Result.success(qemuBinary)
        } catch (e: Exception) {
            Logger.e("QemuExtractor", "Gagal mengekstrak aset QEMU", e)
            Result.failure(e)
        }
    }

    private fun copyAssetToFile(assetPath: String, destFile: File) {
        context.assets.open(assetPath).use { input ->
            FileOutputStream(destFile).use { output ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var bytesRead: Int
                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                }
                output.flush()
            }
        }
    }

    private fun makeExecutable(file: File) {
        file.setReadable(true, false)
        file.setExecutable(true, false)

        // Fallback chmod +x lewat shell jika dibutuhkan
        try {
            val process = ProcessBuilder("chmod", "+x", file.absolutePath)
                .redirectErrorStream(true)
                .start()
            process.waitFor()
        } catch (e: Exception) {
            Logger.w("QemuExtractor", "chmod +x shell fallback gagal: ${e.message}")
        }
    }
}
