package com.virtualphone.guest

import android.content.Context
import android.net.Uri
import com.virtualphone.utils.FileUtils
import com.virtualphone.utils.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

class GuestImageManager(
    private val context: Context,
    private val validator: GuestImageValidator,
    private val storageManager: GuestStorageManager
) {

    suspend fun importFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        val fileName = FileUtils.getDisplayName(context, uri)
        if (!validator.isSupportedExtension(fileName)) {
            Logger.w("GuestImageManager", "Ekstensi file tidak didukung: $fileName")
            return@withContext null
        }

        val imagesDir = storageManager.getImagesDir()
        if (!imagesDir.exists()) imagesDir.mkdirs()

        return@withContext if (fileName.endsWith(".zip", ignoreCase = true)) {
            extractImageFromZip(uri, imagesDir)
        } else {
            copyRawImage(uri, imagesDir, fileName)
        }
    }

    private fun copyRawImage(uri: Uri, targetDir: File, fileName: String): String? {
        val destFile = File(targetDir, sanitizeFileName(fileName))
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    FileUtils.copyStream(input, output)
                }
            } ?: return null

            if (validator.isValidImageFile(destFile)) {
                Logger.i("GuestImageManager", "Image OS tersimpan: ${destFile.absolutePath}")
                destFile.absolutePath
            } else {
                destFile.delete()
                null
            }
        } catch (e: Exception) {
            Logger.e("GuestImageManager", "Gagal menyalin image OS", e)
            if (destFile.exists()) destFile.delete()
            null
        }
    }

    private fun extractImageFromZip(uri: Uri, targetDir: File): String? {
        return try {
            var extractedFile: File? = null
            context.contentResolver.openInputStream(uri)?.use { input ->
                ZipInputStream(input).use { zipInput ->
                    var entry = zipInput.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory && validator.isDiskImageExtension(entry.name)) {
                            val outName = sanitizeFileName(File(entry.name).name)
                            val outFile = File(targetDir, outName)
                            FileOutputStream(outFile).use { output ->
                                FileUtils.copyStream(zipInput, output)
                            }
                            if (validator.isValidImageFile(outFile)) {
                                extractedFile = outFile
                                break
                            } else {
                                outFile.delete()
                            }
                        }
                        zipInput.closeEntry()
                        entry = zipInput.nextEntry
                    }
                }
            }
            extractedFile?.absolutePath
        } catch (e: Exception) {
            Logger.e("GuestImageManager", "Gagal mengekstrak image dari ZIP", e)
            null
        }
    }

    private fun sanitizeFileName(name: String): String {
        return name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
    }
}
