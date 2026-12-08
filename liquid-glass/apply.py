#!/usr/bin/env python3
"""Apply only to matching upstream source shapes; refuse partial or ambiguous changes."""
import argparse
from pathlib import Path

HERE = Path(__file__).resolve().parent
YT = "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/YouTubeGlassNavigationBar.java"
GLASS = "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/ui/glass/GlassCapsuleDrawable.java"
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
    private final Paint liquidOpticsPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF liquidOpticsBounds = new RectF();
    private LinearGradient liquidOpticsGradient;
    private float liquidOpticsTop = Float.NaN, liquidOpticsBottom = Float.NaN;
    // Keep the API-33 implementation lazy.
    private Object liquidGlassRenderer;

    public void setLiquidGlassEnabled(boolean enabled) {
        liquidGlassEnabled = enabled;
        if (enabled) android.util.Log.i("LiquidGlassNavigation", "v3 optional patch active");
        invalidateSelf();
    }

    private boolean drawLiquidGlass(Canvas canvas, Drawable background, float radius) {
        if (!liquidGlassEnabled || liquidGlassFailed || android.os.Build.VERSION.SDK_INT < 33
                || !canvas.isHardwareAccelerated() || getBounds().isEmpty()) return false;
        try {
            if (liquidGlassRenderer == null) liquidGlassRenderer = new LiquidGlassRenderer();
            return ((LiquidGlassRenderer) liquidGlassRenderer).draw(canvas, background, view, getBounds(), capsule, radius);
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

    private boolean drawLiquidSelection(Canvas canvas, RectF rect, float radius) {
        if (!liquidGlassEnabled || liquidGlassFailed || android.os.Build.VERSION.SDK_INT < 33
                || liquidGlassRenderer == null) return false;
        try {
            return ((LiquidGlassRenderer) liquidGlassRenderer).drawSelection(canvas, getBounds(), rect, radius);
        } catch (RuntimeException | LinkageError error) {
            liquidGlassFailed = true;
            liquidGlassRenderer = null;
            android.util.Log.w("LiquidGlassNavigation", "Selection lens fallback", error);
            return false;
        }
    }

    // Optical highlights are independent of the availability of a native blurred background.
    private void drawLiquidOptics(Canvas canvas, RectF rect, float radius, boolean selected) {
        if (!liquidGlassEnabled || rect.width() <= 0 || rect.height() <= 0) return;
        final float h = rect.height();
        final float edge = Math.max(1f, h * (selected ? 0.025f : 0.034f));
        if (liquidOpticsGradient == null || liquidOpticsTop != rect.top || liquidOpticsBottom != rect.bottom) {
            liquidOpticsTop = rect.top;
            liquidOpticsBottom = rect.bottom;
            liquidOpticsGradient = new LinearGradient(0, rect.top, 0, rect.bottom,
                    new int[]{0xA8FFFFFF, 0x35FFFFFF, 0x04FFFFFF, 0x08000000, 0x25DDEBFF, 0x8AFFFFFF},
                    new float[]{0f, 0.10f, 0.34f, 0.65f, 0.93f, 1f}, Shader.TileMode.CLAMP);
        }
        liquidOpticsPaint.setStyle(Paint.Style.FILL);
        liquidOpticsPaint.setColor(Color.WHITE);
        liquidOpticsPaint.setShader(liquidOpticsGradient);
        canvas.drawRoundRect(rect, radius, radius, liquidOpticsPaint);
        liquidOpticsPaint.setStyle(Paint.Style.STROKE);
        liquidOpticsPaint.setStrokeWidth(edge);
        liquidOpticsBounds.set(rect);
        liquidOpticsBounds.inset(edge / 2, edge / 2);
        canvas.drawRoundRect(liquidOpticsBounds, Math.max(0, radius-edge/2), Math.max(0, radius-edge/2), liquidOpticsPaint);
        liquidOpticsPaint.setShader(null);
        liquidOpticsPaint.setStrokeWidth(Math.max(0.8f, edge * 0.38f));
        liquidOpticsPaint.setColor(0x80FFFFFF);
        liquidOpticsBounds.set(rect);
        liquidOpticsBounds.inset(edge * 1.8f, edge * 1.8f);
        if (!liquidOpticsBounds.isEmpty()) {
            canvas.drawRoundRect(liquidOpticsBounds, Math.max(0, radius-edge*1.8f), Math.max(0, radius-edge*1.8f), liquidOpticsPaint);
        }
    }"""),
    (YT, "return capsule.height() * CORNER_RADIUS_FRACTION;", """return capsule.height() * (isPatchIncluded() ? 0.5f : CORNER_RADIUS_FRACTION);"""),
    (GLASS, "                    appBackground.draw(canvas);", """                    if (!drawLiquidGlass(canvas, appBackground, radius)) {
                        appBackground.draw(canvas);
                    }"""),
    (GLASS, "                    host.drawBackdrop(canvas);", """                    if (!drawLiquidGlass(canvas, null, radius)) {
                        host.drawBackdrop(canvas);
                    }"""),
    (GLASS, "            host.getCapsule(getBounds(), capsule);", """            resetLiquidFrame();
            host.getCapsule(getBounds(), capsule);"""),
    (GLASS, "            drawIndicator(canvas);", """            drawLiquidOptics(canvas, capsule, radius, false);
            drawIndicator(canvas);"""),
    (GLASS, "        canvas.drawRoundRect(scratch, radius, radius, indicatorPaint);", """        if (liquidGlassEnabled) {
            boolean refracted = drawLiquidSelection(canvas, scratch, radius);
            int oldAlpha = indicatorPaint.getAlpha();
            indicatorPaint.setAlpha(Math.min(oldAlpha, refracted ? 24 : 58));
            try {
                canvas.drawRoundRect(scratch, radius, radius, indicatorPaint);
            } finally {
                indicatorPaint.setAlpha(oldAlpha);
            }
            drawLiquidOptics(canvas, scratch, radius, true);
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
