/*
 * Copyright © 2026 anonymous
 * https://github.com/anonymous/gamechanger-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gamechanger.misc.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Central entitlement gate. Returns true only when the user's [UserAccessLevel]
 * is PREMIUM, so every premium feature in the app funnels through it.
 * Bytecode: `public static final` (flags 25).
 */
internal object IsPremiumAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/LoggedInUserKt;",
    name = "isPremiumAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lcom/gc/androdyssey/models/UserAccessLevel;"),
)

/**
 * The domain user model's access level. Read directly by ~20 call sites (feature
 * gates, badges, video tabs) that never route through [IsPremiumAccessLevelFingerprint],
 * so forcing this to PREMIUM is what actually unlocks the UI after login.
 * `public final`, body is `iget-object v0, accessLevel; return-object v0`.
 */
internal object LoggedInUserGetAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/LoggedInUser;",
    name = "getAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/UserAccessLevel;",
    parameters = emptyList(),
)

/**
 * The domain user model's subscription flag. Read directly by several call sites;
 * forced true so the app treats the account as subscribed. `public final`.
 */
internal object LoggedInUserGetHasSubscriptionFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/LoggedInUser;",
    name = "getHasSubscription",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * The paid-tier check the reels/highlights and insights loaders read directly with the raw
 * access level: returns true for PLUS or PREMIUM. isPremiumAccessLevel is forced true below,
 * but these call sites bypass it, so force this one true too. `public static final`.
 */
internal object IsPaidAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/LoggedInUserKt;",
    name = "isPaidAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lcom/gc/androdyssey/models/UserAccessLevel;"),
)

/**
 * The network user model's access level, read directly during parsing/conversion and by call
 * sites that bypass the domain model. Force it to PREMIUM like the domain getter.
 * `public final`, body is `iget-object v0, accessLevel; return-object v0`.
 */
internal object NetworkLoggedInUserGetAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkLoggedInUser;",
    name = "getAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/UserAccessLevel;",
    parameters = emptyList(),
)

/** The network user model's subscription flag, read directly during conversion. `public final`. */
internal object NetworkLoggedInUserGetHasSubscriptionFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkLoggedInUser;",
    name = "getHasSubscription",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Video tab clips list: gates the premium clip tray behind a paid subscription. `private final`. */
internal object TeamClipsHasPremiumAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/video/clip/TeamClipsListComposeFragment;",
    name = "getHasPremiumAccess",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Event clips list: same premium clip gate for a single game/event. `private final`. */
internal object EventClipsHasPremiumAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/video/eventVideoTab/EventClipsListComposeFragment;",
    name = "getHasPremiumAccess",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Event video tab: gates the premium video tray for a single game/event. `private final`. */
internal object EventVideoTabHasPremiumAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/video/eventVideoTab/EventVideoTabComposeFragment;",
    name = "getHasPremiumAccess",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Team video tab: gates the premium video tray for a whole team. `private final`. */
internal object TeamVideoTabHasPremiumAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/video/teamVideoTab/TeamVideoTabComposeFragment;",
    name = "getHasPremiumAccess",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Written game recaps are a Premium feature for non-Premium viewers. `public final`. */
internal object GameRecapRequiresPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameRecap;",
    name = "getRequiresPremium",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Player game stats carry a per-item premium flag. `public final`. */
internal object GameStatsRequiresPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameStats;",
    name = "getRequiresPremium",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Player season summaries carry a per-item premium flag. `public final`. */
internal object SeasonSummaryRequiresPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerSeasonSummary;",
    name = "getRequiresPremium",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Featured season stats carry a premium flag. `public final`. */
internal object FeaturedSeasonStatsHasPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerFeaturedSeasonStats;",
    name = "getHasPremium",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Player game insights carry a per-item premium flag; the insights tab paywall reads it. `public final`. */
