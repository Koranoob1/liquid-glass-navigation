#!/usr/bin/env python3
"""Apply only to matching upstream source shapes; refuse partial or ambiguous changes."""
import argparse
from pathlib import Path

HERE = Path(__file__).resolve().parent
YT = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/YouTubeGlassNavigationBar.java"
GLASS = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/GlassCapsuleDrawable.java"
NAV = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java"
SETTINGS = "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/Settings.java"
STRINGS = "patches/src/main/resources/addresources/values/youtube/strings.xml"
KOREAN = "patches/src/main/resources/addresources/values-ko-rKR/youtube/strings.xml"
ARRAYS = "patches/src/main/resources/addresources/values/youtube/arrays.xml"
EDITS = [
    (STRINGS, "</resources>", """    <string name="morphe_liquid_glass_screen_title">Liquid Glass</string>
    <string name="morphe_liquid_glass_screen_summary">Configure the custom navigation glass. Enable the standard glass navigation bar first.</string>
    <string name="morphe_liquid_glass_enabled_title">Enable Liquid Glass</string>
    <string name="morphe_liquid_glass_enabled_summary">Use the custom lens instead of the standard Morphe glass.</string>
    <string name="morphe_liquid_glass_preset_title">Glass preset</string>
    <string name="morphe_liquid_glass_preset_balanced">Balanced</string>
    <string name="morphe_liquid_glass_preset_clear">Clear</string>
    <string name="morphe_liquid_glass_preset_tinted">Tinted</string>
    <string name="morphe_liquid_glass_preset_custom">Custom</string>
    <string name="morphe_liquid_glass_blur_title">Background blur</string>
    <string name="morphe_liquid_glass_refraction_title">Refraction strength</string>
    <string name="morphe_liquid_glass_opacity_title">Glass tint opacity</string>
    <string name="morphe_liquid_glass_highlight_title">Reflection intensity</string>
    <string name="morphe_liquid_glass_power_saver_title">Automatic battery saver</string>
    <string name="morphe_liquid_glass_power_saver_summary">Use lightweight glass when Android battery saver is enabled.</string>
    <string name="morphe_liquid_glass_touch_title">Touch lens animation</string>
    <string name="morphe_liquid_glass_touch_summary">Expand and refract the selected tab while pressing or switching.</string>
</resources>"""),
    (KOREAN, "</resources>", """    <string name="morphe_liquid_glass_screen_title">리퀴드 글래스</string>
    <string name="morphe_liquid_glass_screen_summary">커스텀 내비게이션 유리를 설정합니다. 기본 글래스 내비게이션 바를 먼저 켜세요.</string>
    <string name="morphe_liquid_glass_enabled_title">리퀴드 글래스 활성화</string>
    <string name="morphe_liquid_glass_enabled_summary">기본 Morphe 유리 대신 커스텀 렌즈를 사용합니다.</string>
    <string name="morphe_liquid_glass_preset_title">유리 프리셋</string>
    <string name="morphe_liquid_glass_preset_balanced">균형</string>
    <string name="morphe_liquid_glass_preset_clear">투명</string>
    <string name="morphe_liquid_glass_preset_tinted">틴트</string>
    <string name="morphe_liquid_glass_preset_custom">사용자 지정</string>
    <string name="morphe_liquid_glass_blur_title">배경 흐림</string>
    <string name="morphe_liquid_glass_refraction_title">굴절 강도</string>
    <string name="morphe_liquid_glass_opacity_title">유리 틴트 불투명도</string>
    <string name="morphe_liquid_glass_highlight_title">반사광 강도</string>
    <string name="morphe_liquid_glass_power_saver_title">자동 절전 모드</string>
    <string name="morphe_liquid_glass_power_saver_summary">Android 절전 모드에서 가벼운 유리 효과를 사용합니다.</string>
    <string name="morphe_liquid_glass_touch_title">터치 렌즈 애니메이션</string>
    <string name="morphe_liquid_glass_touch_summary">탭을 누르거나 전환할 때 선택된 렌즈가 확대되고 굴절됩니다.</string>
</resources>"""),
    (ARRAYS, "</resources>", """    <string-array name="morphe_liquid_glass_preset_entries">
        <item>@string/morphe_liquid_glass_preset_balanced</item>
        <item>@string/morphe_liquid_glass_preset_clear</item>
        <item>@string/morphe_liquid_glass_preset_tinted</item>
        <item>@string/morphe_liquid_glass_preset_custom</item>
    </string-array>
    <string-array name="morphe_liquid_glass_preset_entry_values">
        <item>BALANCED</item>
        <item>CLEAR</item>
        <item>TINTED</item>
        <item>CUSTOM</item>
    </string-array>
</resources>"""),
    (SETTINGS, "    public static final IntegerSetting NAVIGATION_BAR_GLASS_OPACITY =", """    public enum LiquidGlassPreset { BALANCED, CLEAR, TINTED, CUSTOM }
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
                    Settings.LIQUID_GLASS_POWER_SAVER.get(), Settings.LIQUID_GLASS_TOUCH.get());
            glass.setLiquidGlassEnabled(true);
        }
        currentDrawable = new WeakReference<>(glass);"""),
    (GLASS, "    private final Host host;", """    private final Host host;
    private boolean liquidGlassEnabled;
    private boolean liquidGlassFailed;
    private float liquidBlur = 2.8f, liquidRefraction = 1f, liquidOpacity = 0.25f, liquidHighlight = 1f;
    private boolean liquidAutoPower = true, liquidTouch = true;

    public void configureLiquidGlass(float blur, float refraction, float opacity, float highlight, boolean power, boolean touch) {
        liquidBlur = Math.max(0f,Math.min(10f,blur));
        liquidRefraction = Math.max(0f,Math.min(1.54f,refraction));
        liquidOpacity = Math.max(0f,Math.min(1f,opacity));
        liquidHighlight = Math.max(0f,Math.min(2.5f,highlight));
        liquidAutoPower = power;
        liquidTouch = touch;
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
            liquidPowerSave = pm != null && pm.isPowerSaveMode();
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
    private LinearGradient liquidOpticsGradient;
    private final RectF liquidGradientBounds = new RectF();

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
        liquidPressAnimator.setInterpolator(new DecelerateInterpolator(1.7f));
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

    public void setLiquidGlassEnabled(boolean enabled) {
        liquidGlassEnabled = enabled;
        if (enabled) android.util.Log.i("LiquidGlassNavigation", "v7 optional patch active");
        invalidateSelf();
    }

    private boolean drawLiquidGlass(Canvas canvas, Drawable background, float radius) {
        if (!liquidGlassEnabled || liquidGlassFailed || android.os.Build.VERSION.SDK_INT < 33
                || !canvas.isHardwareAccelerated() || getBounds().isEmpty() || liquidPowerSaving()) return false;
        try {
            if (liquidGlassRenderer == null) liquidGlassRenderer = new LiquidGlassRenderer(liquidBlur, liquidRefraction, liquidHighlight, liquidOpacity);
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
        final float progress = selected ? (0.42f + 0.58f*liquidProgress()) : 1f;
        if (progress <= 0.005f) return;
        final float density = view.getResources().getDisplayMetrics().density;
        final float edge = Math.max(0.6f, 0.5f * density);
        if (liquidOpticsGradient == null || !liquidGradientBounds.equals(rect)) {
            liquidGradientBounds.set(rect);
            liquidOpticsGradient = new LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                    new int[]{0xB0FFFFFF,0x35FFFFFF,0x08FFFFFF,0x25FFFFFF,0x90FFFFFF},
                    new float[]{0f,0.22f,0.5f,0.78f,1f}, Shader.TileMode.CLAMP);
        }
        liquidOpticsPaint.setStyle(Paint.Style.STROKE);
        liquidOpticsPaint.setColor(Color.WHITE);
        liquidOpticsPaint.setShader(liquidOpticsGradient);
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
        float tint = rendered ? (dark ? 0.08f : 0.10f) + (liquidOpacity-0.25f)*0.36f : (dark ? 0.58f : 0.62f) + Math.max(0f,liquidOpacity-0.25f)*0.3f;
        float floor = rendered ? 0.04f : (dark ? 0.55f : 0.60f);
        liquidOpticsPaint.setAlpha(Math.round(255*Math.max(floor,scaledAlpha(tint))));
        canvas.drawRoundRect(capsule,radius,radius,liquidOpticsPaint);
    }"""),
    (NAV, "    public static MotionEvent navigationBarTouched(MotionEvent event) {", """    public static MotionEvent navigationBarTouched(MotionEvent event) {
        YouTubeGlassNavigationBar.liquidGlassTouch(event.getActionMasked());"""),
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

    static void liquidGlassTouch(int action) {
        if (!liquidGlassActive()) return;
        GlassCapsuleDrawable drawable = currentDrawable.get();
        if (drawable == null) return;
        if (action == android.view.MotionEvent.ACTION_DOWN) drawable.setLiquidPressed(true);
        else if (action == android.view.MotionEvent.ACTION_UP
                || action == android.view.MotionEvent.ACTION_CANCEL
                || action == android.view.MotionEvent.ACTION_POINTER_DOWN) drawable.setLiquidPressed(false);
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
            liquidSelectedBounds.inset(-scratch.width()*0.06f*progress,-scratch.height()*0.08f*progress);
            liquidSelectedBounds.intersect(capsule);
            float lensRadius = liquidSelectedBounds.height()/2f;
            int clip = canvas.save();
            try {
                canvas.clipPath(capsulePath);
                boolean refracted = progress > 0.02f && drawLiquidSelection(canvas, liquidSelectedBounds, lensRadius, progress);
                liquidOpticsPaint.setShader(null);
                liquidOpticsPaint.setStyle(Paint.Style.FILL);
                liquidOpticsPaint.setColor(liquidDark() ? Color.WHITE : Color.BLACK);
                liquidOpticsPaint.setAlpha(Math.round((refracted ? 8 : 18)*(1f-progress)+6*progress));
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
