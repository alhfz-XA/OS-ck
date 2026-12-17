package com.virtualphone.engine

import java.io.File

class QemuArgsBuilder {

    fun build(config: VmConfig): List<String> {
        val args = mutableListOf<String>()

        // Arsitektur mesin virtual ARM64
        args.addAll(listOf("-M", "virt"))
        args.addAll(listOf("-cpu", "cortex-a57"))
        args.addAll(listOf("-smp", config.cpuCores.toString()))
        args.addAll(listOf("-m", config.ramMb.toString()))

        // BIOS / Firmware dari assets yang sudah diekstrak
        if (config.biosPath.isNotBlank() && File(config.biosPath).exists()) {
            args.addAll(listOf("-bios", config.biosPath))
        }

        // Disk image Guest OS (.img)
        if (config.diskImagePath.isNotBlank()) {
            val format = detectDiskFormat(config.diskImagePath)
            args.addAll(
                listOf(
                    "-drive",
                    "file=${config.diskImagePath},if=virtio,format=$format"
                )
            )
        }

        // Display & VNC loopback lokal agar bisa dirender di SurfaceView host
        val vncDisplayIndex = (config.vncPort - 5900).coerceAtLeast(0)
        args.addAll(listOf("-device", "virtio-gpu-pci"))
        args.addAll(listOf("-vnc", "${config.vncHost}:$vncDisplayIndex"))

        // Settings 1 - ROOT (hanya meneruskan flag kernel/property ke Guest OS, host tidak terpengaruh)
        if (config.rootEnabled) {
            args.addAll(listOf("-fw_cfg", "name=opt/virtualphone.root,string=1"))
        } else {
            args.addAll(listOf("-fw_cfg", "name=opt/virtualphone.root,string=0"))
        }

        // Settings 2 - INTERNET GUEST
        if (config.internetEnabled) {
            args.addAll(listOf("-netdev", "user,id=net0"))
            args.addAll(listOf("-device", "virtio-net-pci,netdev=net0"))
        } else {
            args.addAll(listOf("-nic", "none"))
        }

        // Settings 3 - CLIPBOARD & FILE SHARING
        if (config.clipboardSharingEnabled && config.sharedFolderPath.isNotBlank()) {
            val sharedDir = File(config.sharedFolderPath)
            if (!sharedDir.exists()) sharedDir.mkdirs()

            args.addAll(
                listOf(
                    "-fsdev",
                    "local,id=fsdev0,path=${sharedDir.absolutePath},security_model=mapped-xattr",
                    "-device",
                    "virtio-9p-pci,fsdev=fsdev0,mount_tag=hostshare"
                )
            )
        }

        // Settings 4 - SUARA & SENSOR
        if (config.audioSensorEnabled) {
            args.addAll(listOf("-audiodev", "none,id=snd0"))
            args.addAll(listOf("-device", "virtio-sound-pci,audiodev=snd0"))
        }

        // Input dasar agar Guest OS bisa menerima sentuhan/keyboard
        args.addAll(listOf("-device", "qemu-xhci"))
        args.addAll(listOf("-device", "usb-kbd"))
        args.addAll(listOf("-device", "usb-tablet"))

        // Nonaktifkan jendela GTK/SDL karena kita memakai SurfaceView Android
        args.add("-nographic")

        return args
    }

    private fun detectDiskFormat(path: String): String {
        return when {
            path.endsWith(".qcow2", ignoreCase = true) -> "qcow2"
            path.endsWith(".vmdk", ignoreCase = true) -> "vmdk"
            else -> "raw"
        }
    }
}
