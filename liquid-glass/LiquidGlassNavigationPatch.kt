package app.morphe.patches.youtube.layout.buttons.navigation

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.settings.preference.ListPreference
import app.morphe.patches.shared.misc.settings.preference.NonInteractivePreference
import app.morphe.patches.shared.misc.settings.preference.PreferenceScreenPreference
import app.morphe.patches.shared.misc.settings.preference.SwitchPreference
import app.morphe.patches.youtube.misc.settings.PreferenceScreen
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded

/** Opt-in enhancement of the upstream Navigation bar patch. */
val liquidGlassNavigationPatch = patch(
    name = "Liquid Glass navigation",
    description = "Adds configurable v7 Liquid Glass lenses, presets, touch animation and battery-saver fallback. Enable the standard glass navigation bar and open Morphe settings > Navigation > Liquid Glass. Android 13+ for refraction.",
    default = false
) {
    dependsOn(navigationBarPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE)
    execute {
        setExtensionIsPatchIncluded(
            "Lapp/morphe/extension/youtube/patches/YouTubeGlassNavigationBar;"
        )
        PreferenceScreen.NAVIGATION.addPreferences(
            PreferenceScreenPreference(
                key = "morphe_liquid_glass_screen",
                sorting = PreferenceScreenPreference.Sorting.UNSORTED,
                preferences = setOf(
                    SwitchPreference("morphe_liquid_glass_enabled", summary = true),
                    ListPreference("morphe_liquid_glass_preset"),
                    NonInteractivePreference("morphe_liquid_glass_blur", tag = "app.morphe.extension.shared.settings.preference.SeekBarPreference", selectable = true),
                    NonInteractivePreference("morphe_liquid_glass_refraction", tag = "app.morphe.extension.shared.settings.preference.SeekBarPreference", selectable = true),
                    NonInteractivePreference("morphe_liquid_glass_opacity", tag = "app.morphe.extension.shared.settings.preference.SeekBarPreference", selectable = true),
                    NonInteractivePreference("morphe_liquid_glass_highlight", tag = "app.morphe.extension.shared.settings.preference.SeekBarPreference", selectable = true),
                    SwitchPreference("morphe_liquid_glass_power_saver", summary = true),
                    SwitchPreference("morphe_liquid_glass_touch", summary = true)
                )
            )
        )
    }
}
