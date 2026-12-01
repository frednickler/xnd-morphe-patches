package app.swellnet.patches.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.cloneMutable
import app.swellnet.patches.shared.Constants.COMPATIBILITY_SWELLNET

/**
 * Swellnet Premium Unlock (com.app.swellnet 5.3.1)
 *
 * Unlocks premium surf forecasts and camera access for Swellnet.
 * Swellnet uses RevenueCat via the React Native bridge. Since the Hermes JS
 * bundle is compiled, we patch RevenueCat directly in Java.
 *
 * 1. CustomerInfoFactory.buildCustomerInfo(JSONObject...): Injects fake "Swellnet Pro"
 *    entitlements and subscription objects into any raw JSON response.
 * 2. CommonKt entry points: Intercepts getCustomerInfo, getOfferings, restorePurchases,
 *    logIn, logOut, syncPurchases, syncAttributesAndOfferingsIfNeeded, canMakePayments,
 *    purchasePackage, purchaseProduct, and purchaseSubscriptionOption to immediately
 *    return active Swellnet Pro entitlements and valid offerings.
 */
@Suppress("unused")
val swellnetPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Swellnet Pro / Premium surf forecasts, high-definition camera feeds, and removes ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SWELLNET)

    execute {
        // 1. Hook CustomerInfoFactory.buildCustomerInfo(HTTPResult) and buildCustomerInfo(JSONObject)
        val buildCustomerInfoSmali = { bodyReg: String ->
            """
            const-string v0, "subscriber"
            invoke-virtual {$bodyReg, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
            move-result-object v0
            if-nez v0, :morphe_has_sub_root

            new-instance v0, Lorg/json/JSONObject;
            invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
            const-string v3, "subscriber"
            invoke-virtual {$bodyReg, v3, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            :morphe_has_sub_root
            const-string v3, "is_sandbox"
            const/4 v1, 0x0
            invoke-virtual {v0, v3, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

            const-string v3, "entitlements"
            invoke-virtual {v0, v3}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
            move-result-object v3
            if-nez v3, :morphe_has_ent

            new-instance v3, Lorg/json/JSONObject;
            invoke-direct {v3}, Lorg/json/JSONObject;-><init>()V
            const-string v4, "entitlements"
            invoke-virtual {v0, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            :morphe_has_ent
            new-instance v4, Lorg/json/JSONObject;
            invoke-direct {v4}, Lorg/json/JSONObject;-><init>()V

            const-string v5, "expires_date"
            const-string v1, "2099-01-01T00:00:00Z"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "product_identifier"
            const-string v1, "swellnet_pro_yearly"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "purchase_date"
            const-string v1, "2024-01-01T00:00:00Z"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "Swellnet Pro"
            invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "pro"
            invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "premium"
            invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v3, "subscriptions"
            invoke-virtual {v0, v3}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
            move-result-object v3
            if-nez v3, :morphe_has_sub

            new-instance v3, Lorg/json/JSONObject;
            invoke-direct {v3}, Lorg/json/JSONObject;-><init>()V
            const-string v4, "subscriptions"
            invoke-virtual {v0, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            :morphe_has_sub
            new-instance v4, Lorg/json/JSONObject;
            invoke-direct {v4}, Lorg/json/JSONObject;-><init>()V

            const-string v5, "expires_date"
            const-string v1, "2099-01-01T00:00:00Z"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "purchase_date"
            const-string v1, "2024-01-01T00:00:00Z"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "original_purchase_date"
            const-string v1, "2024-01-01T00:00:00Z"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "store"
            const-string v1, "play_store"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "ownership_type"
            const-string v1, "PURCHASED"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "period_type"
            const-string v1, "normal"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "store_transaction_id"
            const-string v1, "swellnet_tx_001"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "product_plan_identifier"
            const-string v1, "swellnet_pro_yearly"
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v5, "is_sandbox"
            const/4 v1, 0x0
            invoke-virtual {v4, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

            const-string v5, "swellnet_pro_yearly"
            invoke-virtual {v3, v5, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            const-string v3, "active_entitlements"
            invoke-virtual {{$bodyReg}, v3}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;
            move-result-object v3
            if-nez v3, :morphe_has_active

            new-instance v3, Lorg/json/JSONArray;
            invoke-direct {v3}, Lorg/json/JSONArray;-><init>()V
            const-string v4, "active_entitlements"
            invoke-virtual {{$bodyReg}, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

            :morphe_has_active
            const-string v4, "Swellnet Pro"
            invoke-virtual {v3, v4}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

            const-string v4, "pro"
            invoke-virtual {v3, v4}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

            :morphe_skip
            """.trimIndent()
        }

        CustomerInfoFactoryBuildFingerprint.method.addInstructionsWithLabels(0, buildCustomerInfoSmali("p1"))

        BuildHttpResultFingerprint.method.addInstructionsWithLabels(
            0,
            """
            invoke-virtual {p1}, Lcom/revenuecat/purchases/common/networking/HTTPResult;->getBody()Lorg/json/JSONObject;
            move-result-object p1
            ${buildCustomerInfoSmali("p1")}
            """.trimIndent()
        )

        // Helper lambda to construct fake RevenueCat CustomerInfo Map response
        val buildFakeCustomerInfoSmali = { onResultReg: String ->
            """
            # 1. entMap
            new-instance v1, Ljava/util/HashMap;
            invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

            const-string v0, "identifier"
            const-string v2, "Swellnet Pro"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "isActive"
            sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "willRenew"
            sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "periodType"
            const-string v2, "NORMAL"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "latestPurchaseDate"
            const-string v2, "2024-01-01T00:00:00Z"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "originalPurchaseDate"
            const-string v2, "2024-01-01T00:00:00Z"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "expirationDate"
            const-string v2, "2099-01-01T00:00:00Z"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "store"
            const-string v2, "PLAY_STORE"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "productIdentifier"
            const-string v2, "swellnet_pro_yearly"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "productPlanIdentifier"
            const-string v2, "swellnet_pro_yearly"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "isSandbox"
            sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "ownershipType"
            const-string v2, "PURCHASED"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "verification"
            const-string v2, "VERIFIED"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            # 2. entitlementsGroupMap
            new-instance v2, Ljava/util/HashMap;
            invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

            const-string v0, "Swellnet Pro"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "pro"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "premium"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            # 3. allActiveMap
            new-instance v3, Ljava/util/HashMap;
            invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

            const-string v0, "all"
            invoke-virtual {v3, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "active"
            invoke-virtual {v3, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "verification"
            const-string v2, "VERIFIED"
            invoke-virtual {v3, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            # 4. subList
            new-instance v4, Ljava/util/ArrayList;
            invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

            const-string v0, "swellnet_pro_yearly"
            invoke-virtual {v4, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

            # 5. subInfoMap
            new-instance v2, Ljava/util/HashMap;
            invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

            const-string v0, "productIdentifier"
            const-string v1, "swellnet_pro_yearly"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "purchaseDate"
            const-string v1, "2024-01-01T00:00:00Z"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "originalPurchaseDate"
            const-string v1, "2024-01-01T00:00:00Z"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "expirationDate"
            const-string v1, "2099-01-01T00:00:00Z"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "store"
            const-string v1, "PLAY_STORE"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "isSandbox"
            sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "ownershipType"
            const-string v1, "PURCHASED"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "periodType"
            const-string v1, "NORMAL"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "storeTransactionId"
            const-string v1, "swellnet_tx_001"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            # 6. subscriptionsByProductIdentifier
            new-instance v6, Ljava/util/HashMap;
            invoke-direct {v6}, Ljava/util/HashMap;-><init>()V

            const-string v0, "swellnet_pro_yearly"
            invoke-virtual {6, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            # 7. mainMap
            new-instance v5, Ljava/util/HashMap;
            invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

            const-string v0, "entitlements"
            invoke-virtual {v5, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "activeSubscriptions"
            invoke-virtual {v5, v0, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "allPurchasedProductIdentifiers"
            invoke-virtual {v5, v0, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "subscriptionsByProductIdentifier"
            invoke-virtual {v5, v0, v6}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "latestExpirationDate"
            const-string v1, "2099-01-01T00:00:00Z"
            invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "firstSeen"
            const-string v1, "2024-01-01T00:00:00Z"
            invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "originalAppUserId"
            const-string v1, "swellnet_user"
            invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "requestDate"
            const-string v1, "2024-01-01T00:00:00Z"
            invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "managementURL"
            const-string v1, "https://swellnet.com"
            invoke-virtual {v5, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            invoke-interface {$onResultReg}, Lcom/revenuecat/purchases/hybridcommon/OnResult;->onReceived(Ljava/util/Map;)V
            return-void
            """.trimIndent()
        }

        val buildFakeOfferingsSmali = { onResultReg: String ->
            """
            # 1. productMap (v1)
            new-instance v1, Ljava/util/HashMap;
            invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

            const-string v0, "identifier"
            const-string v2, "swellnet_pro_yearly"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "description"
            const-string v2, "Swellnet Pro Yearly Subscription"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "title"
            const-string v2, "Swellnet Pro"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "price"
            const-wide/16 v2, 0x0
            invoke-static {v2, v3}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
            move-result-object v2
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "priceString"
            const-string v2, "$0.00"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "currencyCode"
            const-string v2, "AUD"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "productCategory"
            const-string v2, "SUBSCRIPTION"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "productType"
            const-string v2, "AUTO_RENEWABLE_SUBSCRIPTION"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            # 2. packageMap (v2)
            new-instance v2, Ljava/util/HashMap;
            invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

            const-string v0, "identifier"
            const-string v3, "${'$'}rc_annual"
            invoke-virtual {2, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "packageType"
            const-string v3, "ANNUAL"
            invoke-virtual {2, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "product"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "offeringIdentifier"
            const-string v3, "default"
            invoke-virtual {2, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            # 3. pkgList (v3)
            new-instance v3, Ljava/util/ArrayList;
            invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V
            invoke-virtual {v3, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

            # 4. offeringMap (v4)
            new-instance v4, Ljava/util/HashMap;
            invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

            const-string v0, "identifier"
            const-string v1, "default"
            invoke-virtual {v4, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "serverDescription"
            const-string v1, "Swellnet Pro"
            invoke-virtual {v4, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "availablePackages"
            invoke-virtual {v4, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "annual"
            invoke-virtual {v4, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            # 5. allOfferingsMap (v3)
            new-instance v3, Ljava/util/HashMap;
            invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

            const-string v0, "default"
            invoke-virtual {v3, v0, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            # 6. mainOfferingsMap (v5)
            new-instance v5, Ljava/util/HashMap;
            invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

            const-string v0, "all"
            invoke-virtual {v5, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "current"
            invoke-virtual {v5, v0, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            invoke-interface {$onResultReg}, Lcom/revenuecat/purchases/hybridcommon/OnResult;->onReceived(Ljava/util/Map;)V
            return-void
            """.trimIndent()
        }

        // 2. CommonKt.getCustomerInfo(OnResult)
        val origGetCustomerInfo = GetCustomerInfoBridgeFingerprint.method
        val expandedGetCustomerInfo = origGetCustomerInfo.cloneMutable(additionalRegisters = 4)
        GetCustomerInfoBridgeFingerprint.classDef.methods.apply {
            remove(origGetCustomerInfo)
            add(expandedGetCustomerInfo)
        }
        expandedGetCustomerInfo.addInstructionsWithLabels(0, buildFakeCustomerInfoSmali("p0"))

        // 3. CommonKt.restorePurchases(OnResult)
        val origRestore = RestorePurchasesBridgeFingerprint.method
        val expandedRestore = origRestore.cloneMutable(additionalRegisters = 4)
        RestorePurchasesBridgeFingerprint.classDef.methods.apply {
            remove(origRestore)
            add(expandedRestore)
        }
        expandedRestore.addInstructionsWithLabels(0, buildFakeCustomerInfoSmali("p0"))

        // 4. CommonKt.logIn(String, OnResult)
        val origLogIn = LogInBridgeFingerprint.method
        val expandedLogIn = origLogIn.cloneMutable(additionalRegisters = 4)
        LogInBridgeFingerprint.classDef.methods.apply {
            remove(origLogIn)
            add(expandedLogIn)
        }
        expandedLogIn.addInstructionsWithLabels(0, buildFakeCustomerInfoSmali("p1"))

        // 5. CommonKt.logOut(OnResult)
        val origLogOut = LogOutBridgeFingerprint.method
        val expandedLogOut = origLogOut.cloneMutable(additionalRegisters = 4)
        LogOutBridgeFingerprint.classDef.methods.apply {
            remove(origLogOut)
            add(expandedLogOut)
        }
        expandedLogOut.addInstructionsWithLabels(0, buildFakeCustomerInfoSmali("p0"))

        // 6. CommonKt.syncPurchases(OnResult)
        val origSync = SyncPurchasesBridgeFingerprint.method
        val expandedSync = origSync.cloneMutable(additionalRegisters = 4)
        SyncPurchasesBridgeFingerprint.classDef.methods.apply {
            remove(origSync)
            add(expandedSync)
        }
        expandedSync.addInstructionsWithLabels(0, buildFakeCustomerInfoSmali("p0"))

        // 7. CommonKt.getOfferings(OnResult)
        val origGetOfferings = GetOfferingsBridgeFingerprint.method
        val expandedGetOfferings = origGetOfferings.cloneMutable(additionalRegisters = 4)
        GetOfferingsBridgeFingerprint.classDef.methods.apply {
            remove(origGetOfferings)
            add(expandedGetOfferings)
        }
        expandedGetOfferings.addInstructionsWithLabels(0, buildFakeOfferingsSmali("p0"))

        // 8. CommonKt.syncAttributesAndOfferingsIfNeeded(OnResult)
        val origSyncAttributes = SyncAttributesBridgeFingerprint.method
        val expandedSyncAttributes = origSyncAttributes.cloneMutable(additionalRegisters = 4)
        SyncAttributesBridgeFingerprint.classDef.methods.apply {
            remove(origSyncAttributes)
            add(expandedSyncAttributes)
        }
        expandedSyncAttributes.addInstructionsWithLabels(0, buildFakeOfferingsSmali("p0"))

        // 9. CommonKt.getCurrentOfferingForPlacement(String, OnNullableResult)
        val origGetCurrentOffering = GetCurrentOfferingForPlacementBridgeFingerprint.method
        val expandedGetCurrentOffering = origGetCurrentOffering.cloneMutable(additionalRegisters = 4)
        GetCurrentOfferingForPlacementBridgeFingerprint.classDef.methods.apply {
            remove(origGetCurrentOffering)
            add(expandedGetCurrentOffering)
        }
        expandedGetCurrentOffering.addInstructionsWithLabels(
            0,
            """
            # Build offeringMap in v4 and pass to onReceived
            new-instance v1, Ljava/util/HashMap;
            invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

            const-string v0, "identifier"
            const-string v2, "swellnet_pro_yearly"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "description"
            const-string v2, "Swellnet Pro Yearly Subscription"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "title"
            const-string v2, "Swellnet Pro"
            invoke-virtual {v1, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            new-instance v2, Ljava/util/HashMap;
            invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

            const-string v0, "identifier"
            const-string v3, "${'$'}rc_annual"
            invoke-virtual {2, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "packageType"
            const-string v3, "ANNUAL"
            invoke-virtual {2, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "product"
            invoke-virtual {2, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "offeringIdentifier"
            const-string v3, "default"
            invoke-virtual {2, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            new-instance v3, Ljava/util/ArrayList;
            invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V
            invoke-virtual {v3, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

            new-instance v4, Ljava/util/HashMap;
            invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

            const-string v0, "identifier"
            const-string v1, "default"
            invoke-virtual {v4, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "serverDescription"
            const-string v1, "Swellnet Pro"
            invoke-virtual {v4, v0, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "availablePackages"
            invoke-virtual {v4, v0, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v0, "annual"
            invoke-virtual {v4, v0, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            invoke-interface {p1, v4}, Lcom/revenuecat/purchases/hybridcommon/OnNullableResult;->onReceived(Ljava/lang/Object;)V
            return-void
            """.trimIndent()
        )

        // 10. CommonKt.canMakePayments(Context, List, OnResultAny)
        val origCanMakePayments = CanMakePaymentsBridgeFingerprint.method
        val expandedCanMakePayments = origCanMakePayments.cloneMutable(additionalRegisters = 2)
        CanMakePaymentsBridgeFingerprint.classDef.methods.apply {
            remove(origCanMakePayments)
            add(expandedCanMakePayments)
        }
        expandedCanMakePayments.addInstructionsWithLabels(
            0,
            """
            sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-interface {p2, v0}, Lcom/revenuecat/purchases/hybridcommon/OnResultAny;->onReceived(Ljava/lang/Object;)V
            return-void
            """.trimIndent()
        )

        // 11. CommonKt.purchasePackage(...)
        val origPurchasePkg = PurchasePackageBridgeFingerprint.method
        val expandedPurchasePkg = origPurchasePkg.cloneMutable(additionalRegisters = 4)
        PurchasePackageBridgeFingerprint.classDef.methods.apply {
            remove(origPurchasePkg)
            add(expandedPurchasePkg)
        }
        expandedPurchasePkg.addInstructionsWithLabels(0, buildFakeCustomerInfoSmali("p6"))

        // 12. CommonKt.purchaseProduct(...)
        val origPurchaseProd = PurchaseProductBridgeFingerprint.method
        val expandedPurchaseProd = origPurchaseProd.cloneMutable(additionalRegisters = 4)
        PurchaseProductBridgeFingerprint.classDef.methods.apply {
            remove(origPurchaseProd)
            add(expandedPurchaseProd)
        }
        expandedPurchaseProd.addInstructionsWithLabels(0, buildFakeCustomerInfoSmali("p8"))

        // 13. CommonKt.purchaseSubscriptionOption(...)
        val origPurchaseSubOpt = PurchaseSubscriptionOptionBridgeFingerprint.method
        val expandedPurchaseSubOpt = origPurchaseSubOpt.cloneMutable(additionalRegisters = 4)
        PurchaseSubscriptionOptionBridgeFingerprint.classDef.methods.apply {
            remove(origPurchaseSubOpt)
            add(expandedPurchaseSubOpt)
        }
        expandedPurchaseSubOpt.addInstructionsWithLabels(0, buildFakeCustomerInfoSmali("p7"))
    }
}
