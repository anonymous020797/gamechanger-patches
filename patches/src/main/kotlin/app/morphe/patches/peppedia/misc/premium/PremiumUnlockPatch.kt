/*
 * Copyright © 2026 anonymous
 * https://github.com/anonymous/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.peppedia.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val peppediaPremiumUnlockPatch = patch(
    name = "Premium Unlock",
    description = "Ultimate entitlement: fabricates active Premium subscriptions " +
        "(peppedia.pro.monthly and peppedia.pro.yearly, active and auto-renewing) at the " +
        "exit of getActiveSubscriptions, after the subscription-id filter, so " +
        "getActiveSubscriptions and hasActiveSubscriptions both report a paid account. " +
        "Unlocks unlimited protocols and inventory, the Half-Life Tracker, AI insights, " +
        "lab uploads/imports, the interaction checker, audit logs and every other " +
        "premium gate.",
) {
    compatibleWith(AppCompatibilities.PEPPEDIA)

    execute {
        // The single return path of the getActiveSubscriptions coroutine.
        // Instruction 254 is `check-cast v5, Ljava/util/List;` and 255 is
        // `return-object v5`; v5 holds the final ArrayList<ActiveSubscription>
        // (every purchase that survived the subscription-id filter has already
        // been mapped through BillingConvertersKt.toActiveSubscription). When
        // the list is empty (free account) append one fabricated ActiveSubscription
        // per real PepPedia SKU; when it is not empty (real subscriber) the block
        // is skipped and real purchases pass through untouched.
        //
        // The fabricated objects are built through
        // ActiveSubscription.Companion.fromJson(Map) — the library's own
        // deserializer. Only three keys are checkNotNull'd by fromJson
        // (isActive: Boolean, productId: String, transactionDate: Number); the
        // rest are nullable and filled with realistic Android-side values.
        // iOS-only keys (environmentIOS, expirationDateIOS, daysUntilExpirationIOS,
        // renewalInfoIOS) are intentionally omitted, mirroring what a real
        // Android purchase deserializes to. transactionDate goes through
        // Long.valueOf(String) to keep the block free of wide-register pairs.
        //
        // Temporary registers t0..t3 are allocated by the patcher into the
        // method's dead registers (v6+ are all dead at the return path); no
        // register expansion is required. Indices/registers verified against
        // the 2.2.0 classes6.dex bytecode.
        GetActiveSubscriptionsResponseFingerprint.method.addInstructions(
            254,
            """
                invoke-interface {v5}, Ljava/util/List;->isEmpty()Z
                move-result t0
                if-nez t0, :premium_unlock_done
                new-instance t1, Ljava/util/HashMap;
                invoke-direct {t1}, Ljava/util/HashMap;-><init>()V
                const-string t2, "isActive"
                sget-object t3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "productId"
                const-string t3, "peppedia.pro.monthly"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "transactionDate"
                const-string t3, "1735689600000"
                invoke-static {t3}, Ljava/lang/Long;->valueOf(Ljava/lang/String;)Ljava/lang/Long;
                move-result-object t3
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "autoRenewingAndroid"
                sget-object t3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "purchaseToken"
                const-string t3, "peppedia.premium-unlock.token"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "purchaseTokenAndroid"
                const-string t3, "peppedia.premium-unlock.token"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "transactionId"
                const-string t3, "PEPPEDIA-PREMIUM-UNLOCK"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "currentPlanId"
                const-string t3, "peppedia.pro.monthly"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "basePlanIdAndroid"
                const-string t3, "peppedia.pro.monthly"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "willExpireSoon"
                sget-object t3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                sget-object t3, Ldev/hyo/openiap/ActiveSubscription;->Companion:Ldev/hyo/openiap/ActiveSubscription${'$'}Companion;
                invoke-virtual {t3, t1}, Ldev/hyo/openiap/ActiveSubscription${'$'}Companion;->fromJson(Ljava/util/Map;)Ldev/hyo/openiap/ActiveSubscription;
                move-result-object t3
                invoke-interface {v5, t3}, Ljava/util/List;->add(Ljava/lang/Object;)Z
                new-instance t1, Ljava/util/HashMap;
                invoke-direct {t1}, Ljava/util/HashMap;-><init>()V
                const-string t2, "isActive"
                sget-object t3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "productId"
                const-string t3, "peppedia.pro.yearly"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "transactionDate"
                const-string t3, "1735689600000"
                invoke-static {t3}, Ljava/lang/Long;->valueOf(Ljava/lang/String;)Ljava/lang/Long;
                move-result-object t3
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "autoRenewingAndroid"
                sget-object t3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "purchaseToken"
                const-string t3, "peppedia.premium-unlock.token"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "purchaseTokenAndroid"
                const-string t3, "peppedia.premium-unlock.token"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "transactionId"
                const-string t3, "PEPPEDIA-PREMIUM-UNLOCK"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "currentPlanId"
                const-string t3, "peppedia.pro.yearly"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "basePlanIdAndroid"
                const-string t3, "peppedia.pro.yearly"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "willExpireSoon"
                sget-object t3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                sget-object t3, Ldev/hyo/openiap/ActiveSubscription;->Companion:Ldev/hyo/openiap/ActiveSubscription${'$'}Companion;
                invoke-virtual {t3, t1}, Ldev/hyo/openiap/ActiveSubscription${'$'}Companion;->fromJson(Ljava/util/Map;)Ldev/hyo/openiap/ActiveSubscription;
                move-result-object t3
                invoke-interface {v5, t3}, Ljava/util/List;->add(Ljava/lang/Object;)Z
                :premium_unlock_done
            """.trimIndent(),
        )
    }
}