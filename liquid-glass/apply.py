#!/usr/bin/env python3
"""Apply only to matching upstream source shapes; refuse partial or ambiguous changes."""
import argparse
from pathlib import Path

HERE = Path(__file__).resolve().parent
YT = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/YouTubeGlassNavigationBar.java"
GLASS = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/GlassCapsuleDrawable.java"
NAV_PATCH = "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/navigation/NavigationBarPatch.kt"
NAV = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java"
MINIPLAYER = NAV.replace("NavigationBarPatch", "MiniplayerPatch")
SETTINGS = "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/Settings.java"
FRAGMENT = "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/preference/YouTubePreferenceFragment.java"
MENU = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/GlassMenusPatch.java"
SNACKBAR = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/SnackbarPatch.java"
OFFICIAL = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/liquidglass/LiquidGlassSettings.java"
PLAYER = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/GlassPlayerControlsPatch.java"
SPOOF = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/spoof/MicroGStreamSpoofingPatch.java"
SPOOF_PATCH = "patches/src/main/kotlin/app/morphe/patches/shared/misc/spoof/MicroGStreamSpoofingPatch.kt"
ARRAYS = "patches/src/main/resources/addresources/values/youtube/arrays.xml"
SHARED = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/settings/SharedYouTubeSettings.java"
LIST = "extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/CustomDialogListPreference.java"
BUILD = "patches/build.gradle.kts"
EDITS = [
    # V12.50: the glass of the player buttons is our own (LiquidGlassPlayerButtons). The official class only hands over
    # where a background is made, and its own drawing is as it was. Its liquid glass still goes first, if it is on.
    # Since v2.9.0-dev.4 each place has a setting (Surface), so what is ours is decided there and ENABLED is as it was.
    (PLAYER, "            && isPatchIncluded() && Settings.GLASS_PLAYER_CONTROL_BUTTONS.get()\n",
     "            && (isPatchIncluded() && Settings.GLASS_PLAYER_CONTROL_BUTTONS.get() || LiquidGlassPlayer.ENABLED)\n",
     "public static final boolean ENABLED"),
    (PLAYER, """        public boolean isGlass() {
""", """        public boolean isGlass() {
            if (isOurs()) return true;
""", "public enum Surface"),
    # A place that is off, or liquid glass, in the official settings is as chosen there.
    (PLAYER, """        /**
         * @return If the glass drawn here is liquid glass.
         */
""", """        /**
         * @return If the glass is drawn by {@link LiquidGlassPlayerButtons}.
         */
        boolean isOurs() {
            return this != HEATMAP && LiquidGlassPlayerButtons.isOn() && !(ENABLED && (!glass.get() || isLiquidGlass()));
        }

        /**
         * @return If the glass drawn here is liquid glass.
         */
""", "private boolean isLiquidGlass()"),
    # Since v2.9.0-dev.7 one setting, the style of the glass, makes all of the official glass liquid.
    (PLAYER, """            return ENABLED && glass.get();
        }
""", """            return ENABLED && glass.get();
        }

        /**
         * @return If the glass is drawn by {@link LiquidGlassPlayerButtons}.
         */
        boolean isOurs() {
            return this != HEATMAP && LiquidGlassPlayerButtons.isOn() && !(ENABLED && (!glass.get() || LiquidGlass.isActive()));
        }
""", "Where the glass is drawn. Each place has its own setting."),
    (PLAYER, "    public static Drawable toGlass(Drawable background) {\n", """    public static Drawable toGlass(Drawable background) {
        if (LiquidGlassPlayerButtons.isOn() && !LiquidGlassSettings.isPlayerButtonsActive()) return LiquidGlassPlayerButtons.toGlass(background);
""", "!public enum Surface"),
    (PLAYER, "    public static Drawable toGlass(Drawable background, Surface surface) {\n", """    public static Drawable toGlass(Drawable background, Surface surface) {
        if (surface.isOurs()) return LiquidGlassPlayerButtons.toGlass(background);
""", "public enum Surface"),
    (PLAYER, "    public static Drawable withoutGlass(Drawable background) {\n", """    public static Drawable withoutGlass(Drawable background) {
        if (LiquidGlassPlayerButtons.inGlass(background) != null) return LiquidGlassPlayerButtons.inGlass(background);
"""),
    (PLAYER, "    public static void onQuickActionsContainer(ViewGroup container) {\n        try {\n", """    public static void onQuickActionsContainer(ViewGroup container) {
        try {
            if (LiquidGlassPlayerButtons.isOn() && !LiquidGlassSettings.isPlayerButtonsActive()) {
                LiquidGlassPlayerButtons.onQuickActions(container);
                return;
            }
""", "!public enum Surface"),
    (PLAYER, "    public static void onQuickActionsContainer(ViewGroup container) {\n        try {\n", """    public static void onQuickActionsContainer(ViewGroup container) {
        try {
            if (Surface.QUICK_ACTIONS.isOurs()) {
                LiquidGlassPlayerButtons.onQuickActions(container);
                return;
            }
""", "public enum Surface"),
    # V12.57: the glass of the heatmap (v2.9.0-dev.2 and dev.3) follows the official setting only. ENABLED is also true for
    # our buttons, which would turn it on, with copies of the video of its own, for those who did not ask for it.
    (PLAYER, """    public static void onDrawHeatmap(View heatmap) {
        if (!ENABLED) {
""", """    public static void onDrawHeatmap(View heatmap) {
        if (!ENABLED || !Settings.GLASS_PLAYER_CONTROL_BUTTONS.get()) {
""", "        if (ENABLED && drawnHeatmap != null) {"),
    # V12.35: finds how dark the app makes the video around the glass.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/CustomPlayerOverlayOpacityPatch.java", "        scrimOverlay.setImageAlpha(PLAYER_OVERLAY_OPACITY_LEVEL);",
     "        scrimOverlay.setImageAlpha(PLAYER_OVERLAY_OPACITY_LEVEL);\n        LiquidGlassPlayer.onScrim(scrimOverlay);"),
    # V12.43: glass behind the buttons at the top of the player.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/HidePlayerOverlayButtonsPatch.java", """                    pill.update(controlsLayout);
                }
""", """                    pill.update(controlsLayout);
                }
                LiquidGlassPlayer.styleTop(controlsLayout);
""", "!Surface.PLAYER_BUTTONS"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/HidePlayerOverlayButtonsPatch.java", """                    pill.update(controlsLayout);
                }
""", """                    pill.update(controlsLayout);
                }
                if (GlassPlayerControlsPatch.Surface.PLAYER_BUTTONS.isGlass()) LiquidGlassPlayer.styleTop(controlsLayout);
