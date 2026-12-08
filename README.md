# Liquid Glass Navigation

Unofficial experimental Morphe-derived YouTube patch. Not affiliated with MorpheApp.

CI checks out pinned [Morphe Patches](https://github.com/MorpheApp/morphe-patches) tags and applies the small source overlay before building a full MPP bundle.

- main: upstream v2.5.0 stable candidate.
- dev: upstream v2.6.0-dev.4 prerelease candidate.
- Liquid Glass v6 Balanced: contrast-aware optical shading, native background preference, bounded fallback capture (at most about 30 recordings/s in stable geometry), one sample for the resting bar, three-channel dispersion during tab motion, and battery-saver native fallback. Android 13+ for GPU refraction. Actual power savings require device measurements.
- Select **Liquid Glass navigation** and enable the original Glass navigation bar in YouTube settings. Use the resulting full bundle instead of combining it with the official one.
- No universal Manager/Patcher/YouTube compatibility or device test is claimed.

## Diagnostics

Use `adb logcat -s LiquidGlassNavigation` to verify `v6 optional patch active`, `v6 renderer active`, and the number of overlapping views. Enable original Glass navigation bar and select the optional patch when patching a fresh APK.

Lens math is adapted from the supplied AndroidLiquidGlass 2.0.2 `Shaders.kt` and `Lens.kt`; styling and motion follow `LiquidBottomTabs.kt`, `Highlight.kt`, and `DampedDragAnimation.kt`. Haze 2.2.0 blur/effect reuse and noise/tint principles are adapted without importing the Compose libraries. See the third-party attribution and Apache license in `liquid-glass/`. This is not Apple's proprietary implementation.

## Source and license

GPL-3.0 with upstream additional section 7 conditions. The complete corresponding modified source and original LICENSE and NOTICE are included in build artifacts. See [upstream license](https://github.com/MorpheApp/morphe-patches/blob/v2.5.0/LICENSE) and [NOTICE](https://github.com/MorpheApp/morphe-patches/blob/v2.5.0/NOTICE). This is a modified, unofficial project.

## Build

See Actions for CI. For local builds, clone the desired upstream tag, run `python3 liquid-glass/apply.py /path/to/morphe-patches`, then run `./gradlew :patches:buildAndroid` in the upstream checkout with JDK 21, Android SDK and GitHub Packages access.

If GitHub Packages access fails, configure a read-only packages credential as repository secret MORPHE_PACKAGES_TOKEN and its username as variable MORPHE_PACKAGES_USER. Never commit credentials.

The initial CI builds downloadable artifacts, not verified stable releases. Test the resulting MPP and APK before publishing.
