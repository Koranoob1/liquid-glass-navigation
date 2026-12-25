/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE.
 *
 * The rim lens (a band along the edge in which each pixel samples from further inside by the square of its
 * closeness to the rim), the raised saturation and the rim lit from the top left are adapted from the Liquid Glass
 * preview of iDroid (site/phone.js lens(), site/phone.css .gl), iDroid contributors, GPL-3.0-or-later,
 * https://github.com/tiann/iDroid. Rewritten as AGSL, with a stronger bend and dimmer highlights. 2026-12-25.
 */
package app.morphe.extension.youtube.patches;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import app.morphe.extension.youtube.settings.Settings;

/**
 * V12.33: Liquid Glass for the buttons of the video player. The official glass of the player buttons finds the
 * buttons, copies the video while they are shown and stops when they hide ({@link GlassPlayerControlsPatch});
 * this only draws that copy through a lens instead of a blur, and the rim over it. Main thread only.
 */
public final class LiquidGlassPlayer {
    /** The width of the copy of the video, sharper than the 160 of the official blur. Its rate is not changed. */
    public static final int COPY_WIDTH = 480;

    public static final boolean ENABLED = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && isPatchIncluded() && Settings.LIQUID_GLASS_PLAYER_VIDEO.get();

    private static final String LENS = """
        uniform shader video;
        uniform float4 box;
        uniform float4 map;
        uniform float2 size;
        uniform float4 glass;
        float inside(float2 v) {
            float2 e = min(v, size - v);
            return clamp(min(e.x, e.y) + 0.5, 0.0, 1.0);
        }
        half4 main(float2 p) {
            float2 d = p - box.xy;
            float2 q = abs(d) - (box.zw - glass.x);
            float2 o = max(q, float2(0.0));
            float len = length(o);
            float depth = max(0.0, glass.x - len - min(max(q.x, q.y), 0.0));
            float2 n = len > 0.0 ? o / len : (q.x > q.y ? float2(1.0, 0.0) : float2(0.0, 1.0));
            n *= float2(d.x < 0.0 ? -1.0 : 1.0, d.y < 0.0 ? -1.0 : 1.0);
            float t = clamp(1.0 - depth / glass.y, 0.0, 1.0);
            float2 at = (p - n * (t * t * glass.z)) * map.xy + map.zw;
            float2 blur = glass.w * map.xy;
            half3 c = video.eval(at).rgb * half(0.2);
            for (int i = 0; i < 8; i++) {
                float a = float(i) * 0.7853982;
                c += video.eval(at + float2(cos(a), sin(a)) * blur).rgb * half(0.1);
            }
            float luma = dot(float3(c), float3(0.2126, 0.7152, 0.0722));
            c = clamp(mix(half3(luma), c, half(1.45)), half3(0.0), half3(1.0));
            // An even light film, a glow towards the rim, and bright video dimmed for the white icons.
            c = c * half(0.96 - 0.3 * smoothstep(0.4, 1.0, luma));
            float film = 0.1 + 0.1 * t * t;
            float seen = inside(at);
            float over = inside(p * map.xy + map.zw);
            // Beside the video only the film is drawn, over what the app shows there.
            return half4(min(c * half(seen) + half3(film), half3(1.0)), 1.0) * half(max(seen, over))
                    + half4(half(film)) * half(1.0 - max(seen, over));
        }
        """;

    private static final Paint lensPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint tintPaint = new Paint();
    private static final Matrix rimMatrix = new Matrix();
    private static RuntimeShader lens;
    private static LinearGradient rim;
    private static Bitmap lensCopy;
    private static int lensCopyGeneration;
    private static boolean failed, powerSave;
    private static long nextPowerCheck;
    private static boolean reportedCopyFailure;
    private static final Matrix videoMatrix = new Matrix();
    private static final RectF newVideoRect = new RectF();
    /** The corner radius of the shape that is drawn next. */
    private static float cornerRadius;

    private LiquidGlassPlayer() {
    }

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /** Called where the outline of a button is made, right before it is drawn. */
    static void setCornerRadius(float radius) {
        cornerRadius = radius;
    }

    /** If the video is not copied now, as the battery saver is on or the device is hot. */
    static boolean isPaused(View view) {
        if (!ENABLED) return false;
        final long now = SystemClock.uptimeMillis();
        if (now >= nextPowerCheck) {
            nextPowerCheck = now + 1000L;
            PowerManager power = view.getContext().getSystemService(PowerManager.class);
            powerSave = power != null && (power.isPowerSaveMode()
                    || power.getCurrentThermalStatus() >= PowerManager.THERMAL_STATUS_SEVERE);
        }
        return powerSave || failed;
    }

    /**
     * V12.33.1: the official copy stops about 130ms after the last frame of the window, as with a paused video.
     * If the video then changes on its own, such as when it is zoomed, the glass kept an older picture. The video
     * is now copied slowly while a button is shown, and only a changed picture draws the buttons again.
     *
     * @param drawn The glass that was drawn with the copy.
     */
    static boolean isShown(Iterable<? extends Drawable> drawn) {
        if (!ENABLED || powerSave || failed) return false;
        for (Drawable glass : drawn) {
            if (!(glass.getCallback() instanceof View host) || !host.isShown()
                    || host.getWindowVisibility() != View.VISIBLE) continue;
            float alpha = 1f;
            View view = host;
            while (view != null && alpha > 0.01f) {
                alpha *= view.getAlpha() * view.getTransitionAlpha();
                view = view.getParent() instanceof View parent ? parent : null;
            }
            if (alpha > 0.01f) return true;
        }
        return false;
    }

