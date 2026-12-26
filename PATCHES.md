# Patches

> Generated from `patches-list.json` for **v1.0.0** (`main`) · **1 patch** across **1 app** · back to [README](README.md)

---

## GameChanger (com.gc.teammanager)

<img src="https://publicmetadata.co.uk/com.gc.teammanager" width="48" height="48" align="top" alt="">

**Supported versions:**

| 2026.49.0.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="gamechanger-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/morphe/patches/gamechanger/misc/premium/UnlockPremiumPatch.kt) | Unlocks GameChanger Premium: premium game recaps, clips and player stats, and removes the paywall access gates from the video tabs. |

### What "Unlock premium" changes

GameChanger funnels every paid feature through a single entitlement check,
`LoggedInUserKt.isPremiumAccessLevel(UserAccessLevel)`, which returns `true` only
for the `PREMIUM` access level. The patch makes that check return `true`
unconditionally, so Premium game recaps, the premium clip/video trays on the team
and event video tabs, and premium player stats all unlock. It also clears the
per-item `requiresPremium` flags on the game-recap, game-stats and season-summary
network models so individually-locked items open without the paywall.

| Target | Method | Change |
|---|---|---|
| `LoggedInUserKt` | `isPremiumAccessLevel(UserAccessLevel)Z` | `returnEarly(true)` |
| `TeamClipsListComposeFragment` | `getHasPremiumAccess()Z` | `returnEarly(true)` |
| `EventClipsListComposeFragment` | `getHasPremiumAccess()Z` | `returnEarly(true)` |
| `EventVideoTabComposeFragment` | `getHasPremiumAccess()Z` | `returnEarly(true)` |
| `TeamVideoTabComposeFragment` | `getHasPremiumAccess()Z` | `returnEarly(true)` |
| `NetworkPlayerGameRecap` | `getRequiresPremium()Z` | `returnEarly(false)` |
| `NetworkPlayerGameStats` | `getRequiresPremium()Z` | `returnEarly(false)` |
| `NetworkPlayerSeasonSummary` | `getRequiresPremium()Z` | `returnEarly(false)` |
