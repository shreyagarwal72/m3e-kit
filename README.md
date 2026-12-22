# M3E Kit (`dev.m3e.kit`)

Standalone **Material 3 Expressive (M3E)** Jetpack Compose UI kit and live-view catalog APK, unifying components, motion, sound effects, navigation, and theming from **Spectra**, **Petal**, **PixelMusic**, and **Zenith**.

## Modules

| Module | Contents |
| :--- | :--- |
| `m3e-core` | `VanshuM3ETheme`, `VanshuM3EShapes`, `VanshuM3ESpring`, `VanshuM3EFonts` (`Nunito`), `VanshuM3ESounds` + `sfx_*.ogg` assets, `VanshuM3EBottomBlur`, `VanshuM3EWindowBlur`, `VanshuM3EPredictiveBack`, `VanshuM3ESharedTransition`, `VanshuM3EPageBackground`, `VanshuM3ENavBarState`, `VanshuM3ETapSounds`, `VanshuM3EText`, `SliderSupport` |
| `m3e-icons` | `VanshuM3EIcons` adaptive solid / outlined icon registry |
| `m3e-navigation` | `VanshuM3EHeader`, `VanshuM3EFloatingNavBar`, `VanshuM3ENavIcon`, `VanshuM3ENavHost` |
| `m3e-components` | Full M3E component suite including `VanshuM3EExtras`, `VanshuM3EHsvPicker`, `VanshuM3EInputs`, `VanshuM3ENavigationSurfaces`, `VanshuM3ETransientSurfaces`, `VanshuM3EMore`, PixelMusic-ported `pixel/*` (`VanshuM3EShimmerBox`, `VanshuM3ESineWaveLine`, `VanshuM3EToggleSegmentButton`, `VanshuM3EWavyArcSlider`, `VanshuM3EWavyMusicSlider`, `VanshuM3EWavySliderExpressive`, `VanshuM3EAnimatedPlaybackControls`, `VanshuM3EDismissUndoBar`), and `sliders/*` (`VanshuM3EFancySlider`, `CustomSlider`, `CustomRangeSlider`) |
| `m3e-catalog` | Live-view APK with `MainActivity`, `ExtrasShowcase`, `MoreShowcase`, `LatestShowcase`, and **Mellune's adaptive Material You launcher icon** (with monochrome themed icon support) |

## Building & Releasing

- **Debug APK (CI):** Every push to `main` runs [build-apk.yml](.github/workflows/build-apk.yml) and uploads `m3e-kit-catalog-debug`.
- **GitHub Releases:** Pushing a `v*` tag (e.g. `v0.1.0`) triggers [release.yml](.github/workflows/release.yml) to build and publish APKs with auto-generated release notes.
- **Local Gradle:**
  ```bash
  ./gradlew :m3e-catalog:assembleDebug
  ```

## Using with Maven / JitPack

Each library module configures `maven-publish` (`dev.m3e.kit:<module>:0.1.0`):

- **Publish locally:** `./gradlew publishToMavenLocal`
- **JitPack:** `jitpack.yml` is preconfigured — tag a release on GitHub to consume via JitPack.
