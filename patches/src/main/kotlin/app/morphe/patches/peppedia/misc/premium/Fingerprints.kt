/*
 * Copyright © 2026 anonymous
 * https://github.com/anonymous/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.peppedia.misc.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The single exit of PepPedia's active-subscription query.
 *
 * PepPedia bills with Nitro IAP (`com.margelo.nitro.iap.HybridRnIap`) on top of
 * OpenIAP (`dev.hyo.openiap`). JS calls `getActiveSubscriptions`, whose coroutine
 * (`OpenIapModule$getActiveSubscriptions$1$1.invokeSuspend`) runs
 * `HelpersKt.queryPurchases`, filters by the requested subscription ids, and maps
 * every remaining `PurchaseAndroid` through `BillingConvertersKt.toActiveSubscription`
 * into a final `ArrayList<ActiveSubscription>` (v5) that is returned as-is.
 * `hasActiveSubscriptions` simply delegates to this same Function2 and negates
 * `isEmpty()`, so appending a fabricated ActiveSubscription right before the final
 * `check-cast`/`return-object` unlocks every client-side entitlement gate at once —
 * after both the subscription-id filter and the ProductDetails cache check, so no
 * cached Play product is required for the fabricated SKU.
 *
 * Bytecode: `public final`, params `(Object)`, returns `Object`. Instruction 254 of
 * the 2.2.0 classes6.dex is `check-cast v5, Ljava/util/List;` followed by
 * `return-object v5`.
 */
internal object GetActiveSubscriptionsResponseFingerprint : Fingerprint(
    definingClass = "Ldev/hyo/openiap/OpenIapModule\$getActiveSubscriptions\$1\$1;",
    name = "invokeSuspend",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/Object;",
    ),
)