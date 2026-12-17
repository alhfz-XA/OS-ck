package com.virtualphone.engine

data class VmConfig(
    val diskImagePath: String,
    val biosPath: String,
    val ramMb: Int,
    val cpuCores: Int,
    val rootEnabled: Boolean,
    val internetEnabled: Boolean,
    val clipboardSharingEnabled: Boolean,
    val audioSensorEnabled: Boolean,
    val vncHost: String = "127.0.0.1",
    val vncPort: Int = 5900,
    val sharedFolderPath: String = ""
)
