/*
 * Copyright © 2026 anonymous
 * https://github.com/anonymous/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gamechanger.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Replaces the field load in a getter with a constant without assuming an instruction index or
 * register number. The fingerprint still identifies the method; this helper finds the field load
 * by its owner and type, which also tolerates renamed Kotlin properties and inserted bytecode.
 */
internal fun replaceFieldLoadWithConstant(
    fingerprint: Fingerprint,
    owner: String,
    fieldType: String,
    constantOwner: String,
    constantName: String,
    constantType: String,
) {
    val filteredFingerprint = Fingerprint(
        fingerprint,
        filters = listOf(
            fieldAccess(
                definingClass = owner,
                type = fieldType,
                opcodes = listOf(Opcode.IGET_OBJECT, Opcode.SGET_OBJECT),
            ),
        ),
    )
    var replaced = false
    filteredFingerprint.matchAllMethodIndicesForEach { index ->
        val instruction = getInstruction<Instruction>(index)
        if (instruction.opcode != Opcode.IGET_OBJECT && instruction.opcode != Opcode.SGET_OBJECT) {
            return@matchAllMethodIndicesForEach
        }
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        if (field == null || field.definingClass != owner || field.type != fieldType) {
            return@matchAllMethodIndicesForEach
        }
        val register = when (instruction) {
            is TwoRegisterInstruction -> instruction.registerA
            is OneRegisterInstruction -> instruction.registerA
            else -> error("Unsupported field-load instruction in $owner")
        }
        replaceInstruction(
            index,
            "sget-object v$register, $constantOwner->$constantName:$constantType",
        )
        replaced = true
    }
    check(replaced) { "No field load matched $owner with type $fieldType" }
}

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
        // Replace the accessLevel field load with the PREMIUM enum constant. The helper finds
        // the load by owner/type and preserves its register, so the existing return-object works.
        replaceFieldLoadWithConstant(
            LoggedInUserGetAccessLevelFingerprint,
            "Lcom/gc/androdyssey/models/LoggedInUser;",
            "Lcom/gc/androdyssey/models/UserAccessLevel;",
            "Lcom/gc/androdyssey/models/UserAccessLevel;",
            "PREMIUM",
            "Lcom/gc/androdyssey/models/UserAccessLevel;",
        )
        LoggedInUserGetHasSubscriptionFingerprint.method.returnEarly(true)

        // The paid-tier check the reels/highlights and insights loaders read directly with the
        // raw access level (PLUS or PREMIUM). Force it true so those features never gate.
        IsPaidAccessLevelFingerprint.method.returnEarly(true)

        // Network user model: force Premium + subscribed so parsing/conversion paths that read
        // the network model directly also see a Premium, subscribed account.
        replaceFieldLoadWithConstant(
            NetworkLoggedInUserGetAccessLevelFingerprint,
            "Lcom/gc/androdyssey/network/models/NetworkLoggedInUser;",
            "Lcom/gc/androdyssey/models/UserAccessLevel;",
            "Lcom/gc/androdyssey/models/UserAccessLevel;",
            "PREMIUM",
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
        // it against Boolean.TRUE. Replace the showPaywall field load with Boolean.FALSE.
        replaceFieldLoadWithConstant(
            PlayerInsightsEntryShowPaywallFingerprint,
            "Lcom/gc/androdyssey/models/postgameInsights/PlayerInsightsEntryV2;",
            "Ljava/lang/Boolean;",
            "Ljava/lang/Boolean;",
            "FALSE",
            "Ljava/lang/Boolean;",
        )

        // Story/reels paywall: every AccessState except UNLOCKED locks the feature.
        AccessStateIsLockedFingerprint.method.returnEarly(false)
        // Family-access gate: the video navigator routes to an AccessWall (blank screen) when
        // this is true. Force false so reels/highlights open the player directly.
        AccessStateRequiresFamilyAccessFingerprint.method.returnEarly(false)

        // Video tab reel/highlight section locks: the server sends a locked AccessState on these
        // DTOs and the section renderers compare it against UNLOCKED directly (bypassing
        // isLocked()). Force UNLOCKED so the green lock, the AccessWall redirect, and the blank
        // player all disappear. Replace each accessState field load with UNLOCKED.
        replaceFieldLoadWithConstant(
            GameHighlightReelDtoGetAccessStateFingerprint,
            "Lcom/gc/androdyssey/network/models/GameHighlightReelDto;",
            "Lcom/gc/androdyssey/models/AccessState;",
            "Lcom/gc/androdyssey/models/AccessState;",
            "UNLOCKED",
            "Lcom/gc/androdyssey/models/AccessState;",
        )
        replaceFieldLoadWithConstant(
            PlayerGameReelTileDtoGetAccessStateFingerprint,
            "Lcom/gc/androdyssey/network/models/PlayerGameReelTileDto;",
            "Lcom/gc/androdyssey/models/AccessState;",
            "Lcom/gc/androdyssey/models/AccessState;",
            "UNLOCKED",
            "Lcom/gc/androdyssey/models/AccessState;",
        )

        // Insight thumbnail locks + blur: the per-insight green lock and the list truncation
        // are driven by these flags. Force them unlocked/unblurred.
        InsightWithClipsThumbnailLockedFingerprint.method.returnEarly(false)
        // isThumbnailLocked returns java.lang.Boolean (object), so returnEarly(false) does not
        // box correctly — swap the field load for Boolean.FALSE instead (the existing
        // return-object then yields FALSE).
        replaceFieldLoadWithConstant(
            NetworkGameInsightThumbnailLockedFingerprint,
            "Lcom/gc/androdyssey/network/models/NetworkPlayerGameInsight;",
            "Ljava/lang/Boolean;",
            "Ljava/lang/Boolean;",
            "FALSE",
            "Ljava/lang/Boolean;",
        )
        NetworkGameInsightBlurredFingerprint.method.returnEarly(false)
        GameRecapSentenceBlurredFingerprint.method.returnEarly(false)
        SeasonSummaryInsightBlurredFingerprint.method.returnEarly(false)
        GameStatsBlurredFingerprint.method.returnEarly(false)
        FeaturedSeasonStatsBlurredFingerprint.method.returnEarly(false)
        FeaturedSeasonStatsV2BlurredFingerprint.method.returnEarly(false)

        // --- Team-level entitlements (stats, spray charts, scorekeeping, streaming) ---
        // Replace each getter's field load with the most permissive enum constant so every
        // wall builder and gate comparison
        // (FANS / CONFIRMED_INDIVIDUAL / STAFF_ONLY checks) sees the top tier. Forcing both
        // the network DTO and the domain model also covers cached/offline AdminTeam copies.
        replaceFieldLoadWithConstant(
            NetworkAdminTeamGetPaidAccessLevelFingerprint,
            "Lcom/gc/androdyssey/data/network/user/NetworkAdminTeam;",
            "Lcom/gc/androdyssey/models/PaidAccessLevel;",
            "Lcom/gc/androdyssey/models/PaidAccessLevel;",
            "PREMIUM",
            "Lcom/gc/androdyssey/models/PaidAccessLevel;",
        )
        replaceFieldLoadWithConstant(
            NetworkAdminTeamGetStatAccessLevelFingerprint,
            "Lcom/gc/androdyssey/data/network/user/NetworkAdminTeam;",
            "Lcom/gc/androdyssey/models/StatAccessLevel;",
            "Lcom/gc/androdyssey/models/StatAccessLevel;",
            "CONFIRMED_FULL",
            "Lcom/gc/androdyssey/models/StatAccessLevel;",
        )
        replaceFieldLoadWithConstant(
            NetworkAdminTeamGetScorekeepingAccessLevelFingerprint,
            "Lcom/gc/androdyssey/data/network/user/NetworkAdminTeam;",
            "Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;",
            "Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;",
            "CONFIRMED_MEMBERS",
            "Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;",
        )
        replaceFieldLoadWithConstant(
            NetworkAdminTeamGetStreamingAccessLevelFingerprint,
            "Lcom/gc/androdyssey/data/network/user/NetworkAdminTeam;",
            "Lcom/gc/androdyssey/models/StreamingAccessLevel;",
            "Lcom/gc/androdyssey/models/StreamingAccessLevel;",
            "CONFIRMED_MEMBERS",
            "Lcom/gc/androdyssey/models/StreamingAccessLevel;",
        )
        replaceFieldLoadWithConstant(
            AdminTeamGetPaidAccessLevelFingerprint,
            "Lcom/gc/androdyssey/models/AdminTeam;",
            "Lcom/gc/androdyssey/models/PaidAccessLevel;",
            "Lcom/gc/androdyssey/models/PaidAccessLevel;",
            "PREMIUM",
            "Lcom/gc/androdyssey/models/PaidAccessLevel;",
        )
        replaceFieldLoadWithConstant(
            AdminTeamGetStatAccessLevelFingerprint,
            "Lcom/gc/androdyssey/models/AdminTeam;",
            "Lcom/gc/androdyssey/models/StatAccessLevel;",
            "Lcom/gc/androdyssey/models/StatAccessLevel;",
            "CONFIRMED_FULL",
            "Lcom/gc/androdyssey/models/StatAccessLevel;",
        )
        replaceFieldLoadWithConstant(
            AdminTeamGetScorekeepingAccessLevelFingerprint,
            "Lcom/gc/androdyssey/models/AdminTeam;",
            "Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;",
            "Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;",
            "CONFIRMED_MEMBERS",
            "Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;",
        )
        replaceFieldLoadWithConstant(
            AdminTeamGetStreamingAccessLevelFingerprint,
            "Lcom/gc/androdyssey/models/AdminTeam;",
            "Lcom/gc/androdyssey/models/StreamingAccessLevel;",
            "Lcom/gc/androdyssey/models/StreamingAccessLevel;",
            "CONFIRMED_MEMBERS",
            "Lcom/gc/androdyssey/models/StreamingAccessLevel;",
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
        // Replace the rawAccessState field load with UNLOCKED so both the null-guard branch
        // and the fallthrough yield UNLOCKED, preserving the original destination register.
        replaceFieldLoadWithConstant(
            PlayerGameReelGetAccessFingerprint,
            "Lcom/gc/androdyssey/models/PlayerGameReel;",
            "Lcom/gc/androdyssey/models/AccessState;",
            "Lcom/gc/androdyssey/models/AccessState;",
            "UNLOCKED",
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
            val field = getInstruction<ReferenceInstruction>(index).reference as FieldReference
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
                    "${field.definingClass}->${field.name}:${field.type}",
            )
        }
        AccessWallStateConstructorMemberFlagFingerprint.matchAllMethodIndicesForEach { index ->
            val instruction = getInstruction<TwoRegisterInstruction>(index)
            val field = getInstruction<ReferenceInstruction>(index).reference as FieldReference
            val valueRegister = instruction.registerA
            val ownerRegister = instruction.registerB
            replaceInstruction(index, "const/4 v$valueRegister, 1")
            addInstruction(
                index + 1,
                "iput-boolean v$valueRegister, v$ownerRegister, " +
                    "${field.definingClass}->${field.name}:${field.type}",
            )
        }
        AccessWallStateConstructorStatLevelFingerprint.matchAllMethodIndicesForEach { index ->
            val instruction = getInstruction<TwoRegisterInstruction>(index)
            val field = getInstruction<ReferenceInstruction>(index).reference as FieldReference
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
                    "${field.definingClass}->${field.name}:${field.type}",
            )
        }

        // --- Access-wall kill switch (other teams / other players) ---
        // No Ltc/H overrides are needed: with teamMemberFlag=true, a/b/c return true directly,
        // d returns true for stats through b(), and d returns true for other features through
        // its teamMemberFlag branch. AccessWallState.d(feature) is still forced false so no
        // per-feature wall or paywall tab renders.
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
