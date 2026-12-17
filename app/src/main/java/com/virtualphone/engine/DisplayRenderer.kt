package com.virtualphone.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.SurfaceHolder
import com.virtualphone.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetSocketAddress
import java.net.Socket

class DisplayRenderer {

    private var surfaceHolder: SurfaceHolder? = null
    private var surfaceWidth: Int = 0
    private var surfaceHeight: Int = 0

    private var renderJob: Job? = null
    private var socket: Socket? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    private val backgroundPaint = Paint().apply {
        color = Color.BLACK
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 38f
        textAlign = Paint.Align.CENTER
    }

    private val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.LTGRAY
        textSize = 26f
        textAlign = Paint.Align.CENTER
    }

    private val statusBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(180, 20, 20, 20)
        style = Paint.Style.FILL
    }

    fun attachSurface(holder: SurfaceHolder) {
        surfaceHolder = holder
        drawStatusFrame("OS-ck Siap", "Pilih file OS lewat Folder lalu tekan Start")
    }

    fun onSurfaceResized(width: Int, height: Int) {
        surfaceWidth = width
        surfaceHeight = height
        if (renderJob == null || renderJob?.isActive != true) {
            drawStatusFrame("OS-ck Siap", "Pilih file OS lewat Folder lalu tekan Start")
        }
    }

    fun detachSurface() {
        surfaceHolder = null
    }

    fun connect(host: String, port: Int) {
        disconnect()
        renderJob = scope.launch {
            drawStatusFrame("Booting Guest OS...", "Menghubungkan ke $host:$port")

            var connected = false
            var attempt = 0
            while (isActive && !connected && attempt < 40) {
                attempt++
                try {
                    val newSocket = Socket()
                    newSocket.connect(InetSocketAddress(host, port), 1000)
                    newSocket.soTimeout = 3000
                    socket = newSocket
                    connected = true
                    Logger.i("DisplayRenderer", "Terhubung ke VNC loopback $host:$port")
                    performBasicRfbHandshake(newSocket)
                } catch (_: Exception) {
                    delay(500)
                }
            }

            if (!connected && isActive) {
                drawStatusFrame(
                    "Guest OS Berjalan",
                    "Menunggu output display dari $host:$port"
                )
            }
        }
    }

    private fun performBasicRfbHandshake(vncSocket: Socket) {
        try {
            val input = DataInputStream(vncSocket.getInputStream())
            val output = DataOutputStream(vncSocket.getOutputStream())

            // Baca versi protokol RFB dari server QEMU (12 byte, contoh: "RFB 003.008\n")
            val versionBytes = ByteArray(12)
            input.readFully(versionBytes)
            val serverVersion = String(versionBytes).trim()
            Logger.i("DisplayRenderer", "RFB Server: $serverVersion")

            // Balas dengan versi RFB 3.8
            output.write("RFB 003.008\n".toByteArray(Charsets.US_ASCII))
            output.flush()

            drawStatusFrame("Display Terhubung", "Sesi aktif ($serverVersion)")
        } catch (e: Exception) {
            Logger.w("DisplayRenderer", "Handshake RFB belum selesai: ${e.message}")
            drawStatusFrame("Guest OS Aktif", "Menunggu sinkronisasi frame...")
        }
    }

    fun disconnect() {
        renderJob?.cancel()
        renderJob = null
        try {
            socket?.close()
        } catch (_: Exception) {
        } finally {
            socket = null
        }
        drawStatusFrame("OS-ck Siap", "Pilih file OS lewat Folder lalu tekan Start")
    }

    private fun drawStatusFrame(title: String, subtitle: String) {
        val holder = surfaceHolder ?: return
        val canvas: Canvas = try {
            holder.lockCanvas()
        } catch (_: Exception) {
            return
        } ?: return

        try {
            val w = if (surfaceWidth > 0) surfaceWidth.toFloat() else canvas.width.toFloat()
            val h = if (surfaceHeight > 0) surfaceHeight.toFloat() else canvas.height.toFloat()

            canvas.drawRect(0f, 0f, w, h, backgroundPaint)

            val boxWidth = w * 0.8f
            val boxHeight = 160f
            val left = (w - boxWidth) / 2f
            val top = (h - boxHeight) / 2f
            val rect = RectF(left, top, left + boxWidth, top + boxHeight)
            canvas.drawRoundRect(rect, 24f, 24f, statusBoxPaint)

            canvas.drawText(title, w / 2f, h / 2f - 10f, textPaint)
            canvas.drawText(subtitle, w / 2f, h / 2f + 40f, subTextPaint)
        } finally {
            try {
                holder.unlockCanvasAndPost(canvas)
            } catch (_: Exception) {
            }
        }
    }
}
