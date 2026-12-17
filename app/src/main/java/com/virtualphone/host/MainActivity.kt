package com.virtualphone.host

import android.net.Uri
import android.os.Bundle
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.virtualphone.R
import com.virtualphone.di.AppModule
import com.virtualphone.engine.VmState
import com.virtualphone.utils.Logger
import com.virtualphone.utils.PermissionHelper
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var guestSurfaceView: SurfaceView
    private lateinit var bottomBarView: BottomBarView
    private lateinit var fullscreenManager: FullscreenManager
    private lateinit var filePickerHelper: FilePickerHelper
    private lateinit var settingsViewModel: SettingsViewModel
    private var settingsDialog: SettingsDialog? = null

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { handleSelectedOsFile(it) }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (!allGranted) {
            Toast.makeText(
                this,
                "Izin penyimpanan diperlukan untuk memuat file OS.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        AppModule.init(applicationContext)
        settingsViewModel = SettingsViewModel(
            settingsRepository = AppModule.settingsRepository,
            compatibilityChecker = AppModule.compatibilityChecker
        )

        guestSurfaceView = findViewById(R.id.guestSurfaceView)
        bottomBarView = findViewById(R.id.bottomBarView)
        fullscreenManager = FullscreenManager(this, bottomBarView)
        filePickerHelper = FilePickerHelper(this)

        setupSurface()
        setupBottomBar()
        observeVmState()

        if (!PermissionHelper.hasStoragePermissions(this)) {
            PermissionHelper.requestStoragePermissions(permissionLauncher)
        }

        // Ketuk layar 2x untuk keluar dari mode Fullscreen (karena Pin Bawah tersembunyi)
        guestSurfaceView.setOnClickListener {
            if (fullscreenManager.isFullscreen()) {
                fullscreenManager.exitFullscreen()
            }
        }
    }

    private fun setupSurface() {
        guestSurfaceView.holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) {
                AppModule.displayRenderer.attachSurface(holder)
            }

            override fun surfaceChanged(
                holder: SurfaceHolder,
                format: Int,
                width: Int,
                height: Int
            ) {
                AppModule.displayRenderer.onSurfaceResized(width, height)
            }

            override fun surfaceDestroyed(holder: SurfaceHolder) {
                AppModule.displayRenderer.detachSurface()
            }
        })
    }

    private fun setupBottomBar() {
        // 1. Folder: pilih file OS (.img / .zip / ROM)
        bottomBarView.onFolderClick = {
            filePickerHelper.openOsFilePicker(filePickerLauncher)
        }

        // 2. Start: nyalakan atau hentikan Guest OS
        bottomBarView.onStartClick = {
            toggleVmState()
        }

        // 3. Gear: buka Panel Settings popup di atas layar Guest OS
        bottomBarView.onGearClick = {
            openSettingsPanel()
        }

        // 4. X: Full Screen (Pin Bawah hilang, layar 100% milik Guest OS)
        bottomBarView.onFullscreenClick = {
            fullscreenManager.enterFullscreen()
        }
    }

    private fun handleSelectedOsFile(uri: Uri) {
        lifecycleScope.launch {
            try {
                val resultPath = AppModule.guestImageManager.importFromUri(uri)
                if (resultPath != null) {
                    settingsViewModel.setGuestImagePath(resultPath)
                    Toast.makeText(
                        this@MainActivity,
                        "OS siap: ${filePickerHelper.getFileName(uri)}",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Format file OS tidak valid (.img / .zip).",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Logger.e("MainActivity", "Gagal memuat file OS", e)
                Toast.makeText(
                    this@MainActivity,
                    "Gagal memuat OS: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun toggleVmState() {
        val currentState = AppModule.qemuEngine.state.value
        if (currentState is VmState.Running || currentState is VmState.Starting) {
            AppModule.qemuEngine.stop()
            return
        }

        val config = AppModule.vmConfigFactory.create(settingsViewModel.getCurrentSettings())
        if (config.diskImagePath.isBlank()) {
            Toast.makeText(
                this,
                "Pilih file OS (.img / .zip) lewat tombol Folder dulu.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        lifecycleScope.launch {
            AppModule.qemuEngine.start(config)
        }
    }

    private fun openSettingsPanel() {
        if (settingsDialog?.isShowing == true) {
            settingsDialog?.dismiss()
            return
        }
        settingsDialog = SettingsDialog(
            context = this,
            viewModel = settingsViewModel,
            bottomBarHeightPx = bottomBarView.height
        ).also { dialog ->
            dialog.show()
        }
    }

    private fun observeVmState() {
        lifecycleScope.launch {
            AppModule.qemuEngine.state.collectLatest { state ->
                when (state) {
                    is VmState.Idle -> bottomBarView.setStartButtonText("Start")
                    is VmState.Extracting -> bottomBarView.setStartButtonText("Prep...")
                    is VmState.Starting -> bottomBarView.setStartButtonText("Boot...")
                    is VmState.Running -> bottomBarView.setStartButtonText("Stop")
                    is VmState.Stopping -> bottomBarView.setStartButtonText("Stop...")
                    is VmState.Error -> {
                        bottomBarView.setStartButtonText("Start")
                        Toast.makeText(this@MainActivity, state.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        settingsDialog?.dismiss()
        AppModule.qemuEngine.stop()
        super.onDestroy()
    }
}
