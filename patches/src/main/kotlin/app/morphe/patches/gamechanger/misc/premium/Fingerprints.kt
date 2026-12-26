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