""", "Surface.PLAYER_BUTTONS"),
    # V12.38: when the miniplayer is closed, YouTube moves the bar out of the screen at once and then slides it in again.
    # Until 2.8.0-dev.6, which never lets it, the official patch only stopped that if the bar is not hidden by scrolling.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java", """    public static boolean disableAutoHidingNavigationBar() {
        return DISABLE_AUTO_HIDE_NAVIGATION_BAR;
""", """    public static boolean disableAutoHidingNavigationBar() {
        return true;
""", "disableAutoHidingNavigationBar"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/videoplayer/PlayerIcons.java", "    public static String shorts(String baseName, String appName) {\n        return shorts(SHORTS_STYLE, baseName, appName);\n    }", "    public static String shorts(String baseName, String appName) {\n        // Shared by both the original constructor wrappers and the attribute-based\n        // wrappers introduced in Morphe v2.6.0-dev.8.\n        if (app.morphe.extension.youtube.patches.LiquidGlassButtons.isOn()) {\n            String heart = null;\n            if (baseName.equals(\"morphe_shorts_like\")) heart = \"morphe_shorts_heart\";\n            else if (baseName.equals(\"morphe_shorts_like_fill\")) heart = \"morphe_shorts_heart_fill\";\n            if (heart != null) {\n                String candidate = shorts(SHORTS_STYLE, heart, heart);\n                if (exists(candidate)) return candidate;\n                if (exists(heart + \"_fluent\")) return heart + \"_fluent\";\n                if (exists(heart)) return heart;\n            }\n        }\n        return shorts(SHORTS_STYLE, baseName, appName);\n    }"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", """    public static void onShortsViewCreated(View view) {
""", """    public static void onShortsViewCreated(View view) {
        LiquidGlassShorts.onShortsViewCreated(view);
"""),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", """        private static void addLayout(ViewGroup overlay, View layout) {
""", """        private static void addLayout(ViewGroup overlay, View layout) {
            LiquidGlassShorts.onButtonsAdded(layout);
"""),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "/MorpheApp/morphe-patches/refs/heads/dev/patches-bundle.json", "/Koranoob1/liquid-glass-navigation/refs/heads/dev/patches-bundle.json"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "/MorpheApp/morphe-patches/refs/heads/main/patches-bundle.json", "/Koranoob1/liquid-glass-navigation/refs/heads/main/patches-bundle.json"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "        if (version != null) return version;", "        if (hasFetchedPatchersVersion()) return version;"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "            version = json.getString(\"version\");\n            if (version.startsWith(\"v\")) {\n                version = version.substring(1);\n            }\n            latestPatchesVersion = version;", "            version = json.getString(\"version\");\n            if (version.startsWith(\"v\")) {\n                version = version.substring(1);\n            }\n            if (parseBundleVersion(version) == null) return null;\n            latestPatchesVersion = version;", '!static String parseVersion(JSONObject json)'),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "        if (version != null) {\n            latestPatchesVersion = version;", "        if (parseBundleVersion(version) == null) return null;\n        if (version != null) {\n            latestPatchesVersion = version;", "static String parseVersion(JSONObject json)"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "    @Nullable\n    private static volatile List<MorpheAboutPreference.WebLink> fetchedLinks;", "    // Custom bundle versions are numeric x.y.z or x.y.z-dev.n; stable is newer\n    // than a prerelease with the same numeric core. Unknown versions are not updates.\n    @Nullable\n    private static int[] parseBundleVersion(String version) {\n        if (version == null) return null;\n        java.util.regex.Matcher matcher = java.util.regex.Pattern\n                .compile(\"^v?([0-9]+)\\\\.([0-9]+)\\\\.([0-9]+)(?:-dev\\\\.([0-9]+))?$\")\n                .matcher(version);\n        if (!matcher.matches()) return null;\n        try {\n            return new int[]{Integer.parseInt(matcher.group(1)),\n                    Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3)),\n                    matcher.group(4) == null ? 1 : 0,\n                    matcher.group(4) == null ? 0 : Integer.parseInt(matcher.group(4))};\n        } catch (NumberFormatException ex) {\n            return null;\n        }\n    }\n\n    @Nullable\n    static Integer compareBundleVersions(String remote, String installed) {\n        int[] a = parseBundleVersion(remote);\n        int[] b = parseBundleVersion(installed);\n        if (a == null || b == null) return null;\n        for (int i = 0; i < a.length; i++) {\n            if (a[i] != b[i]) return Integer.compare(a[i], b[i]);\n        }\n        return 0;\n    }\n\n    @Nullable\n    private static volatile List<MorpheAboutPreference.WebLink> fetchedLinks;"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/MorpheAboutPreference.java", "        if (currentVersion != null) {\n            if (appPatchesVersion.equalsIgnoreCase(currentVersion)) {", "        Integer comparison = AboutRoutes.compareBundleVersions(currentVersion, appPatchesVersion);\n        if (comparison != null) {\n            if (comparison <= 0) {"),
    # V12.54: LiquidGlassMenuBackdrop draws the glass of the menus as their renderer, in place of the one of the
    # official "Liquid glass" patch. LiquidGlassMenuTint draws their color and rim.
    (MENU, "    @Nullable\n    static volatile BackdropRenderer backdropRenderer;", """    /**
     * If the liquid glass of the "Liquid glass" patch was chosen when the app started. Then nothing of ours is drawn.
     */
    private static final class Chosen {
        // V12.72: read on first use. This class can be loaded before the settings can be read, see onWrappedDrawable.
        static final boolean LIQUID = GlassStyle.getCurrent() == GlassStyle.LIQUID;
    }

    static boolean isLiquidGlassChosen() {
        return Chosen.LIQUID;
    }

    @Nullable
    static volatile BackdropRenderer backdropRenderer = LiquidGlassMenuStyle.renderer();""", "import app.morphe.extension.shared.ui.glass.GlassStyle;"),
    # Until v2.9.0-dev.6 the setting is not in the shared code, so its patch tells when the app is opened.
    (MENU, "    @Nullable\n    static volatile BackdropRenderer backdropRenderer;", """    private static volatile boolean liquidGlassChosen;

    static boolean isLiquidGlassChosen() {
        return liquidGlassChosen;
    }

    public static void setLiquidGlassChosen(boolean chosen) {
        liquidGlassChosen = chosen;
        // Until then it is ours, which needs the same Android version.
        if (chosen) backdropRenderer = null;
    }

    @Nullable
    static volatile BackdropRenderer backdropRenderer = LiquidGlassMenuStyle.renderer();""", "!import app.morphe.extension.shared.ui.glass.GlassStyle;"),
    (OFFICIAL.replace("LiquidGlassSettings", "LiquidGlassMenus"), "    public static void initialize() {\n", """    public static void initialize() {
        GlassMenusPatch.setLiquidGlassChosen(LiquidGlassSettings.isLiquidGlassChosen());
""", "return LiquidGlassSettings.isMenusActive();"),
    (MENU, "    public static void setBackdropRenderer(BackdropRenderer renderer) {\n", "    public static void setBackdropRenderer(BackdropRenderer renderer) {\n        if (LiquidGlassMenuStyle.isOn()) return;\n"),
    (MENU, "            tint = new GlassDrawable(corners == CORNERS_NONE ? 0 : cornerRadiusOf(originalBackground));", "            tint = new GlassDrawable(corners == CORNERS_NONE ? 0 : LiquidGlassMenuTint.radius(cornerRadiusOf(originalBackground)));"),
    (MENU, "                final float radius = fillOutline.getRadius();", "                final float radius = LiquidGlassMenuTint.radius(fillOutline.getRadius());"),
    (MENU, "            if (drawnByRenderer) return;\n", "            if (LiquidGlassMenuTint.draw(canvas, this, fillPath, rimPath, fill.getAlpha())) return;\n            if (drawnByRenderer) return;\n"),
    # Since v2.9.0-dev.4 this needs what draws the videos behind the glass as well, which the snackbar has none of.
    ("extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/GlassBackdrop.java",
     "    private void drawSource(RecordingCanvas recording, View source, @Nullable SurfaceDrawer surfaces) {\n",
     """    public void draw(Canvas canvas, View target, List<View> sources, @ColorInt int background) {
        draw(canvas, target, sources, background, null);
    }

    private void drawSource(RecordingCanvas recording, View source, @Nullable SurfaceDrawer surfaces) {
""", "drawSource(RecordingCanvas recording, View source, @Nullable SurfaceDrawer surfaces)"),
    ("extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/GlassBackdrop.java",
     "    private void drawSource(RecordingCanvas recording, View target, View source, @Nullable SurfaceDrawer surfaces) {\n",
     """    public void draw(Canvas canvas, View target, List<View> sources, @ColorInt int background) {
        draw(canvas, target, sources, background, null);
    }

    private void drawSource(RecordingCanvas recording, View target, View source, @Nullable SurfaceDrawer surfaces) {
""", "drawSource(RecordingCanvas recording, View target, View source, @Nullable SurfaceDrawer surfaces)"),
    # V12.60: the snackbar has the glass of the navigation bar (LiquidGlassSnackbar). The official class finds the
    # snackbars and colors their text. Since v2.9.0-dev.2 it has a glass of its own, whose places are used. Its liquid
    # glass still goes first, if it is on.
    (SNACKBAR, "    private static final boolean GLASS = !HIDE_SNACKBAR && Settings.SNACKBAR_GLASS.get();\n",
     """    private static final boolean OUR_GLASS = LiquidGlassSnackbar.ENABLED && !(Settings.SNACKBAR_GLASS.get()
            && app.morphe.extension.youtube.patches.liquidglass.LiquidGlassSettings.isSnackbarActive());

    private static final boolean GLASS = OUR_GLASS || (!HIDE_SNACKBAR && Settings.SNACKBAR_GLASS.get());
""", "Settings.SNACKBAR_GLASS.get()"),
    # Since v2.9.0-dev.7 the style of the glass decides if it is liquid.
    (SNACKBAR, "    private static final boolean GLASS = !HIDE_SNACKBAR && GlassStyle.isShown(Settings.SNACKBAR_GLASS);\n",
     """    private static final boolean OUR_GLASS = LiquidGlassSnackbar.ENABLED && !(GlassStyle.isShown(Settings.SNACKBAR_GLASS)
            && app.morphe.extension.shared.ui.glass.liquid.LiquidGlass.isActive());

    private static final boolean GLASS = OUR_GLASS || (!HIDE_SNACKBAR && GlassStyle.isShown(Settings.SNACKBAR_GLASS));
""", "GlassStyle.isShown(Settings.SNACKBAR_GLASS)"),
    (SNACKBAR, "            STROKE_COLOR = 0;\n            CORNER_RADIUS = Dim.dp(loadCornerRadius());",
     "            STROKE_COLOR = 0;\n            CORNER_RADIUS = OUR_GLASS ? LiquidGlassSnackbar.CORNER_RADIUS : Dim.dp(loadCornerRadius());",
     "Settings.SNACKBAR_GLASS"),
    (SNACKBAR, "    private static Drawable glassOf(View snackbar) {\n",
     "    private static Drawable glassOf(View snackbar) {\n        if (OUR_GLASS) return LiquidGlassSnackbar.glassOf(snackbar);\n",
     "Settings.SNACKBAR_GLASS"),
    # Until v2.9.0-dev.1 it only has custom colors.
    (SNACKBAR, "    private static final boolean CUSTOM_THEME = !HIDE_SNACKBAR && Settings.CUSTOM_SNACKBAR_THEME.get();",
     "    private static final boolean CUSTOM_THEME = LiquidGlassSnackbar.ENABLED\n"
     "            || (!HIDE_SNACKBAR && Settings.CUSTOM_SNACKBAR_THEME.get());", "!Settings.SNACKBAR_GLASS"),
    (SNACKBAR, "        if (CUSTOM_THEME) {\n            DARK_BACKGROUND_COLOR = loadColor(", """        if (LiquidGlassSnackbar.ENABLED) {
            // Only for the text color.
            DARK_BACKGROUND_COLOR = Color.BLACK;
            LIGHT_BACKGROUND_COLOR = Color.WHITE;
            STROKE_COLOR = 0;
            CORNER_RADIUS = LiquidGlassSnackbar.CORNER_RADIUS;
        } else if (CUSTOM_THEME) {
            DARK_BACKGROUND_COLOR = loadColor(""", "!Settings.SNACKBAR_GLASS"),
    (SNACKBAR, "                    view.setBackground(createBackground(backgroundColor));",
     "                    view.setBackground(LiquidGlassSnackbar.ENABLED\n"
     "                            ? LiquidGlassSnackbar.glassOf(view) : createBackground(backgroundColor));",
     "!Settings.SNACKBAR_GLASS"),
    (SNACKBAR, "            snackbar.setBackgroundColor(getBackgroundColor());\n",
     "            if (LiquidGlassSnackbar.ENABLED) snackbar.setBackground(LiquidGlassSnackbar.glassOf(snackbar));\n"
     "            else snackbar.setBackgroundColor(getBackgroundColor());\n", "!Settings.SNACKBAR_GLASS"),
    (SNACKBAR, "                    && lithoView.getParent() == snackbar) {\n",
     "                    && lithoView.getParent() == snackbar) {\n"
     "                if (LiquidGlassSnackbar.ENABLED) return Color.TRANSPARENT;\n", "!Settings.SNACKBAR_GLASS"),
    (FRAGMENT, """    @Override
    protected void initialize() {""", """    // Runtime-only preference: no additional Android resource IDs or XML declarations.
    private void addLiquidGlassPreference() {
        if (!app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isPatchIncluded()) return;
        app.morphe.extension.shared.settings.preference.LiquidGlassChoiceLock.setUsed(
                app.morphe.extension.youtube.patches.LiquidGlassNavigationBar::isActive);
        android.preference.Preference target = findPreference("morphe_navigation_bar_screen");
        if (!(target instanceof android.preference.PreferenceGroup group)
                || findPreference("morphe_liquid_glass_screen") != null) return;
        android.content.Context context = getActivity();
        if (context == null) return;
        boolean ko = "ko".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
        android.preference.Preference row = new android.preference.Preference(context);
        row.setKey("morphe_liquid_glass_screen");
        row.setPersistent(false);
        row.setTitle(ko ? "리퀴드 글래스" : "Liquid Glass");
        // V12.70: only one of the two kinds of liquid glass can be used.
        final boolean official = app.morphe.extension.youtube.patches.liquidglass.LiquidGlassSettings.isLiquidGlassChosen();
        row.setEnabled(!official);
        row.setSummary(official
                ? (ko ? "모르페 공식 리퀴드 글래스를 사용 중이라 쓸 수 없습니다. 공식 리퀴드 글래스를 끄면(글래스 스타일을 '프로스티드'로) 다시 쓸 수 있습니다"
                : "Not available while the official Liquid glass of Morphe is on. Turn it off (glass style 'Frosted') to use this one")
                : (ko ? "프리셋, 굴절, 투명도 및 절전 설정" : "Presets, refraction, tint and power saving"));
        row.setOnPreferenceClickListener(p -> {
            LiquidGlassSettingsDialog.show(context, ko);
            return true;
        });
        group.addPreference(row);
        // V12.72: the official switches of what ours draws by itself.
        String own = ko ? "Liquid Glass UI가 직접 그리고 있어 이 설정은 쓰이지 않습니다. 끄거나 바꾸려면 하단바 > 리퀴드 글래스로 가세요"
                : "Not used, as Liquid Glass UI draws it by itself. Change it in Navigation bar > Liquid Glass";
        final boolean ownBar = app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isActive();
        for (String key : new String[]{"morphe_navigation_bar_glass", "morphe_navigation_bar_glass_round", "morphe_navigation_bar_glass_edge",
                "morphe_navigation_bar_glass_edge_match_player", "morphe_glass_menus"}) {
            android.preference.Preference preference = findPreference(key);
            if (preference != null && (key.equals("morphe_glass_menus")
                    ? app.morphe.extension.shared.patches.glassmenus.LiquidGlassMenuStyle.isOn() : ownBar)) preference.setSummary(own);
        }
        for (String key : new String[]{"morphe_liquid_glass_detached_search", "morphe_liquid_glass_hold_drag_tabs"}) {
            android.preference.Preference preference = findPreference(key);
            if (ownBar && preference != null) preference.setSummary(
                    app.morphe.extension.shared.settings.preference.LiquidGlassChoiceLock.text(context));
        }
        // Hardly changes ours, which has an opacity of its own. The glass miniplayer follows it, so it stays available.
        android.preference.Preference opacity = findPreference("morphe_navigation_bar_glass_opacity");
        if (ownBar && opacity != null) opacity.setSummary(ko
                ? "글래스 미니 플레이어의 불투명도입니다. 하단바의 투명도는 하단바 > 리퀴드 글래스에서 바꾸세요"
                : "How opaque the glass miniplayer is. For the navigation bar, use Navigation bar > Liquid Glass");
        // V12.73: this one does not need the official switch above, which cannot be turned on while ours is used.
        android.preference.Preference miniplayer = findPreference("morphe_miniplayer_glass");
        if (ownBar && miniplayer != null) miniplayer.setSummary(ko
                ? "미니 플레이어를 모서리가 둥근 반투명 글래스 형태로 표시합니다. 미니 플레이어 유형이 '최소화 1'이나 '최소화 2'일 때만 쓸 수 있습니다"
                : "Shows the miniplayer as translucent glass with rounded corners. Only for the miniplayer types Minimal and Minimal 2");
    }

    @Override
    protected void initialize() {"""),
    (FRAGMENT, "            preferenceScreen = getPreferenceScreen();", """            preferenceScreen = getPreferenceScreen();
            addLiquidGlassPreference();""", '!            PreferenceScreen preferenceScreen = getPreferenceScreen();'),
    (FRAGMENT, "            PreferenceScreen preferenceScreen = getPreferenceScreen();\n", "            PreferenceScreen preferenceScreen = getPreferenceScreen();\n            addLiquidGlassPreference();\n", "            PreferenceScreen preferenceScreen = getPreferenceScreen();"),
    # V12.70: while the liquid glass of the official "Liquid glass" patch is chosen, nothing of ours is drawn. What was
    # chosen when the app started counts for ours, so until the restart the official one does not draw the same bar.
    (OFFICIAL, "    public static boolean isNavbarActive() {\n", """    /**
     * @return If this liquid glass is turned on, so that the one of LiquidGlassNavigationBar is not used.
     */
    public static boolean isLiquidGlassChosen() {
        return isPatchIncluded() && enabled;
    }

    public static boolean isNavbarActive() {
""", "enabled && applyNavbar"),
    (OFFICIAL, """    /**
     * @return If the detached search button is shown.
     */
""", """    /**
     * @return If this liquid glass is turned on, so that the one of LiquidGlassNavigationBar is not used.
     */
    public static boolean isLiquidGlassChosen() {
        return LiquidGlass.isActive();
    }

    /**
     * @return If the detached search button is shown.
     */
""", "return LiquidGlass.isActive() && Settings.LIQUID_GLASS_DETACHED_SEARCH.get()"),
    (OFFICIAL, "        return isPatchIncluded() && enabled && applyNavbar;", """        return isPatchIncluded() && enabled && applyNavbar
                && !app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isActive();""", "enabled && applyNavbar"),
    # Since v2.9.0-dev.2 it reads its settings directly.
    (OFFICIAL, "        return isActive(Settings.LIQUID_GLASS_NAVIGATION_BAR);", """        return isActive(Settings.LIQUID_GLASS_NAVIGATION_BAR)
                && !app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isActive();""", "isActive(Settings.LIQUID_GLASS_NAVIGATION_BAR)"),
    # Since v2.9.0-dev.7 the bar asks ours first (below), and only the search button next to the bar is decided there.
    (OFFICIAL, "        return LiquidGlass.isActive() && Settings.LIQUID_GLASS_DETACHED_SEARCH.get();",
     """        return LiquidGlass.isActive() && Settings.LIQUID_GLASS_DETACHED_SEARCH.get()
                && !app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isActive();""", "LiquidGlass.isActive() && Settings.LIQUID_GLASS_DETACHED_SEARCH.get()"),
    (SETTINGS, "    public static final IntegerSetting NAVIGATION_BAR_GLASS_OPACITY =", """    public enum LiquidGlassPreset { BALANCED, CLEAR, TINTED, CUSTOM }
    public static final BooleanSetting LIQUID_GLASS_HAPTIC = new BooleanSetting("morphe_liquid_glass_haptic", FALSE, true);
    public static final BooleanSetting LIQUID_GLASS_MINIMIZE = new BooleanSetting("morphe_liquid_glass_minimize", TRUE, true);
    public static final BooleanSetting LIQUID_GLASS_MINIMIZE_CIRCLE = new BooleanSetting("morphe_liquid_glass_minimize_circle", FALSE, true);
    public static final BooleanSetting LIQUID_GLASS_SHORTS_BUTTONS = new BooleanSetting("morphe_liquid_glass_shorts_buttons", TRUE, true);
    public static final BooleanSetting LIQUID_GLASS_SHORTS_VIDEO = new BooleanSetting("morphe_liquid_glass_shorts_video", TRUE, true);
    public static final BooleanSetting LIQUID_GLASS_PLAYER_VIDEO = new BooleanSetting("morphe_liquid_glass_player_video", TRUE, true);
    public static final BooleanSetting LIQUID_GLASS_UI_SNACKBAR = new BooleanSetting("morphe_liquid_glass_ui_snackbar", TRUE, true);
    public enum LiquidGlassQuality { ECONOMY, BALANCED, HIGH }
    public static final EnumSetting<LiquidGlassQuality> LIQUID_GLASS_QUALITY = new EnumSetting<>("morphe_liquid_glass_quality", LiquidGlassQuality.BALANCED, true);
    public static final BooleanSetting LIQUID_GLASS_ENABLED = new BooleanSetting("morphe_liquid_glass_enabled", TRUE, true, parentsAll(parentNot(HIDE_NAVIGATION_BAR), new GlassAvailability()));
    public static final EnumSetting<LiquidGlassPreset> LIQUID_GLASS_PRESET = new EnumSetting<>("morphe_liquid_glass_preset", LiquidGlassPreset.BALANCED, true, parent(LIQUID_GLASS_ENABLED));
    private static Setting.Availability liquidCustom() {
        return parentsAll(parent(LIQUID_GLASS_ENABLED),
                () -> LIQUID_GLASS_PRESET.get() == LiquidGlassPreset.CUSTOM);
    }
    public static final IntegerSetting LIQUID_GLASS_BLUR = new IntegerSetting("morphe_liquid_glass_blur", 28, true, liquidCustom());
    public static final IntegerSetting LIQUID_GLASS_REFRACTION = new IntegerSetting("morphe_liquid_glass_refraction", 65, true, liquidCustom());
    public static final IntegerSetting LIQUID_GLASS_OPACITY = new IntegerSetting("morphe_liquid_glass_opacity", 25, true, liquidCustom());
    public static final IntegerSetting LIQUID_GLASS_HIGHLIGHT = new IntegerSetting("morphe_liquid_glass_highlight", 40, true, liquidCustom());
    public static final BooleanSetting LIQUID_GLASS_POWER_SAVER = new BooleanSetting("morphe_liquid_glass_power_saver", TRUE, true, parent(LIQUID_GLASS_ENABLED));
    public static final BooleanSetting LIQUID_GLASS_TOUCH = new BooleanSetting("morphe_liquid_glass_touch", TRUE, true, parent(LIQUID_GLASS_ENABLED));
    public static final IntegerSetting NAVIGATION_BAR_GLASS_OPACITY ="""),
    (SETTINGS, "        SeekBarPreference.register(new SeekBarConfig(NAVIGATION_BAR_GLASS_OPACITY,", """        SeekBarPreference.register(new SeekBarConfig(LIQUID_GLASS_BLUR, 0, 100, 1, "%"));
        SeekBarPreference.register(new SeekBarConfig(LIQUID_GLASS_REFRACTION, 0, 100, 1, "%"));
        SeekBarPreference.register(new SeekBarConfig(LIQUID_GLASS_OPACITY, 0, 100, 1, "%"));
        SeekBarPreference.register(new SeekBarConfig(LIQUID_GLASS_HIGHLIGHT, 0, 100, 1, "%"));
        SeekBarPreference.register(new SeekBarConfig(NAVIGATION_BAR_GLASS_OPACITY,"""),
    # V12.52: the glass navigation bar is our own: LiquidGlassBar draws it and LiquidGlassNavigationBar has its touches,
    # settings and hiding on scroll. The official classes lay the bar out and call ours in the places below.
    (GLASS, "    public static final class ButtonRipple extends RippleDrawable {", "    public static class ButtonRipple extends RippleDrawable {"),
    (YT, "return LiquidGlassNavBar.drawNavigationBar(drawable, this, canvas, capsule);",
     "return LiquidGlassNavBar.drawNavigationBar(drawable, this, canvas, capsule)\n"
     "                    || LiquidGlassNavigationBar.draw(drawable, canvas, capsule);", "LiquidGlassNavBar.drawNavigationBar("),
    (YT, "return LiquidGlassNavBar.draw(LiquidGlassSettings.NAVIGATION_BAR, drawable, this, canvas, capsule);",
     "return LiquidGlassNavigationBar.draw(drawable, canvas, capsule)\n"
     "                    || LiquidGlassNavBar.draw(LiquidGlassSettings.NAVIGATION_BAR, drawable, this, canvas, capsule);",
     "LiquidGlassNavBar.draw(LiquidGlassSettings.NAVIGATION_BAR"),
    (YT, "pivotBar.getViewTreeObserver().addOnPreDrawListener(() -> {",
     "LiquidGlassNavigationBar.addPreDrawListener(pivotBar, capsuleHost, glass, () -> {"),
    (YT, "                            && bar.getChildAt(0) instanceof ViewGroup tabs) {",
     "                            && bar.getChildAt(0) instanceof ViewGroup tabs && LiquidGlassNavigationBar.isMeasureDue(glass)) {"),
    (YT, "    private static void setButtonRipples(List<View> buttons, GlassCapsuleDrawable glass) {\n",
     "    private static void setButtonRipples(List<View> buttons, GlassCapsuleDrawable glass) {\n"
     "        if (LiquidGlassNavigationBar.setButtonRipples(buttons, glass, appButtonBackgrounds)) return;\n"),
    (YT, "    private static View getTabView(NavigationButton button) {", "    static View getTabView(NavigationButton button) {"),
    (YT, "    static void lightenBlurTint(Paint tint) {\n", "    static void lightenBlurTint(Paint tint) {\n"
     "        if (ENABLED && LiquidGlassNavigationBar.lightenBlurTint(tint, OPACITY_SCALE)) return;\n"),
    (YT, "return capsule.height() * CORNER_RADIUS_FRACTION;",
     "return capsule.height() * (LiquidGlassNavigationBar.isActive() ? 0.5f : CORNER_RADIUS_FRACTION);"),
    (NAV, "            if (Math.abs(listScrollDistance) < listScrollTouchSlop) return;",
     "            if (Math.abs(listScrollDistance) < LiquidGlassNavigationBar.scrollDistance(list, listScrollTouchSlop)) return;"),
    (NAV, "        ObjectAnimator animator = ObjectAnimator.ofFloat(container, View.TRANSLATION_Y,\n",
     """        ObjectAnimator liquidAnimator = LiquidGlassNavigationBar.shrinkAnimator(container, hide,
                NavigationBarPatch::drawNavigationBarBlurAgain, NavigationBarPatch::restorePageRoom);
        if (liquidAnimator != null) {
            navigationBarScrollAnimator = liquidAnimator;
            liquidAnimator.start();
            return;
        }
        ObjectAnimator animator = ObjectAnimator.ofFloat(container, View.TRANSLATION_Y,
"""),
    (NAV, "                container.setTranslationY(0);\n                container.setVisibility(View.VISIBLE);\n",
     "                container.setTranslationY(0);\n                LiquidGlassNavigationBar.showAgain();\n"
     "                container.setVisibility(View.VISIBLE);\n"),
    (NAV, "    public static MotionEvent navigationBarTouched(View navigationBar, MotionEvent event) {\n",
     """    public static MotionEvent navigationBarTouched(View navigationBar, MotionEvent event) {
        MotionEvent liquidEvent = LiquidGlassNavigationBar.onTouch(navigationBar, event, tabLongPressed);
        if (liquidEvent != event) {
            cancelTabLongPress();
            touchedTabRef = new WeakReference<>(null);
            tabLongPressed = false;
            return liquidEvent;
        }
"""),
    # V12.74: the bar can shrink to a round glass that stays. A tap on it opens the bar, a touch beside it is for the page.
    (NAV, "    private static void showNavigationBarHiddenOnScroll() {", "    static void showNavigationBarHiddenOnScroll() {"),
    (NAV, "            return navigationBarHiddenOnScroll ? 0 : height;\n",
     "            return navigationBarHiddenOnScroll && !LiquidGlassNavigationBar.keepsRoom() ? 0 : height;\n"),
    (NAV_PATCH, """                const/4 t0, 0x1
                return t0
""", """                invoke-static { }, Lapp/morphe/extension/youtube/patches/LiquidGlassNavigationBar;->isTouchTaken()Z
                move-result t0
                return t0
"""),
    # V12.67: the token API of Morphe is a private service that only the official patches may use, and an app that uses it
    # has to state that it was not patched with a fork. That is not true for this bundle, so the API and the statement are
    # taken out. YouTube makes its tokens on the device as before. If an anchor here is not found, look at what changed. Never build with the API in it.
    (SPOOF, """        LOCAL("app.morphe.microg.local", "Local token"),
        /**
         * Made by Morphe.
         */
        API("app.morphe.microg.api", "API token");
""", """        LOCAL("app.morphe.microg.local", "Local token");
"""),
    (SPOOF, "            return IS_YOUTUBE_MUSIC ? API : LOCAL;\n", "            return IS_YOUTUBE_MUSIC ? DISABLED : LOCAL;\n"),
    (SPOOF, """    private static final String API_STATEMENT_KEY = "app.morphe.microg.api.statement";
    /**
     * Forks and derivative works must change this statement, because it is not true for them.
     * <p>
     * The terms of the NOTICE file (GPLv3 Section 7c) prohibit misrepresenting the origin of this code,
     * and require that modified versions are marked as different from the original. A fork or derivative work
     * that keeps this text claims to be the official Morphe patches, which these terms do not allow.
     * <p>
     * The Morphe token API is not part of this code and has no open source license. It is a private service that
     * only the official Morphe patches may use. Forks and derivative works must use local spoofing or
     * 'Spoof video streams' instead.
     */
    private static final String API_STATEMENT = "This app was patched with the official patches of "
            + "https://github.com/MorpheApp/morphe-patches, and not with a fork or derivative work. "
            + "I understand that the Morphe token API is a private service, is not open source, "
            + "and must not be used by any other project.";
""", """    // This bundle is a derivative work, so it has no token API and no statement for it.
"""),
    (SPOOF, """    /**
     * Injection point.
     * Called each time the app connects to a service of Google Play services.
     *
     * @param serviceAction Original action of the service.
     * @param extras        What the app sends to the service.
     */
    public static void addApiStatement(@Nullable String serviceAction, Bundle extras) {
        try {
            if (isApiUsed(serviceAction)) {
                extras.putString(API_STATEMENT_KEY, API_STATEMENT);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "addApiStatement failure", ex);
        }
    }

    static boolean isApiUsed(@Nullable String serviceAction) {
        return MicroGStreamSpoofing.API.serviceAction.equals(getOverriddenServiceAction(serviceAction));
    }

    /**
     * Injection point.
     * The app does not wait long enough for its first token.
""", """    /**
     * Injection point.
     * The app does not wait long enough for its first token. This bundle only has the ones of the device.
"""),
    (SPOOF_PATCH, """        // Morphe MicroG only gives out tokens of the API to apps that send a statement.
        GetRemoteServiceFingerprint.let {
            it.method.apply {
                val extrasIndex = it.instructionMatches[1].index
                val extrasRegister = getInstruction<OneRegisterInstruction>(extrasIndex).registerA
                val clientRegister = it.instructionMatches.first().instruction.registersUsed.first()
                val actionRegister = getFreeRegisterProvider(
                    extrasIndex + 1, 1, extrasRegister, clientRegister
                ).getFreeRegister()
                val getServiceAction = PoTokenServiceActionFingerprint.method.name

                addInstructions(
                    extrasIndex + 1,
                    \"\"\"
                        invoke-virtual { v$clientRegister }, $definingClass->$getServiceAction()Ljava/lang/String;
                        move-result-object v$actionRegister
                        invoke-static { v$actionRegister, v$extrasRegister }, $EXTENSION_CLASS->addApiStatement(Ljava/lang/String;Landroid/os/Bundle;)V
                    \"\"\"
                )
            }
        }
""", """        // This bundle has no token API, so nothing is sent with the request.
"""),
    (ARRAYS, """        <item>@string/morphe_microg_stream_spoofing_entry_2</item>
        <item>@string/morphe_microg_stream_spoofing_entry_3</item>
    </string-array>
    <string-array name="morphe_microg_stream_spoofing_entry_values">
        <item>DISABLED</item>
        <item>LOCAL</item>
        <item>API</item>
""", """        <item>@string/morphe_microg_stream_spoofing_entry_2</item>
    </string-array>
    <string-array name="morphe_microg_stream_spoofing_entry_values">
        <item>DISABLED</item>
        <item>LOCAL</item>
"""),
    # V12.72: ours no longer needs the official "Glass navigation bar", "Glass menus" and glass style to be on. While ours
    # is on it is always shown, and those two switches are grayed out, as they would change nothing.
    *[(file, before, f"LiquidGlassNavigationBar.isShown({official}){after}", mark) for official, mark in (
        ("GlassStyle.isShown(Settings.NAVIGATION_BAR_GLASS)", "GlassStyle.isShown(Settings.NAVIGATION_BAR_GLASS)"),
        ("Settings.NAVIGATION_BAR_GLASS.get()", "!GlassStyle.isShown(Settings.NAVIGATION_BAR_GLASS)"))
      for file, before, after in (
        (YT, f"{official}\n            && Settings.NAVIGATION_BAR_STYLE", "\n            && Settings.NAVIGATION_BAR_STYLE"),
        (NAV, f"{official} && !Settings.HIDE_NAVIGATION_BAR.get()\n                    ?", " && !Settings.HIDE_NAVIGATION_BAR.get()\n                    ?"),
        (NAV, f"{official} && !Settings.HIDE_NAVIGATION_BAR.get()\n            &&", " && !Settings.HIDE_NAVIGATION_BAR.get()\n            &&"),
        (MINIPLAYER, f"{official};", ";"))],
    # V12.73: the glass of the miniplayer does not wait for a switch that ours grays out, only for the type of miniplayer
    # that can be glass, and for the glass style, as that glass is the one of Morphe.
    (MINIPLAYER, "super.isAvailable() && LiquidGlassNavigationBar.isShown(GlassStyle", "super.isAvailable() && !GlassStyle.isOff() && LiquidGlassNavigationBar.isShown(GlassStyle", "GlassStyle.isShown(Settings.NAVIGATION_BAR_GLASS)"),
    (MINIPLAYER, "            return List.of(Settings.GLASS_STYLE, Settings.MINIPLAYER_TYPE, Settings.NAVIGATION_BAR_GLASS);\n",
     """            if (LiquidGlassNavigationBar.isActive()) {
                return GlassStyle.isOff() ? List.of(Settings.GLASS_STYLE, Settings.MINIPLAYER_TYPE) : List.of(Settings.MINIPLAYER_TYPE);
            }
            return List.of(Settings.GLASS_STYLE, Settings.MINIPLAYER_TYPE, Settings.NAVIGATION_BAR_GLASS);
""", "GlassStyle.isShown(Settings.NAVIGATION_BAR_GLASS)"),
    (MINIPLAYER, "            return List.of(Settings.MINIPLAYER_TYPE, Settings.NAVIGATION_BAR_GLASS);\n",
     """            if (LiquidGlassNavigationBar.isActive()) return List.of(Settings.MINIPLAYER_TYPE);
            return List.of(Settings.MINIPLAYER_TYPE, Settings.NAVIGATION_BAR_GLASS);
""", "!GlassStyle.isShown(Settings.NAVIGATION_BAR_GLASS)"),
    *[(SETTINGS, f'"morphe_navigation_bar_glass_{name}, true, parentsAll({parent}(NAVIGATION_BAR_GLASS), ',
       f'"morphe_navigation_bar_glass_{name}, true, parentsAll(LiquidGlassChoiceLock.or(() -> LiquidGlassNavigationBar.isActive(), {parent}(NAVIGATION_BAR_GLASS)), ', mark)
      for parent, mark in (("parentGlass", "parentGlass(NAVIGATION_BAR_GLASS)"), ("parent", "!parentGlass(NAVIGATION_BAR_GLASS)"))
      for name in ('opacity", 20', 'bottom_margin", 0', 'height", 100', 'width", 100', 'button_spacing", 48')],
    # V12.73: ours is always round and draws its own edge, so these switches change nothing.
    *[(SETTINGS, f'"morphe_navigation_bar_glass_{name}, true, {rest});',
       f'"morphe_navigation_bar_glass_{name}, true, LiquidGlassChoiceLock.unless(() -> LiquidGlassNavigationBar.isActive(), {rest}));', mark)
      for name in ('round", FALSE', 'edge", TRUE') for rest, mark in (
        ("parentsAll(parentGlass(NAVIGATION_BAR_GLASS), parentNot(HIDE_NAVIGATION_BAR), new GlassAvailability())", "parentGlass(NAVIGATION_BAR_GLASS)"),
        ("parentsAll(parent(NAVIGATION_BAR_GLASS), parentNot(HIDE_NAVIGATION_BAR), new GlassAvailability())", "!parentGlass(NAVIGATION_BAR_GLASS)"))],
    *[(SETTINGS, f'"morphe_navigation_bar_glass_edge_match_player", FALSE, true, {rest});',
       f'"morphe_navigation_bar_glass_edge_match_player", FALSE, true, LiquidGlassChoiceLock.unless(() -> LiquidGlassNavigationBar.isActive(), {rest}));',
       "NAVIGATION_BAR_GLASS_EDGE_MATCH_PLAYER")
      for rest in ("parentsAll(parentGlass(NAVIGATION_BAR_GLASS), parent(NAVIGATION_BAR_GLASS_EDGE), parentNot(HIDE_NAVIGATION_BAR), new GlassAvailability(), () -> !LiquidGlass.isActive())",)],
    # V12.73: only for the liquid glass of Morphe, which cannot be chosen while ours is used.
    *[(SETTINGS, f'"morphe_liquid_glass_{name}", TRUE, parentsAll(GLASS_STYLE.availability(GlassStyle.LIQUID), parent(NAVIGATION_BAR_GLASS)));',
       f'"morphe_liquid_glass_{name}", TRUE, LiquidGlassChoiceLock.unless(() -> LiquidGlassNavigationBar.isActive(), parentsAll(GLASS_STYLE.availability(GlassStyle.LIQUID), parent(NAVIGATION_BAR_GLASS))));',
       "GLASS_STYLE.availability(GlassStyle.LIQUID), parent(NAVIGATION_BAR_GLASS)") for name in ("detached_search", "hold_drag_tabs")],
    *[(SETTINGS, f'"morphe_navigation_bar_glass", FALSE, true, {availability});',
       f'"morphe_navigation_bar_glass", FALSE, true, LiquidGlassChoiceLock.unless(() -> LiquidGlassNavigationBar.isActive(), {availability}));', mark)
      for availability, mark in (
        ("parentsAll(new GlassStyleAvailability(), parentNot(HIDE_NAVIGATION_BAR), new GlassAvailability())", "parentGlass(NAVIGATION_BAR_GLASS)"),
        ("parentsAll(parentNot(HIDE_NAVIGATION_BAR), new GlassAvailability())", "!parentGlass(NAVIGATION_BAR_GLASS)"))],
    *[(SETTINGS, f'parentsAll(parentNot(HIDE_NAVIGATION_BAR), {parent}(NAVIGATION_BAR_GLASS)));',
       f'LiquidGlassChoiceLock.unless(() -> LiquidGlassNavigationBar.isActive(), parentsAll(parentNot(HIDE_NAVIGATION_BAR), {parent}(NAVIGATION_BAR_GLASS))));', mark)
      for parent, mark in (("parentGlassNot", "parentGlassNot(NAVIGATION_BAR_GLASS)"), ("parentNot", "!parentGlassNot(NAVIGATION_BAR_GLASS)"))],
    (SETTINGS, "import app.morphe.extension.shared.settings.Setting;\n", """import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.LiquidGlassChoiceLock;
import app.morphe.extension.youtube.patches.LiquidGlassNavigationBar;
"""),
    *[(MENU, f"return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && {official};",
       f"return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && (LiquidGlassMenuStyle.isOn() || {official});", mark) for official, mark in (
        ("GlassStyle.isShown(SharedYouTubeSettings.GLASS_MENUS)", "GlassStyle.isShown(SharedYouTubeSettings.GLASS_MENUS)"),
        ("SharedYouTubeSettings.GLASS_MENUS.get()", "!GlassStyle.isShown(SharedYouTubeSettings.GLASS_MENUS)"))],
    (SHARED, '    public static final BooleanSetting GLASS_MENUS = new BooleanSetting("morphe_glass_menus", FALSE, false, new GlassMenusAvailability());',
     """    public static final BooleanSetting LIQUID_GLASS_UI_MENUS = new BooleanSetting("morphe_liquid_glass_ui_menus", TRUE, true);
    public static final BooleanSetting GLASS_MENUS = new BooleanSetting("morphe_glass_menus", FALSE, false,
            LiquidGlassChoiceLock.unless(() -> LiquidGlassMenuStyle.isOn(), new GlassMenusAvailability()));"""),
    *[(SHARED, f'"morphe_glass_menus_{name}, false, parentsAll(parent(GLASS_MENUS), new GlassMenusAvailability())',
       f'"morphe_glass_menus_{name}, false, LiquidGlassChoiceLock.or(() -> LiquidGlassMenuStyle.isOn(), parentsAll(parent(GLASS_MENUS), new GlassMenusAvailability()))')
      for name in ('opacity", 30', 'blur", 24', 'dim", 20')],
    (SHARED, "import app.morphe.extension.shared.patches.glassmenus.GlassMenusPatch.GlassMenusAvailability;\n",
     """import app.morphe.extension.shared.patches.glassmenus.GlassMenusPatch.GlassMenusAvailability;
import app.morphe.extension.shared.patches.glassmenus.LiquidGlassMenuStyle;
import app.morphe.extension.shared.settings.preference.LiquidGlassChoiceLock;
"""),
    # V12.71: while ours is used, the liquid glass of the official patch cannot be chosen. It is an entry of the list of
    # glass styles. Until v2.9.0-dev.6 it had a dialog of its own.
    (LIST, "                getEntriesForDialog(),\n", "                LiquidGlassChoiceLock.entries(this, getEntriesForDialog()),\n"),
    (LIST, "                    if (callChangeListener(selectedValue)) {\n",
     "                    if (LiquidGlassChoiceLock.allows(this, selectedValue) && callChangeListener(selectedValue)) {\n"),
    (YT.replace("patches/YouTubeGlassNavigationBar", "settings/preference/LiquidGlassPreference"),
     "        setSummary(LiquidGlassSettings.buildSummary());\n", """        final boolean locked = app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isActive();
        setEnabled(!locked);
        setSummary(locked ? app.morphe.extension.shared.settings.preference.LiquidGlassChoiceLock.text(getContext())
                : LiquidGlassSettings.buildSummary());
""", "?"),
    # V12.70: the list of the kinds of spoofing says why there is none with the API.
    (LIST, "        // Add a listener to clear when the dialog is closed in any way.\n", """        onDialogCreated(dialog);
        LiquidGlassChoiceLock.addNote(this, dialog);

        // Add a listener to clear when the dialog is closed in any way.
"""),
    (LIST, """    @Override
    protected void showDialog(Bundle state) {
""", """    /**
     * The dialog was made and is not shown yet.
     */
    protected void onDialogCreated(Dialog dialog) {
    }

    @Override
    protected void showDialog(Bundle state) {
"""),
    (LIST.replace("shared/library", "shared-youtube/library").replace("CustomDialogList", "MicroGStreamSpoofing"), """    public MicroGStreamSpoofingPreference(Context context, AttributeSet attrs) {
""", """    @Override
    protected void onDialogCreated(android.app.Dialog dialog) {
        LiquidGlassApiNote.addTo(getContext(), dialog);
    }

    public MicroGStreamSpoofingPreference(Context context, AttributeSet attrs) {
"""),
    # V12.68: this bundle is for YouTube only, as the user asked. The patches of YouTube Music and Reddit stay in the source,
    # so its archive is complete, but are not compiled or put into the bundle. The patches of YouTube do not use them.
    (BUILD, """    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}
""", """    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
    sourceSets["main"].kotlin.exclude("app/morphe/patches/music/**", "app/morphe/patches/reddit/**")
}
"""),
    (BUILD, """        exclude("addresources/values-*/*/strings.xml")
""", """        exclude("addresources/values-*/*/strings.xml")
        listOf("music", "reddit").forEach { app ->
            exclude("addresources/values*/$app/**", "addresources-json/*/$app.json", "settings/$app/**", "extensions/$app.mpe")
        }
"""),
]
ADDITIONS = {
    "extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/LiquidGlassChoiceLock.java": "LiquidGlassChoiceLock.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/settings/preference/LiquidGlassApiNote.java": "LiquidGlassApiNote.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/LiquidGlassBar.java": "LiquidGlassBar.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassNavigationBar.java": "LiquidGlassNavigationBar.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassPlayer.java": "LiquidGlassPlayer.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassPlayerButtons.java": "LiquidGlassPlayerButtons.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassVideo.java": "LiquidGlassVideo.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/overlay/LiquidGlassPlayerPatch.kt": "LiquidGlassPlayerPatch.kt",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassButtons.java": "LiquidGlassButtons.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassSnackbar.java": "LiquidGlassSnackbar.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassShorts.java": "LiquidGlassShorts.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassShortsPress.java": "LiquidGlassShortsPress.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/navigation/LiquidGlassButtonsPatch.kt": "LiquidGlassButtonsPatch.kt",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/LiquidGlassMenuStyle.java": "LiquidGlassMenuStyle.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/LiquidGlassMenuBackdrop.java": "LiquidGlassMenuBackdrop.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/LiquidGlassMenuTint.java": "LiquidGlassMenuTint.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/glassmenus/LiquidGlassMenusPatch.kt": "LiquidGlassMenusPatch.kt",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/LiquidGlassDrop.java": "LiquidGlassDrop.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/LiquidGlassLook.java": "LiquidGlassLook.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/LiquidGlassMotion.java": "LiquidGlassMotion.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassTabClip.java": "LiquidGlassTabClip.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/preference/LiquidGlassSettingsDialog.java": "LiquidGlassSettingsDialog.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/preference/LiquidGlassBarPreview.java": "LiquidGlassBarPreview.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/LiquidGlassRenderer.java": "LiquidGlassRenderer.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/navigation/LiquidGlassNavigationPatch.kt": "LiquidGlassNavigationPatch.kt",
}

def apply(root):
    pending = {}
    for rel, before, after, *when in EDITS:
        path = root / rel
        # "?": a file that only newer upstream versions have.
        if when and when[0] == "?":
            if not path.exists():
                continue
            when = []
        original = pending.get(path, path.read_text(encoding="utf-8"))
        # Optional upstream-shape condition: "marker" must be present, "!marker" absent.
        if when and (when[0][1:] in original if when[0].startswith("!") else when[0] not in original):
            continue
        if original.count(after) == 1:
            continue
        if original.count(before) != 1:
            raise ValueError(f"Unsupported upstream anchor: {rel}: {before!r}")
        pending[path] = original.replace(before, after, 1)
    for rel, source in ADDITIONS.items():
        path = root / rel
        expected = (HERE / source).read_text(encoding="utf-8")
        if not path.parent.is_dir():
            raise ValueError(f"Missing upstream directory: {rel}")
        if path.exists() and path.read_text(encoding="utf-8") != expected:
            raise ValueError(f"Existing file differs: {rel}")
        pending[path] = expected
    for path, value in pending.items():
        path.write_text(value, encoding="utf-8")
    print("Liquid Glass overlay applied or already present.")

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("root", type=Path)
    apply(parser.parse_args().root.resolve())
