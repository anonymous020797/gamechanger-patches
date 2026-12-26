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
    description = "Ultimate entitlement: fabricates an active Premium subscription " +
        "(com.peppedia.pro.yearly, PURCHASED, auto-renewing) inside the OpenIAP purchase " +
        "query callback, so getActiveSubscriptions, getAvailablePurchases and " +
        "hasActiveSubscriptions all report a paid account. Unlocks unlimited protocols " +
        "and inventory, the Half-Life Tracker, AI insights, lab uploads/imports, the " +
        "interaction checker, audit logs and every other premium gate, and fires the " +
        "unlockAllOnSubscribe server sync with the fabricated token.",
) {
    compatibleWith(AppCompatibilities.PEPPEDIA)

    execute {
        // The OK-path resume of the billing callback. Instruction 30 is
        // `check-cast v0, Ljava/util/List;` (v0 = the mapped ArrayList of
        // PurchaseAndroid); insert right after it so v0 is already typed for
        // the isEmpty/add calls. When the real list is empty (free account),
        // append a fully-formed Premium subscription purchase; when it is not
        // empty (real subscriber) the block is skipped and the real purchases
        // pass through untouched.
        //
        // The fabricated PurchaseAndroid is built through its own
        // Companion.fromJson(Map) factory so the block stays small: keys are
        // the JSON field names fromJson reads (id/ids/isAutoRenewing/platform/
        // productId/purchaseState/quantity/transactionDate/transactionId +
        // the optional platform extras). platform="android" and
        // purchaseState="purchased" are the serialized enum names its
        // Companion.fromJson switches accept.
        //
        // Temporary registers t0..t3 are allocated by the patcher into the
        // method's dead registers (verified: t0->v3 scratch, map->v1, key->v2,
        // value->v5 with the wide pair v5/v6 for the transactionDate double);
        // no register expansion is required. p0 stays intact for the
        // continuation read that follows the block. Indices/registers verified
        // against the 2.2.0 classes6.dex bytecode.
        QueryPurchasesResponseListenerFingerprint.method.addInstructions(
            31,
            """
                check-cast v0, Ljava/util/ArrayList;
                invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z
                move-result t0
                if-eqz t0, :premium_unlock_done
                new-instance t1, Ljava/util/HashMap;
                invoke-direct {t1}, Ljava/util/HashMap;-><init>()V
                const-string t2, "id"
                const-string t3, "PEPPEDIA-PREMIUM-UNLOCK"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "ids"
                const-string t3, "PEPPEDIA-PREMIUM-UNLOCK"
                invoke-static {t3}, Lkotlin/collections/CollectionsKt;->listOf(Ljava/lang/Object;)Ljava/util/List;
                move-result-object t3
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "isAcknowledgedAndroid"
                sget-object t3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "isAutoRenewing"
                sget-object t3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "autoRenewingAndroid"
                sget-object t3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "packageNameAndroid"
                const-string t3, "org.peppedia.peppedia"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "platform"
                const-string t3, "android"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "productId"
                const-string t3, "com.peppedia.pro.yearly"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "purchaseState"
                const-string t3, "purchased"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "purchaseToken"
                const-string t3, "peppedia.premium-unlock.token"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "currentPlanId"
                const-string t3, "com.peppedia.pro.yearly"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "quantity"
                const/4 t3, 0x1
                invoke-static {t3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object t3
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "transactionDate"
                const-wide t3, 0x4279b76daa800000L
                invoke-static {t3}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;
                move-result-object t3
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                const-string t2, "transactionId"
                const-string t3, "PEPPEDIA-PREMIUM-UNLOCK"
                invoke-interface {t1, t2, t3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                sget-object t3, Ldev/hyo/openiap/PurchaseAndroid;->Companion:Ldev/hyo/openiap/PurchaseAndroid${'$'}Companion;
                invoke-virtual {t3, t1}, Ldev/hyo/openiap/PurchaseAndroid${'$'}Companion;->fromJson(Ljava/util/Map;)Ldev/hyo/openiap/PurchaseAndroid;
                move-result-object t3
                invoke-virtual {v0, t3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                :premium_unlock_done
            """.trimIndent(),
        )
    }
}