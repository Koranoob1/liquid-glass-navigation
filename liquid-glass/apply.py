#!/usr/bin/env python3
"""Apply only to matching upstream source shapes; refuse partial or ambiguous changes."""
import argparse
from pathlib import Path

HERE = Path(__file__).resolve().parent
YT = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/YouTubeGlassNavigationBar.java"
GLASS = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/GlassCapsuleDrawable.java"
NAV = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/NavigationBarPatch.java"
EDITS = [
    (YT, "    static boolean isEnabled() {", """    // Liquid Glass Navigation: set true only when the optional patch is selected.
    @SuppressWarnings("SameReturnValue")
    public static boolean isPatchIncluded() {
        return false;
    }

    static boolean isEnabled() {"""),
    (YT, "        currentDrawable = new WeakReference<>(glass);", """        glass.setLiquidGlassEnabled(isPatchIncluded());
        currentDrawable = new WeakReference<>(glass);"""),
    (GLASS, "    private final Host host;", """    private final Host host;
    private boolean liquidGlassEnabled;
    private boolean liquidGlassFailed;
    private long liquidPowerCheck = -10000L;
    private boolean liquidPowerSave;

    private boolean liquidPowerSaving() {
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
        if (!liquidGlassEnabled) return;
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
        if (enabled) android.util.Log.i("LiquidGlassNavigation", "v6 optional patch active");
        invalidateSelf();
    }

    private boolean drawLiquidGlass(Canvas canvas, Drawable background, float radius) {
        if (!liquidGlassEnabled || liquidGlassFailed || android.os.Build.VERSION.SDK_INT < 33
                || !canvas.isHardwareAccelerated() || getBounds().isEmpty() || liquidPowerSaving()) return false;
        try {
            if (liquidGlassRenderer == null) liquidGlassRenderer = new LiquidGlassRenderer();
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
        if (!liquidGlassEnabled || rect.width() <= 0 || rect.height() <= 0) return;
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
        liquidOpticsPaint.setAlpha(Math.round(255*progress));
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
        float tint = rendered ? (dark ? 0.08f : 0.10f) : (dark ? 0.58f : 0.62f);
        float floor = rendered ? 0.04f : (dark ? 0.55f : 0.60f);
        liquidOpticsPaint.setAlpha(Math.round(255*Math.max(floor,scaledAlpha(tint))));
        canvas.drawRoundRect(capsule,radius,radius,liquidOpticsPaint);
    }"""),
    (NAV, "    public static MotionEvent navigationBarTouched(MotionEvent event) {", """    public static MotionEvent navigationBarTouched(MotionEvent event) {
        YouTubeGlassNavigationBar.liquidGlassTouch(event.getActionMasked());"""),
    (YT, "    private YouTubeGlassNavigationBar() {", """    static void liquidGlassTouch(int action) {
        if (!isPatchIncluded()) return;
        GlassCapsuleDrawable drawable = currentDrawable.get();
        if (drawable == null) return;
        if (action == android.view.MotionEvent.ACTION_DOWN) drawable.setLiquidPressed(true);
        else if (action == android.view.MotionEvent.ACTION_UP
                || action == android.view.MotionEvent.ACTION_CANCEL
                || action == android.view.MotionEvent.ACTION_POINTER_DOWN) drawable.setLiquidPressed(false);
    }

    private YouTubeGlassNavigationBar() {"""),
    (YT, "Utils.isDarkModeEnabled() ? DARK_BLUR_TINT_ALPHA : LIGHT_BLUR_TINT_ALPHA, OPACITY_SCALE));", """isPatchIncluded() ? (Utils.isDarkModeEnabled() ? 0.18f : 0.24f)
                        : (Utils.isDarkModeEnabled() ? DARK_BLUR_TINT_ALPHA : LIGHT_BLUR_TINT_ALPHA), OPACITY_SCALE));"""),
    (YT, "return capsule.height() * CORNER_RADIUS_FRACTION;", """return capsule.height() * (isPatchIncluded() ? 0.5f : CORNER_RADIUS_FRACTION);"""),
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
