/*
 * Copyright © 2026 anonymous
 * https://github.com/anonymous/gamechanger-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.peppedia.misc.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * The single chokepoint every purchase/subscription query flows through.
 *
 * PepPedia bills with Nitro IAP (`com.margelo.nitro.iap.HybridRnIap`) on top of
 * OpenIAP (`dev.hyo.openiap`). Both `getActiveSubscriptions` and
 * `getAvailablePurchases` (and therefore `hasActiveSubscriptions`, which just
 * checks the former for emptiness) end up in `HelpersKt.queryPurchases`, whose
 * billing callback maps `PurchaseDetails` -> `PurchaseAndroid` and resumes the
 * coroutine with the list. This listener is that callback: patching it to append
 * a fabricated active premium subscription unlocks every client-side gate at
 * once — the JS side sees `hasActiveSubscription == true`, the purchase lists
 * are non-empty, and the `unlockAllOnSubscribe` sync fires with the token.
 *
 * Bytecode: `public final`, params `(BillingResult, List)`.
 */
internal object QueryPurchasesResponseListenerFingerprint : Fingerprint(
    definingClass = "Ldev/hyo/openiap/helpers/HelpersKt\$queryPurchases\$2\$1;",
    name = "onQueryPurchasesResponse",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lcom/android/billingclient/api/BillingResult;",
        "Ljava/util/List;",
    ),
)