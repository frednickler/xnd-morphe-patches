package app.truesurf.patches.billing

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object BillingOnPurchaseFingerprint : Fingerprint(
    definingClass = "Lcom/trueaxis/googleIAP/GoogleBillingHelper;",
    name = "billingOnPurchase",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;", "I")
)

object BillingOnUpgradeFingerprint : Fingerprint(
    definingClass = "Lcom/trueaxis/googleIAP/GoogleBillingHelper;",
    name = "billingOnUpgrade",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;")
)

object BillingRestoreOnePurchaseFingerprint : Fingerprint(
    definingClass = "Lcom/trueaxis/googleIAP/GoogleBillingHelper;",
    name = "billingRestoreOnePurchase",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;")
)

object BillingRestorePurchasesFingerprint : Fingerprint(
    definingClass = "Lcom/trueaxis/googleIAP/GoogleBillingHelper;",
    name = "billingRestorePurchases",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("I")
)

object IsStoreActiveFingerprint : Fingerprint(
    definingClass = "Lcom/trueaxis/googleIAP/GoogleBillingHelper;",
    name = "IsStoreActive",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList()
)
