package com.virtualphone.engine

import com.virtualphone.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

class QemuProcessManager {

    private var process: Process? = null
    private var outputJob: Job? = null
    private val logScope = CoroutineScope(Dispatchers.IO)

    var onProcessExited: ((exitCode: Int) -> Unit)? = null

    fun start(binaryFile: File, args: List<String>, workingDir: File): Result<Unit> {
        if (isRunning()) {
            return Result.failure(IllegalStateException("Proses QEMU sudah berjalan."))
        }

        return try {
            val command = ArrayList<String>(args.size + 1)
            command.add(binaryFile.absolutePath)
            command.addAll(args)

            Logger.i("QemuProcessManager", "Menjalankan: ${command.joinToString(" ")}")

            val builder = ProcessBuilder(command)
                .directory(workingDir)
                .redirectErrorStream(true)

            val startedProcess = builder.start()
            process = startedProcess

            outputJob = logScope.launch {
                try {
                    BufferedReader(InputStreamReader(startedProcess.inputStream)).use { reader ->
                        var line: String?
                        while (reader.readLine().also { line = it } != null) {
                            Logger.d("QEMU", line ?: "")
                        }
                    }
                } catch (e: Exception) {
                    Logger.w("QemuProcessManager", "Stream output QEMU berhenti: ${e.message}")
                } finally {
                    val exitCode = try {
                        startedProcess.waitFor()
                    } catch (_: InterruptedException) {
                        -1
                    }
                    Logger.i("QemuProcessManager", "Proses QEMU keluar dengan kode: $exitCode")
                    if (process === startedProcess) {
                        process = null
                    }
                    onProcessExited?.invoke(exitCode)
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Logger.e("QemuProcessManager", "Gagal menjalankan QEMU via ProcessBuilder", e)
            Result.failure(e)
        }
    }

    fun stop() {
        val current = process ?: return
        try {
            current.destroy()
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                if (current.isAlive) {
                    current.destroyForcibly()
                }
            }
        } catch (e: Exception) {
            Logger.w("QemuProcessManager", "Gagal menghentikan proses QEMU: ${e.message}")
        } finally {
            outputJob?.cancel()
            outputJob = null
            process = null
        }
    }

    fun isRunning(): Boolean {
        val current = process ?: return false
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            current.isAlive
        } else {
            try {
                current.exitValue()
                false
            } catch (_: IllegalThreadStateException) {
                true
            }
        }
    }
}
