package app.morphe.patches.youtube.layout.buttons.overlay

import app.morphe.patcher.patch.patch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded

/** Not shown in Manager: part of the "Liquid Glass UI" patch. The official patch finds the buttons and the video. */
val liquidGlassPlayerPatch = patch(
    description = "Draws the video player buttons as Liquid Glass."
) {
    dependsOn(glassPlayerControlButtonsPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded("Lapp/morphe/extension/youtube/patches/LiquidGlassPlayer;")
    }
}
