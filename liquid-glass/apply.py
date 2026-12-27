#!/usr/bin/env python3
"""Apply only to matching upstream source shapes; refuse partial or ambiguous changes."""
import argparse
from pathlib import Path

HERE = Path(__file__).resolve().parent
YT = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/YouTubeGlassNavigationBar.java"
GLASS = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/GlassCapsuleDrawable.java"
NAV = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java"
SETTINGS = "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/Settings.java"
FRAGMENT = "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/preference/YouTubePreferenceFragment.java"
MENU = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/GlassMenusPatch.java"
BACKDROP = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/AppBackdropDrawable.java"
OFFICIAL = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/liquidglass/LiquidGlassSettings.java"
PLAYER = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/GlassPlayerControlsPatch.java"
EDITS = [
    # V12.50: the glass of the player buttons is our own (LiquidGlassPlayerButtons). The official class only hands over
    # where a background is made, and its own drawing is as it was. Its liquid glass still goes first, if it is on.
    (PLAYER, "            && isPatchIncluded() && Settings.GLASS_PLAYER_CONTROL_BUTTONS.get()\n",
     "            && (isPatchIncluded() && Settings.GLASS_PLAYER_CONTROL_BUTTONS.get() || LiquidGlassPlayer.ENABLED)\n"),
    (PLAYER, "    public static Drawable toGlass(Drawable background) {\n", """    public static Drawable toGlass(Drawable background) {
        if (ENABLED && LiquidGlassPlayerButtons.isOn()) return LiquidGlassPlayerButtons.toGlass(background);
"""),
    (PLAYER, "    public static Drawable withoutGlass(Drawable background) {\n", """    public static Drawable withoutGlass(Drawable background) {
        if (LiquidGlassPlayerButtons.inGlass(background) != null) return LiquidGlassPlayerButtons.inGlass(background);
"""),
    (PLAYER, "    public static void onQuickActionsContainer(ViewGroup container) {\n        try {\n", """    public static void onQuickActionsContainer(ViewGroup container) {
        try {
            if (ENABLED && LiquidGlassPlayerButtons.isOn()) {
                LiquidGlassPlayerButtons.onQuickActions(container);
                return;
            }
"""),
    # V12.35: finds how dark the app makes the video around the glass.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/CustomPlayerOverlayOpacityPatch.java", "        scrimOverlay.setImageAlpha(PLAYER_OVERLAY_OPACITY_LEVEL);",
     "        scrimOverlay.setImageAlpha(PLAYER_OVERLAY_OPACITY_LEVEL);\n        LiquidGlassPlayer.onScrim(scrimOverlay);"),
    # V12.43: glass behind the buttons at the top of the player.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/HidePlayerOverlayButtonsPatch.java", """                    pill.update(controlsLayout);
                }
""", """                    pill.update(controlsLayout);
                }
                LiquidGlassPlayer.styleTop(controlsLayout);
