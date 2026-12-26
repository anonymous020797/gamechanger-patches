/*
 * Copyright © 2026 anonymous
 * https://github.com/anonymous/gamechanger-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.compat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

@Suppress("MemberVisibilityCanBePrivate")
internal object AppCompatibilities {
    val GAMECHANGER = Compatibility(
        name = "GameChanger",
        packageName = "com.gc.teammanager",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x00843D,
        signatures = setOf(
            "c8b308232b18779776970fb3486889eec64dde8776b5ba9750167d573ac5ed62",
        ),
        targets = listOf(
            AppTarget(version = "2026.49.0.0", versionCode = 200188, minSdk = 30),
        ),
    )
}
