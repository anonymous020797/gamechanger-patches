# How to push semantic-versioned updates

This repository releases itself with [semantic-release](https://github.com/semantic-release/semantic-release),
the same way `hxreborn/morphe-patches` does: **you write conventional commits, the
machine decides the version, cuts the tag, builds the `.mpp` bundle, regenerates the
indexes, and publishes the GitHub release.** You never hand-edit a version number or
write a changelog entry by hand.

---

## 1. The version contract

Versions are `MAJOR.MINOR.PATCH` and follow [SemVer](https://semver.org/). The bump is
chosen entirely from your commit messages by the rules in [`.releaserc`](.releaserc):

| Your commit | Release | Use it for |
|---|---|---|
| `fix: ...` | **PATCH** | A patch stopped working, matched the wrong method, or misbehaves. |
| `perf: ...` | **PATCH** | A patch is faster, smaller, or more robust with no behaviour change. |
| `bump: ...` | **PATCH** | Support for a new GameChanger version (new target added to `AppCompatibilities`). |
| `feat: ...` | **MINOR** | A new patch, or a new user-facing option on an existing patch. |
| `feat!: ...` or any commit with a `BREAKING CHANGE:` footer | **MAJOR** | A patch is removed, renamed, or changes behaviour incompatibly. |
| `build(Needs bump): ...` | **PATCH** | Forces a release for build-only changes that still need shipping. |
| `chore:`, `docs:`, `style:`, `refactor:`, `test:`, `ci:` | *no release* | Housekeeping. These never trigger a version on their own. |

The commit **scope** is the app or area, e.g. `fix(gamechanger): ...`, and shows up in
the release notes. The **subject** is the one-line description.

### Writing a good commit

```
feat(gamechanger): add option to keep the Plus trial banner

Adds a boolean option to the Unlock premium patch so users can keep the
Plus free-trial banner visible.

Closes #12
```

- Lowercase, imperative subject ("add", not "added").
- Scope in parentheses when it helps.
- `Closes #N` / `Fixes #N` in the footer links and closes issues automatically.
- A `!` after the type (`feat!:`) **or** a `BREAKING CHANGE: <text>` footer forces MAJOR.

---

## 2. The branch model

Two long-lived branches, exactly like the upstream repo:

- **`dev`** — integration branch. Every push here publishes a **pre-release**
  (`vX.Y.Z-dev.N`, tagged `prerelease` on GitHub). Use it to stage and test a batch
  of changes before they go stable.
- **`main`** — the stable branch. Every push here that contains a releasable commit
  publishes a **stable** release.

The flow:

1. Do your work on `dev` (or a feature branch merged into `dev`).
2. Push `dev` → semantic-release cuts a pre-release so you can test the `.mpp` in Morphe.
3. When it's good, open a pull request `dev` → `main`. The
   [`open_pull_request.yml`](.github/workflows/open_pull_request.yml) workflow opens it
   for you automatically on every push to `dev`.
4. Merge the PR into `main` → semantic-release cuts the **stable** release.
5. The release workflow back-merges `main` into `dev` so the branches never drift.

> You do not merge `main` into `dev` by hand. The `backmerge` job in
> [`release.yml`](.github/workflows/release.yml) keeps `dev` in sync after every release.

---

## 3. What happens automatically on a push

When a push to `main` (or `dev`) contains a releasable commit, the
[`Release`](.github/workflows/release.yml) workflow runs semantic-release, which:

1. **Analyzes** the commits since the last tag and computes the next version.
2. **Builds** the patches bundle with Gradle (`gradle-semantic-release-plugin` runs
   `./gradlew publish`, which depends on `generatePatchesList`), producing
   `patches/build/libs/patches-<version>.mpp`.
3. **Regenerates** [`patches-list.json`](patches-list.json) (via `./gradlew
   generatePatchesList`) and stamps it with the new version, then regenerates the
   patch tables in `README.md` and `PATCHES.md` (via
   `.github/scripts/generate_patches_readme.py`).
4. **Writes** the release notes into `CHANGELOG.md` and updates `version` in
   `gradle.properties`.
5. **Commits** those generated files back with `chore: Release vX.Y.Z [skip ci]`
   (`@semantic-release/git`).
6. **Tags** `vX.Y.Z` and publishes a **GitHub release** attaching the `.mpp` bundle
   (`@semantic-release/github`).
7. **Publishes** `patches-bundle.json` (the index Morphe Manager reads) back to the
   branch (`@semantic-release/exec` success step).
8. **Attests** build provenance for the bundle.

Because the generated files are committed with `[skip ci]`, the release commit does
not trigger another release — no infinite loop.

---

## 4. Day-to-day recipes

### Ship a bug fix
```sh
git checkout dev
# ...edit the patch...
git commit -am "fix(gamechanger): match the obfuscated recap getter on 2026.50"
git push origin dev          # pre-release cut
# open/merge the dev -> main PR when ready -> stable release
```

### Add support for a new GameChanger version
1. Add the new target in
   [`AppCompatibilities.kt`](patches/src/main/kotlin/app/morphe/patches/shared/compat/AppCompatibilities.kt):
   ```kotlin
   targets = listOf(
       AppTarget(version = "2026.49.0.0", versionCode = 200188, minSdk = 30),
       AppTarget(version = "2026.50.0.0", versionCode = 200195, minSdk = 30), // new
   ),
   ```
2. If the new version renamed/obfuscated a target method, update the matching
   `Fingerprint` in [`Fingerprints.kt`](patches/src/main/kotlin/app/morphe/patches/gamechanger/misc/premium/Fingerprints.kt).
3. Commit with the `bump` type so it ships as a PATCH:
   ```sh
   git commit -am "bump(gamechanger): add support for 2026.50.0.0"
   ```

### Add a new patch
1. Create `patches/src/main/kotlin/app/morphe/patches/gamechanger/<area>/<Feature>Patch.kt`
   and a sibling `Fingerprints.kt` if you need new fingerprints.
2. Register compatibility with `compatibleWith(AppCompatibilities.GAMECHANGER)`.
3. Commit with `feat`:
   ```sh
   git commit -am "feat(gamechanger): add AMOLED dark theme patch"
   ```
   This cuts a MINOR release.

### Force a release for a build-only change
```sh
git commit -am "build(Needs bump): refresh the Morphe patcher dependency"
```

---

## 5. Releasing without the CI (manual fallback)

If you are not running on GitHub Actions, or you want to cut a release locally:

```sh
# 1. Bump the version in gradle.properties (semantic-release would do this for you).
# 2. Build the bundle and regenerate the index:
./gradlew generatePatchesList
# 3. Stamp the index with the version and refresh the docs:
jq '.version="1.1.0"' patches-list.json > tmp.json && mv tmp.json patches-list.json
python3 .github/scripts/generate_patches_readme.py anonymous/gamechanger-patches main patches-list.json README.md
# 4. Commit, tag, and push:
git commit -am "chore: Release v1.1.0"
git tag v1.1.0
git push origin main --tags
# 5. Create the GitHub release for v1.1.0 and attach patches/build/libs/patches-1.1.0.mpp
```

Never edit `patches-list.json` by hand when semantic-release is active — the `NOTE`
at the top of the file warns that manual edits break releases and third-party tools.

---

## 6. Rules of thumb

- **One logical change per commit.** The version is derived from commits, so a mixed
  commit releases the highest bump it contains and muddies the changelog.
- **`bump:` for new app versions, `feat:` for new patches.** Mixing them releases the
  wrong thing.
- **Never hand-edit generated files** (`patches-list.json`, the `PATCHES_START` block
  in `README.md`, `PATCHES.md`, `CHANGELOG.md`, the `version` in `gradle.properties`).
  They are rewritten on every release.
- **Test on `dev` first.** Pre-releases let you validate the `.mpp` in Morphe before it
  becomes the stable release users get.
- **Keep fingerprints tight.** Match on `definingClass` + method name + signature so a
  patch never silently matches the wrong method after an app update.
