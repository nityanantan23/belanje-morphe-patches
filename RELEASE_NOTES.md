Adds a local DuitNow QR image to Belanje payment reminders:

- Upload a bank/e-wallet QR from Android's document picker and reuse it later.
- Change or remove the saved QR.
- Choose whether to attach the QR alongside the existing reminder text in Android's share menu.

Supports the supplied Belanje 5.7.0 (151) Hermes bundle only. Patch application and bytecode checks pass; phone testing is pending. A complete original APK set is required because the supplied APK is a base-only split package.

The patched build disables downloaded Expo JavaScript updates to preserve the modified bundled logic. This is a third-party experimental patch, not an official Belanje or Morphe release. No personal QR, bank details, or original APK is included.

Add `https://github.com/nityanantan23/belanje-morphe-patches` as a patch source in Morphe Manager, or use the release MPP in Morphe Desktop.
