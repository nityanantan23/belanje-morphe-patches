Nity Mods 0.2.0-beta.3 fixes unsafe Hermes register allocation in beta.1/beta.2.

- Injected code now uses four new local registers at the beginning of each frame.
- All original register operands are rebased, preserving outgoing argument and VM metadata positions.
- Keeps combined Personal + Business local flags, unlimited local caps, saved DuitNow QR and integrated controls.

Repatch the original Belanje 5.7.0 (151) APK with this version; do not patch an already modified APK. Server permissions and backend quotas remain unchanged. Android phone validation is still required.
