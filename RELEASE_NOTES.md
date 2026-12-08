# Nity Mods 0.4.0-timer-test.1

Experimental local countdown demo for Shopee MY 3.87.12, bundled with the seven unchanged Belanje patches. Twenty-one selectable patches remain available.

The Nity rewards dashboard now includes **Timer test → Open 30-second test**. Start runs a separate 30-second countdown, Reset returns it to 00:30, and leaving the screen cancels it. Opening the test stops any active Nity claim session. The demo sends no reward requests and writes no coin records. Existing separately selected reward features otherwise retain their behavior.

**This release does not shorten the actual Watch & Earn timers in Live, Video, Drama or For You, and does not test whether shortening those timers enables Claim.** Isolation of every production reward submission path has not been established.

Phone verification: updated the existing installation using the same signing identity; launched the dashboard and observed the local countdown running and completing at 00:00 with “Test complete · no reward requested.” Compilation, D8 packaging, full XAPK patch/rebuild, signature matching and update installation passed.

Only source code, the combined Morphe patch bundle, metadata and checksums are published. App APKs, signing keys, account screenshots, proprietary module dumps and diagnostic probes are excluded.

The default main/dev source stays at 0.4.0-beta.2. For this test, import the release MPP manually, or use the timer-test branch metadata.
