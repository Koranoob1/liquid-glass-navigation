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
EDITS = [
    (GLASS, "public void invalidateDrawable(@NonNull Drawable who) {", """public void invalidateDrawable(@NonNull Drawable who) {
            markLiquidNativeDirty();"""),
    (GLASS, "public void setAppBackground(@Nullable Drawable background) {", """public void setAppBackground(@Nullable Drawable background) {
        markLiquidNativeDirty();"""),
    (GLASS, "for (int i = SHADOW_LAYERS; i >= 1; i--) {", """for (int i = liquidGlassEnabled && view.getClipToOutline() ? 0 : SHADOW_LAYERS; i >= 1; i--) {"""),
    (YT, "        CapsuleHost capsuleHost = new CapsuleHost(pivotBar);", """        CapsuleHost capsuleHost = new CapsuleHost(pivotBar);
        final LiquidGlassTabClip liquidTabClip = new LiquidGlassTabClip();
        pivotBar.addOnAttachStateChangeListener(new android.view.View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {}
            @Override public void onViewDetachedFromWindow(View v) { liquidTabClip.clear(); }
        });"""),
    (YT, "            if (layoutChanged && skippedFrames[0] < 2) {", """            // Clip the entire PivotBar render node: background, children, foreground,
            // and the bar's own overlay. A child-only outline misses native pressed effects.
            try {
                if (liquidGlassActive() && pivotBar.getBackground() == glass
                        && pivotBar.isAttachedToWindow()) {
                    liquidTabClip.sync(pivotBar, capsuleHost, glass.getBounds());
                } else {
                    liquidTabClip.clear();
                }
            } catch (Exception ex) {
                liquidTabClip.clear();
                Logger.printException(() -> "Liquid Glass capsule clip failure", ex);
            }
            if (layoutChanged && skippedFrames[0] < 2) {"""),
    (FRAGMENT, """    @Override
    protected void initialize() {""", """    // Runtime-only preference: no additional Android resource IDs or XML declarations.
    private void addLiquidGlassPreference() {
        if (!app.morphe.extension.youtube.patches.YouTubeGlassNavigationBar.isPatchIncluded()) return;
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
            addLiquidGlassPreference();"""),
    (SETTINGS, "    public static final IntegerSetting NAVIGATION_BAR_GLASS_OPACITY =", """    public enum LiquidGlassPreset { BALANCED, CLEAR, TINTED, CUSTOM }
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
    (YT, "    static boolean isEnabled() {", """    // Liquid Glass Navigation: set true only when the optional patch is selected.
    @SuppressWarnings("SameReturnValue")
    public static boolean isPatchIncluded() {
        return false;
    }

    static boolean isEnabled() {"""),
    (YT, "        currentDrawable = new WeakReference<>(glass);", """        if (liquidGlassActive()) {
            int[] p = liquidGlassParameters();
            glass.configureLiquidGlass(p[0]/10f, p[1]/65f, p[2]/100f, p[3]/40f,
                    Settings.LIQUID_GLASS_POWER_SAVER.get(), Settings.LIQUID_GLASS_TOUCH.get(), Settings.LIQUID_GLASS_QUALITY.get().ordinal());
            glass.setLiquidGlassEnabled(true);
        }
        currentDrawable = new WeakReference<>(glass);"""),
    (GLASS, "    private final Host host;", """    private final Host host;
    private boolean liquidGlassEnabled;
    private boolean liquidGlassFailed;
    private float liquidBlur = 2.8f, liquidRefraction = 1f, liquidOpacity = 0.25f, liquidHighlight = 1f;
    private boolean liquidAutoPower = true, liquidTouch = true;
    private int liquidQuality = 1;
    private float liquidDragOffset, liquidDownX;
    private boolean liquidTracking;
    private final ValueAnimator liquidReturnAnimator = ValueAnimator.ofFloat(0f,1f);

    public void configureLiquidGlass(float blur, float refraction, float opacity, float highlight, boolean power, boolean touch, int quality) {
        liquidBlur = Math.max(0f,Math.min(10f,blur));
        liquidRefraction = Math.max(0f,Math.min(1.54f,refraction));
        liquidOpacity = Math.max(0f,Math.min(1f,opacity));
        liquidHighlight = Math.max(0f,Math.min(2.5f,highlight));
        liquidAutoPower = power;
        liquidTouch = touch;
        liquidQuality = Math.max(0,Math.min(2,quality));
    }
    private long liquidPowerCheck = -10000L;
    private boolean liquidPowerSave;

    private boolean liquidPowerSaving() {
        if (!liquidAutoPower) return false;
        long now = android.os.SystemClock.uptimeMillis();
        if (now-liquidPowerCheck >= 1000L) {
            liquidPowerCheck = now;
            android.os.PowerManager pm = (android.os.PowerManager) view.getContext()
                    .getSystemService(android.content.Context.POWER_SERVICE);
            liquidPowerSave = pm != null && (pm.isPowerSaveMode()
                    || (android.os.Build.VERSION.SDK_INT >= 29
                    && pm.getCurrentThermalStatus() >= android.os.PowerManager.THERMAL_STATUS_SEVERE));
        }
        return liquidPowerSave;
    }

    private boolean liquidDark() {
        return Utils.isDarkModeEnabled() || style == STYLE_DARK_PLAYER;
    }
    private final Paint liquidOpticsPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF liquidOpticsBounds = new RectF();
    private final RectF liquidSelectedBounds = new RectF();
    private final ValueAnimator liquidPressAnimator = ValueAnimator.ofFloat(0f,1f);
    private float liquidPress;
    private boolean liquidPressInitialized;
    private LinearGradient liquidOpticsGradient, liquidSelectedGradient;
    private final RectF liquidGradientBounds = new RectF();
    private final RectF liquidSelectedGradientBounds = new RectF();

    private static float spring(float x) {
        if (x >= 1f) return 1f;
        return (float)(1.0-Math.exp(-6.0*x)*Math.cos(9.0*x));
    }

    public void liquidTouchPosition(int action,float x) {
        if (!liquidGlassEnabled || !liquidTouch) return;
        if (action == android.view.MotionEvent.ACTION_DOWN) {
            liquidReturnAnimator.cancel();
            liquidDragOffset=0f;
            liquidTracking=lastIndicatorValid && x>=lastIndicatorLeft && x<=lastIndicatorRight;
            liquidDownX=x;
            setLiquidPressed(true);
        } else if (action == android.view.MotionEvent.ACTION_MOVE && liquidTracking) {
            liquidDragOffset=x-liquidDownX;
            invalidateSelf();
        } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL
                || action == android.view.MotionEvent.ACTION_POINTER_DOWN) {
            liquidTracking=false;
            setLiquidPressed(false);
            liquidReturnAnimator.cancel();
            liquidReturnAnimator.removeAllUpdateListeners();
            final float from=liquidDragOffset;
            if(Math.abs(from)>0.5f) {
                liquidReturnAnimator.setDuration(380);
                liquidReturnAnimator.setInterpolator(input -> spring(input));
                liquidReturnAnimator.addUpdateListener(anim -> {
                    liquidDragOffset=from*(1f-(float)anim.getAnimatedValue());
                    invalidateSelf();
                });
                liquidReturnAnimator.start();
            } else {liquidDragOffset=0f;invalidateSelf();}
        }
    }

    public void setLiquidPressed(boolean pressed) {
        if (!liquidGlassEnabled || !liquidTouch) return;
        if (!liquidPressInitialized) {
            liquidPressAnimator.addUpdateListener(animation -> {
                liquidPress = (float) animation.getAnimatedValue();
                invalidateSelf();
            });
            liquidPressInitialized = true;
        }
        liquidPressAnimator.cancel();
        liquidPressAnimator.setFloatValues(liquidPress, pressed ? 1f : 0f);
        liquidPressAnimator.setDuration(pressed ? 150 : 280);
        liquidPressAnimator.setInterpolator(input -> spring(input));
        liquidPressAnimator.start();
    }

    private float liquidProgress() {
        if (!liquidTouch) return 0f;
        float progress = liquidPress;
        if (indicatorAnimator.isRunning()) {
            float f = (float) indicatorAnimator.getAnimatedValue();
            progress = Math.max(progress, (float)Math.sin(Math.PI * Math.max(0f,Math.min(1f,f))));
        }
        return Math.max(0f,Math.min(1f,progress));
    }
    // Keep the API-33 implementation lazy.
    private Object liquidGlassRenderer;

    private void markLiquidNativeDirty() {
        if (liquidGlassEnabled && android.os.Build.VERSION.SDK_INT >= 33 && liquidGlassRenderer != null) {
            ((LiquidGlassRenderer) liquidGlassRenderer).invalidateNative();
        }
    }

    public void setLiquidGlassEnabled(boolean enabled) {
        liquidGlassEnabled = enabled;
        if (enabled) {
            android.util.Log.i("LiquidGlassNavigation", "v9.1 optional patch active");
            if (liquidTouch) {
                indicatorAnimator.setDuration(360);
                indicatorAnimator.setInterpolator(input -> spring(input));
            }
        }
        invalidateSelf();
    }

    private boolean drawLiquidGlass(Canvas canvas, Drawable background, float radius) {
        if (!liquidGlassEnabled || liquidGlassFailed || android.os.Build.VERSION.SDK_INT < 33
                || !canvas.isHardwareAccelerated() || getBounds().isEmpty() || liquidPowerSaving()) return false;
        try {
            if (liquidGlassRenderer == null) liquidGlassRenderer = new LiquidGlassRenderer(liquidBlur, liquidRefraction, liquidHighlight, liquidOpacity, liquidQuality);
            return ((LiquidGlassRenderer) liquidGlassRenderer).draw(canvas, background, view, getBounds(), capsule, radius, liquidDark());
        } catch (RuntimeException | LinkageError error) {
            liquidGlassFailed = true;
            liquidGlassRenderer = null;
            android.util.Log.w("LiquidGlassNavigation", "Backdrop lens fallback", error);
            return false;
        }
    }

    private void resetLiquidFrame() {
        if (liquidGlassEnabled && android.os.Build.VERSION.SDK_INT >= 33
                && liquidGlassRenderer != null) {
            ((LiquidGlassRenderer) liquidGlassRenderer).reset();
        }
    }

    private boolean drawLiquidSelection(Canvas canvas, RectF rect, float radius, float progress) {
        if (!liquidGlassEnabled || liquidGlassFailed || android.os.Build.VERSION.SDK_INT < 33
                || liquidGlassRenderer == null || liquidPowerSaving()) return false;
        try {
            return ((LiquidGlassRenderer) liquidGlassRenderer).drawSelection(canvas, getBounds(), rect, radius, progress);
        } catch (RuntimeException | LinkageError error) {
            liquidGlassFailed = true;
            liquidGlassRenderer = null;
            android.util.Log.w("LiquidGlassNavigation", "Selection lens fallback", error);
            return false;
        }
    }

    // LiquidBottomTabs uses one thin (0.5dp) directional highlight, not multiple rims.
    private void drawLiquidOptics(Canvas canvas, RectF rect, float radius, boolean selected) {
        if (!liquidGlassEnabled || liquidHighlight <= 0f || rect.width() <= 0 || rect.height() <= 0) return;
        final float progress = selected ? (0.76f + 0.24f*liquidProgress()) : 1f;
        if (progress <= 0.005f) return;
        final float density = view.getResources().getDisplayMetrics().density;
        final float edge = Math.max(0.6f, (selected ? 0.85f : 0.5f) * density);
        RectF cachedBounds = selected ? liquidSelectedGradientBounds : liquidGradientBounds;
        LinearGradient gradient = selected ? liquidSelectedGradient : liquidOpticsGradient;
        if (gradient == null || !cachedBounds.equals(rect)) {
            cachedBounds.set(rect);
            gradient = new LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                    new int[]{0xB0FFFFFF,0x35FFFFFF,0x08FFFFFF,0x25FFFFFF,0x90FFFFFF},
                    new float[]{0f,0.22f,0.5f,0.78f,1f}, Shader.TileMode.CLAMP);
            if (selected) liquidSelectedGradient = gradient;
            else liquidOpticsGradient = gradient;
        }
        liquidOpticsPaint.setStyle(Paint.Style.STROKE);
        liquidOpticsPaint.setColor(Color.WHITE);
        liquidOpticsPaint.setShader(gradient);
        liquidOpticsPaint.setAlpha(Math.round(255*Math.min(1f,progress*liquidHighlight)));
        liquidOpticsPaint.setStrokeWidth(edge);
        liquidOpticsBounds.set(rect);
        liquidOpticsBounds.inset(edge/2,edge/2);
        canvas.drawRoundRect(liquidOpticsBounds,Math.max(0,radius-edge/2),Math.max(0,radius-edge/2),liquidOpticsPaint);
        liquidOpticsPaint.setShader(null);
    }

    private void drawLiquidTint(Canvas canvas, float radius) {
        boolean dark = liquidDark();
        liquidOpticsPaint.setShader(null);
        liquidOpticsPaint.setStyle(Paint.Style.FILL);
        // The GPU path already tone maps bright/dark images. Keep an opacity floor
        // for native, software and battery-saver fallbacks, even at zero opacity setting.
        boolean rendered = android.os.Build.VERSION.SDK_INT >= 33 && liquidGlassRenderer != null
                && ((LiquidGlassRenderer) liquidGlassRenderer).isReady();
        liquidOpticsPaint.setColor(dark ? 0xFF101010 : 0xFFFAFAFA);
        float tint = rendered ? (dark ? 0.05f : 0.06f) + (liquidOpacity-0.25f)*0.36f : (dark ? 0.58f : 0.62f) + Math.max(0f,liquidOpacity-0.25f)*0.3f;
        float floor = rendered ? 0.04f : (dark ? 0.55f : 0.60f);
        liquidOpticsPaint.setAlpha(Math.round(255*Math.max(floor,scaledAlpha(tint))));
        canvas.drawRoundRect(capsule,radius,radius,liquidOpticsPaint);
    }"""),
    (NAV, "    public static MotionEvent navigationBarTouched(MotionEvent event) {", """    public static MotionEvent navigationBarTouched(MotionEvent event) {
        YouTubeGlassNavigationBar.liquidGlassTouch(event);"""),
    (YT, "    private YouTubeGlassNavigationBar() {", """    private static boolean liquidGlassActive() {
        return isPatchIncluded() && Settings.LIQUID_GLASS_ENABLED.get();
    }

    private static int[] liquidGlassParameters() {
        return switch (Settings.LIQUID_GLASS_PRESET.get()) {
            case CLEAR -> new int[]{12,85,12,60};
            case TINTED -> new int[]{60,45,65,30};
            case CUSTOM -> new int[]{
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_BLUR),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_REFRACTION),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_OPACITY),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_HIGHLIGHT)};
            default -> new int[]{28,65,25,40};
        };
    }

    private static final int[] liquidTouchLocation = new int[2];
    static void liquidGlassTouch(android.view.MotionEvent event) {
        if (!liquidGlassActive()) return;
        GlassCapsuleDrawable drawable = currentDrawable.get();
        View bar=currentPivotBar.get();
        if (drawable == null || bar == null || bar.getBackground()!=drawable) return;
        bar.getLocationOnScreen(liquidTouchLocation);
        drawable.liquidTouchPosition(event.getActionMasked(),event.getRawX()-liquidTouchLocation[0]);
    }

    private YouTubeGlassNavigationBar() {"""),
    (YT, "Utils.isDarkModeEnabled() ? DARK_BLUR_TINT_ALPHA : LIGHT_BLUR_TINT_ALPHA, OPACITY_SCALE));", """liquidGlassActive() ? (Utils.isDarkModeEnabled() ? 0.18f : 0.24f)
                        : (Utils.isDarkModeEnabled() ? DARK_BLUR_TINT_ALPHA : LIGHT_BLUR_TINT_ALPHA), OPACITY_SCALE));"""),
    (YT, "return capsule.height() * CORNER_RADIUS_FRACTION;", """return capsule.height() * (liquidGlassActive() ? 0.5f : CORNER_RADIUS_FRACTION);"""),
    (GLASS, "                    appBackground.draw(canvas);", """                    if (!drawLiquidGlass(canvas, appBackground, radius)) {
                        appBackground.draw(canvas);
                    }"""),
    (GLASS, "                    host.drawBackdrop(canvas);", """                    if (!drawLiquidGlass(canvas, null, radius)) {
                        host.drawBackdrop(canvas);
                    }"""),
    (GLASS, "            host.getCapsule(getBounds(), capsule);", """            resetLiquidFrame();
            host.getCapsule(getBounds(), capsule);"""),
    (GLASS, """            if (Color.alpha(fillPaint.getColor()) != 0) {
                canvas.drawRoundRect(capsule, radius, radius, fillPaint);
            }
            canvas.drawRoundRect(capsule, radius, radius, sheenPaint);""", """            if (liquidGlassEnabled) {
                drawLiquidTint(canvas, radius);
                drawLiquidOptics(canvas, capsule, radius, false);
            } else {
                if (Color.alpha(fillPaint.getColor()) != 0) {
                    canvas.drawRoundRect(capsule, radius, radius, fillPaint);
                }
                canvas.drawRoundRect(capsule, radius, radius, sheenPaint);
            }"""),
    (GLASS, "            if (rimScale <= 0) return;", """            if (liquidGlassEnabled || rimScale <= 0) return;"""),
    (GLASS, "        canvas.drawRoundRect(scratch, radius, radius, indicatorPaint);", """        if (liquidGlassEnabled) {
            float progress = liquidProgress();
            // Keep native tab click/drag semantics; animate only the selected glass surface.
            liquidSelectedBounds.set(scratch);
            float offset=Math.max(capsule.left+INDICATOR_INSET-scratch.left,
                    Math.min(capsule.right-INDICATOR_INSET-scratch.right,liquidDragOffset));
            liquidSelectedBounds.offset(offset,0f);
            // Leave breathing room around the selected lens even at full press.
            // Bound its expansion before the final rounded-path clipping.
            liquidSelectedBounds.inset(-scratch.width()*0.08f*progress,-scratch.height()*0.04f*progress);
            if (!liquidSelectedBounds.intersect(capsule.left + INDICATOR_INSET * 0.5f,
                    capsule.top + INDICATOR_INSET * 0.5f,
                    capsule.right - INDICATOR_INSET * 0.5f,
                    capsule.bottom - INDICATOR_INSET * 0.5f)) return;
            float lensRadius = liquidSelectedBounds.height()/2f;
            int clip = canvas.save();
            try {
                canvas.clipPath(capsulePath);
                boolean refracted = drawLiquidSelection(canvas, liquidSelectedBounds, lensRadius, progress);
                liquidOpticsPaint.setShader(null);
                liquidOpticsPaint.setStyle(Paint.Style.FILL);
                liquidOpticsPaint.setColor(liquidDark() ? Color.WHITE : Color.BLACK);
                liquidOpticsPaint.setAlpha(Math.round((refracted ? 12 : 35)*(1f-progress)+12*progress));
                canvas.drawRoundRect(liquidSelectedBounds,lensRadius,lensRadius,liquidOpticsPaint);
                drawLiquidOptics(canvas,liquidSelectedBounds,lensRadius,true);
            } finally {
                canvas.restoreToCount(clip);
            }
        } else {
            canvas.drawRoundRect(scratch, radius, radius, indicatorPaint);
        }"""),
]
ADDITIONS = {
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/LiquidGlassTabClip.java": "LiquidGlassTabClip.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/preference/LiquidGlassSettingsDialog.java": "LiquidGlassSettingsDialog.java",
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/LiquidGlassRenderer.java": "LiquidGlassRenderer.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/layout/buttons/navigation/LiquidGlassNavigationPatch.kt": "LiquidGlassNavigationPatch.kt",
}

def apply(root):
    pending = {}
    for rel, before, after in EDITS:
        path = root / rel
        original = pending.get(path, path.read_text(encoding="utf-8"))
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
