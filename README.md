# 🧩 anonymous020797 Patches

[![Add to Morphe](https://img.shields.io/badge/Add%20to-Morphe-6d4aff?style=for-the-badge)](https://morphe.software/add-source?github=anonymous020797/morphe-patches)
![Patches](https://img.shields.io/badge/patches-2-blue?style=for-the-badge)
![License](https://img.shields.io/badge/license-GPLv3-green?style=for-the-badge)

Premium unlock and quality-of-life patches, built for Morphe and released with semantic versioning. 
## 📥 How to use these patches

Click the button below, or manually add this repo url to Morphe Manager:

https://github.com/anonymous020797/morphe-patches

<a href="https://morphe.software/add-source?github=anonymous020797/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.3.2](https://github.com/anonymous020797/morphe-patches/releases/tag/v1.3.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**GameChanger**](PATCHES.md#gamechanger-comgcteammanager) | 1 | `2026.49.0.0` | [`com.gc.teammanager`](https://play.google.com/store/apps/details?id=com.gc.teammanager) |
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
./gradlew :patches:test              # run regression tests (fixture tests skip without an APK)
```

To run the GameChanger application-level tests, point `GAMECHANGER_APK` at the extracted
`2026.49.0.0` APK:

```sh
GAMECHANGER_APK=/path/to/com.gc.teammanager.apk ./gradlew :patches:test
```

God mode exposes independent `forceStaff` and `forceNonFan` boolean options; both default to
`true` to preserve the original behavior.

## 📄 License

GPL-3.0-only. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

This project is not affiliated with or endorsed by GameChanger Media.
