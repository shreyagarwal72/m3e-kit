# VanshuM3E Kit (`dev.m3e.kit`)

**Material 3 Expressive** Jetpack Compose UI kit and catalog APK. Components are ported from
[Spectra](https://github.com/shreyagarwal72/spectra) and prefixed `VanshuM3E`.

Licensed under **GPL-3.0-or-later**: apps that include the kit must be GPL-compatible. See `NOTICE`.

## Modules

| Module | Contents |
| :--- | :--- |
| `m3e-core` | `VanshuM3ETheme`, shapes, springs and haptics, typography, predictive back, shared transitions, window and progressive blur, page background |
| `m3e-icons` | `VanshuM3EIcons` |
| `m3e-navigation` | `VanshuM3EHeader`, `VanshuM3EFloatingNavBar`, animated nav icons |
| `m3e-components` | Grouped cards and rows, buttons, switches, chips, button groups, sliders, progress and loaders, search and chat inputs, bento grid, carousel, scaffold, dialogs, bottom sheets, snackbar, pull to refresh, tooltips, color picker, arc dial, tag; from PixelMusic: draggable scrollbar, wavy sliders, segment toggle, playback controls, marquee and auto-sizing text, shimmer, undo bar |
| `m3e-catalog` | Catalog APK with theme controls |

Requires `minSdk 26`, `compileSdk 37.1` and Compose UI `1.13.0-alpha03`.

## App hooks

- `VanshuM3ESounds.init(context)`: turn on UI sounds; the kit is silent until then.
- `VariableFontFactory.flexFontResId`: supply a variable font for `AppFont.FLEX`. Nunito is bundled.
- `LocalHeaderBlurEnabled`: set `false` to keep headers opaque.
- `VanshuM3EBlurPrefs.isOpaqueHost`: mark translucent-theme activities that draw an opaque page.

## Using with Maven (GitHub Packages / JitPack / Local)

Each library module has `maven-publish` configured (`dev.m3e.kit:<module>:0.2.0`).

- **Publish locally:** `./gradlew publishToMavenLocal`
- **JitPack:** Push to GitHub and tag a release (e.g. `v0.2.0`); `jitpack.yml` is preconfigured.
- **Build live-view APK:** `./gradlew :m3e-catalog:assembleDebug` (also automated in `.github/workflows/build-apk.yml`).
