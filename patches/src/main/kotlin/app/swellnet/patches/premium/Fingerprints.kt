package app.swellnet.patches.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Fingerprint for `com.revenuecat.purchases.common.CustomerInfoFactory.buildCustomerInfo(HTTPResult)`.
 */
object BuildHttpResultFingerprint : Fingerprint(
    returnType = "Lcom/revenuecat/purchases/CustomerInfo;",
    parameters = listOf(
        "Lcom/revenuecat/purchases/common/networking/HTTPResult;"
    )
)

/**
 * Fingerprint for `com.revenuecat.purchases.common.CustomerInfoFactory.buildCustomerInfo(JSONObject...)`.
 */
object CustomerInfoFactoryBuildFingerprint : Fingerprint(
    returnType = "Lcom/revenuecat/purchases/CustomerInfo;",
    parameters = listOf(
        "Lorg/json/JSONObject;",
        "Ljava/util/Date;",
        "Lcom/revenuecat/purchases/VerificationResult;",
        "Lcom/revenuecat/purchases/CustomerInfoOriginalSource;",
        "Z"
    )
)

/**
 * Fingerprints for `com.revenuecat.purchases.hybridcommon.CommonKt` entry points.
 */
object GetCustomerInfoBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "getCustomerInfo" }
)

object RestorePurchasesBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "restorePurchases" }
)

object LogInBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "logIn" }
)

object LogOutBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "logOut" }
)

object SyncPurchasesBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "syncPurchases" }
)

object SyncAttributesBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "syncAttributesAndOfferingsIfNeeded" }
)

object GetOfferingsBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/hybridcommon/OnResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "getOfferings" }
)

object GetCurrentOfferingForPlacementBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/revenuecat/purchases/hybridcommon/OnNullableResult;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "getCurrentOfferingForPlacement" }
)

object CanMakePaymentsBridgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/util/List;", "Lcom/revenuecat/purchases/hybridcommon/OnResultAny;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "canMakePayments" }
)

object PurchasePackageBridgeFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "purchasePackage" && method.parameters.size == 7 }
)

object PurchaseProductBridgeFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "purchaseProduct" && method.parameters.size == 9 }
)

object PurchaseSubscriptionOptionBridgeFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    custom = { method, _ -> method.name == "purchaseSubscriptionOption" && method.parameters.size == 8 }
)
