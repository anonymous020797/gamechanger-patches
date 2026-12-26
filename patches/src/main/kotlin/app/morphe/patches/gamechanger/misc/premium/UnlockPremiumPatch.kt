/*
 * Copyright © 2026 anonymous
 * https://github.com/anonymous/gamechanger-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gamechanger.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks GameChanger Premium: forces the logged-in user to Premium with an " +
        "active subscription, and removes the paywall gates from recaps, clips, player stats " +
        "and the video tabs.",
) {
    compatibleWith(AppCompatibilities.GAMECHANGER)

    execute {
        // Domain user model: force Premium + subscribed so every read site sees it after login.
        // getAccessLevel's body is `iget-object v0, accessLevel; return-object v0`; swap the
        // load for the PREMIUM enum constant so the existing return-object yields PREMIUM.
        LoggedInUserGetAccessLevelFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/UserAccessLevel;->PREMIUM:" +
                "Lcom/gc/androdyssey/models/UserAccessLevel;",
        )
        LoggedInUserGetHasSubscriptionFingerprint.method.returnEarly(true)

        // Central entitlement: every premium feature checks this.
        IsPremiumAccessLevelFingerprint.method.returnEarly(true)

        // Video tab premium gates.
        TeamClipsHasPremiumAccessFingerprint.method.returnEarly(true)
        EventClipsHasPremiumAccessFingerprint.method.returnEarly(true)
        EventVideoTabHasPremiumAccessFingerprint.method.returnEarly(true)
        TeamVideoTabHasPremiumAccessFingerprint.method.returnEarly(true)

        // Per-item premium flags on network models.
        GameRecapRequiresPremiumFingerprint.method.returnEarly(false)
        GameStatsRequiresPremiumFingerprint.method.returnEarly(false)
        SeasonSummaryRequiresPremiumFingerprint.method.returnEarly(false)
        GameInsightsRequiresPremiumFingerprint.method.returnEarly(false)
        FeaturedSeasonStatsHasPremiumFingerprint.method.returnEarly(true)

        // Insights paywall: the server sends showPaywall per player entry and the UI compares
        // it against Boolean.TRUE. Force the getter to FALSE. Body is
        // `iget-object v0, showPaywall; return-object v0`; swap the load for Boolean.FALSE.
        PlayerInsightsEntryShowPaywallFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;",
        )

        // Story/reels paywall: every AccessState except UNLOCKED locks the feature.
        AccessStateIsLockedFingerprint.method.returnEarly(false)
    }
}
