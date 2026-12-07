Nity Mods 0.2.0-beta.4 fixes Change QR image showing the previous image.

- Each successfully imported QR is saved to a unique private filename, giving the React Native image cache a fresh URI.
- The active image changes only after the new PNG and filename setting are saved. Invalid image selection preserves the previous QR.
- Existing QR images saved by earlier versions remain readable and migrate on replacement.
- Keeps the beta.3 startup fix and all current Nity Mods features.

Android storage smoke test covers migration, replacement URI and pixels, old-file cleanup, invalid-image preservation, removal, and reupload. Test app uses a separate package and storage. Full Belanje gallery/preview confirmation on a phone remains pending.

Enable pre-release in Morphe and repatch the original Belanje 5.7.0 (151) APK. Install using the same signing key as your current patched build.
