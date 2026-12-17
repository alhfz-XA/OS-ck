package com.virtualphone.guest

import com.virtualphone.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.InetSocketAddress
import java.net.Socket

class GuestBootWatcher {

    private var watchJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    fun startWatching(
        host: String,
        port: Int,
        timeoutMs: Long = 20_000L,
        pollIntervalMs: Long = 500L,
        onBootReady: () -> Unit,
        onTimeout: () -> Unit
    ) {
        stopWatching()

        watchJob = scope.launch {
            val startTime = System.currentTimeMillis()
            while (isActive) {
                if (isPortOpen(host, port)) {
                    Logger.i("GuestBootWatcher", "Guest OS siap (port $host:$port aktif).")
                    onBootReady()
                    return@launch
                }

                if (System.currentTimeMillis() - startTime >= timeoutMs) {
                    Logger.w("GuestBootWatcher", "Batas waktu boot tercapai untuk $host:$port.")
                    onTimeout()
                    return@launch
                }

                delay(pollIntervalMs)
            }
        }
    }

    fun stopWatching() {
        watchJob?.cancel()
        watchJob = null
    }

    private fun isPortOpen(host: String, port: Int): Boolean {
        return try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port), 400)
                true
            }
        } catch (_: Exception) {
            false
        }
    }
}
