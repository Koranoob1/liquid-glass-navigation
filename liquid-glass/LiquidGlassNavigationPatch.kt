package app.morphe.patches.youtube.layout.buttons.navigation

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded

/** Opt-in enhancement of the upstream Navigation bar patch. */
val liquidGlassNavigationPatch = patch(
    name = "Liquid Glass navigation",
    description = "Adds v6 Balanced AndroidLiquidGlass-derived lenses, contrast correction and touch refraction with battery-saver fallback to the glass navigation bar (refraction on Android 13+). Enable Glass navigation bar in YouTube settings. Falls back to the original glass.",
    default = false
) {
    dependsOn(navigationBarPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/youtube/patches/YouTubeGlassNavigationBar;"
        )
    }
}
