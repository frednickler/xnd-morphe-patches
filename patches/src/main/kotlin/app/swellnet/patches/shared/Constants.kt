package app.swellnet.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SWELLNET = Compatibility(
        name = "Swellnet",
        packageName = "com.app.swellnet",
        // Swellnet 5.3.1 is distributed as a multi-split XAPK bundle
        // (base APK + config.arm64_v8a.apk + config.xxhdpi.apk + locale splits).
        apkFileType = ApkFileType.XAPK,
        // Brand cyan (#57C1CC) from adaptive icon background & splash screen.
        appIconColor = 0x57C1CC,
        targets = listOf(
            AppTarget(version = "5.3.1"),
        ),
    )
}
