package com.virtualphone.host

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import com.virtualphone.R

class BottomBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private val btnFolder: ImageButton
    private val btnStart: TextView
    private val btnGear: ImageButton
    private val btnFullscreen: ImageButton

    var onFolderClick: (() -> Unit)? = null
    var onStartClick: (() -> Unit)? = null
    var onGearClick: (() -> Unit)? = null
    var onFullscreenClick: (() -> Unit)? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.view_bottom_bar, this, true)

        btnFolder = findViewById(R.id.btnFolder)
        btnStart = findViewById(R.id.btnStart)
        btnGear = findViewById(R.id.btnGear)
        btnFullscreen = findViewById(R.id.btnFullscreen)

        btnFolder.setOnClickListener { onFolderClick?.invoke() }
        btnStart.setOnClickListener { onStartClick?.invoke() }
        btnGear.setOnClickListener { onGearClick?.invoke() }
        btnFullscreen.setOnClickListener { onFullscreenClick?.invoke() }
    }

    fun setStartButtonText(text: String) {
        btnStart.text = text
    }

    fun setControlsEnabled(enabled: Boolean) {
        btnFolder.isEnabled = enabled
        btnStart.isEnabled = enabled
        btnGear.isEnabled = enabled
        btnFullscreen.isEnabled = enabled
        alpha = if (enabled) 1f else 0.7f
    }
}
