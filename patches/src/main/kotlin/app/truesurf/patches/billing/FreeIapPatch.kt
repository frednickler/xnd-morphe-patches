package app.truesurf.patches.billing

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.util.returnEarly
import app.truesurf.patches.shared.Constants.COMPATIBILITY_TRUE_SURF

val trueSurfFreeIapPatch = bytecodePatch(
    name = "Free IAP",
    description = "Unlocks all in-app purchases for free.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TRUE_SURF)

    dependsOn(
        rawResourcePatch(
            name = "Free IAP Native Verifier Bypass",
            description = "Bypasses server verification in libtrueaxis.so so purchases complete instantly.",
            default = true
        ) {
            compatibleWith(COMPATIBILITY_TRUE_SURF)

            execute {
                val libFile = runCatching { get("lib/arm64-v8a/libtrueaxis.so", true) }.getOrNull()
                if (libFile != null && libFile.exists()) {
                    val bytes = libFile.readBytes()
                    val patches = listOf(
                        // IAPManager::Update(float) @ 0x3f6238..0x3f6258 (9 ARM64 instructions):
                        //   0x3f6238: mov  x0, x19          (E00313AA) - this (IAPManager*)
                        //   0x3f623c: mov  x1, x23          (E10317AA) - productId ([x19, #0xa0])
                        //   0x3f6240: mov  x2, xzr          (E2031FAA) - expTimeStr = nullptr
                        //   0x3f6244: mov  w3, #0x423f      (E3478852) - clams low 16 bits
                        //   0x3f6248: movk w3, #0xf, lsl#16 (E301A072) - w3 = 999,999 (0x000f423f)
                        //   0x3f624c: mov  w4, #1           (24008052) - perfectStormTokens = 1
                        //   0x3f6250: bl   0x3f5918         (B2FDFF97) - IAPManager::VerifyIAPPurchaseSuccess (PC-rel -0x938)
                        //   0x3f6254: nop                   (1F2003D5)
                        //   0x3f6258: b    0x3f629c         (11000014) - shared cleanup str wzr, [x19, #0x88] (PC-rel +0x44)
                        "686A40F9E00314AAE10315AAE203162AE30317AAE4031F2AE503182AE80300F9B6720594" to
                        "E00313AAE10317AAE2031FAAE3478852E301A07224008052B2FDFF971F2003D511000014",
                        // PlayerProfile::IsSubscribedToPerfectStorm
                        "FD7BBEA9F30B00F9FD030091F30300AAA8EB099468CA41F9F30300AA09A14429" to
                        "20008052C0035FD6FD030091F30300AAA8EB099468CA41F9F30300AA09A14429",
                        // PlayerProfile::IsSubscribedToFrequentFlyer
                        "FD7BBEA9F30B00F9FD030091F30300AA6DEB099468BE41F9F30300AA09A14429" to
                        "20008052C0035FD6FD030091F30300AA6DEB099468BE41F9F30300AA09A14429"
                    )

                    var patchedAny = false
                    for ((verifyHex, replaceHex) in patches) {
                        val verifyBytes = hexBytes(verifyHex)
                        val replaceBytes = hexBytes(replaceHex)
                        val offset = indexOfBytes(bytes, verifyBytes)
                        if (offset != -1) {
                            replaceBytes.copyInto(bytes, offset)
                            patchedAny = true
                            println("Successfully patched libtrueaxis.so at offset 0x${offset.toString(16)}")
                        } else {
                            println("Warning: Target verify pattern in libtrueaxis.so not found or already patched: $verifyHex")
                        }
                    }
                    if (patchedAny) {
                        libFile.writeBytes(bytes)
                    }
                }
            }
        }
    )

    execute {
        IsStoreActiveFingerprint.method.returnEarly(true)

        BillingOnPurchaseFingerprint.method.addInstructions(
            0, """
            const-string v0, "morphe-token"
            const-string v1, "com.trueaxis.truesurf"
            const/4 v2, 0x0
            invoke-static {p1, v0, v1, v2}, Lcom/trueaxis/cLib/TrueaxisLib;->billingPurchaseSuccess(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            return-void
        """.trimIndent()
        )

        BillingOnUpgradeFingerprint.method.addInstructions(
            0, """
            const-string v0, "morphe-token"
            const-string v1, "com.trueaxis.truesurf"
            const/4 v2, 0x0
            invoke-static {p1, v0, v1, v2}, Lcom/trueaxis/cLib/TrueaxisLib;->billingPurchaseSuccess(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            return-void
        """.trimIndent()
        )

        BillingRestoreOnePurchaseFingerprint.method.addInstructions(
            0, """
            const-string v0, "morphe-token"
            const-string v1, "com.trueaxis.truesurf"
            const/4 v2, 0x0
            invoke-static {p1, v0, v1, v2}, Lcom/trueaxis/cLib/TrueaxisLib;->billingPurchaseSuccess(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            return-void
        """.trimIndent()
        )

        BillingRestorePurchasesFingerprint.method.addInstructions(
            0, """
            invoke-static {}, Lcom/trueaxis/cLib/TrueaxisLib;->billingNothingToRestore()V
            return-void
        """.trimIndent()
        )
    }
}

private fun hexBytes(hex: String): ByteArray {
    return ByteArray(hex.length / 2) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
}

private fun indexOfBytes(haystack: ByteArray, needle: ByteArray): Int {
    for (i in 0..haystack.size - needle.size) {
        var match = true
        for (j in needle.indices) {
            if (haystack[i + j] != needle[j]) {
                match = false
                break
            }
        }
        if (match) return i
    }
    return -1
}
