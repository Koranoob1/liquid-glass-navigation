/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE.
 *
 * The lens samples from further inside along the normal of a rounded box, as the Liquid Glass preview of iDroid does
 * (site/phone.js lens(), iDroid contributors, GPL-3.0-or-later, https://github.com/tiann/iDroid). Since V12.34 its
 * curve is the circle profile of AndroidLiquidGlass (Kyant, Apache-2.0), with the sizes measured from a photo of the
 * real glass of iOS that the user took. Since V12.35 the brightness and the rim are as in that photo on the screen, with
 * what the app draws over the video and over the glass taken into account. V12.36 is as clear as that glass. 2026-12-25.
 */
package app.morphe.extension.youtube.patches;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * V12.33: Liquid Glass for the buttons of the video player. The official glass of the player buttons finds the
 * buttons, copies the video while they are shown and stops when they hide ({@link GlassPlayerControlsPatch});
 * this only draws that copy through a lens instead of a blur, and the rim over it. Main thread only.
 */
public final class LiquidGlassPlayer {
    /**
     * The width of the copy of the video. Text in the video is still text behind the glass, as on iOS, and a video of
     * 1080 lines is copied at exactly half its size, which does not flicker. The rate of the copies is the official one.
     */
    public static final int COPY_WIDTH = 960;

    public static final boolean ENABLED = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && isPatchIncluded() && Settings.LIQUID_GLASS_PLAYER_VIDEO.get();

    private static final String LENS = """
        uniform shader video;
        uniform float4 box;
        uniform float4 map;
        uniform float2 size;
        uniform float4 glass;
        uniform float3 shade;
        uniform float2 tone;
        float edge(float2 v) {
            float2 e = min(v, size - v) / map.xy;
            return min(e.x, e.y);
        }
        half4 main(float2 p) {
            float2 d = p - box.xy;
            float2 q = abs(d) - (box.zw - glass.x);
            float2 o = max(q, float2(0.0));
            float len = length(o);
            float depth = max(0.0, glass.x - len - min(max(q.x, q.y), 0.0));
            float2 n = len > 0.0 ? o / len : (q.x > q.y ? float2(1.0, 0.0) : float2(0.0, 1.0));
            n *= float2(d.x < 0.0 ? -1.0 : 1.0, d.y < 0.0 ? -1.0 : 1.0);
            float t = clamp(1.0 - depth / glass.y, 0.0, 0.95);
            float2 from = p - n * ((1.0 - sqrt(1.0 - t * t)) * glass.z);
            float2 at = from * map.xy + map.zw;
            float2 blur = glass.w * map.xy;
            half3 c = video.eval(at).rgb * half(0.2);
            for (int i = 0; i < 8; i++) {
                float a = float(i) * 0.7853982;
                c += video.eval(at + float2(cos(a), sin(a)) * blur).rgb * half(0.1);
            }
            // The video as the app shows it there: below its dark layer, and nothing beside it.
            float down = clamp((from.y - box.y) / (2.0 * box.w) + 0.5, 0.0, 1.0);
            c *= half(mix(shade.x, shade.y, down) * clamp(edge(at) / (2.0 * glass.w) + 0.5, 0.0, 1.0));
            float luma = dot(float3(c), float3(0.2126, 0.7152, 0.0722));
            float light = 0.075 + 0.05 * n.y * n.y * exp(-depth / (1.6 * tone.y));
            float3 lit = float3(c) * 1.03 + light;
            // White video is held back, as the icons on the glass are white.
            float bright = max(luma * 1.03 + light, 0.001);
            float knee = tone.x - 0.14;
            float held = bright < knee ? bright : tone.x - 0.14 * exp((knee - bright) / 0.14);
            lit = clamp(lit * (held / bright) * shade.z, 0.0, 1.0);
            // Beside the video only the light is drawn, over what the app shows there.
            float over = clamp(edge(p * map.xy + map.zw) + 1.0, 0.0, 1.0);
            return half4(half3(lit), 1.0) * half(over) + half4(half(light * shade.z)) * half(1.0 - over);
        }
        """;

    /** How opaque the app draws its black shapes behind the buttons, unless the settings change it. */
    private static final float APP_OPACITY = 0.3f;

    private static final Paint lensPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint addPaint = new Paint();
    private static final Matrix rimMatrix = new Matrix();
    private static RuntimeShader lens;
    private static LinearGradient rim;
    private static Bitmap lensCopy;
    private static int lensCopyGeneration;
    private static boolean failed, powerSave;
    private static long nextPowerCheck, lastTouched;
    private static boolean reportedCopyFailure;
    private static final Matrix videoMatrix = new Matrix();
    private static final RectF newVideoRect = new RectF();
    /** The dark layers of the app over the video, or null if the app was not seen to make them. */
    private static Shade[] shades;
    /** Of the shape that is drawn next: its corner radius, and how much of the glass the app's own black leaves. */
    private static float cornerRadius, strength;
    /** How much of the video the dark layers leave at the top and at the bottom of the shape. */
    private static float shadeTop, shadeBottom;
    private static boolean shadeKnown;
    /** How opaque the button is shown, which is less while it fades in. */
    private static float buttonAlpha;
    private static int reports, reportedHeight;
    /** If the lens was drawn in the shape. */
    private static boolean drawn;

    private LiquidGlassPlayer() {
    }

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /**
     * Called where the outline of a button is made, right before it is drawn.
     *
     * @param background The black shape of the app, which is left out over the lens ({@link #drawBackground}), or null
     *                   for the quick actions, whose pills Litho draws over the glass. The lens is made as much lighter.
     */
    static void setShape(View host, RectF shape, float radius, GradientDrawable background) {
        if (!ENABLED) return;
        drawn = false;
        cornerRadius = radius;
        if (background == null) {
            strength = 1 / (1 - APP_OPACITY);
        } else {
            ColorStateList color = background.getColor();
            final float opacity = color == null ? APP_OPACITY : Color.alpha(color.getDefaultColor()) / 255f;
            strength = Math.min(1, (1 - opacity) / (1 - APP_OPACITY));
        }
        shadeTop = shadeBottom = 1;
        buttonAlpha = host == null ? 1 : shownAlpha(host);
        float darkest = 0;
        boolean shown = false;
        if (shades != null && host != null) {
            for (Shade shade : shades) {
                if (!shade.update(host)) continue;
                shown = true;
                darkest = Math.max(darkest, shade.darkest);
                shadeTop *= 1 - shade.at(shape.centerX(), shape.top);
                shadeBottom *= 1 - shade.at(shape.centerX(), shape.bottom);
            }
        }
        shadeKnown = shades != null && (!shown || darkest > 0 || Settings.PLAYER_OVERLAY_OPACITY.get() == 0);
    }

    /**
     * V12.35: called where the app finds the dark layer over its video. While the buttons are shown the app darkens the
     * video to 40% at the top and the bottom, and not at all in the middle. The copy of the video has none of it.
     */
    static void onScrim(View scrim) {
        if (!ENABLED) return;
        try {
            if (!(scrim.getParent() instanceof View parent)) return;
            String[] names = {"scrim_overlay", "top_gradient_scrim_overlay", "bottom_gradient_scrim_overlay"};
            Shade[] found = new Shade[names.length];
            for (int i = 0; i < names.length; i++) {
                found[i] = new Shade(parent.findViewById(ResourceUtils.getIdentifier(ResourceType.ID, names[i])));
            }
            shades = found;
        } catch (RuntimeException ex) {
            Log.w("LiquidGlassNavigation", "v12.35 player shade not found", ex);
        }
    }

    /**
     * V12.36: if a dark layer was faded in or out since the glass was drawn. The glass over a paused video is not drawn
     * again for its picture, and it could keep the darkness of the first frame of the buttons.
     */
    static boolean isShadeChanged() {
        if (!ENABLED || shades == null) return false;
        for (Shade shade : shades) {
            if (Math.abs(shade.shownNow() - shade.shown) > 0.02f) return true;
        }
        return false;
    }

    /** What the dark layers usually leave, measured in a screenshot, for a version of the app they are not found in. */
    private static float usualShade(float y, RectF video) {
        final float distance = Math.min(1, Math.abs(y - video.centerY()) / (video.height() / 2));
        return 1 - 0.0063f * Settings.PLAYER_OVERLAY_OPACITY.get() * (float) Math.pow(distance, 1.25);
    }

    /** A dark layer over the video, and how dark it is from its top to its bottom. */
    private static final class Shade {
        private static final int ROWS = 32;

        private final WeakReference<View> viewRef;
        /** From the canvas of the button to the layer. */
        private final Matrix toLayer = new Matrix();
        private final float[] point = new float[2];
        private final float[] rows = new float[ROWS];
        private float darkest;
        /** How opaque the layer was shown when the glass was drawn, and that compared to the button. */
        private float shown, alpha;
        private int height;
        private Drawable background, image;
        private int state = -1;

        Shade(View view) {
            viewRef = new WeakReference<>(view);
        }

        float shownNow() {
            View view = viewRef.get();
            return view == null || !view.isShown() ? 0 : shownAlpha(view);
        }

        /** @return If the layer is shown. */
        boolean update(View host) {
            View view = viewRef.get();
            shown = shownNow();
            if (view == null || shown < 0.02f) return false;
            // The layers fade in with the buttons, and the lens is made for when both are fully shown.
            alpha = Math.min(1, shown / Math.max(0.02f, buttonAlpha));
            // V12.36: the layer at the bottom is the one at the top turned upside down. V12.35 only looked at where it is,
            // and read it the wrong way round: the middle of the video was too dark in the glass and the bottom too light.
            toLayer.reset();
            host.transformMatrixToGlobal(toLayer);
            view.transformMatrixToLocal(toLayer);
            height = view.getHeight();
            Drawable newBackground = view.getBackground();
            Drawable newImage = view instanceof ImageView imageView ? imageView.getDrawable() : null;
            final int newState = (view.getWidth() * 4099 + height) * 66049 + (newBackground == null ? 0 : newBackground.getAlpha()) * 257
                    + (newImage == null ? 0 : newImage.getAlpha());
            if (newBackground != background || newImage != image || newState != state) {
                background = newBackground;
                image = newImage;
                state = newState;
                read(view);
            }
            return true;
        }

        /** Draws the layer as the app does into a column of a few pixels. */
        private void read(View view) {
            Bitmap column = Bitmap.createBitmap(1, ROWS, Bitmap.Config.ARGB_8888);
            if (view.getWidth() > 0 && height > 0) {
                try {
                    Canvas canvas = new Canvas(column);
                    canvas.scale(1f / view.getWidth(), (float) ROWS / height);
                    view.draw(canvas);
                } catch (RuntimeException ex) {
                    // Such as an image that only the GPU can draw.
                    column.eraseColor(Color.TRANSPARENT);
                }
            }
            darkest = 0;
            for (int i = 0; i < ROWS; i++) {
                rows[i] = Color.alpha(column.getPixel(0, i)) / 255f;
                darkest = Math.max(darkest, rows[i]);
            }
            column.recycle();
        }

        /** How dark it is at a point on the canvas of the button. */
        float at(float x, float y) {
            point[0] = x;
            point[1] = y;
            toLayer.mapPoints(point);
            if (height <= 0 || point[1] < 0 || point[1] > height) return 0;
            final float row = Math.max(0, Math.min(ROWS - 1, point[1] / height * ROWS - 0.5f));
            final int above = Math.min(ROWS - 2, (int) row);
            return alpha * (rows[above] + (rows[above + 1] - rows[above]) * (row - above));
        }
    }

    /** How opaque a view is drawn, faded with the views it is in. */
    private static float shownAlpha(View view) {
        float alpha = 1;
        while (view != null && alpha > 0.01f) {
            alpha *= view.getAlpha() * view.getTransitionAlpha();
            view = view.getParent() instanceof View parent ? parent : null;
        }
        return alpha;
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
            if (shownAlpha(host) > 0.01f) return true;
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
     * Sets the rect to where the video is relative to the host. A zoomed video is scaled by a parent of its surface.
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
            }
            report(copy, video);
            // The same two bitmaps are copied to in turn, so a new copy is told by its generation.
            if (copy != lensCopy || copy.getGenerationId() != lensCopyGeneration) {
                lensCopy = copy;
                lensCopyGeneration = copy.getGenerationId();
                BitmapShader shader = new BitmapShader(copy, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                shader.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
                lens.setInputShader("video", shader);
                lens.setFloatUniform("size", copy.getWidth(), copy.getHeight());
            }
            // V12.34, measured from circles of 22 and 32dp radius: the bend is of a fixed size, 20dp wide and 41dp far
            // at the rim, up to 3/4 and 7/4 of the radius of smaller ones. It reaches the opposite side.
            // V12.36: it is blurred as little as the real glass, which leaves a third of the detail of small text.
            final float half = Math.min(shape.width(), shape.height()) / 2;
            final float scaleX = copy.getWidth() / video.width(), scaleY = copy.getHeight() / video.height();
            lens.setFloatUniform("box", shape.centerX(), shape.centerY(), shape.width() / 2, shape.height() / 2);
            lens.setFloatUniform("map", scaleX, scaleY, -video.left * scaleX, -video.top * scaleY);
            lens.setFloatUniform("glass", Math.min(cornerRadius, half), Math.max(1f, Math.min(20 * density, half * 0.75f)),
                    Math.min(41 * density, half * 1.75f), 0.8f * density);
            if (!shadeKnown) {
                shadeTop = usualShade(shape.top, video);
                shadeBottom = usualShade(shape.bottom, video);
            }
            lens.setFloatUniform("shade", shadeTop, shadeBottom, strength);
            // White video is at most as light as the app's own buttons are over it, and a bit darker behind small text.
            lens.setFloatUniform("tone", half < 14 * density ? 0.64f : 0.7f, density);
            lensPaint.setAlpha(alpha);
            canvas.drawPath(clip, lensPaint);
            drawn = true;
            return true;
        } catch (RuntimeException ex) {
            // The buttons keep the background of the app.
            failed = true;
            Log.w("LiquidGlassNavigation", "v12.33 player glass off", ex);
            return false;
        }
    }

    /** Logs how dark the video is taken to be, in percent from its top to its bottom, once for each size of the video. */
    private static void report(Bitmap copy, RectF video) {
        final int videoHeight = Math.round(video.height());
        if (reports >= 4 || videoHeight == reportedHeight || buttonAlpha < 0.98f) return;
        reports++;
        reportedHeight = videoHeight;
        StringBuilder dark = new StringBuilder();
        for (int i = 0; i <= 4; i++) {
            final float y = video.top + video.height() * (0.01f + 0.245f * i);
            float left = shadeKnown ? 1 : usualShade(y, video);
            if (shadeKnown && shades != null) {
                for (Shade shade : shades) if (shade.shown >= 0.02f) left *= 1 - shade.at(video.centerX(), y);
            }
            dark.append(' ').append(Math.round(100 * (1 - left)));
        }
        Log.i("LiquidGlassNavigation", "v12.36 player glass active; copy=" + copy.getWidth() + "x" + copy.getHeight()
                + " video=" + Math.round(video.width()) + "x" + videoHeight + " shade=" + (shadeKnown ? "app" : "usual")
                + dark);
    }

    /**
     * V12.35: the black shape of the app made the glass a gray disc. The lens is as dark as the settings ask for, so the
     * shape is left out over it. The ripple of a touched button is kept: it is added as light, to which black adds nothing.
     *
     * @return If this drew the background, otherwise the app's is drawn as it is.
     */
    static boolean drawBackground(Canvas canvas, Drawable background) {
        if (!ENABLED || !drawn || background == null) return false;
        if (isTouched(background)) lastTouched = SystemClock.uptimeMillis();
        // A ripple still fades out after the touch.
        if (!isOnlyShape(background) && SystemClock.uptimeMillis() - lastTouched < 800L) {
            addPaint.setBlendMode(BlendMode.PLUS);
            Rect bounds = background.getBounds();
            final int save = canvas.saveLayer(bounds.left, bounds.top, bounds.right, bounds.bottom, addPaint);
            background.draw(canvas);
            canvas.restoreToCount(save);
        }
        return true;
    }

    private static boolean isTouched(Drawable background) {
        for (int state : background.getState()) {
            if (state == android.R.attr.state_pressed || state == android.R.attr.state_focused
                    || state == android.R.attr.state_hovered) return true;
        }
        return false;
    }

    private static boolean isOnlyShape(Drawable drawable) {
        return drawable instanceof GradientDrawable
                || drawable instanceof DrawableWrapper wrapper && isOnlyShape(wrapper.getDrawable());
    }

    /**
     * Draws the tint and the rim of the glass.
     *
     * @return If they were drawn, otherwise the official ones are.
     */
    static boolean drawFinish(Canvas canvas, Path clip, RectF shape, int alpha, float density, int tint) {
        if (!ENABLED) return false;
        drawTint(canvas, clip, alpha, tint);
        drawRim(canvas, shape, cornerRadius, alpha, density);
        return true;
    }

    /** As {@link #drawFinish} for a pill of the quick actions, whose rim is drawn by {@link PillRims}. */
    static boolean drawPillFinish(Canvas canvas, View container, Path clip, RectF shape, int alpha, float density, int tint) {
        if (!ENABLED) return false;
        drawTint(canvas, clip, alpha, tint);
        if (!(container.getForeground() instanceof PillRims rims) || !rims.add(shape, alpha)) {
            drawRim(canvas, shape, cornerRadius, alpha, density);
        }
        return true;
    }

    private static void drawTint(Canvas canvas, Path clip, int alpha, int tint) {
        final int tintAlpha = (tint >>> 24) * alpha / 255;
        if (tintAlpha <= 0) return;
        tintPaint.setColor(tint);
        tintPaint.setAlpha(tintAlpha);
        canvas.drawPath(clip, tintPaint);
    }

    /**
     * V12.35: a thin dark line at the very edge, and inside it a hairline of light, which is added as on the real glass.
     * V12.34: lit from above and below alike and dark at the sides, as measured. The height within a circle or a pill is
     * the sine of the angle of its rim, so this is a vertical gradient.
     */
    private static void drawRim(Canvas canvas, RectF shape, float radius, int alpha, float density) {
        if (rim == null) {
            rim = new LinearGradient(0, 0, 0, 1, new int[]{0x58FFFFFF, 0x12FFFFFF, 0x58FFFFFF}, null,
                    Shader.TileMode.CLAMP);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setShader(rim);
            rimPaint.setBlendMode(BlendMode.PLUS);
            edgePaint.setStyle(Paint.Style.STROKE);
        }
        final float edge = 0.5f * density, light = 0.7f * density;
        float inset = edge / 2;
        edgePaint.setAlpha(alpha * 0x54 / 255);
        edgePaint.setStrokeWidth(edge);
        canvas.drawRoundRect(shape.left + inset, shape.top + inset, shape.right - inset, shape.bottom - inset,
                Math.max(0, radius - inset), Math.max(0, radius - inset), edgePaint);
        inset = edge + light / 2;
        rimMatrix.setScale(1, shape.height());
        rimMatrix.postTranslate(0, shape.top);
        rim.setLocalMatrix(rimMatrix);
        rimPaint.setAlpha(alpha);
        rimPaint.setStrokeWidth(light);
        canvas.drawRoundRect(shape.left + inset, shape.top + inset, shape.right - inset, shape.bottom - inset,
                Math.max(0, radius - inset), Math.max(0, radius - inset), rimPaint);
    }

    /** Called where the container of the quick actions gets its glass. */
    static void onQuickActions(View container) {
        if (ENABLED && container.getForeground() == null) container.setForeground(new PillRims());
    }

    /** Called before the glass of the quick actions is drawn, also if there is none now. */
    static void clearPills(View container) {
        if (ENABLED && container.getForeground() instanceof PillRims rims) rims.count = 0;
    }

    /**
     * V12.35: the rims of the pills of the quick actions. Litho draws its black pills over the glass, which made the rims
     * gray, so they are the foreground of the container. It is drawn right after the glass and the pills.
     */
    private static final class PillRims extends Drawable {
        private final RectF[] shapes = {new RectF(), new RectF(), new RectF(), new RectF(), new RectF(), new RectF()};
        private final int[] alphas = new int[shapes.length];
        private int count;

        boolean add(RectF shape, int alpha) {
            if (count == shapes.length) return false;
            shapes[count].set(shape);
            alphas[count++] = alpha;
            return true;
        }

        @Override
        public void draw(Canvas canvas) {
            if (count == 0 || !(getCallback() instanceof View container)) return;
            final float density = container.getResources().getDisplayMetrics().density;
            canvas.save();
            // The glass is drawn by the background, which does not scroll.
            canvas.translate(container.getScrollX(), container.getScrollY());
            for (int i = 0; i < count; i++) {
                drawRim(canvas, shapes[i], Math.min(shapes[i].width(), shapes[i].height()) / 2, alphas[i], density);
            }
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