internal object GameInsightsRequiresPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameInsights;",
    name = "getRequiresPremium",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Server-driven paywall flag on each player's insights entry. The insights UI compares it
 * against Boolean.TRUE to decide whether to show the paywall, so force it to FALSE.
 * `public final`, body is `iget-object v0, showPaywall; return-object v0`.
 */
internal object PlayerInsightsEntryShowPaywallFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/postgameInsights/PlayerInsightsEntryV2;",
    name = "getShowPaywall",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList(),
)

/**
 * Generic lock state for the season/game story and game reels features: every value except
 * UNLOCKED (PAYWALL_PREMIUM, PAYWALL_PLUS, MEMBERSHIP_PENDING, ...) counts as locked and
 * shows a paywall. Force isLocked false so those features never gate. `public final`.
 */
internal object AccessStateIsLockedFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/AccessState;",
    name = "isLocked",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Family-access gate checked by the video navigator before opening the player. If true, it
 * routes to an AccessWallFragment instead of playback (causing the blank white screen).
 * Returns true for REQUIRES_CONFIRMED_MEMBER or MEMBERSHIP_PENDING. Force false. `public final`.
 */
internal object AccessStateRequiresFamilyAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/AccessState;",
    name = "getRequiresFamilyAccess",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

// --- Video tab reel/highlight section locks (green lock + AccessWall redirect) ---

/**
 * Game highlight reel DTO access state. The server sends a locked AccessState and the video
 * tab's game-highlights section compares it against UNLOCKED to draw the green lock and route
 * clicks to the AccessWall. Force UNLOCKED. `public final`, body is
 * `iget-object v0, accessState; return-object v0`.
 */
internal object GameHighlightReelDtoGetAccessStateFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/GameHighlightReelDto;",
    name = "getAccessState",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/AccessState;",
    parameters = emptyList(),
)

/**
 * Player game reel tile DTO access state. Feeds the video tab's player-reels section (with a
 * null->UNKNOWN fallback). Force UNLOCKED so the green lock and AccessWall redirect disappear.
 * `public final`, body is `iget-object v0, accessState; return-object v0`.
 */
internal object PlayerGameReelTileDtoGetAccessStateFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/PlayerGameReelTileDto;",
    name = "getAccessState",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/AccessState;",
    parameters = emptyList(),
)

// --- Insight thumbnail / blur locks (per-insight green lock + list truncation) ---

/** Domain insight-with-clips thumbnail lock; the insight card reads this to draw the green lock. `public final`. */
internal object InsightWithClipsThumbnailLockedFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/postgameInsights/Insight\$WithClips;",
    name = "isThumbnailLocked",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Network insight thumbnail lock (Boolean, server-driven); feeds the domain mapper. `public final`. */
internal object NetworkGameInsightThumbnailLockedFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameInsight;",
    name = "isThumbnailLocked",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList(),
)

/** Network insight blur flag. `public final`. */
internal object NetworkGameInsightBlurredFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameInsight;",
    name = "isBlurred",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

// --- Blur flags on the other network models (same lock family, for completeness) ---

internal object GameRecapSentenceBlurredFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameRecapSentence;",
    name = "isBlurred",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

internal object SeasonSummaryInsightBlurredFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerSeasonSummaryInsight;",
    name = "isBlurred",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

internal object GameStatsBlurredFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameStats;",
    name = "isBlurred",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

internal object FeaturedSeasonStatsBlurredFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerFeaturedSeasonStats;",
    name = "isBlurred",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

internal object FeaturedSeasonStatsV2BlurredFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerFeaturedSeasonStatsV2;",
    name = "isBlurred",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

// --- Team-level entitlements (gate stats, spray charts, scorekeeping, streaming) ---
// The server sends four per-team access levels on NetworkAdminTeam; AdminTeamMapperKt copies
// them onto the domain AdminTeam. Every access-wall builder and stats gate reads these getters
// and compares against restricted constants (FANS, CONFIRMED_INDIVIDUAL, STAFF_ONLY), so
// forcing both layers to the most permissive constant unlocks the whole family. All eight
// bodies are `iget-object v0, <field>; return-object v0` (`public final`).