    /** The time to the next copy: 4 a second just after the last frame of the window, then 1 a second. */
    static long copyDelay(long interval, long lastShown) {
        if (!ENABLED) return interval;
        final long still = SystemClock.uptimeMillis() - lastShown;
        return still <= 2 * interval ? interval : Math.max(interval, still < 3000L ? 250L : 1000L);
    }

    /** If the last copy is of an earlier time the buttons were shown. */
    static boolean isOld(long lastCopy) {
        return ENABLED && SystemClock.uptimeMillis() - lastCopy > 1500L;
    }

    /** @return If the picture is dropped, as the video cannot be copied now and the picture would be old. */
    static boolean dropsCopy(int failedCopies) {
        if (!ENABLED || failedCopies < 3) return false;
        if (!reportedCopyFailure) {
            reportedCopyFailure = true;
            Log.i("LiquidGlassNavigation", "v12.33 player video not copied");
        }
        return true;
    }

    /**
     * Sets the rect to where the video is, relative to the host. A zoomed video is scaled by a parent of its surface.
     *
     * @return If it was elsewhere before.
     */
    static boolean updateVideoRect(View host, View video, RectF rect) {
        videoMatrix.reset();
        video.transformMatrixToGlobal(videoMatrix);
        host.transformMatrixToLocal(videoMatrix);
        newVideoRect.set(0, 0, video.getWidth(), video.getHeight());
        videoMatrix.mapRect(newVideoRect);
        if (newVideoRect.equals(rect)) return false;
        rect.set(newVideoRect);
        return true;
    }

    /**
     * Draws the copy of the video through the lens.
     *
     * @param video Where the video is on the canvas.
     * @param shape The shape of the button on the canvas.
     * @return If it was drawn, which it is not beside the video.
     */
    static boolean draw(Canvas canvas, Bitmap copy, RectF video, RectF shape, Path clip, int alpha, float density) {
        if (failed || video.isEmpty() || !RectF.intersects(video, shape)) return false;
        try {
            if (lens == null) {
                lens = new RuntimeShader(LENS);
                lensPaint.setShader(lens);
                Log.i("LiquidGlassNavigation", "v12.33 player glass active; copy=" + copy.getWidth() + "x"
                        + copy.getHeight() + " video=" + Math.round(video.width()) + "x" + Math.round(video.height()));
            }
            // The same two bitmaps are copied to in turn, so a new copy is told by its generation.
            if (copy != lensCopy || copy.getGenerationId() != lensCopyGeneration) {
                lensCopy = copy;
                lensCopyGeneration = copy.getGenerationId();
                BitmapShader shader = new BitmapShader(copy, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                shader.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
                lens.setInputShader("video", shader);
                lens.setFloatUniform("size", copy.getWidth(), copy.getHeight());
            }
            final float side = Math.min(shape.width(), shape.height());
            final float scaleX = copy.getWidth() / video.width(), scaleY = copy.getHeight() / video.height();
            lens.setFloatUniform("box", shape.centerX(), shape.centerY(), shape.width() / 2, shape.height() / 2);
            lens.setFloatUniform("map", scaleX, scaleY, -video.left * scaleX, -video.top * scaleY);
            lens.setFloatUniform("glass", Math.min(cornerRadius, side / 2), Math.max(1f, Math.min(16 * density, side / 2)),
                    Math.min(26 * density, side * 0.42f), 2 * density);
            lensPaint.setAlpha(alpha);
            canvas.drawPath(clip, lensPaint);
            return true;
        } catch (RuntimeException ex) {
            // The buttons keep the background of the app.
            failed = true;
            Log.w("LiquidGlassNavigation", "v12.33 player glass off", ex);
            return false;
        }
    }

    /**
     * Draws the tint and the rim of the glass over the background of the app.
     *
     * @return If they were drawn, otherwise the official ones are.
     */
    static boolean drawFinish(Canvas canvas, Path clip, RectF shape, int alpha, float density, int tint) {
        if (!ENABLED) return false;
        if (rim == null) {
            // Along the diagonal of a square of 1: lit from the top left, softer at the bottom right.
            rim = new LinearGradient(0, 0, 1, 1, new int[]{0xC8FFFFFF, 0x60FFFFFF, 0x50FFFFFF, 0x94FFFFFF},
                    new float[]{0f, 0.38f, 0.62f, 1f}, Shader.TileMode.CLAMP);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setShader(rim);
        }
        final int save = canvas.save();
        canvas.clipPath(clip);
        final int tintAlpha = (tint >>> 24) * alpha / 255;
        if (tintAlpha > 0) {
            tintPaint.setColor(tint);
            tintPaint.setAlpha(tintAlpha);
            canvas.drawRect(shape, tintPaint);
        }
        rimMatrix.setScale(shape.width(), shape.height());
        rimMatrix.postTranslate(shape.left, shape.top);
        rim.setLocalMatrix(rimMatrix);
        rimPaint.setAlpha(alpha);
        // Half of the stroke is outside the shape, which the canvas is clipped to.
        rimPaint.setStrokeWidth(2 * density);
        canvas.drawPath(clip, rimPaint);
        canvas.restoreToCount(save);
        return true;
    }
}
