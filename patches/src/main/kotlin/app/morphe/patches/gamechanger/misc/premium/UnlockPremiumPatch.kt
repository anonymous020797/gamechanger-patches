/*
 * Copyright © 2026 anonymous
 * https://github.com/anonymous/gamechanger-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gamechanger.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks GameChanger Premium: premium game recaps, clips and player stats, " +
        "and removes the paywall access gates from the video tabs.",
) {
    compatibleWith(AppCompatibilities.GAMECHANGER)

    execute {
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
        FeaturedSeasonStatsHasPremiumFingerprint.method.returnEarly(true)
    }
}
