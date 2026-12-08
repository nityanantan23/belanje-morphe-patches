# Nity Mods

One Morphe source for **Belanje** and **Shopee MY**, with seventeen individually selectable patches.

[Add to Morphe](https://morphe.software/add-source?github=nityanantan23/nity-mods) · [Combined beta release](https://github.com/nityanantan23/nity-mods/releases/tag/v0.3.0-beta.2)

## Add the source

In Morphe, add `https://github.com/nityanantan23/nity-mods` as a GitHub source, or use this remote metadata URL:

```text
https://raw.githubusercontent.com/nityanantan23/nity-mods/main/patches-bundle.json
```

Both main and dev publish the same combined beta metadata. Select the app you want to patch and enable Expert mode to choose its individual patches. Morphe filters by package and supported version. You only need one Nity Mods source; remove a separate Shopee source from Morphe if already added.

## Supported apps

| App | Supported version | Patches | Guide and source |
| --- | --- | --- | --- |
| Belanje | 5.7.0 (151), `com.aizztech.belanje` | 7 | [Belanje](apps/belanje/README.md) |
| Shopee MY | 3.87.12 (38712), `com.shopee.my` | 10 | [Shopee MY](apps/shopee/README.md) |

### Belanje

- Nity Mods menu
- DuitNow QR storage
- Payment reminder QR
- Bill split QR controls
- Personal premium flags
- Business premium flags
- Remove local plan limits

The plan flags affect local UI logic; backend permissions and quotas still apply.

### Shopee MY

- Nity rewards dashboard
- Direct Coins navigation
- Reward automation engine
- Daily reward queue at 9 AM MY
- Daily check-in assist (experimental)
- Farm harvest assist
- Farm 5-coin seed assist
- Farm rainwater assist
- Farm watering assist
- Farm visible-friends assist

Automation is opt-in, requires manually enabled Accessibility, and runs with Shopee visible and the phone unlocked. Farm references target 1440×3120 portrait. Lucky Draw, Poly/Go rolls and Live automation are not included. Full patched Shopee startup, login and actual claims remain untested.

## Installation

Use your own original matching full APK/split bundle. The combined MPP is a patch source, not an app installer. App package names are retained; a different signing key may require uninstalling the original app, which removes local data. See the app guides before installing.

Existing Belanje releases and Git history are preserved after renaming the repository. The former Belanje repository URL redirects here. The separate Shopee repository is retained as a migration pointer; ongoing combined releases live here.

## Build the combined bundle

Requirements: Python 3.9+, JDK 21 or newer, Android SDK build-tools 37.0.0. Set `JAVA_HOME` and `ANDROID_HOME`.

```sh
python3 scripts/combine_bundles.py
```

The script checks pinned SHA-256 hashes of both published input bundles (downloaded into the ignored `bundles/` cache), preserves their app-specific extension/resource files, recompiles their JVM patch classes together into one Android DEX, and writes `dist/nity-mods-0.3.0-beta.2.mpp`, metadata and checksums. Morphe Desktop 2.6.3 is downloaded from its official release and its checksum is verified. Pass `--desktop-jar` to reuse a local copy.

The original per-app source and build instructions are under `apps/`. This aggregation build does not recompile per-app extensions or alter their behavior. Update an app's source, rebuild its input MPP, then update the pinned aggregation checksum together for future changes. Original app APKs, QR images and signing keys are not included.

## Verification and licensing

See [combined verification](verification/combined.json), [Shopee verification](apps/shopee/verification.json) and the Belanje guide. Source license notices are retained per app: Belanje GPL-3.0, Shopee AGPL-3.0-or-later. The combined distribution uses AGPL-3.0-or-later. Third-party patches; not endorsed by the app publishers or Morphe.
