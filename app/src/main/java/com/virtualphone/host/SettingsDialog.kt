package com.virtualphone.host

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import com.virtualphone.R

class SettingsDialog(
    context: Context,
    private val viewModel: SettingsViewModel,
    private val bottomBarHeightPx: Int
) : Dialog(context) {

    // Settings 1 - ROOT (default ON, hijau di atas)
    private lateinit var toggleRoot: FrameLayout
    private lateinit var knobRoot: View

    // Settings 2 - INTERNET GUEST (default ON, hijau di atas)
    private lateinit var toggleInternet: FrameLayout
    private lateinit var knobInternet: View

    // Settings 3 - CLIPBOARD & FILE SHARING (default OFF, merah di bawah)
    private lateinit var toggleClipboard: FrameLayout
    private lateinit var knobClipboard: View

    // Settings 4 - SUARA & SENSOR (default OFF, hitam di tengah)
    private lateinit var toggleAudioSensor: FrameLayout
    private lateinit var knobAudioSensor: View

    // Settings 5 - RAM GUEST (OPTION 1..4)
    private lateinit var option1: TextView
    private lateinit var option2: TextView
    private lateinit var option3: TextView
    private lateinit var option4: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_settings)

        window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setGravity(Gravity.BOTTOM or Gravity.START)
            clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            val params = attributes
            params.width = WindowManager.LayoutParams.MATCH_PARENT
            params.height = WindowManager.LayoutParams.WRAP_CONTENT
            params.y = bottomBarHeightPx
            attributes = params
        }

        setCanceledOnTouchOutside(true)

        bindViews()
        setupListeners()
        renderState()
    }

    private fun bindViews() {
        toggleRoot = findViewById(R.id.toggleRoot)
        knobRoot = findViewById(R.id.knobRoot)

        toggleInternet = findViewById(R.id.toggleInternet)
        knobInternet = findViewById(R.id.knobInternet)

        toggleClipboard = findViewById(R.id.toggleClipboard)
        knobClipboard = findViewById(R.id.knobClipboard)

        toggleAudioSensor = findViewById(R.id.toggleAudioSensor)
        knobAudioSensor = findViewById(R.id.knobAudioSensor)

        option1 = findViewById(R.id.btnOption1)
        option2 = findViewById(R.id.btnOption2)
        option3 = findViewById(R.id.btnOption3)
        option4 = findViewById(R.id.btnOption4)
    }

    private fun setupListeners() {
        toggleRoot.setOnClickListener {
            viewModel.toggleRoot()
            renderState()
        }

        toggleInternet.setOnClickListener {
            viewModel.toggleInternet()
            renderState()
        }

        toggleClipboard.setOnClickListener {
            viewModel.toggleClipboardSharing()
            renderState()
        }

        toggleAudioSensor.setOnClickListener {
            viewModel.toggleAudioSensor()
            renderState()
        }

        option1.setOnClickListener { selectRam(1024) }
        option2.setOnClickListener { selectRam(2048) }
        option3.setOnClickListener { selectRam(4096) }
        option4.setOnClickListener { selectRam(8192) }
    }

    private fun selectRam(ramMb: Int) {
        if (!viewModel.isRamOptionSupported(ramMb)) {
            Toast.makeText(
                context,
                "RAM HP asli tidak mencukupi untuk ${ramMb / 1024}GB.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        viewModel.setRamMb(ramMb)
        renderState()
    }

    private fun renderState() {
        val state = viewModel.getCurrentSettings()

        // Settings 1: ON = hijau di atas, OFF = merah di bawah
        updateVerticalToggle(
            knob = knobRoot,
            isOn = state.rootEnabled,
            onColorRes = R.drawable.bg_knob_green,
            offColorRes = R.drawable.bg_knob_red,
            offGravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        )

        // Settings 2: ON = hijau di atas, OFF = merah di bawah
        updateVerticalToggle(
            knob = knobInternet,
            isOn = state.internetEnabled,
            onColorRes = R.drawable.bg_knob_green,
            offColorRes = R.drawable.bg_knob_red,
            offGravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        )

        // Settings 3: ON = hijau di atas, OFF = merah di bawah (default OFF)
        updateVerticalToggle(
            knob = knobClipboard,
            isOn = state.clipboardSharingEnabled,
            onColorRes = R.drawable.bg_knob_green,
            offColorRes = R.drawable.bg_knob_red,
            offGravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        )

        // Settings 4: ON = hijau di atas, OFF = hitam di tengah (default OFF)
        updateVerticalToggle(
            knob = knobAudioSensor,
            isOn = state.audioSensorEnabled,
            onColorRes = R.drawable.bg_knob_green,
            offColorRes = R.drawable.bg_knob_black,
            offGravity = Gravity.CENTER
        )

        // Settings 5: OPTION 1 (1GB), OPTION 2 (2GB), OPTION 3 (4GB), OPTION 4 (8GB)
        renderRamOption(option1, 1024, state.ramMb)
        renderRamOption(option2, 2048, state.ramMb)
        renderRamOption(option3, 4096, state.ramMb)
        renderRamOption(option4, 8192, state.ramMb)
    }

    private fun updateVerticalToggle(
        knob: View,
        isOn: Boolean,
        onColorRes: Int,
        offColorRes: Int,
        offGravity: Int
    ) {
        val params = knob.layoutParams as FrameLayout.LayoutParams
        if (isOn) {
            params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            knob.setBackgroundResource(onColorRes)
        } else {
            params.gravity = offGravity
            knob.setBackgroundResource(offColorRes)
        }
        knob.layoutParams = params
    }

    private fun renderRamOption(view: TextView, ramMb: Int, selectedRamMb: Int) {
        val supported = viewModel.isRamOptionSupported(ramMb)
        val isSelected = ramMb == selectedRamMb

        if (isSelected) {
            view.setBackgroundResource(R.drawable.bg_option_selected)
            view.setTextColor(Color.BLACK)
        } else {
            view.setBackgroundResource(R.drawable.bg_option_unselected)
            view.setTextColor(if (supported) Color.WHITE else Color.GRAY)
        }

        view.alpha = if (supported) 1.0f else 0.45f
    }
}
