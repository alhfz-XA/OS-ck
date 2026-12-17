package com.virtualphone.utils

object Constants {

    // Lokasi aset QEMU di dalam app/src/main/assets/qemu/
    const val QEMU_ASSETS_PATH = "qemu"
    const val QEMU_BINARY_NAME = "qemu-system-aarch64"
    const val QEMU_BIOS_NAME = "bios.bin"

    // Folder kerja di dalam filesDir internal aplikasi
    const val QEMU_DIR_NAME = "qemu"
    const val GUEST_IMAGES_DIR_NAME = "guest_images"
    const val SHARED_DIR_NAME = "shared"

    // Loopback lokal untuk display Guest OS (VNC internal)
    const val DEFAULT_VNC_HOST = "127.0.0.1"
    const val DEFAULT_VNC_PORT = 5900

    // Pilihan RAM Guest (MB)
    const val RAM_1GB_MB = 1024
    const val RAM_2GB_MB = 2048
    const val RAM_4GB_MB = 4096
    const val RAM_8GB_MB = 8192
}
