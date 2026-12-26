# 🧩 GameChanger Patches

[![Add to Morphe](https://img.shields.io/badge/Add%20to-Morphe-6d4aff?style=for-the-badge)](https://morphe.software/add-source?github=james-anon/gamechanger-patches)
![Patches](https://img.shields.io/badge/patches-1-blue?style=for-the-badge)
![License](https://img.shields.io/badge/license-GPLv3-green?style=for-the-badge)

Premium unlock and quality-of-life patches for **GameChanger** (`com.gc.teammanager`), the youth-sports app for live streaming, scorekeeping and stats. Built for [Morphe](https://morphe.software) and released with semantic versioning.

## 📥 How to use these patches

Click the button below, or manually add this repo url to Morphe Manager:

https://github.com/james-anon/gamechanger-patches

<a href="https://morphe.software/add-source?github=james-anon/gamechanger-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->

<!-- Do not modify this section by hand. The patch list is generated when release.yml creates a new release.
     This section shows one row for each app. The details of each patch are in PATCHES.md,
     which is generated at the same time.

     If you wish to manually keep this list updated then remove the PATCHES_START and PATCHES_END
     comment blocks entirely. -->

### GameChanger (`com.gc.teammanager`)

Supported versions: **2026.49.0.0**

| Patch | Details |
|---|---|
| [**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/gamechanger/misc/premium/UnlockPremiumPatch.kt) | Unlocks GameChanger Premium: premium game recaps, clips and player stats, and removes the paywall access gates from the video tabs. |

<!-- PATCHES_END -->

## 🔖 Versioning

Releases follow [Semantic Versioning](https://semver.org/) and are produced automatically by
semantic-release from conventional commits:

- **PATCH** (`fix:`, `perf:`, `bump:`) — bug fixes, improvements, and support for a new GameChanger version.
- **MINOR** (`feat:`) — a new patch or a new option on an existing patch.
- **MAJOR** (`feat!:` / `BREAKING CHANGE:`) — a patch is removed, renamed, or its behaviour changes incompatibly.

See [HOWTO-VERSIONING.md](HOWTO-VERSIONING.md) for the full push-and-release workflow.

## 🛠 Building

Requires JDK 21+.

```sh
./gradlew :patches:buildAndroid      # compile the patches bundle (.mpp)
./gradlew generatePatchesList        # regenerate patches-list.json from the built bundle
```

## 📄 License

GPL-3.0-only. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

This project is not affiliated with or endorsed by GameChanger Media.
