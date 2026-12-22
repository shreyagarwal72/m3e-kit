# M3E Kit (`dev.m3e.kit`)

Standalone **Material 3 Expressive (M3E)** Jetpack Compose UI kit and live-view catalog APK, unifying components from **Spectra**, **Petal**, **PixelMusic**, and **Zenith**.

## Modules

| Module | Contents |
| :--- | :--- |
| `m3e-core` | `M3ETheme`, `M3ESeedPalette`, `M3EShapes`, `M3EMotion`, `CompositionLocal` hooks |
| `m3e-icons` | `M3EIcons` adaptive Rounded / Outlined icon registry |
| `m3e-navigation` | `M3EExpressiveHeader`, `M3EFloatingNavBar` |
| `m3e-components` | `M3ESectionHeader`, `M3EGroupedCard`, `M3EListRow`, `M3EBentoTile`, `M3EPrimaryButton`, `M3ETonalButton`, `M3ETogglePill`, `M3ESegmentedRow`, `M3ESwitch`, `M3EBadge`, `M3ESearchBar`, `M3EChatInput`, `M3EContainedLoadingIndicator`, `M3EWavyProgressBar`, `M3EStreakGauge`, `M3EFancySlider`, `M3EWavyArcSlider`, `M3EExpressiveScrollBar`, `M3EFeaturedCarousel`, `M3EEmptyStateBlob` |
| `m3e-catalog` | Live-view APK showcasing every component + interactive theme tuner |

## Using with Maven (GitHub Packages / JitPack / Local)

Each library module has `maven-publish` configured (`dev.m3e.kit:<module>:0.1.0`).

- **Publish locally:** `./gradlew publishToMavenLocal`
- **JitPack:** Push to GitHub and tag a release (e.g. `v0.1.0`); `jitpack.yml` is preconfigured.
- **Build live-view APK:** `./gradlew :m3e-catalog:assembleDebug` (also automated in `.github/workflows/build-apk.yml`).
