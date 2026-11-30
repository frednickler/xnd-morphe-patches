package app.truesurf.patches.billing

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.returnEarly
import app.truesurf.patches.shared.Constants.COMPATIBILITY_TRUE_SURF

val trueSurfFreeIapPatch = bytecodePatch(
    name = "Free IAP",
    description = "Unlocks all in-app purchases for free.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TRUE_SURF)

    execute {
        IsStoreActiveFingerprint.method.returnEarly(true)

        BillingOnPurchaseFingerprint.method.addInstructions(
            0, """
            const-string v0, "morphe-token"
            const-string v1, "com.trueaxis.truesurf"
            const/4 v2, 0x0
            invoke-static {p1, v0, v1, v2}, Lcom/trueaxis/cLib/TrueaxisLib;->billingPurchaseSuccess(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            invoke-static {p1, v0, v1, v2}, Lcom/trueaxis/cLib/TrueaxisLib;->billingVerifyReceipt(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            return-void
        """.trimIndent()
        )

        BillingOnUpgradeFingerprint.method.addInstructions(
            0, """
            const-string v0, "morphe-token"
            const-string v1, "com.trueaxis.truesurf"
            const/4 v2, 0x0
            invoke-static {p1, v0, v1, v2}, Lcom/trueaxis/cLib/TrueaxisLib;->billingPurchaseSuccess(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            invoke-static {p1, v0, v1, v2}, Lcom/trueaxis/cLib/TrueaxisLib;->billingVerifyReceipt(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            return-void
        """.trimIndent()
        )

        BillingRestoreOnePurchaseFingerprint.method.addInstructions(
            0, """
            const-string v0, "morphe-token"
            const-string v1, "com.trueaxis.truesurf"
            const/4 v2, 0x0
            invoke-static {p1, v0, v1, v2}, Lcom/trueaxis/cLib/TrueaxisLib;->billingPurchaseSuccess(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            invoke-static {p1, v0, v1, v2}, Lcom/trueaxis/cLib/TrueaxisLib;->billingVerifyReceipt(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
            return-void
        """.trimIndent()
        )

        BillingRestorePurchasesFingerprint.method.addInstructions(
            0, """
            invoke-static {}, Lcom/trueaxis/cLib/TrueaxisLib;->VerifyCompleted()V
            return-void
        """.trimIndent()
        )
    }
}
