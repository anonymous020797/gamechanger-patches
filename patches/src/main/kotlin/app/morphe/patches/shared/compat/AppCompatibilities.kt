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

    val PEPPEDIA = Compatibility(
        name = "PepPedia",
        packageName = "org.peppedia.peppedia",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x0B62F8,
        signatures = setOf(
            // Google Play App Signing leaf (v2/v3 signer of the 2.2.0 splits).
            "424d734e4ef1c1dd966763caea3122028090c544c240fad0777b96bca629eee0",
        ),
        targets = listOf(
            AppTarget(version = "2.2.0", versionCode = 12, minSdk = 26),
        ),
    )
}
