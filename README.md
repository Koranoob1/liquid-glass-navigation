# Liquid Glass Navigation

Unofficial experimental Morphe-derived YouTube patch. Not affiliated with MorpheApp.

CI checks out pinned [Morphe Patches](https://github.com/MorpheApp/morphe-patches) tags and applies the small source overlay before building a full MPP bundle.

- main: upstream v2.5.0 stable candidate.
- dev: upstream v2.6.0-dev.4 prerelease candidate.
- Liquid Glass v2: visible layered specular highlights and a selected-tab lens even on flat backgrounds; Android 13+ adds stronger AGSL refraction and safe overlapping sibling sampling. Older Android uses the optical overlay without refraction. Real backdrop distortion requires overlapping content and is device-dependent.
- Select **Liquid Glass navigation** and enable the original Glass navigation bar in YouTube settings. Use the resulting full bundle instead of combining it with the official one.
- No universal Manager/Patcher/YouTube compatibility or device test is claimed.

## Source and license

GPL-3.0 with upstream additional section 7 conditions. The complete corresponding modified source and original LICENSE and NOTICE are included in build artifacts. See [upstream license](https://github.com/MorpheApp/morphe-patches/blob/v2.5.0/LICENSE) and [NOTICE](https://github.com/MorpheApp/morphe-patches/blob/v2.5.0/NOTICE). This is a modified, unofficial project.

## Build

See Actions for CI. For local builds, clone the desired upstream tag, run `python3 liquid-glass/apply.py /path/to/morphe-patches`, then run `./gradlew :patches:buildAndroid` in the upstream checkout with JDK 21, Android SDK and GitHub Packages access.

If GitHub Packages access fails, configure a read-only packages credential as repository secret MORPHE_PACKAGES_TOKEN and its username as variable MORPHE_PACKAGES_USER. Never commit credentials.

The initial CI builds downloadable artifacts, not verified stable releases. Test the resulting MPP and APK before publishing.
