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
val godModePatch = patch(
    name = "God mode",
    description = "Ultimate entitlement: forces Premium + subscribed + staff on every team and " +
        "unlocks all videos, clips, full events, stats, insights, scorekeeping and streaming. " +
        "Kills every access wall, paywall, green lock and blur — including the audience " +
        "authorization gates and direct member-flag reads that bypass the wall utility.",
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

        // The paid-tier check the reels/highlights and insights loaders read directly with the
        // raw access level (PLUS or PREMIUM). Force it true so those features never gate.
        IsPaidAccessLevelFingerprint.method.returnEarly(true)

        // Network user model: force Premium + subscribed so parsing/conversion paths that read
        // the network model directly also see a Premium, subscribed account.
        NetworkLoggedInUserGetAccessLevelFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/UserAccessLevel;->PREMIUM:" +
                "Lcom/gc/androdyssey/models/UserAccessLevel;",
        )
        NetworkLoggedInUserGetHasSubscriptionFingerprint.method.returnEarly(true)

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
        // Family-access gate: the video navigator routes to an AccessWall (blank screen) when
        // this is true. Force false so reels/highlights open the player directly.
        AccessStateRequiresFamilyAccessFingerprint.method.returnEarly(false)

        // Video tab reel/highlight section locks: the server sends a locked AccessState on these
        // DTOs and the section renderers compare it against UNLOCKED directly (bypassing
        // isLocked()). Force UNLOCKED so the green lock, the AccessWall redirect, and the blank
        // player all disappear. Body is `iget-object v0, accessState; return-object v0`; swap
        // the load for the UNLOCKED constant.
        GameHighlightReelDtoGetAccessStateFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/AccessState;->UNLOCKED:" +
                "Lcom/gc/androdyssey/models/AccessState;",
        )
        PlayerGameReelTileDtoGetAccessStateFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/AccessState;->UNLOCKED:" +
                "Lcom/gc/androdyssey/models/AccessState;",
        )

        // Insight thumbnail locks + blur: the per-insight green lock and the list truncation
        // are driven by these flags. Force them unlocked/unblurred.
        InsightWithClipsThumbnailLockedFingerprint.method.returnEarly(false)
        // isThumbnailLocked returns java.lang.Boolean (object), so returnEarly(false) does not
        // box correctly — swap the field load for Boolean.FALSE instead (the existing
        // return-object then yields FALSE).
        NetworkGameInsightThumbnailLockedFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;",
        )
        NetworkGameInsightBlurredFingerprint.method.returnEarly(false)
        GameRecapSentenceBlurredFingerprint.method.returnEarly(false)
        SeasonSummaryInsightBlurredFingerprint.method.returnEarly(false)
        GameStatsBlurredFingerprint.method.returnEarly(false)
        FeaturedSeasonStatsBlurredFingerprint.method.returnEarly(false)
        FeaturedSeasonStatsV2BlurredFingerprint.method.returnEarly(false)

        // --- Team-level entitlements (stats, spray charts, scorekeeping, streaming) ---
        // All eight getters are `iget-object v0, <field>; return-object v0`; swap the load
        // for the most permissive enum constant so every wall builder and gate comparison
        // (FANS / CONFIRMED_INDIVIDUAL / STAFF_ONLY checks) sees the top tier. Forcing both
        // the network DTO and the domain model also covers cached/offline AdminTeam copies.
        NetworkAdminTeamGetPaidAccessLevelFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/PaidAccessLevel;->PREMIUM:" +
                "Lcom/gc/androdyssey/models/PaidAccessLevel;",
        )
        NetworkAdminTeamGetStatAccessLevelFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/StatAccessLevel;->CONFIRMED_FULL:" +
                "Lcom/gc/androdyssey/models/StatAccessLevel;",
        )
        NetworkAdminTeamGetScorekeepingAccessLevelFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;" +
                "->CONFIRMED_MEMBERS:Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;",
        )
        NetworkAdminTeamGetStreamingAccessLevelFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/StreamingAccessLevel;" +
                "->CONFIRMED_MEMBERS:Lcom/gc/androdyssey/models/StreamingAccessLevel;",
        )
        AdminTeamGetPaidAccessLevelFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/PaidAccessLevel;->PREMIUM:" +
                "Lcom/gc/androdyssey/models/PaidAccessLevel;",
        )
        AdminTeamGetStatAccessLevelFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/StatAccessLevel;->CONFIRMED_FULL:" +
                "Lcom/gc/androdyssey/models/StatAccessLevel;",
        )
        AdminTeamGetScorekeepingAccessLevelFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;" +
                "->CONFIRMED_MEMBERS:Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;",
        )
        AdminTeamGetStreamingAccessLevelFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/StreamingAccessLevel;" +
                "->CONFIRMED_MEMBERS:Lcom/gc/androdyssey/models/StreamingAccessLevel;",
        )

        // --- Staff / coach role gates ---
        // isStaff() is `this == MANAGER`: force true so scorekeeping tools, coach view and
        // staff pickers treat the account as staff on every team. isFan() is `this == FAN`:
        // force false so restricted fan-only UI branches never trigger. Coregistry (official
        // scoring) staff access forced true as well.
        TeamAssociationIsStaffFingerprint.method.returnEarly(true)
        TeamAssociationIsFanFingerprint.method.returnEarly(false)
        CoregistryUserGetHasStaffAccessFingerprint.method.returnEarly(true)

        // --- Group-based staff role + video tab staff flags ---
        // TeamMemberKt.isStaff is `groups.contains(TeamGroup$Managers)` and feeds
        // TeamMember.isStaff(); the two video tabs also expose their own delegated staff
        // flag. Force all three true so staff-only UI renders everywhere.
        TeamMemberKtIsStaffFingerprint.method.returnEarly(true)
        EventVideoTabIsStaffFingerprint.method.returnEarly(true)
        TeamVideoTabIsStaffFingerprint.method.returnEarly(true)

        // --- Player game reel effective access ---
        // getAccess() is `rawAccessState ?: UNLOCKED`; a locked raw state passes through.
        // Swap the field load for UNLOCKED so both the null-guard branch and the fallthrough
        // yield UNLOCKED (iget-object and sget-object share the 21c width).
        PlayerGameReelGetAccessFingerprint.method.replaceInstruction(
            0,
            "sget-object v0, Lcom/gc/androdyssey/models/AccessState;->UNLOCKED:" +
                "Lcom/gc/androdyssey/models/AccessState;",
        )

        // --- Family-access flags on network DTOs (read directly by mappers) ---
        GameInsightsRequiresFamilyAccessFingerprint.method.returnEarly(false)
        GameRecapRequiresFamilyAccessFingerprint.method.returnEarly(false)
        GameStatsRequiresFamilyAccessFingerprint.method.returnEarly(false)
        SeasonSummaryRequiresFamilyAccessFingerprint.method.returnEarly(false)

        // --- Access-wall kill switch (other teams / other players) ---
        // Ltc/H a/b/c/d are entitlement checks (true = allowed): force all true so every
        // screen treats the account as fully entitled regardless of membership, age group
        // or team stat level. AccessWallState.d(feature) is the per-feature "wall required"
        // decision feeding team-home stats tabs, player profiles and the reel resolver:
        // force false so no wall or paywall tab ever renders.
        WallUtilHasAccessFingerprint.method.returnEarly(true)
        WallUtilIsEntitledFingerprint.method.returnEarly(true)
        WallUtilIsEntitledToLevelFingerprint.method.returnEarly(true)
        WallUtilShouldAllowFingerprint.method.returnEarly(true)
        AccessWallStateRequiresWallFingerprint.method.returnEarly(false)

        // --- Video playback authorization (other teams' clips & full events) ---
        // Clip gate: false => NotAuthorized => PlayerClip wall effect. Force true so taps
        // route straight to the UVP deeplink instead of the (now silent) wall fragment.
        ClipAudienceAuthorizedFingerprint.method.returnEarly(true)
        // Full-event gate: false => Jg/q locked marker => ArchiveVideo wall effect.
        // Jg/p.g is the only Jg/q producer, so this unlocks every archive video.
        FullEventAudienceAuthorizedFingerprint.method.returnEarly(true)

        // --- Direct AccessWallState.teamMemberFlag (field c) reads (god mode) ---
        // These sites iget-boolean the member-flag field directly, bypassing the forced
        // Ltc/H.* and AccessWallState.d methods. Swap each read for const/4 1 so the
        // following branch always takes the entitled path. Indices/registers verified
        // against the 2026.49 APK bytecode.
        CdN1EmitMemberFlagReadFingerprint.method.replaceInstruction(374, "const/4 v1, 1")
        MaterialInternalAOMemberFlagReadFingerprint.method.replaceInstruction(22, "const/4 v3, 1")
        ZgGAMemberFlagReadFingerprint.method.replaceInstruction(17, "const/4 v2, 1")
        LdtA0SMemberFlagReadFingerprint.method.replaceInstruction(80, "const/4 v2, 1")
        BmUEmitMemberFlagReadFingerprint.method.replaceInstruction(1196, "const/4 v2, 1")
        InfoComposeFragmentMemberFlagReadFingerprint.method.replaceInstruction(239, "const/4 v11, 1")
        KuUMemberFlagReadFingerprint.method.replaceInstruction(26, "const/4 v3, 1")
        TJBFInvokeMemberFlagReadFingerprint.method.replaceInstruction(247, "const/4 v2, 1")
        TJBFInvokeMemberFlagReadFingerprint.method.replaceInstruction(264, "const/4 v2, 1")
        TJBFInvokeMemberFlagReadFingerprint.method.replaceInstruction(281, "const/4 v2, 1")
    }
}