/** Network team model's paid tier (PLUS/PREMIUM). Feeds PaidAccessLevel.toUserAccessLevel(). */
internal object NetworkAdminTeamGetPaidAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/data/network/user/NetworkAdminTeam;",
    name = "getPaidAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/PaidAccessLevel;",
    parameters = emptyList(),
)

/** Network team model's stat visibility (FANS/CONFIRMED_INDIVIDUAL/CONFIRMED_FULL). */
internal object NetworkAdminTeamGetStatAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/data/network/user/NetworkAdminTeam;",
    name = "getStatAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/StatAccessLevel;",
    parameters = emptyList(),
)

/** Network team model's scorekeeping permission (CONFIRMED_MEMBERS/STAFF_ONLY). */
internal object NetworkAdminTeamGetScorekeepingAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/data/network/user/NetworkAdminTeam;",
    name = "getScorekeepingAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;",
    parameters = emptyList(),
)

/** Network team model's streaming permission (CONFIRMED_MEMBERS/STAFF_ONLY). */
internal object NetworkAdminTeamGetStreamingAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/data/network/user/NetworkAdminTeam;",
    name = "getStreamingAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/StreamingAccessLevel;",
    parameters = emptyList(),
)

/** Domain team model's paid tier; also covers cached/offline AdminTeam instances. */
internal object AdminTeamGetPaidAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/AdminTeam;",
    name = "getPaidAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/PaidAccessLevel;",
    parameters = emptyList(),
)

/** Domain team model's stat visibility; gates player/team stats + spray chart walls. */
internal object AdminTeamGetStatAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/AdminTeam;",
    name = "getStatAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/StatAccessLevel;",
    parameters = emptyList(),
)

/** Domain team model's scorekeeping permission. */
internal object AdminTeamGetScorekeepingAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/AdminTeam;",
    name = "getScorekeepingAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/ScorekeepingAccessLevel;",
    parameters = emptyList(),
)

/** Domain team model's streaming permission. */
internal object AdminTeamGetStreamingAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/AdminTeam;",
    name = "getStreamingAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/StreamingAccessLevel;",
    parameters = emptyList(),
)

// --- Staff / coach role gates ---

/**
 * Team-role gate: body is `this == MANAGER`. Every staff-only surface (scorekeeping tools,
 * coach view, staff pickers) funnels through it. Force true so the account is treated as
 * staff on every team. `public final`.
 */
internal object TeamAssociationIsStaffFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/TeamAssociation;",
    name = "isStaff",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Fan-role gate: body is `this == FAN`. Restricted fan UI branches read it; force false. */
internal object TeamAssociationIsFanFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/TeamAssociation;",
    name = "isFan",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Coregistry (official scoring) staff-access flag on the user model. `public final`. */
internal object CoregistryUserGetHasStaffAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/data/models/CoregistryUser;",
    name = "getHasStaffAccess",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

// --- Group-based staff role, reel access, family-access DTO flags (v1.0.9) ---

/**
 * Group-based staff check: body is `groups.contains(TeamGroup$Managers.INSTANCE)`.
 * TeamMember.isStaff() delegates here and the video tabs derive their staff state
 * from it. Force true so every member counts as staff. `public static final`.
 */
internal object TeamMemberKtIsStaffFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/TeamMemberKt;",
    name = "isStaff",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Ljava/util/Collection;"),
)

/** Event video tab's own staff flag (delegated Boolean property). `private final`. */
internal object EventVideoTabIsStaffFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/video/eventVideoTab/EventVideoTabComposeFragment;",
    name = "isStaff",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Team video tab's own staff flag (delegated Boolean property). `private final`. */
internal object TeamVideoTabIsStaffFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/video/teamVideoTab/TeamVideoTabComposeFragment;",
    name = "isStaff",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Player game reel's effective access. Body is `rawAccessState ?: UNLOCKED` — a locked
 * raw state passes straight through, and the game story screen plus the reel mapper read
 * this getter directly. Swapping the field load for UNLOCKED makes both the null-guard
 * branch and the fallthrough yield UNLOCKED (same 21c instruction width). `public final`.
 */
internal object PlayerGameReelGetAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/PlayerGameReel;",
    name = "getAccess",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/AccessState;",
    parameters = emptyList(),
)

/** Family-access flag on the insights DTO; read directly by mappers. `public final`. */
internal object GameInsightsRequiresFamilyAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameInsights;",
    name = "getRequiresFamilyAccess",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Family-access flag on the game recap DTO. `public final`. */
internal object GameRecapRequiresFamilyAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameRecap;",
    name = "getRequiresFamilyAccess",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Family-access flag on the game stats DTO. `public final`. */
internal object GameStatsRequiresFamilyAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameStats;",
    name = "getRequiresFamilyAccess",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Family-access flag on the season summary DTO; LMl/A reads it directly. `public final`. */
internal object SeasonSummaryRequiresFamilyAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerSeasonSummary;",
    name = "getRequiresFamilyAccess",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

// --- Access-wall decision kill switch (v1.0.10) ---

/**
 * Wall utility entitlement: `accessLevel == PREMIUM || teamMemberFlag`. Force true so every
 * screen treats the account as entitled. `public static final`.
 */
internal object WallUtilHasAccessFingerprint : Fingerprint(
    definingClass = "Ltc/H;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lcom/gc/androdyssey/ui/accesswall/AccessWallState;"),
)

/**
 * Wall utility entitlement: `userLevel >= feature.requiredLevel || teamMemberFlag`.
 * Force true. `public static final`.
 */
internal object WallUtilIsEntitledFingerprint : Fingerprint(
    definingClass = "Ltc/H;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(
        "Lcom/gc/androdyssey/ui/accesswall/AccessWallState;",
        "Lcom/gc/androdyssey/ui/accesswall/AccessWallFeature;",
    ),
)

/**
 * Wall utility entitlement: `userLevel >= requiredAccessLevel || teamMemberFlag`.
 * Force true. `public static final`.
 */
internal object WallUtilIsEntitledToLevelFingerprint : Fingerprint(
    definingClass = "Ltc/H;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(
        "Lcom/gc/androdyssey/ui/accesswall/AccessWallState;",
        "Lcom/gc/androdyssey/models/UserAccessLevel;",
    ),
)

/**
 * Wall utility composite entitlement: PlayerStats/SprayCharts/TeamStats delegate straight
 * to b(); other features check membership + level. Force true. `public static final`.
 */
internal object WallUtilShouldAllowFingerprint : Fingerprint(
    definingClass = "Ltc/H;",
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(
        "Lcom/gc/androdyssey/ui/accesswall/AccessWallState;",
        "Lcom/gc/androdyssey/ui/accesswall/AccessWallFeature;",
    ),
)

/**
 * Per-feature wall decision (audience-type + stat-level gates over all 13 AccessWallFeature
 * variants). Consumed by team-home stats tabs, player profiles, reel resolver and wall
 * navigation. Force false so no wall ever renders. `public final`.
 */
internal object AccessWallStateRequiresWallFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/accesswall/AccessWallState;",
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lcom/gc/androdyssey/ui/accesswall/AccessWallFeature;"),
)

// --- Video playback authorization gates (v1.0.11) ---

/**
 * Clip audience authorization gate. Lag/N1.h/i consult it before building a
 * VideoClipPlayResponse: false => NotAuthorized => PlayerClip wall effect (Mg/c0) =>
 * silent wall bail after the kill switch. Also used by Lag/P1.d. Force true so every
 * clip routes straight to playback. `public static final`.
 */
