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
 */
internal object IsPremiumAccessLevelFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/models/LoggedInUserKt;",
    name = "isPremiumAccessLevel",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lcom/gc/androdyssey/models/UserAccessLevel;"),
)

/** Video tab clips list: gates the premium clip tray behind a paid subscription. */
internal object TeamClipsHasPremiumAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/video/clip/TeamClipsListComposeFragment;",
    name = "getHasPremiumAccess",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
)

/** Event clips list: same premium clip gate for a single game/event. */
internal object EventClipsHasPremiumAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/video/eventVideoTab/EventClipsListComposeFragment;",
    name = "getHasPremiumAccess",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
)

/** Event video tab: gates the premium video tray for a single game/event. */
internal object EventVideoTabHasPremiumAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/video/eventVideoTab/EventVideoTabComposeFragment;",
    name = "getHasPremiumAccess",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
)

/** Team video tab: gates the premium video tray for a whole team. */
internal object TeamVideoTabHasPremiumAccessFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/ui/video/teamVideoTab/TeamVideoTabComposeFragment;",
    name = "getHasPremiumAccess",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
)

/** Written game recaps are a Premium feature for non-Premium viewers. */
internal object GameRecapRequiresPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameRecap;",
    name = "getRequiresPremium",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
)

/** Player game stats carry a per-item premium flag. */
internal object GameStatsRequiresPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerGameStats;",
    name = "getRequiresPremium",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
)

/** Player season summaries carry a per-item premium flag. */
internal object SeasonSummaryRequiresPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/gc/androdyssey/network/models/NetworkPlayerSeasonSummary;",
    name = "getRequiresPremium",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
)
