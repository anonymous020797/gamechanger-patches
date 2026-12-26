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
> **[v1.0.11](https://github.com/anonymous/gamechanger-patches/releases/tag/v1.0.11)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**GameChanger**](PATCHES.md#gamechanger-comgcteammanager) | 1 | `2026.49.0.0` | [`com.gc.teammanager`](https://play.google.com/store/apps/details?id=com.gc.teammanager) |
| 2 | [**PepPedia**](PATCHES.md#peppedia-orgpeppediapeppedia) | 1 | `2.2.0` | [`org.peppedia.peppedia`](https://play.google.com/store/apps/details?id=org.peppedia.peppedia) |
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