internal object ClipAudienceAuthorizedFingerprint : Fingerprint(
    definingClass = "Lag/P1;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(
        "Lcom/gc/androdyssey/models/AudienceType;",
        "Z",
        "Z",
    ),
)

/**
 * Full-event video authorization gate. LJg/p.g calls it after fetching playback data:
 * false => Jg/q locked marker => ArchiveVideo wall effect (Mg/z). Jg/p.g is the only
 * producer of Jg/q, so forcing true unlocks every full-event/archive video. Also used
 * by LJg/p.c. `public static`.
 */
internal object FullEventAudienceAuthorizedFingerprint : Fingerprint(
    definingClass = "LJg/p;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(
        "Lcom/gc/androdyssey/models/AudienceType;",
        "Z",
        "Z",
        "Lcom/gc/androdyssey/models/UserId;",
        "Lcom/gc/androdyssey/models/UserId;",
    ),
)

// --- Direct AccessWallState.teamMemberFlag (field c) reads — god mode (v1.0.12) ---
// The wall kill switch forces Ltc/H.* and AccessWallState.d, but the sites below read the
// member-flag FIELD directly with iget-boolean, bypassing every forced method. Each read
// is swapped for `const/4 vDEST, 1` so the branch that follows always sees an entitled
// member. Indices/registers verified against the 2026.49 APK bytecode.

/** Team-home stats stream (coroutine emit). Read @374 into v1. `public final`. */
internal object CdN1EmitMemberFlagReadFingerprint : Fingerprint(
    definingClass = "Lcd/n1;",
    name = "emit",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;"),
)

/** R8-shaded 5-arg utility reading the wall state. Read @22 into v3. `public`. */
internal object MaterialInternalAOMemberFlagReadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/material/internal/a;",
    name = "o",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
        "Ljava/lang/Object;",
    ),
)

/** Team-home stats tab wall builder. Read @17 into v2. `public static final`. */
internal object ZgGAMemberFlagReadFingerprint : Fingerprint(
    definingClass = "Lzg/g;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf(
        "Lzg/g;",
        "Ljava/util/ArrayList;",
        "Lcom/gc/androdyssey/models/AdminTeam;",
        "Lcom/gc/androdyssey/ui/accesswall/AccessWallState;",
    ),
)

/** Player-profile stats wall builder. Read @80 into v2. `public static final`. */
internal object LdtA0SMemberFlagReadFingerprint : Fingerprint(
    definingClass = "LDt/A0;",
    name = "s",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    parameters = listOf(
        "LDt/A0;",
        "Lcom/gc/androdyssey/models/PlayerId;",
        "Lcom/gc/androdyssey/models/TeamId;",
        "Lcom/gc/androdyssey/models/Sport;",
        "Z",
        "Lcom/gc/androdyssey/ui/accesswall/AccessWallState;",
        "Z",
    ),
)

/** Second wall-state stream (coroutine emit). Read @1196 into v2. `public final`. */
internal object BmUEmitMemberFlagReadFingerprint : Fingerprint(
    definingClass = "Lbm/u;",
    name = "emit",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lkotlin/coroutines/Continuation;"),
)

/** Info tab composable gate. Read @239 into v11. `public`. */
internal object InfoComposeFragmentMemberFlagReadFingerprint : Fingerprint(
    definingClass = "Lcom/gc/feature/infotab/impl/InfoComposeFragment;",
    name = "Composable",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroidx/compose/runtime/m;", "I"),
)

/** Reel resolver access mapper. Read @26 into v3. `public final`. */
internal object KuUMemberFlagReadFingerprint : Fingerprint(
    definingClass = "Lku/U;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/gc/androdyssey/models/AccessState;",
    parameters = listOf("Lcom/gc/androdyssey/models/AccessState;"),
)

/** Wall-state consumer (Function1). Reads @247/@264/@281 into v2. `public final`. */
internal object TJBFInvokeMemberFlagReadFingerprint : Fingerprint(
    definingClass = "LTJ/b;",
    name = "invoke",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)