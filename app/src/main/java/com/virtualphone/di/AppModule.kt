package com.virtualphone.di

import android.content.Context
import com.virtualphone.data.SettingsRepository
import com.virtualphone.data.VmPreferences
import com.virtualphone.engine.DisplayRenderer
import com.virtualphone.engine.QemuArgsBuilder
import com.virtualphone.engine.QemuEngine
import com.virtualphone.engine.QemuExtractor
import com.virtualphone.engine.QemuProcessManager
import com.virtualphone.engine.VmConfigFactory
import com.virtualphone.guest.GuestBootWatcher
import com.virtualphone.guest.GuestImageManager
import com.virtualphone.guest.GuestImageValidator
import com.virtualphone.guest.GuestStorageManager
import com.virtualphone.resources.CompatibilityChecker
import com.virtualphone.resources.HardwareManager
import com.virtualphone.resources.RamCalculator
import com.virtualphone.resources.StorageCalculator

object AppModule {

    private var initialized = false

    lateinit var preferences: VmPreferences
        private set
    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var hardwareManager: HardwareManager
        private set
    lateinit var ramCalculator: RamCalculator
        private set
    lateinit var storageCalculator: StorageCalculator
        private set
    lateinit var compatibilityChecker: CompatibilityChecker
        private set

    lateinit var guestStorageManager: GuestStorageManager
        private set
    lateinit var guestImageValidator: GuestImageValidator
        private set
    lateinit var guestImageManager: GuestImageManager
        private set
    lateinit var guestBootWatcher: GuestBootWatcher
        private set

    lateinit var qemuExtractor: QemuExtractor
        private set
    lateinit var qemuArgsBuilder: QemuArgsBuilder
        private set
    lateinit var qemuProcessManager: QemuProcessManager
        private set
    lateinit var displayRenderer: DisplayRenderer
        private set
    lateinit var vmConfigFactory: VmConfigFactory
        private set
    lateinit var qemuEngine: QemuEngine
        private set

    fun init(context: Context) {
        if (initialized) return
        val appContext = context.applicationContext

        preferences = VmPreferences(appContext)
        settingsRepository = SettingsRepository(preferences)

        hardwareManager = HardwareManager(appContext)
        ramCalculator = RamCalculator(hardwareManager)
        storageCalculator = StorageCalculator(appContext)
        compatibilityChecker = CompatibilityChecker(
            hardwareManager = hardwareManager,
            ramCalculator = ramCalculator,
            storageCalculator = storageCalculator
        )

        guestStorageManager = GuestStorageManager(appContext)
        guestImageValidator = GuestImageValidator()
        guestImageManager = GuestImageManager(
            context = appContext,
            validator = guestImageValidator,
            storageManager = guestStorageManager
        )
        guestBootWatcher = GuestBootWatcher()

        qemuExtractor = QemuExtractor(appContext)
        qemuArgsBuilder = QemuArgsBuilder()
        qemuProcessManager = QemuProcessManager()
        displayRenderer = DisplayRenderer()
        vmConfigFactory = VmConfigFactory(
            hardwareManager = hardwareManager,
            compatibilityChecker = compatibilityChecker,
            qemuDir = qemuExtractor.qemuDir,
            sharedDir = guestStorageManager.getSharedDir()
        )
        qemuEngine = QemuEngine(
            extractor = qemuExtractor,
            argsBuilder = qemuArgsBuilder,
            processManager = qemuProcessManager,
            displayRenderer = displayRenderer,
            bootWatcher = guestBootWatcher
        )

        initialized = true
    }
}
