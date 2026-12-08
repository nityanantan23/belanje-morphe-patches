# Shopee MY — in-app Morphe runner

Included in [Nity Mods](../../README.md), targeting **com.shopee.my 3.87.12 (38712)** only.

## Recommended selection

Use Morphe Expert mode and Recommended patches. This selects six patches:

- Nity rewards dashboard
- Direct Coins navigation
- Daily reward queue at 9 AM MY
- In-app reward runner
- In-app daily check-in
- In-app Farm harvest and watering

The legacy Accessibility engine and six legacy action selections are now disabled by default. They remain available individually. When the in-app runner is selected, the legacy runner stays idle. The recommended build adds no Accessibility service and requires no Accessibility grant or standalone assistant.

Long-press Shopee’s launcher icon → Coin rewards → Start in-app runner. Enable Automatic daily session for one attempt per Malaysian calendar day after 09:00 when Shopee is visible and the phone is unlocked. While foreground, the due time is checked every 30 seconds; paused apps do not run. This is not silent locked-phone background claiming. STOP is attached to Shopee’s own window; leaving the app stops a session.

## Execution

Check-in runs first against the live Coins native views. The runner presses an available explicitly labelled check-in control once, or moves on when no such control is present. It does not reset the claimed state. Farm is opened through the live Coins entry.

Farm runs only in the visible `https://games.shopee.com.my/farm/` WebView. The bundled script locates the game’s Egret scene controls and dispatches their normal touch events, without screenshots, screen-coordinate templates, private reward API requests, balance edits or quota changes.

It handles a ready Harvest Now control, a recognized available free 5-coin seed with verified selection, and up to three own-plant watering actions. An action is not retried until the expected water state changes. Missing/ambiguous controls, sold-out seeds, unconfirmed selection, unknown dialogs, login or verification stop the session. Limits: 90 seconds and eight actions. Reward confirmations end the run.

Friend assistance and rainwater remain **legacy-only** for this release. Lucky Draw, Poly/Go rolls and Live automation are not included. The hosted game can change independently of the APK, so unknown structures stop instead of guessing.

## Phone evidence and limits

On 8 December 2026, the diagnostic Farm adapter invoked the actual game’s ready Harvest control. Shopee displayed **5 Coins**, and the Coins balance increased **7 → 12**. This action used the same game-event mechanism as the production adapter, through the temporary diagnostic connection. That is separate from testing a second mature harvest through the integrated runner; no second ripe plant was available.

The integrated build installed in place with Morphe’s signing identity and retained the account. Android reported no enabled Accessibility services. Its native dashboard, manual start and Farm unavailable-seed state were observed. A verification puzzle was completed manually by the user.

Today’s check-in was already claimed, so an unclaimed-day check-in payout is **not verified**. The current picker had no free 5-coin seed, so live planting and subsequent watering of a new plant remain unverified. Watering limits/state changes, duplicate harvest prevention, origin/visibility guards and unknown dialogs are covered by 12 JavaScript fixture checks; verification and Malaysia 09:00 boundaries have 10 Java checks. Fixtures do not establish server reward credit.

See [verification](verification.json) for the final release test record. Original APK/XAPK files, signed app builds, account screenshots, tokens and signing keys are not distributed. Temporary WebView debugging used for discovery is absent from the production extension.

## Build

From the repository root, with JDK 25, Python 3.9+, Android platform 36 and build-tools 37.0.0:

```sh
python3 apps/shopee/scripts/build_mpp.py
node apps/shopee/tests/farm-runner.test.cjs
```

The build compiles both generated legacy Kotlin and the custom `app/nity/inapp/InAppPatches.kt`, then the Java extension and its bundled Farm adapter. It uses pinned official Morphe Desktop 2.6.3 and Gson artifacts, and Kotlin 2.4.21 from Gradle 9.9.3. A Gradle wrapper is supplied by the Belanje project. No original APK is needed to compile a patch source.

`patches.json` records the selection manifest; the custom Kotlin is maintained alongside generated Kotlin. Do not regenerate the legacy Kotlin through an older Studio template: it would overwrite the changed defaults and daily dependency. Build this source using the supplied script.
