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
            showLiquidGlassSettings(context, ko);
            return true;
        });
        group.addPreference(row);
    }

    private static void showLiquidGlassSettings(android.content.Context context, boolean ko) {
        android.widget.LinearLayout content = new android.widget.LinearLayout(context);
        content.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = Math.round(20 * context.getResources().getDisplayMetrics().density);
        content.setPadding(pad, pad/2, pad, pad/2);
        android.widget.ScrollView scroll = new android.widget.ScrollView(context);
        scroll.addView(content);
        android.widget.TextView note = new android.widget.TextView(context);
        note.setText(ko ? "기본 글래스 내비게이션 바를 먼저 켜세요. 저장 후 앱 재시작 시 적용됩니다."
                : "Enable the standard glass navigation bar first. Saved changes apply after restarting.");
        content.addView(note);
        android.widget.Switch enabled = new android.widget.Switch(context);
        enabled.setText(ko ? "리퀴드 글래스 활성화" : "Enable Liquid Glass");
        enabled.setChecked(app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_ENABLED.get());
        content.addView(enabled);
        android.widget.TextView presetLabel = new android.widget.TextView(context);
        presetLabel.setText(ko ? "유리 프리셋" : "Glass preset");
        content.addView(presetLabel);
        android.widget.Spinner preset = new android.widget.Spinner(context);
        String[] options = ko ? new String[]{"균형", "투명", "틴트", "사용자 지정"}
                : new String[]{"Balanced", "Clear", "Tinted", "Custom"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(
                context, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        preset.setAdapter(adapter);
        content.addView(preset);
        app.morphe.extension.shared.settings.IntegerSetting[] settings = {
                app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_BLUR,
                app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_REFRACTION,
                app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_OPACITY,
                app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_HIGHLIGHT};
        String[] labels = ko ? new String[]{"배경 흐림", "굴절 강도", "유리 틴트 불투명도", "반사광 강도"}
                : new String[]{"Background blur", "Refraction strength", "Glass tint opacity", "Reflection intensity"};
        int[][] presets = {{28,65,25,40},{12,85,12,60},{60,45,65,30}};
        int[] custom = new int[4];
        android.widget.SeekBar[] bars = new android.widget.SeekBar[4];
        android.widget.TextView[] captions = new android.widget.TextView[4];
        for (int i=0;i<4;i++) {
            final int index = i;
            custom[i] = Math.max(0,Math.min(100,settings[i].get()));
            android.widget.TextView caption = new android.widget.TextView(context);
            captions[i] = caption;
            content.addView(caption);
            android.widget.SeekBar bar = new android.widget.SeekBar(context);
            bars[i] = bar;
            bar.setMax(100);
            bar.setProgress(custom[i]);
            caption.setText(labels[i] + " · " + custom[i] + "%");
            bar.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(android.widget.SeekBar view, int value, boolean fromUser) {
                    caption.setText(labels[index] + " · " + value + "%");
                    if (fromUser && preset.getSelectedItemPosition() == 3) custom[index] = value;
                }
                @Override public void onStartTrackingTouch(android.widget.SeekBar view) {}
                @Override public void onStopTrackingTouch(android.widget.SeekBar view) {}
            });
            content.addView(bar);
        }
        android.widget.Switch power = new android.widget.Switch(context);
        power.setText(ko ? "자동 절전 모드" : "Automatic battery saver");
        power.setChecked(app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_POWER_SAVER.get());
        content.addView(power);
        android.widget.Switch touch = new android.widget.Switch(context);
        touch.setText(ko ? "터치 렌즈 애니메이션" : "Touch lens animation");
        touch.setChecked(app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_TOUCH.get());
        content.addView(touch);
        Runnable refresh = () -> {
            int position = Math.max(0,Math.min(3,preset.getSelectedItemPosition()));
            boolean active = enabled.isChecked();
            preset.setEnabled(active);
            power.setEnabled(active);
            touch.setEnabled(active);
            for (int i=0;i<4;i++) {
                bars[i].setEnabled(active && position == 3);
                bars[i].setProgress(position == 3 ? custom[i] : presets[position][i]);
                captions[i].setText(labels[i] + " · " + bars[i].getProgress() + "%");
            }
        };
        preset.setSelection(app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_PRESET.get().ordinal());
        preset.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) { refresh.run(); }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        enabled.setOnCheckedChangeListener((button, checked) -> refresh.run());
        refresh.run();
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(context)
                .setTitle(ko ? "리퀴드 글래스" : "Liquid Glass")
                .setView(scroll)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(ko ? "초기화" : "Reset", null)
                .setPositiveButton(android.R.string.ok, (d, which) -> {
                    app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_ENABLED.save(enabled.isChecked());
                    app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_PRESET.save(
                            app.morphe.extension.youtube.settings.Settings.LiquidGlassPreset.values()[Math.max(0,Math.min(3,preset.getSelectedItemPosition()))]);
                    for (int i=0;i<4;i++) settings[i].save(custom[i]);
                    app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_POWER_SAVER.save(power.isChecked());
                    app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_TOUCH.save(touch.isChecked());
                    setRestartNeeded();
                }).create();
        dialog.setOnShowListener(d -> dialog.getButton(android.app.AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            System.arraycopy(presets[0],0,custom,0,4);
            enabled.setChecked(true);
            preset.setSelection(0);
            power.setChecked(true);
            touch.setChecked(true);
            refresh.run();
        }));
        dialog.show();
    }

    @Override
    protected void initialize() {"""),
    (FRAGMENT, "            preferenceScreen = getPreferenceScreen();", """            preferenceScreen = getPreferenceScreen();
            addLiquidGlassPreference();"""),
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
        if (enabled) android.util.Log.i("LiquidGlassNavigation", "v7.1 optional patch active");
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