"""),
    # V12.38: when the miniplayer is closed, YouTube moves the bar out of the screen at once and then slides it in again.
    # Until 2.8.0-dev.6, which never lets it, the official patch only stopped that if the bar is not hidden by scrolling.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java", """    public static boolean disableAutoHidingNavigationBar() {
        return DISABLE_AUTO_HIDE_NAVIGATION_BAR;
""", """    public static boolean disableAutoHidingNavigationBar() {
        return true;
""", "disableAutoHidingNavigationBar"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/videoplayer/PlayerIcons.java", "    public static String shorts(String baseName, String appName) {\n        return shorts(SHORTS_STYLE, baseName, appName);\n    }", "    public static String shorts(String baseName, String appName) {\n        // Shared by both the original constructor wrappers and the attribute-based\n        // wrappers introduced in Morphe v2.6.0-dev.8.\n        if (app.morphe.extension.youtube.patches.LiquidGlassButtons.isPatchIncluded()) {\n            String heart = null;\n            if (baseName.equals(\"morphe_shorts_like\")) heart = \"morphe_shorts_heart\";\n            else if (baseName.equals(\"morphe_shorts_like_fill\")) heart = \"morphe_shorts_heart_fill\";\n            if (heart != null) {\n                String candidate = shorts(SHORTS_STYLE, heart, heart);\n                if (exists(candidate)) return candidate;\n                if (exists(heart + \"_fluent\")) return heart + \"_fluent\";\n                if (exists(heart)) return heart;\n            }\n        }\n        return shorts(SHORTS_STYLE, baseName, appName);\n    }"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            if (!HIDE_LABELS && !isAnyButtonShown()) {", "            if (!LiquidGlassButtons.isPatchIncluded() && !HIDE_LABELS && !isAnyButtonShown()) {", "!private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            if (!HIDE_LABELS && !isAnyButtonShown() && !isViewCountShown()) {", "            if (!LiquidGlassButtons.isPatchIncluded() && !HIDE_LABELS && !isAnyButtonShown() && !isViewCountShown()) {", "private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "                final boolean scan = laidOut || now - lastScan >= SCAN_INTERVAL_MILLISECONDS;", "                final boolean scan = laidOut || now - lastScan >= SCAN_INTERVAL_MILLISECONDS;\n                LiquidGlassButtons.onShortsFrame(scan);\n                if (!scan && LiquidGlassButtons.isPatchIncluded() && !HIDE_LABELS && !isAnyButtonShown()) {\n                    for (Column column : columns.values()) column.updateGlass();\n                    return true;\n                }", "!private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "                final boolean scan = laidOut || now - lastScan >= SCAN_INTERVAL_MILLISECONDS;", "                final boolean scan = laidOut || now - lastScan >= SCAN_INTERVAL_MILLISECONDS;\n                LiquidGlassButtons.onShortsFrame(scan);\n                if (!scan && LiquidGlassButtons.isPatchIncluded() && !HIDE_LABELS && !isAnyButtonShown() && !isViewCountShown()) {\n                    for (Column column : columns.values()) column.updateGlass();\n                    return true;\n                }", "private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "        private static LinearLayout createLayout(Context context) {", "        private static LinearLayout createLayout(Context context) {\n            if (LiquidGlassButtons.isPatchIncluded() && !isAnyButtonShown()) return null;", "!private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            cell.addView(createIcon(context, button.iconName()), new LinearLayout.LayoutParams(ICON_SIZE, ICON_SIZE));", "            cell.addView(createIcon(context, button.iconName()), new LinearLayout.LayoutParams(ICON_SIZE, ICON_SIZE));\n            LiquidGlassButtons.styleShorts(cell, cell.getChildAt(0));", "!private static boolean isViewCountShown() {"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            cell.setOnClickListener(v -> button.onClick().run());\n\n            TypedValue background = new TypedValue();\n            if (context.getTheme().resolveAttribute(\n                    android.R.attr.selectableItemBackgroundBorderless, background, true)) {\n                cell.setBackgroundResource(background.resourceId);\n            }\n            return cell;", "            cell.setOnClickListener(v -> button.onClick().run());\n\n            TypedValue background = new TypedValue();\n            if (context.getTheme().resolveAttribute(\n                    android.R.attr.selectableItemBackgroundBorderless, background, true)) {\n                cell.setBackgroundResource(background.resourceId);\n            }\n            LiquidGlassButtons.styleShorts(cell, cell.getChildAt(0));\n            return cell;", "private static boolean isViewCountShown() {"),
    # The parent of a like animation that is larger than the icon has the icon's size and place. Since v2.8.0-dev.2
    # findIcon() returns the animation itself.
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "    private static boolean extendsPastParent(View view, View parent) {", """    /** The whole view if the view draws no icon itself. Rect or RectF, depending on the upstream version. */
    static RectF findGlassIconBounds(View icon) {
        return new RectF(getIconBounds(icon));
    }

    static View findGlassIcon(View view) {
        View icon = findIcon(view);
        return icon != view && icon instanceof ImageView && icon.getParent() instanceof View parent
                && parent != view && extendsPastParent(icon, parent) ? parent : icon;
    }

    private static boolean extendsPastParent(View view, View parent) {"""),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "        private final WeakReference<ViewGroup> overlayRef;", "        private final WeakReference<ViewGroup> overlayRef;\n        private final LiquidGlassButtons.ShortsLayer liquidGlassLayer;\n\n        void updateGlass() {\n            if (liquidGlassLayer != null) liquidGlassLayer.updateGeometry();\n        }"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            overlayRef = new WeakReference<>(overlay);", "            overlayRef = new WeakReference<>(overlay);\n            liquidGlassLayer = LiquidGlassButtons.isPatchIncluded()\n                    ? new LiquidGlassButtons.ShortsLayer(overlay) : null;"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            if (child.getId() == OVERLAY_CONTAINER_ID && child instanceof FrameLayout overlay) {\n                overlays.add(overlay);\n            } else if (child instanceof ViewGroup childGroup) {", "            if (child.getId() == OVERLAY_CONTAINER_ID && child instanceof FrameLayout overlay) {\n                overlays.add(overlay);\n            } else if (child instanceof ViewGroup childGroup) {\n                if (LiquidGlassButtons.isPatchIncluded()) LiquidGlassButtons.notePostRoot(childGroup);"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "        private void setButtons(ViewGroup overlay, List<View> buttons) {", "        private void setButtons(ViewGroup overlay, List<View> buttons) {\n            if (liquidGlassLayer != null) {\n                liquidGlassLayer.scan(overlay, buttons);\n            }"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/ShortsActionButtonsPatch.java", "            if (layout == null) {\n                return;\n            }", "            updateGlass();\n            if (layout == null) {\n                return;\n            }"),
    ("extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java", "                toolbarCastButtonViews.add(view);", "                toolbarCastButtonViews.add(view);\n                LiquidGlassButtons.styleToolbar(view);"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "/MorpheApp/morphe-patches/refs/heads/dev/patches-bundle.json", "/Koranoob1/liquid-glass-navigation/refs/heads/dev/patches-bundle.json"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "/MorpheApp/morphe-patches/refs/heads/main/patches-bundle.json", "/Koranoob1/liquid-glass-navigation/refs/heads/main/patches-bundle.json"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "        if (version != null) return version;", "        if (hasFetchedPatchersVersion()) return version;"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "            version = json.getString(\"version\");\n            if (version.startsWith(\"v\")) {\n                version = version.substring(1);\n            }\n            latestPatchesVersion = version;", "            version = json.getString(\"version\");\n            if (version.startsWith(\"v\")) {\n                version = version.substring(1);\n            }\n            if (parseBundleVersion(version) == null) return null;\n            latestPatchesVersion = version;", '!static String parseVersion(JSONObject json)'),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "        if (version != null) {\n            latestPatchesVersion = version;", "        if (parseBundleVersion(version) == null) return null;\n        if (version != null) {\n            latestPatchesVersion = version;", "static String parseVersion(JSONObject json)"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/AboutRoutes.java", "    @Nullable\n    private static volatile List<MorpheAboutPreference.WebLink> fetchedLinks;", "    // Custom bundle versions are numeric x.y.z or x.y.z-dev.n; stable is newer\n    // than a prerelease with the same numeric core. Unknown versions are not updates.\n    @Nullable\n    private static int[] parseBundleVersion(String version) {\n        if (version == null) return null;\n        java.util.regex.Matcher matcher = java.util.regex.Pattern\n                .compile(\"^v?([0-9]+)\\\\.([0-9]+)\\\\.([0-9]+)(?:-dev\\\\.([0-9]+))?$\")\n                .matcher(version);\n        if (!matcher.matches()) return null;\n        try {\n            return new int[]{Integer.parseInt(matcher.group(1)),\n                    Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3)),\n                    matcher.group(4) == null ? 1 : 0,\n                    matcher.group(4) == null ? 0 : Integer.parseInt(matcher.group(4))};\n        } catch (NumberFormatException ex) {\n            return null;\n        }\n    }\n\n    @Nullable\n    static Integer compareBundleVersions(String remote, String installed) {\n        int[] a = parseBundleVersion(remote);\n        int[] b = parseBundleVersion(installed);\n        if (a == null || b == null) return null;\n        for (int i = 0; i < a.length; i++) {\n            if (a[i] != b[i]) return Integer.compare(a[i], b[i]);\n        }\n        return 0;\n    }\n\n    @Nullable\n    private static volatile List<MorpheAboutPreference.WebLink> fetchedLinks;"),
    ("extensions/shared/library/src/main/java/app/morphe/extension/shared/settings/preference/about/MorpheAboutPreference.java", "        if (currentVersion != null) {\n            if (appPatchesVersion.equalsIgnoreCase(currentVersion)) {", "        Integer comparison = AboutRoutes.compareBundleVersions(currentVersion, appPatchesVersion);\n        if (comparison != null) {\n            if (comparison <= 0) {"),
    (MENU, "            tint = new GlassDrawable(corners == CORNERS_NONE ? 0 : cornerRadiusOf(originalBackground));", "            tint = new GlassDrawable(corners == CORNERS_NONE ? 0 : GlassDrawable.liquidRadius(cornerRadiusOf(originalBackground)));"),
    (MENU, "                final float radius = fillOutline.getRadius();", "                final float radius = GlassDrawable.liquidRadius(fillOutline.getRadius());"),
    (MENU, "        GlassDrawable(float radius) {", "        static float liquidRadius(float radius) {\n            return LiquidGlassMenuStyle.isPatchIncluded() && radius>0f ? Math.max(radius,Dim.dp(18)) : radius;\n        }\n\n        GlassDrawable(float radius) {"),
    (MENU, "            fill.setColor(blendWithWhite(background, dark ? 0.08f : 0.6f));", "            fill.setColor(blendWithWhite(background, liquidStyle ? (dark ? 0.045f : 0.48f) : (dark ? 0.08f : 0.6f)));", '!ColorMix.mix(background'),
    (MENU, "            fill.setColor(ColorMix.mix(background, Color.WHITE, dark ? 0.08f : 0.6f));", "            fill.setColor(ColorMix.mix(background, Color.WHITE, liquidStyle ? (dark ? 0.045f : 0.48f) : (dark ? 0.08f : 0.6f)));", "ColorMix.mix(background"),
    (MENU, "            if (blur != null) {\n                BlurRegion.setBlurRadius(blur, enabled ? blurRadiusPx() : 0);\n            }\n            appBackdrop.setShown(!isSystemBlurred() && view.isAttachedToWindow());", "            // Prefer a real sampled lens only for an eligible separate-window menu.\n            // Preserve the native Morphe/Samsung fallback if the activity is unavailable.\n            boolean custom = LiquidGlassMenuStyle.enabled(view);\n            appBackdrop.setShown((custom || !isSystemBlurred()) && view.isAttachedToWindow());\n            if (blur != null) {\n                BlurRegion.setBlurRadius(blur, enabled && !(custom && appBackdrop.isShown()) ? blurRadiusPx() : 0);\n            }", '!interface BackdropRenderer'),
    # v2.8.0-dev.3: the menus can also be drawn by the renderer of the official "Liquid glass" patch.
    (MENU, """            appBackdrop.setShown((rendererActive || !isSystemBlurred()) && view.isAttachedToWindow());
            final boolean systemBlurred = isSystemBlurred();""", """            // Prefer a real sampled lens only for an eligible separate-window menu.
            // Preserve the native Morphe/Samsung fallback if the activity is unavailable.
            boolean custom = LiquidGlassMenuStyle.enabled(view);
            appBackdrop.setShown((custom || rendererActive || !isSystemBlurred()) && view.isAttachedToWindow());
            final boolean systemBlurred = isSystemBlurred() && !(custom && appBackdrop.isShown());""", "interface BackdropRenderer"),
    (MENU, "            tint.setRoundCorners(top, bottom);\n            view.invalidateOutline();", "            tint.setRoundCorners(top, bottom);\n            appBackdrop.setLiquidCorners(top ? tint.radius : 0f, bottom ? tint.radius : 0f);\n            view.invalidateOutline();"),
    (MENU, "        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);", "        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);\n        private final Paint liquidRim = new Paint(Paint.ANTI_ALIAS_FLAG);\n        private final boolean liquidStyle = LiquidGlassMenuStyle.isPatchIncluded();\n        private final Rect liquidRimBounds = new Rect();\n        private final boolean liquidDark = Utils.isDarkModeEnabled();"),
    (MENU, "            rect.inset(inset, inset);\n            rimPath.reset();", "            if(liquidStyle && !bounds.isEmpty() && !liquidRimBounds.equals(bounds)) {\n                liquidRimBounds.set(bounds);\n                liquidRim.setStyle(Paint.Style.STROKE);\n                liquidRim.setStrokeWidth(Math.max(0.75f,Dim.dp(0.8f)));\n                // One directional rim, not a white outline stacked on a second rim.\n                liquidRim.setShader(new android.graphics.LinearGradient(bounds.left,bounds.top,bounds.right,bounds.bottom,\n                        liquidDark ? new int[]{0xA8FFFFFF,0x42FFFFFF,0x12FFFFFF,0x28FFFFFF,0x78FFFFFF}\n                                : new int[]{0xC0FFFFFF,0x70FFFFFF,0x20000000,0x28FFFFFF,0xA0FFFFFF},\n                        new float[]{0f,0.18f,0.49f,0.77f,1f},android.graphics.Shader.TileMode.CLAMP));\n            }\n            rect.inset(inset, inset);\n            rimPath.reset();"),
    (MENU, "            canvas.drawPath(rimPath, rim);", "            if(liquidStyle && liquidRim.getShader()!=null) canvas.drawPath(rimPath,liquidRim);\n            else canvas.drawPath(rimPath,rim);"),
    (BACKDROP, "    private long shownTime;", "    private long shownTime;\n    private float liquidTop, liquidBottom;\n    private int effectW=-1,effectH=-1;\n    private boolean liquidActive, liquidFailed, liquidOpticsLogged;\n    private long lastRecord=-10000L;\n    private final Rect recordedBounds=new Rect();\n    private int recordedX,recordedY,recordedAppX,recordedAppY;\n\n    void setLiquidCorners(float top,float bottom) {\n        if(top!=liquidTop||bottom!=liquidBottom){liquidTop=top;liquidBottom=bottom;effectW=-1;}\n    }", '!drawnAppToMenu'),
    (BACKDROP, "    private long shownTime;", "    private long shownTime;\n    private float liquidTop, liquidBottom;\n    private int effectW=-1,effectH=-1;\n    private boolean liquidActive, liquidFailed, liquidOpticsLogged;\n    private long lastRecord=-10000L;\n    private final Rect recordedBounds=new Rect();\n    private final Matrix recordedAppToMenu=new Matrix();\n\n    void setLiquidCorners(float top,float bottom) {\n        if(top!=liquidTop||bottom!=liquidBottom){liquidTop=top;liquidBottom=bottom;effectW=-1;}\n    }", 'drawnAppToMenu'),
    (BACKDROP, "    private void setRenderEffect() {\n        if (blurRadius > 0) {\n            node.setRenderEffect(RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP));\n        }\n    }", "    private void setRenderEffect() {\n        RenderEffect base=blurRadius>0?RenderEffect.createBlurEffect(blurRadius,blurRadius,Shader.TileMode.CLAMP):null;\n        Rect b=getBounds();\n        if(liquidActive && !liquidFailed && b.width()>0 && b.height()>0){\n            try {\n                // Preserve the user setting with shallower diffusion for V11.2 clear glass.\n                float opticalBlur=blurRadius*0.40f;\n                RenderEffect clear=opticalBlur>0?RenderEffect.createBlurEffect(opticalBlur,opticalBlur,Shader.TileMode.CLAMP):null;\n                node.setRenderEffect(LiquidGlassMenuStyle.Optics.effect(b.width(),b.height(),liquidTop,liquidBottom,menu.getResources().getDisplayMetrics().density,clear));\n                effectW=b.width();effectH=b.height();\n                if(!liquidOpticsLogged){\n                    liquidOpticsLogged=true;\n                    android.util.Log.d(\"LiquidGlassNavigation\",\"V11.4 menu optics effect created\");\n                }\n                return;\n            } catch(RuntimeException|LinkageError ex){\n                liquidFailed=true;\n                android.util.Log.w(\"LiquidGlassNavigation\",\"Menu optics fallback\",ex);\n            }\n        }\n        node.setRenderEffect(base);\n        effectW=b.width();effectH=b.height();\n    }"),
    (BACKDROP, "            app = null;\n            return;", "            app = null;\n            if(LiquidGlassMenuStyle.isPatchIncluded()){\n                node.discardDisplayList();lastRecord=-10000L;effectW=-1;liquidActive=false;\n            }\n            return;", '!drawnAppToMenu'),
    (BACKDROP, "            app = null;\n            if (tint.drawnByRenderer) {", "            app = null;\n            if(LiquidGlassMenuStyle.isPatchIncluded()){\n                node.discardDisplayList();lastRecord=-10000L;effectW=-1;liquidActive=false;\n            }\n            if (tint.drawnByRenderer) {", "drawnAppToMenu"),
    (BACKDROP, "            shownTime = SystemClock.uptimeMillis();", "            shownTime = SystemClock.uptimeMillis();\n            liquidActive=LiquidGlassMenuStyle.enabled(menu);\n            effectW=-1;lastRecord=-10000L;"),
    (BACKDROP, "        node.setPosition(bounds);\n        RecordingCanvas recording = node.beginRecording();", "        long now=SystemClock.uptimeMillis();\n        boolean eligible=LiquidGlassMenuStyle.enabled(menu);\n        if(eligible!=liquidActive){liquidActive=eligible;effectW=-1;}\n        boolean changed=!recordedBounds.equals(bounds)||recordedX!=drawnLocation[0]||recordedY!=drawnLocation[1]\n                ||recordedAppX!=appLocation[0]||recordedAppY!=appLocation[1];\n        boolean refresh=!liquidActive||changed||!node.hasDisplayList()||now-lastRecord>=50L;\n        if(refresh){\n        node.setPosition(bounds);\n        RecordingCanvas recording = node.beginRecording();", '!drawnAppToMenu'),
    (BACKDROP, "        node.setPosition(bounds);\n        RecordingCanvas recording = node.beginRecording();", "        long now=SystemClock.uptimeMillis();\n        boolean eligible=LiquidGlassMenuStyle.enabled(menu);\n        if(eligible!=liquidActive){liquidActive=eligible;effectW=-1;}\n        boolean changed=!recordedBounds.equals(bounds)||!recordedAppToMenu.equals(appToMenu);\n        boolean refresh=!liquidActive||changed||!node.hasDisplayList()||now-lastRecord>=50L;\n        if(refresh){\n        node.setPosition(bounds);\n        RecordingCanvas recording = node.beginRecording();", 'drawnAppToMenu'),
    (BACKDROP, "        if (GlassBackdrop.RENEW_BLUR_AFTER_RECORDING) setRenderEffect();", "        recordedBounds.set(bounds);recordedX=drawnLocation[0];recordedY=drawnLocation[1];\n        recordedAppX=appLocation[0];recordedAppY=appLocation[1];lastRecord=now;\n        }\n        if(effectW!=bounds.width()||effectH!=bounds.height()||(refresh&&GlassBackdrop.RENEW_BLUR_AFTER_RECORDING))setRenderEffect();", '!drawnAppToMenu'),
    (BACKDROP, "        if (GlassBackdrop.RENEW_BLUR_AFTER_RECORDING) setRenderEffect();", "        recordedBounds.set(bounds);recordedAppToMenu.set(appToMenu);lastRecord=now;\n        }\n        if(effectW!=bounds.width()||effectH!=bounds.height()||(refresh&&GlassBackdrop.RENEW_BLUR_AFTER_RECORDING))setRenderEffect();", 'drawnAppToMenu'),
    (FRAGMENT, """    @Override
    protected void initialize() {""", """    // Runtime-only preference: no additional Android resource IDs or XML declarations.
    private void addLiquidGlassPreference() {
        if (!app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isPatchIncluded()) return;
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
        row.setSummary(ko ? "프리셋, 굴절, 투명도 및 절전 설정" : "Presets, refraction, tint and power saving");
        row.setOnPreferenceClickListener(p -> {
            LiquidGlassSettingsDialog.show(context, ko);
            return true;
        });
        group.addPreference(row);
    }

    @Override
    protected void initialize() {"""),
    (FRAGMENT, "            preferenceScreen = getPreferenceScreen();", """            preferenceScreen = getPreferenceScreen();
            addLiquidGlassPreference();""", '!            PreferenceScreen preferenceScreen = getPreferenceScreen();'),
    (FRAGMENT, "            PreferenceScreen preferenceScreen = getPreferenceScreen();\n", "            PreferenceScreen preferenceScreen = getPreferenceScreen();\n            addLiquidGlassPreference();\n", "            PreferenceScreen preferenceScreen = getPreferenceScreen();"),
    # The official "Liquid glass" patch (v2.8.0-dev.3) and ours draw the same bar and the same menus. If both are
    # included, ours draws them and the official one keeps the miniplayer and the thumbnail badges.
    (OFFICIAL, "        return isPatchIncluded() && enabled && applyNavbar;", """        return isPatchIncluded() && enabled && applyNavbar
                && !(app.morphe.extension.youtube.patches.LiquidGlassNavigationBar.isPatchIncluded()
                && Settings.LIQUID_GLASS_ENABLED.get());""", "?"),
    (OFFICIAL, "        return isPatchIncluded() && enabled && applyMenus;", """        return isPatchIncluded() && enabled && applyMenus
                && !app.morphe.extension.shared.patches.glassmenus.LiquidGlassMenuStyle.isPatchIncluded();""", "?"),
    (SETTINGS, "    public static final IntegerSetting NAVIGATION_BAR_GLASS_OPACITY =", """    public enum LiquidGlassPreset { BALANCED, CLEAR, TINTED, CUSTOM }
    public static final BooleanSetting LIQUID_GLASS_HAPTIC = new BooleanSetting("morphe_liquid_glass_haptic", FALSE, true, parent(NAVIGATION_BAR_GLASS));
    public static final BooleanSetting LIQUID_GLASS_MINIMIZE = new BooleanSetting("morphe_liquid_glass_minimize", TRUE, true, parent(NAVIGATION_BAR_GLASS));
    public static final BooleanSetting LIQUID_GLASS_SHORTS_VIDEO = new BooleanSetting("morphe_liquid_glass_shorts_video", TRUE, true);
    public static final BooleanSetting LIQUID_GLASS_PLAYER_VIDEO = new BooleanSetting("morphe_liquid_glass_player_video", TRUE, true);
    public enum LiquidGlassQuality { ECONOMY, BALANCED, HIGH }
    public static final EnumSetting<LiquidGlassQuality> LIQUID_GLASS_QUALITY = new EnumSetting<>("morphe_liquid_glass_quality", LiquidGlassQuality.BALANCED, true, parent(NAVIGATION_BAR_GLASS));
    public static final BooleanSetting LIQUID_GLASS_ENABLED = new BooleanSetting("morphe_liquid_glass_enabled", TRUE, true, parentsAll(parent(NAVIGATION_BAR_GLASS), parentNot(HIDE_NAVIGATION_BAR), new GlassAvailability()));
    public static final EnumSetting<LiquidGlassPreset> LIQUID_GLASS_PRESET = new EnumSetting<>("morphe_liquid_glass_preset", LiquidGlassPreset.BALANCED, true, parentsAll(parent(NAVIGATION_BAR_GLASS), parent(LIQUID_GLASS_ENABLED)));
    private static Setting.Availability liquidCustom() {
        return parentsAll(parent(NAVIGATION_BAR_GLASS), parent(LIQUID_GLASS_ENABLED),
                () -> LIQUID_GLASS_PRESET.get() == LiquidGlassPreset.CUSTOM);
    }
    public static final IntegerSetting LIQUID_GLASS_BLUR = new IntegerSetting("morphe_liquid_glass_blur", 28, true, liquidCustom());
    public static final IntegerSetting LIQUID_GLASS_REFRACTION = new IntegerSetting("morphe_liquid_glass_refraction", 65, true, liquidCustom());
    public static final IntegerSetting LIQUID_GLASS_OPACITY = new IntegerSetting("morphe_liquid_glass_opacity", 25, true, liquidCustom());
    public static final IntegerSetting LIQUID_GLASS_HIGHLIGHT = new IntegerSetting("morphe_liquid_glass_highlight", 40, true, liquidCustom());
    public static final BooleanSetting LIQUID_GLASS_POWER_SAVER = new BooleanSetting("morphe_liquid_glass_power_saver", TRUE, true, parentsAll(parent(NAVIGATION_BAR_GLASS), parent(LIQUID_GLASS_ENABLED)));
    public static final BooleanSetting LIQUID_GLASS_TOUCH = new BooleanSetting("morphe_liquid_glass_touch", TRUE, true, parentsAll(parent(NAVIGATION_BAR_GLASS), parent(LIQUID_GLASS_ENABLED)));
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
     "                    || LiquidGlassNavigationBar.draw(drawable, canvas, capsule);"),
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
     "                container.setTranslationY(0);\n                LiquidGlassNavigationBar.resetHidden();\n"
     "                container.setVisibility(View.VISIBLE);\n"),
    (NAV, "    public static MotionEvent navigationBarTouched(View navigationBar, MotionEvent event) {\n",
     """    public static MotionEvent navigationBarTouched(View navigationBar, MotionEvent event) {
        MotionEvent liquidEvent = LiquidGlassNavigationBar.onTouch(event, tabLongPressed);
        if (liquidEvent != event) {
            cancelTabLongPress();
            touchedTabRef = new WeakReference<>(null);
            tabLongPressed = false;
            return liquidEvent;
        }
"""),
]
ADDITIONS = {
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/LiquidGlassBar.java": "LiquidGlassBar.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassNavigationBar.java": "LiquidGlassNavigationBar.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassPlayer.java": "LiquidGlassPlayer.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassPlayerButtons.java": "LiquidGlassPlayerButtons.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassVideo.java": "LiquidGlassVideo.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/overlay/LiquidGlassPlayerPatch.kt": "LiquidGlassPlayerPatch.kt",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassButtons.java": "LiquidGlassButtons.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/navigation/LiquidGlassButtonsPatch.kt": "LiquidGlassButtonsPatch.kt",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/patches/glassmenus/LiquidGlassMenuStyle.java": "LiquidGlassMenuStyle.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/glassmenus/LiquidGlassMenusPatch.kt": "LiquidGlassMenusPatch.kt",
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
