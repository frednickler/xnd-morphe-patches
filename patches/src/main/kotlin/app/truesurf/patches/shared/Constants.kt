package app.truesurf.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TRUE_SURF = Compatibility(
        name = "True Surf",
        packageName = "com.trueaxis.truesurf",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0099CC,
        targets = listOf(
            AppTarget(version = "1.2.32")
        )
    )
}
