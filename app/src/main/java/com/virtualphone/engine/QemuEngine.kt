package com.virtualphone.engine

import com.virtualphone.guest.GuestBootWatcher
import com.virtualphone.utils.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class QemuEngine(
    private val extractor: QemuExtractor,
    private val argsBuilder: QemuArgsBuilder,
    private val processManager: QemuProcessManager,
    private val displayRenderer: DisplayRenderer,
    private val bootWatcher: GuestBootWatcher
) {

    private val _state = MutableStateFlow<VmState>(VmState.Idle)
    val state: StateFlow<VmState> = _state.asStateFlow()

    init {
        processManager.onProcessExited = { exitCode ->
            bootWatcher.stopWatching()
            displayRenderer.disconnect()
            if (_state.value !is VmState.Stopping && _state.value !is VmState.Idle) {
                if (exitCode == 0) {
                    _state.value = VmState.Idle
                } else {
                    _state.value = VmState.Error("QEMU berhenti (kode keluar: $exitCode)")
                }
            } else {
                _state.value = VmState.Idle
            }
        }
    }

    suspend fun start(config: VmConfig) {
        if (_state.value is VmState.Running || _state.value is VmState.Starting) {
            Logger.w("QemuEngine", "VM sudah berjalan atau sedang booting.")
            return
        }

        _state.value = VmState.Extracting

        val binaryResult = withContext(Dispatchers.IO) {
            extractor.extractIfNeeded()
        }

        val binaryFile = binaryResult.getOrElse { error ->
            _state.value = VmState.Error(error.message ?: "Gagal mengekstrak QEMU dari assets.")
            return
        }

        _state.value = VmState.Starting
        val args = argsBuilder.build(config)

        val startResult = withContext(Dispatchers.IO) {
            processManager.start(
                binaryFile = binaryFile,
                args = args,
                workingDir = extractor.qemuDir
            )
        }

        startResult.onSuccess {
            displayRenderer.connect(config.vncHost, config.vncPort)
            bootWatcher.startWatching(
                host = config.vncHost,
                port = config.vncPort,
                onBootReady = {
                    if (processManager.isRunning()) {
                        _state.value = VmState.Running
                    }
                },
                onTimeout = {
                    if (processManager.isRunning()) {
                        _state.value = VmState.Running
                    }
                }
            )
        }.onFailure { error ->
            _state.value = VmState.Error(error.message ?: "Gagal menjalankan proses QEMU.")
        }
    }

    fun stop() {
        if (_state.value is VmState.Idle) return
        _state.value = VmState.Stopping
        bootWatcher.stopWatching()
        displayRenderer.disconnect()
        processManager.stop()
        _state.value = VmState.Idle
    }
}
