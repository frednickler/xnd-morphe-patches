package app.swellnet.patches.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.swellnet.patches.shared.Constants.COMPATIBILITY_SWELLNET

/**
 * Swellnet Premium Unlock (com.app.swellnet 5.3.1)
 *
 * Unlocks premium surf forecasts and camera access for Swellnet.
 * Swellnet uses RevenueCat via the React Native bridge. Since the Hermes JS
 * bundle is compiled, we patch RevenueCat directly in Java.
 *
 * Specifically, we hook `CustomerInfoFactory.buildCustomerInfo(JSONObject...)`
 * which parses the backend JSON response. We inject our fake entitlement
 * "Swellnet Pro" into `subscriber.entitlements` directly on the `JSONObject`
 * before parsing so RevenueCat and React Native treat the user as a Pro
 * subscriber.
 */
@Suppress("unused")
val swellnetPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Swellnet Pro / Premium surf forecasts, high-definition camera feeds, and removes ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SWELLNET)

    execute {
        CustomerInfoFactoryBuildFingerprint.method.addInstructionsWithLabels(
            0,
            """
            const-string v11, "subscriber"
            invoke-virtual {p1, v11}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
            move-result-object v11
            if-nez v11, :morphe_skip
            
            const-string v12, "entitlements"
            invoke-virtual {v11, v12}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
            move-result-object v12
            if-nez v12, :morphe_has_ent
            
            new-instance v12, Lorg/json/JSONObject;
            invoke-direct {v12}, Lorg/json/JSONObject;-><init>()V
            const-string v13, "entitlements"
            invoke-virtual {v11, v13, v12}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            
            :morphe_has_ent
            new-instance v13, Lorg/json/JSONObject;
            invoke-direct {v13}, Lorg/json/JSONObject;-><init>()V
            const-string v11, "expires_date"
            const-string v9, "2099-01-01T00:00:00Z"
            invoke-virtual {v13, v11, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            const-string v11, "product_identifier"
            const-string v9, "morphe_pro"
            invoke-virtual {v13, v11, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            const-string v11, "purchase_date"
            const-string v9, "2024-01-01T00:00:00Z"
            invoke-virtual {v13, v11, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            
            const-string v11, "Swellnet Pro"
            invoke-virtual {v12, v11, v13}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            const-string v11, "pro"
            invoke-virtual {v12, v11, v13}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            const-string v11, "premium"
            invoke-virtual {v12, v11, v13}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            
            const-string v11, "subscriber"
            invoke-virtual {p1, v11}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
            move-result-object v11
            const-string v12, "subscriptions"
            invoke-virtual {v11, v12}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
            move-result-object v12
            if-nez v12, :morphe_has_sub
            new-instance v12, Lorg/json/JSONObject;
            invoke-direct {v12}, Lorg/json/JSONObject;-><init>()V
            const-string v9, "subscriptions"
            invoke-virtual {v11, v9, v12}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            :morphe_has_sub
            const-string v11, "swellnet_pro_yearly"
            invoke-virtual {v12, v11, v13}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
            
            :morphe_skip
            """.trimIndent()
        )
    }
}
