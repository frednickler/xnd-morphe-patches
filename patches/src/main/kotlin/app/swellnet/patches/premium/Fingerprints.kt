package app.swellnet.patches.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Fingerprint for `com.revenuecat.purchases.common.CustomerInfoFactory.buildCustomerInfo()`.
 * This method takes the raw JSONObject from the RevenueCat backend and parses it into a
 * CustomerInfo object that is eventually bridged to React Native. By hooking here, we can
 * inject fake entitlements before parsing begins.
 */
object CustomerInfoFactoryBuildFingerprint : Fingerprint(
    returnType = "Lcom/revenuecat/purchases/CustomerInfo;",
    parameters = listOf(
        "Lorg/json/JSONObject;",
        "Ljava/util/Date;",
        "Lcom/revenuecat/purchases/VerificationResult;",
        "Lcom/revenuecat/purchases/CustomerInfoOriginalSource;",
        "Z"
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("body"),
        string("verificationResult"),
        string("originalSource"),
        string("subscriber")
    )
)
