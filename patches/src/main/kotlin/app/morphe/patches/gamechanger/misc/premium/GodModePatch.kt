/*
 * Copyright © 2026 anonymous
 * https://github.com/anonymous/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gamechanger.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val godModePatch = patch(
    name = "God mode",
    description = "Ultimate entitlement: forces Premium + subscribed and optionally staff on every team and " +
        "unlocks all videos, clips, full events, stats, insights, scorekeeping and streaming. " +
        "Kills every access wall, paywall, green lock and blur — including the audience " +
        "authorization gates and shared wall-state member flags.",
) {
    compatibleWith(AppCompatibilities.GAMECHANGER)

    val forceStaff by booleanOption(
        key = "forceStaff",
        default = true,
        title = "Force staff",
        description = "Treat the account as a staff member for staff-only tools and video tabs.",
    )
    val forceNonFan by booleanOption(
        key = "forceNonFan",
        default = true,
        title = "Force non-fan",
        description = "Disable fan-only role branches without changing the staff option.",
    )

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

        // --- Optional staff / coach role gates ---
        // Keep role overrides independent so fan-only UI can be preserved when staff mode is off.
        if (forceStaff == true) {
            TeamAssociationIsStaffFingerprint.method.returnEarly(true)
            CoregistryUserGetHasStaffAccessFingerprint.method.returnEarly(true)

            // TeamMemberKt.isStaff feeds TeamMember.isStaff(); the video tabs expose their own
            // delegated staff flags as well.
            TeamMemberKtIsStaffFingerprint.method.returnEarly(true)
            EventVideoTabIsStaffFingerprint.method.returnEarly(true)
            TeamVideoTabIsStaffFingerprint.method.returnEarly(true)
        }
        if (forceNonFan == true) {
            TeamAssociationIsFanFingerprint.method.returnEarly(false)
        }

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

        // --- Shared AccessWallState initialization ---
        // The eight-argument constructor is the common construction path for wall states. Replace
        // its field assignments by field reference instead of relying on instruction indices or
        // register numbers. The seven-argument overload delegates to this constructor. Each
        // original field write becomes a constant load followed by a new field write; replacing
        // it with only the load would leave the field unset.
        AccessWallStateConstructorUserLevelFingerprint.matchAllMethodIndicesForEach { index ->
            val instruction = getInstruction<TwoRegisterInstruction>(index)
            val valueRegister = instruction.registerA
            val ownerRegister = instruction.registerB
            replaceInstruction(
                index,
                "sget-object v$valueRegister, Lcom/gc/androdyssey/models/UserAccessLevel;->PREMIUM:" +
                    "Lcom/gc/androdyssey/models/UserAccessLevel;",
            )
            addInstruction(
                index + 1,
                "iput-object v$valueRegister, v$ownerRegister, " +
                    "Lcom/gc/androdyssey/ui/accesswall/AccessWallState;->b:" +
                    "Lcom/gc/androdyssey/models/UserAccessLevel;",
            )
        }
        AccessWallStateConstructorMemberFlagFingerprint.matchAllMethodIndicesForEach { index ->
            val instruction = getInstruction<TwoRegisterInstruction>(index)
            val valueRegister = instruction.registerA
            val ownerRegister = instruction.registerB
            replaceInstruction(index, "const/4 v$valueRegister, 1")
            addInstruction(
                index + 1,
                "iput-boolean v$valueRegister, v$ownerRegister, " +
                    "Lcom/gc/androdyssey/ui/accesswall/AccessWallState;->c:Z",
            )
        }
        AccessWallStateConstructorStatLevelFingerprint.matchAllMethodIndicesForEach { index ->
            val instruction = getInstruction<TwoRegisterInstruction>(index)
            val valueRegister = instruction.registerA
            val ownerRegister = instruction.registerB
            replaceInstruction(
                index,
                "sget-object v$valueRegister, Lcom/gc/androdyssey/models/StatAccessLevel;->CONFIRMED_FULL:" +
                    "Lcom/gc/androdyssey/models/StatAccessLevel;",
            )
            addInstruction(
                index + 1,
                "iput-object v$valueRegister, v$ownerRegister, " +
                    "Lcom/gc/androdyssey/ui/accesswall/AccessWallState;->e:" +
                    "Lcom/gc/androdyssey/models/StatAccessLevel;",
            )
        }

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
    }
}
