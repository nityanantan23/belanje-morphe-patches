# Belanje Reminder QR Patch

Adds a local DuitNow QR image attachment to Belanje's payment-reminder share flow.

[Add to Morphe](https://morphe.software/add-source?github=nityanantan23/belanje-morphe-patches) · [Latest release](https://github.com/nityanantan23/belanje-morphe-patches/releases/latest)

In Morphe Manager, add this patch source: `https://github.com/nityanantan23/belanje-morphe-patches`.

**Experimental:** patch application is verified; Android device testing is pending. Use the matching full Belanje 5.7.0 (151) APK set.

## Behavior

1. Create a payment reminder in Belanje and tap its share action.
2. A payment-reminder dialog opens with the original message.
3. Use **Upload QR image** to select your existing bank/e-wallet QR through Android's document picker.
4. Review the saved QR preview. Leave **Include DuitNow QR** selected to share the image and reminder text together through Android's share menu, or clear it for text-only sharing.
5. Use **Change QR image** or **Remove saved QR** in the same dialog whenever needed.

The image is stored privately on the device and reused for later reminders. The patch does not generate a payment QR, change its recipient, embed the amount, or send payments. The receiving app decides how to display a shared image and text. Other Belanje share actions keep their original behavior.

The patched build disables Expo's downloaded JavaScript updates so they cannot silently replace the patched embedded logic. Future app updates need a compatible patch build.

## Supported build and installation status

- Package: `com.aizztech.belanje`
- Version: `5.7.0`, version code `151`
- Supplied base APK SHA-256: `e933b78426114db4a83a7b089c2508134edd71a84939518ea6d9a69eb232d380`
- Hermes bundle SHA-256: `39583ecec5b86d9433aed9158f0261d17435d5d19ae8a2932a10000e5df91158`
- Required Morphe Patcher API: `2.8.2` or compatible newer release.

**The supplied APK is only the base of a split installation.** Its manifest requires ABI and density splits, and it contains no native `.so` libraries. A patched copy of this base alone is not a standalone installer. Supply a complete `.apks`, `.apkm`, `.xapk`, or `base.apk` plus all matching split APKs from the same installed version before assembling an installable package. All parts of a patched split installation must be signed consistently.

The MPP has been loaded and applied successfully by official Morphe Desktop 2.6.3 to the supplied base. Android device testing is still pending. App startup, image selection, the recipient app's attachment handling, and the original app's integrity/signature checks have not been verified on a phone. Do not uninstall an existing installation just to try a base-only development artifact; uninstalling can remove local app data.

## Build the MPP without GitHub Packages credentials

Requirements: Python 3.9+, JDK 21 or newer to run Morphe Desktop, `javac`, `jar`, and an Android SDK with a platform and build-tools. Set `ANDROID_HOME` or `ANDROID_SDK_ROOT` if needed. A Kotlin compiler is found in the Gradle 9.9.3 distribution; if absent, the script invokes the bundled Gradle wrapper with `--version` to download that distribution.

```sh
python3 scripts/build_mpp.py --out Belanje-Reminder-QR-0.1.0.mpp
```

Use `--java /path/to/jdk21-or-newer/bin/java` if the default Java is older. Optional flags: `--desktop-jar /path/to/morphe-desktop-2.6.3-all.jar` and `--kotlin-lib-dir /path/to/gradle-9.9.3/lib`.

The script downloads the official Desktop 2.6.3 JAR if necessary, checks its pinned SHA-256, compiles the native helper and Kotlin patch, packages both desktop class files and Android DEX, then checks that Morphe can list the patch. Build files stay under `.local/`. No personal QR image or original APK is included in the bundle.

The GitHub Actions release workflow uses this public-JAR build. Pushes to main/dev verify compilation and save an artifact. Publishing a version tag (for example `v0.1.0`) creates a release, uploads the MPP, and updates Morphe metadata. The optional upstream Gradle build still requires access to the Morphe Gradle plugin and dependencies.

## Apply to the supplied base for development verification

This validates patch application only. It does not create a standalone installable app.

```sh
java -jar /path/to/morphe-desktop-2.6.3-all.jar patch \
  --patches Belanje-Reminder-QR-0.1.0.mpp \
  --unsigned --out patched-base.apk \
  --result-file patch-result.json Belanje.apk
```

There is also an alternate Apktool developer build:

```sh
python3 scripts/build_apk.py Belanje.apk --allow-base-only --out patched-base.apk
```

It requires Apktool, Android SDK tools, and `javac`, and locally signs its output. Its `.local/signing.jks` is for local development only; retain it if reusing that signing identity. Prefer the Morphe MPP workflow for normal patching.

## Implementation

- `ReminderQrPatch.kt` verifies the original Hermes bundle hash, tags only the debt payment-reminder share call, hooks React Native's native share method, and adds a result handler for the image picker.
- `ReminderQr.java` implements the local dialog, image import, persistence, removal, and attachment sharing. It uses the app's existing non-exported Expo SharingFileProvider with URI read grants. No manifest permission or provider is added.
- `patch-spec.json` records the exact bytecode fingerprint and relocation information. Builds with a different bundle fail instead of modifying unknown bytecode.
- The manifest's existing `expo.modules.updates.ENABLED` setting is changed to `false`; no new Android permission or provider is added.
- The original reminder's message building and optional private-balance link are preserved. The patch appends two Hermes instructions, relocates that function, updates its branches/exception table, and recalculates the bundle footer hash.

## Verification

- Kotlin patch and Java helper compiled successfully; D8 produced Android-compatible DEX.
- Official Morphe Desktop loaded the bundle and applied the patch successfully.
- Morphe's result report recorded successful patching and rebuilding, with no failed patches.
- The Morphe and alternate Python implementations produced identical patched Hermes bundles.
- An independent Hermes parser read the modified bundle; branch and exception-table checks passed and other function bodies stayed unchanged.
- A local base-only APK build passed APK signing verification. It is not distributed as an installer because the required splits are missing.
- No device was connected. Runtime tests remain outstanding.

## License

GPL-3.0, following the upstream template. See `LICENSE` and `NOTICE`. This is a third-party patch and is not authored or endorsed by Morphe or Belanje.
