> This app is included in [Nity Mods](../../README.md). Use the combined source for new installations.

# Shopee MY 3.87.12 — Nity Morphe patches

Bundle version: **0.3.0-beta.1**. Target: **com.shopee.my 3.87.12 (38712)**, from the supplied XAPK.

## GitHub release and Morphe source

Download the [beta release](https://github.com/nityanantan23/nity-mods/releases/tag/v0.3.0-beta.2).

For a remote source in Morphe, use:

`https://raw.githubusercontent.com/nityanantan23/nity-mods/main/patches-bundle.json`

The release contains the exact tested MPP, source ZIP, patch list and verification report. Original Shopee APK/XAPK files are not distributed.

## Install the patch source

1. In Morphe, open **Sources → + → Local** and select `nity-mods-0.3.0-beta.2.mpp`.
2. Enable **Expert mode** to choose individual patches.
3. Select Shopee 3.87.12 and provide the original `Shopee-MY-12-12-Birthday-Sale-3.87.12.xapk`. Use the full XAPK: it includes the native libraries missing from a base-only APK. The complete XAPK merge/patch/rebuild was tested with Morphe Desktop 2.6.3.
4. Choose the patches below and build. Dependencies are added automatically.
5. Review the installation result before installing. This bundle retains the `com.shopee.my` package name. A differently signed installed copy can require uninstalling it, which removes its local data. No Shopee installation was replaced during this work.

Morphe documents [local patch sources](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patch-sources.md#local), [Expert mode selections](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patching-expert-mode.md#4-select-patches), and [split-bundle merging](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patching-expert-mode.md#optimize-for-device-architecture).

## Ten separate selections

| Patch | What it adds | Dependency |
|---|---|---|
| Nity rewards dashboard | Coin rewards app-icon shortcut, manual coin journal and optional local reminders | None |
| Direct Coins navigation | Opens the registered `/shopee-coins` page directly | Dashboard |
| Reward automation engine | Opt-in Accessibility runner, screen matching and floating STOP control | Dashboard |
| Daily reward queue at 9 AM MY | Allows one automatic attempt per Malaysian calendar day, after 9 AM, while Shopee is visible and unlocked | Engine |
| Daily check-in assist (experimental) | Attempts an explicitly labelled check-in control on the recognized Coins screen | Engine |
| Farm harvest assist | Recognizes Farm artwork and Harvest Now; stops on a reward confirmation | Engine |
| Farm 5-coin seed assist | Selects and plants the available 5-coin seed in the recognized picker | Engine |
| Farm rainwater assist | Collects the inspected free rainwater prompt | Engine |
| Farm watering assist | Allows up to three own-plant watering taps per session | Engine |
| Farm visible-friends assist | Gives water to recognized eligible game friends visible on the first page | Engine |

The dashboard and action capabilities are selected by default; the engine is pulled in when an action requires it. Dashboard-only and individual feature selections are supported. Unselected capabilities are absent from the APK's immutable capability assets and cannot be enabled through app preferences. A missing configuration file does not unlock them.

## Open and configure the dashboard

Open the patched app once. Long-press its launcher icon and choose **Coin rewards**.

For automation, enable **Nity reward claim assistant** manually in Android **Accessibility → Installed apps**, then return to the dashboard. Automation requires Android 11 or newer. Start manually, or turn on **Automatic daily session** for the 9 AM Malaysia queue.

The daily queue is opt-in. It does not unlock your phone or claim invisibly behind other apps. It starts once when Shopee is in front after the due time. Sessions stop after three minutes, twelve actions, leaving Shopee, verification prompts, screenshot failure, or an unrecognized screen. Android may delay the reminder notification. A manual retry remains available after an automatic attempt.

A reward confirmation ends the session. Automatically closing the confirmation and replanting again in that same session is not implemented.

## Using the existing Nity Coin Assistant

If the standalone Nity Coin Assistant Accessibility service is enabled, this patched runner stays idle and its Start button opens the standalone dashboard. The standalone app keeps its own settings; Morphe selections control the runner inside the patched app.

To test these Morphe selections specifically, disable the standalone Accessibility service and enable the service belonging to patched Shopee. This keeps one runner in charge. It does not require uninstalling the standalone app.

## Current limits

- The direct Coins route was opened successfully in the installed 3.86.41 app. The relevant route module is byte-identical in the supplied 3.87.12 package. Opening the route in a complete patched 3.87.12 runtime remains untested.
- Unclaimed-day check-in testing is pending. The existing check-in was already claimed during inspection.
- Farm visual references are bound to the inspected **1440×3120 portrait layout**. Layout changes, scrolled friend lists, bundles or unfamiliar animations can stop a run. Friend assistance does not sync contacts, send invitations or scan every friend page.
- Lucky Draw, Poly/Shopee Go rolls and Live claim automation are **not included**. Static module names alone do not establish a valid active campaign or a claim-ready control. The dashboard includes the official Shopee Go information-page shortcut only.
- There are no private reward API calls, fabricated balances, quota changes or watch-time changes. The journal remains a manual local record.

## Verification completed

- Compiled ten compatible Morphe patches and generated patch metadata.
- Applied/rebuilt against both the extracted 3.87.12 base APK and the **complete supplied XAPK**. The merged output contains all 167 ARM64 native libraries.
- Verified dashboard-only and watering-only patch selections. The latter contains only the watering capability flag plus its engine/dashboard dependencies.
- **56 Android checks passed** across all capabilities, no capabilities, watering-only and missing-configuration fixtures. These used the actual generated capability assets and compiled extension; the test runner dispatched no real taps.
- Nine Studio engine tests and four recipe-validation guard cases passed.

The full patched Shopee app has **not** been installed, launched or tested for login and actual coin claims. Compilation, patch application and capability tests do not establish complete runtime compatibility.

The Studio project is `Shopee MY 3.87.12 Nity rewards`. The source ZIP contains the recipe, generated Kotlin, Java extension and reference assets. It excludes the original APKs, generated APK outputs and signing keys.

## Source and build provenance

`patches.json` is the Nity Patch Studio recipe; `patches/` contains the generated Kotlin patches and resources, and `extensions/` contains the Android Java companion. This export is a Studio project, not a standalone Gradle project. Compile it using Nity Patch Studio's project build pipeline. The published MPP was compiled with Morphe Desktop 2.6.3 (patcher 2.8.2), Kotlin 2.4.21, Java 25 and Android build-tools 37.0.0.

The verified release binary SHA-256 is `a07f7ba57c547a3b01b002b0111334eb43c68c91caec0bd180d79735553b0abc`. See `verification.json` for completed checks and their limits.
