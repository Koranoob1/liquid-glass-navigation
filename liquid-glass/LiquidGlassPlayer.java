/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE.
 *
 * The lens samples from further inside along the normal of a rounded box, as the Liquid Glass preview of iDroid does
 * (site/phone.js lens(), iDroid contributors, GPL-3.0-or-later, https://github.com/tiann/iDroid). Since V12.34 its
 * curve is the circle profile of AndroidLiquidGlass (Kyant, Apache-2.0), with the sizes measured from a photo of the
 * real glass of iOS that the user took. Since V12.35 the brightness and the rim are as in that photo on the screen, with
 * what the app draws over the video and over the glass taken into account. V12.36 is as clear as that glass. V12.37
 * changes together with the video ({@link LiquidGlassVideo}) and moves. V12.39 is measured from the real glass over the
 * same picture in one recording: the bend is as large compared to the button, and the video around it is darker.
 * 2026-12-25.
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
import android.animation.ValueAnimator;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.Choreographer;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * V12.33: Liquid Glass for the buttons of the video player. The official glass of the player buttons finds the
 * buttons and the video ({@link GlassPlayerControlsPatch}); this draws the picture of the video through a lens
 * instead of a blur, and the rim over it. Main thread only.
 */
public final class LiquidGlassPlayer {
    public static final boolean ENABLED = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && isPatchIncluded() && Settings.LIQUID_GLASS_PLAYER_VIDEO.get();

    private static final String LENS = """
        uniform shader video;
        uniform float4 box;
        uniform float4 map;
        uniform float2 size;
        uniform float4 glass;
        uniform float3 shade;
        uniform float3 tone;
        uniform float4 touch;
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
            // V12.39: the bend begins at the line of light, which is inside the dark one.
            float t = clamp(1.0 - (depth - 0.8 * tone.y) / glass.y, 0.0, 0.98);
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
            // V12.37: as the glass appears it is the plain video at first, so the video is not seen twice.
            float light = (0.075 + 0.05 * n.y * n.y * exp(-depth / (1.6 * tone.y))) * tone.z;
            float gain = 1.0 + 0.03 * tone.z;
            float3 lit = float3(c) * gain + light;
            // White video is held back, as the icons on the glass are white.
            float bright = max(luma * gain + light, 0.001);
            float top = mix(1.2, tone.x, tone.z);
            float knee = top - 0.14;
            float held = bright < knee ? bright : top - 0.14 * exp((knee - bright) / 0.14);
            // V12.39: a touch lights up the whole glass, most of all under the finger.
            float2 far = (p - touch.xy) / touch.z;
            float touched = touch.w * exp(-dot(far, far));
            lit = clamp((lit * (held / bright) + touched) * shade.z, 0.0, 1.0);
            // Beside the video only the light is drawn, over what the app shows there.
            float over = clamp(edge(p * map.xy + map.zw) + 1.0, 0.0, 1.0);
            return half4(half3(lit), 1.0) * half(over) + half4(half((light + touched) * shade.z)) * half(1.0 - over);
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
    private static LinearGradient rim, rimEdge;
    private static Bitmap lensCopy;
    private static int lensCopyGeneration;
    private static boolean failed, powerSave, warm;
    private static long nextPowerCheck, lastMarked;
    private static final Matrix videoMatrix = new Matrix();
    private static final RectF newVideoRect = new RectF();
    /** The dark layers of the app over the video, or null if the app was not seen to make them. */
    private static Shade[] shades;
    /** The view they are in. */
    private static WeakReference<View> shadesParent = new WeakReference<>(null);
    /** Of the shape that is drawn next: its corner radius, and how much of the glass the app's own black leaves. */
    private static float cornerRadius, strength;
    /** How much of the video the dark layers leave at the top and at the bottom of the shape. */
    private static float shadeTop, shadeBottom;
    private static boolean shadeKnown;
    private static final Dusk dusk = new Dusk();
    /** How opaque the button is shown, which is less while it fades in, and what holds both it and the dark layers. */
    private static float buttonAlpha, sharedAlpha;
    private static int reports, reportedHeight, pressReports;
    private static float reportedLayers = -1;
    private static long layersSince;
    /** If the lens was drawn in the shape. */
    private static boolean drawn;
    /** How the glass of each view moves, and of the shape that is drawn next. */
    private static final Map<View, Motion> motions = new WeakHashMap<>();
    private static final Motion STILL = new Motion();
    private static Motion motion = STILL;
    private static final Choreographer.FrameCallback move = LiquidGlassPlayer::move;
    private static boolean moving;
    private static long lastMove;
    /** The shape while the glass appears. */
    private static final RectF grown = new RectF();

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
        sharedAlpha = sharedAlpha(host);
        motion = host == null ? STILL : motions.computeIfAbsent(host, view -> new Motion());
        // The quick actions are all drawn by one view, which is not pressed itself.
        if (host != null) motion.onDraw(host, shape, background != null);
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
            shadesParent = new WeakReference<>(parent);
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

    /** Called when the glass is about to be shown over a video. */
    static void onShown(View video) {
        if (!ENABLED || shades == null || !(video instanceof SurfaceView) || !video.isAttachedToWindow()) return;
        try {
            dusk.show(video);
        } catch (RuntimeException ex) {
            Log.w("LiquidGlassNavigation", "v12.41 player dusk off", ex);
        }
    }

    /**
     * V12.39: iOS makes the whole video 30% darker behind its buttons, which is why its glass looks lit. YouTube leaves the
     * middle as it is, so the glass there was either darker than the video around it or too light for its white icon. This
     * adds what is missing, most in the middle and nothing at the top and the bottom, where the app's own layers are darker.
     * It is drawn right over the surface of the video, below all that the app draws there, and fades with those layers.
     */
    private static final class Dusk extends Drawable implements ViewTreeObserver.OnPreDrawListener {
        private static final float DARK = 0.3f;

        private final Paint paint = new Paint(Paint.DITHER_FLAG);
        private final Matrix matrix = new Matrix();
        private WeakReference<View> videoRef = new WeakReference<>(null);
        private ViewTreeObserver observer;
        /** How much of it is shown: 0 to 1. */
        private float amount;

        void show(View video) {
            if (video == videoRef.get() && observer != null && observer.isAlive()) return;
            hide();
            videoRef = new WeakReference<>(video);
            video.getOverlay().add(this);
            observer = video.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        private void hide() {
            View video = videoRef.get();
            if (video != null) video.getOverlay().remove(this);
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            videoRef = new WeakReference<>(null);
            observer = null;
            amount = 0;
        }

        @Override
        public boolean onPreDraw() {
            try {
                View video = videoRef.get();
                final float next = video == null ? 0 : wanted();
                if (next == 0 && !LiquidGlassVideo.isWanted()) {
                    hide();
                } else if (video != null) {
                    // The app may resize the video, or fade its layers, in any frame.
                    setBounds(0, 0, video.getWidth(), video.getHeight());
                    if (Math.abs(next - amount) > 0.004f || next == 0 && amount != 0) {
                        amount = next;
                        invalidateSelf();
                        LiquidGlassVideo.redraw();
                    }
                }
            } catch (RuntimeException ex) {
                hide();
                Log.w("LiquidGlassNavigation", "v12.41 player dusk off", ex);
            }
            return true;
        }

        /**
         * As much as the app shows of its own layers, also if the settings make them lighter. Both are needed, as each is
         * over one half of the video: where no view is over the surface of a video, the system leaves out what the window
         * draws there, and it does not know of this.
         */
        private static float wanted() {
            float both = 1;
            for (int i = 1; i < shades.length; i++) {
                both = Math.min(both, shades[i].shownNow() * Math.min(1, shades[i].darkest / 0.6f));
            }
            // An older layout of the app has one layer over the whole video.
            return both * (1 - Math.min(1, shades[0].shownNow() * shades[0].darkest / DARK));
        }

        /** How much darker it makes the video at a height. */
        float at(float y, RectF video) {
            final float distance = Math.min(1, Math.abs(y - video.centerY()) / (video.height() / 2));
            return DARK * amount * (1 - distance * distance);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (amount == 0 || bounds.isEmpty()) return;
            if (paint.getShader() == null) {
                final int[] colors = new int[17];
                for (int i = 0; i < colors.length; i++) {
                    final float distance = i / 8f - 1;
                    colors[i] = Math.round(255 * DARK * (1 - distance * distance)) << 24;
                }
                paint.setShader(new LinearGradient(0, 0, 0, 1, colors, null, Shader.TileMode.CLAMP));
            }
            matrix.setScale(1, bounds.height());
            paint.getShader().setLocalMatrix(matrix);
            paint.setAlpha(Math.round(255 * amount));
            canvas.drawRect(bounds, paint);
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
        /** How opaque the layer was shown when the glass was drawn, and that without what also fades the button. */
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
            // The lens replaces what is below it, the layers as they are now. V12.39: compared to the button, which the app
            // fades on its own, the glass was darker than the video around it for a moment as it went away.
            alpha = Math.min(1, shown / Math.max(0.02f, sharedAlpha));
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
            view = above(view);
        }
        return alpha;
    }

    /** How opaque the innermost view is shown that holds both the button and the dark layers of the app. */
    private static float sharedAlpha(View host) {
        View button = host, layers = shadesParent.get();
        final int more = depth(button) - depth(layers);
        for (int i = 0; i < more; i++) button = above(button);
        for (int i = 0; i < -more; i++) layers = above(layers);
        while (button != layers) {
            button = above(button);
            layers = above(layers);
        }
        return button == null ? 1 : shownAlpha(button);
    }

    private static int depth(View view) {
        int depth = 0;
        for (; view != null; view = above(view)) depth++;
        return depth;
    }

    private static View above(View view) {
        return view.getParent() instanceof View parent ? parent : null;
    }

    /** If the video is not copied now, as the battery saver is on or the device is hot. */
    static boolean isPaused(View view) {
        if (!ENABLED) return false;
        final long now = SystemClock.uptimeMillis();
        if (now >= nextPowerCheck) {
            nextPowerCheck = now + 1000L;
            PowerManager power = view.getContext().getSystemService(PowerManager.class);
            final int heat = power == null ? 0 : power.getCurrentThermalStatus();
            powerSave = power != null && power.isPowerSaveMode() || heat >= PowerManager.THERMAL_STATUS_SEVERE;
            warm = heat >= PowerManager.THERMAL_STATUS_MODERATE;
        }
        return powerSave || failed;
    }

    static boolean isWarm() {
        return warm;
    }

    /** If one of the glasses is still shown, also over a paused video, which may be zoomed. */
    static boolean isShown(Iterable<? extends Drawable> drawn) {
        if (!ENABLED || failed) return false;
        for (Drawable glass : drawn) {
            if (!(glass.getCallback() instanceof View host) || !host.isShown()
                    || host.getWindowVisibility() != View.VISIBLE) continue;
            if (shownAlpha(host) > 0.01f) return true;
        }
        return false;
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
            // A few bitmaps are copied to in turn, so a new copy is told by its generation.
            if (copy != lensCopy || copy.getGenerationId() != lensCopyGeneration) {
                lensCopy = copy;
                lensCopyGeneration = copy.getGenerationId();
                BitmapShader shader = new BitmapShader(copy, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                shader.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
                lens.setInputShader("video", shader);
                lens.setFloatUniform("size", copy.getWidth(), copy.getHeight());
            }
            // V12.39, measured from the real glass over the same picture: the bend is 0.44 of the radius of the button in the
            // middle wide and 0.84 of it far, and 0.63 and 1.2 of it at the smaller ones beside it. So 12dp and 23dp for the
            // buttons of this app, which are smaller. The 20dp and 41dp of iOS bent all of a button until nothing was left to
            // see in it. Even smaller ones bend up to 3/4 and 7/4 of their radius. Of small text a third of the detail is left.
            final float half = Math.min(shape.width(), shape.height()) / 2;
            final float there = motion.there(), inset = motion.inset(half);
            grown.set(shape);
            grown.inset(inset, inset);
            final float radius = Math.max(0, Math.min(cornerRadius, half) - inset);
            final float scaleX = copy.getWidth() / video.width(), scaleY = copy.getHeight() / video.height();
            lens.setFloatUniform("box", shape.centerX(), shape.centerY(), grown.width() / 2, grown.height() / 2);
            lens.setFloatUniform("map", scaleX, scaleY, -video.left * scaleX, -video.top * scaleY);
            lens.setFloatUniform("glass", radius, Math.max(1f, Math.min(12.2f * density, half * 0.75f)),
                    Math.min(23.4f * density, half * 1.75f) * motion.bend * (1 + 0.25f * motion.press),
                    Math.max(0.01f, density * there));
            if (!shadeKnown) {
                shadeTop = usualShade(shape.top, video);
                shadeBottom = usualShade(shape.bottom, video);
            }
            final float top = shadeTop * (1 - dusk.at(shape.top, video)), bottom = shadeBottom * (1 - dusk.at(shape.bottom, video));
            lens.setFloatUniform("shade", top, bottom, strength);
            // V12.39: the glass is lighter than the video around it, up to a white the icons can still be seen on. Where the
            // video is not made darker, it is as light as the app's own buttons are over white, a bit less behind small text.
            // V12.40: whoever makes it darker. In portrait the app has a single layer over the whole video and no dusk is added.
            final float dark = Math.min(1, (1 - (top + bottom) / 2) / Dusk.DARK);
            lens.setFloatUniform("tone", (half < 14 * density ? 0.64f : 0.7f) + 0.16f * dark, density, there);
            lens.setFloatUniform("touch", motion.touchX, motion.touchY, half * (1 + 3 * motion.spread), motion.light());
            lensPaint.setAlpha(alpha);
            if (inset > 0) canvas.drawRoundRect(grown, radius, radius, lensPaint);
            else canvas.drawPath(clip, lensPaint);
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
        if (reports >= 4 || videoHeight == reportedHeight || buttonAlpha < 0.98f || motion.press != 0) return;
        // The layers fade in for longer than the buttons.
        float layers = dusk.amount;
        if (shadeKnown && shades != null) for (Shade shade : shades) layers += shade.shown;
        final long now = SystemClock.uptimeMillis();
        if (layers != reportedLayers) {
            reportedLayers = layers;
            layersSince = now;
        }
        if (now - layersSince < 300) return;
        reports++;
        reportedHeight = videoHeight;
        StringBuilder dark = new StringBuilder();
        for (int i = 0; i <= 4; i++) {
            final float y = video.top + video.height() * (0.01f + 0.245f * i);
            float left = shadeKnown ? 1 : usualShade(y, video);
            if (shadeKnown && shades != null) {
                for (Shade shade : shades) if (shade.shown >= 0.02f) left *= 1 - shade.at(video.centerX(), y);
            }
            left *= 1 - dusk.at(y, video);
            dark.append(' ').append(Math.round(100 * (1 - left)));
        }
        Log.i("LiquidGlassNavigation", "v12.41 player glass active; copy=" + copy.getWidth() + "x" + copy.getHeight()
                + " video=" + Math.round(video.width()) + "x" + videoHeight + " shade=" + (shadeKnown ? "app" : "usual")
                + dark);
    }

    /**
     * V12.35: the black shape of the app made the glass a gray disc. The lens is as dark as the settings ask for, so the
     * shape is left out over it. What shows that a button is focused is kept: it is added as light, to which black adds
     * nothing. V12.37: a touched button lights up from the finger instead of the ripple.
     *
     * @return If this drew the background, otherwise the app's is drawn as it is.
     */
    static boolean drawBackground(Canvas canvas, Drawable background) {
        if (!ENABLED || background == null) return false;
        // The first picture comes in a moment, and the black shape would flash before it.
        if (!drawn) return LiquidGlassVideo.isStarting();
        if (isMarked(background)) lastMarked = SystemClock.uptimeMillis();
        if (!isOnlyShape(background) && SystemClock.uptimeMillis() - lastMarked < 800L) {
            addPaint.setBlendMode(BlendMode.PLUS);
            Rect bounds = background.getBounds();
            final int save = canvas.saveLayer(bounds.left, bounds.top, bounds.right, bounds.bottom, addPaint);
            background.draw(canvas);
            canvas.restoreToCount(save);
        }
        return true;
    }

    private static boolean isMarked(Drawable background) {
        for (int state : background.getState()) {
            if (state == android.R.attr.state_focused || state == android.R.attr.state_hovered) return true;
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
        drawFinish(canvas, clip, shape, alpha, density, tint, null);
        return true;
    }

    private static void drawFinish(Canvas canvas, Path clip, RectF shape, int alpha, float density, int tint, PillRims rims) {
        final float inset = motion.inset(Math.min(shape.width(), shape.height()) / 2);
        final int there = Math.round(alpha * motion.there());
        if (inset == 0) drawTint(canvas, clip, there, tint);
        grown.set(shape);
        grown.inset(inset, inset);
        if (rims == null || !rims.add(grown, there)) {
            drawRim(canvas, grown, Math.max(0, cornerRadius - inset), there, density);
            // The rim lights up as well.
            if (motion.glow > 0.02f) drawLight(canvas, grown, cornerRadius - inset, Math.round(there * motion.glow), density);
        }
    }

    /** As {@link #drawFinish} for a pill of the quick actions, whose rim is drawn by {@link PillRims}. */
    static boolean drawPillFinish(Canvas canvas, View container, Path clip, RectF shape, int alpha, float density, int tint) {
        if (!ENABLED) return false;
        drawFinish(canvas, clip, shape, alpha, density, tint, container.getForeground() instanceof PillRims rims ? rims : null);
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
     * the sine of the angle of its rim, so this is a vertical gradient. V12.39: the light is almost white at the top and
     * the bottom and gone at the sides, where the dark line is stronger. An even ring looks drawn.
     */
    private static void drawRim(Canvas canvas, RectF shape, float radius, int alpha, float density) {
        if (rim == null) {
            final int[] lights = new int[17], darks = new int[17];
            for (int i = 0; i < lights.length; i++) {
                final float height = (float) Math.pow(Math.abs(i / 8f - 1), 1.7);
                lights[i] = Math.round(255 * (0.03f + 0.6f * height)) << 24 | 0xFFFFFF;
                darks[i] = Math.round(255 * (0.5f - 0.2f * height)) << 24;
            }
            rim = new LinearGradient(0, 0, 0, 1, lights, null, Shader.TileMode.CLAMP);
            rimEdge = new LinearGradient(0, 0, 0, 1, darks, null, Shader.TileMode.CLAMP);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setShader(rim);
            rimPaint.setBlendMode(BlendMode.PLUS);
            edgePaint.setStyle(Paint.Style.STROKE);
            edgePaint.setShader(rimEdge);
        }
        rimMatrix.setScale(1, shape.height());
        rimMatrix.postTranslate(0, shape.top);
        rim.setLocalMatrix(rimMatrix);
        rimEdge.setLocalMatrix(rimMatrix);
        final float edge = 0.5f * density, inset = edge / 2;
        edgePaint.setAlpha(alpha);
        edgePaint.setStrokeWidth(edge);
        canvas.drawRoundRect(shape.left + inset, shape.top + inset, shape.right - inset, shape.bottom - inset,
                Math.max(0, radius - inset), Math.max(0, radius - inset), edgePaint);
        drawLight(canvas, shape, radius, alpha, density);
    }

    /** The hairline of light of {@link #drawRim}. */
    private static void drawLight(Canvas canvas, RectF shape, float radius, int alpha, float density) {
        final float light = 0.6f * density, inset = 0.5f * density + light / 2;
        rimPaint.setAlpha(alpha);
        rimPaint.setStrokeWidth(light);
        canvas.drawRoundRect(shape.left + inset, shape.top + inset, shape.right - inset, shape.bottom - inset,
                Math.max(0, radius - inset), Math.max(0, radius - inset), rimPaint);
    }

    /** Called where a finger touches a view with glass, and where it moves on it. */
    static void onTouch(Drawable.Callback callback, float x, float y) {
        if (!ENABLED || !(callback instanceof View host)) return;
        Motion touched = motions.get(host);
        if (touched == null) return;
        touched.touchX = x;
        touched.touchY = y;
        touched.start();
    }

    private static void move(long now) {
        final float seconds = lastMove == 0 ? 0.008f : Math.max(0, Math.min(0.05f, (now - lastMove) / 1e9f));
        lastMove = now;
        moving = false;
        for (Map.Entry<View, Motion> entry : motions.entrySet()) {
            if (entry.getValue().step(entry.getKey(), seconds)) moving = true;
        }
        if (moving) Choreographer.getInstance().postFrameCallback(move);
    }

    /**
     * V12.37: how the glass of a view moves. Apple describes its glass so: it does not fade in, but bends the light more
     * and more as it appears, and where it is touched it flexes like gel and lights up from the finger on.
     */
    private static final class Motion {
        private static final float STEP = 0.004f;

        /** How far the lens bends the video and how far the glass is pressed: 0 to 1, and a bit beyond as it swings. */
        float bend = 1, press;
        private float bendSpeed, pressSpeed;
        /** The light of a touch, how far it has spread from the finger, and how much stronger it is at first. */
        float glow, spread, flash;
        float touchX, touchY;
        /** How opaque the view was shown last, and for how many seconds it did not change. */
        private float alpha, steady;
        /** How far the lens is about to bend the video. */
        private float bent;
        /** The scale that was set to the view here. */
        private float scale = 1;
        /** Half the longer side of the glass, or 0 if it is not one button. */
        private float extent;
        /** How much a button swells while it is touched. */
        private float swell;
        private long drawnAt;
        private boolean running;

        /** How much of the glass is there yet. */
        float there() {
            return Math.min(1, bend);
        }

        /** V12.39, measured from the real glass: brightest a tenth of a second after the touch, then a bit less. */
        float light() {
            return glow * (0.17f + 0.16f * flash);
        }

        /** How much smaller the glass is yet. The pills of the quick actions are as large as what Litho draws over them. */
        float inset(float half) {
            return extent > 0 ? 0.22f * half * (1 - there()) : 0;
        }

        void onDraw(View host, RectF shape, boolean single) {
            final long now = SystemClock.uptimeMillis();
            if (drawnAt == 0) {
                touchX = shape.centerX();
                touchY = shape.centerY();
            }
            // The buttons begin to fade in.
            if (drawnAt == 0 || buttonAlpha < 0.5f && buttonAlpha != alpha && now - drawnAt > 200) bend = bendSpeed = 0;
            drawnAt = now;
            extent = single ? Math.max(shape.width(), shape.height()) / 2 : 0;
            if (buttonAlpha != alpha || bend != bent || host.isPressed()) start();
        }

        void start() {
            running = true;
            if (moving) return;
            moving = true;
            lastMove = 0;
            Choreographer.getInstance().postFrameCallback(move);
        }

        /** @return If it still moves. */
        boolean step(View host, float seconds) {
            if (!running) return false;
            final float now = host.isAttachedToWindow() && host.isShown() ? shownAlpha(host) : 0;
            final boolean hides = now < alpha - 0.002f || now < 0.01f, touched = now > 0.5f && host.isPressed();
            // V12.41: it is glass from the first moment the button is seen. It used to begin to bend the video once the button
            // was half seen, so that the video is not seen twice, but then the icon was there a quarter of a second before the
            // glass. It bends so fast now that this is not seen. As the button goes, the glass flattens before it is gone.
            final boolean shows = now > alpha + 0.002f;
            steady = now == alpha ? steady + seconds : 0;
            alpha = now;
            // A button that is not enabled stays faded.
            bent = now < 0.01f ? 0 : shows || steady > 0.1f ? 1 : hides ? Math.max(0, Math.min(1, (now - 0.45f) * 2)) : bent;
            final float pressed = touched ? 1 : 0;
            final float before = bend + press + glow + spread + flash;
            if (!ValueAnimator.areAnimatorsEnabled()) {
                bend = bent;
                press = bendSpeed = pressSpeed = 0;
            }
            for (float left = seconds; left > 0 && ValueAnimator.areAnimatorsEnabled(); left -= STEP) {
                final float time = Math.min(left, STEP);
                bendSpeed += pull(bent - bend, bendSpeed, 34, hides ? 1 : 0.6f) * time;
                bend += bendSpeed * time;
                pressSpeed += pull(pressed - press, pressSpeed, touched ? 30 : 21, touched ? 0.85f : 0.3f) * time;
                press += pressSpeed * time;
            }
            bend = Math.max(0, bend);
            flash = touched && glow < 0.02f ? 1 : flash * (float) Math.exp(-seconds * 8);
            glow += (pressed - glow) * (1 - (float) Math.exp(-seconds * (touched ? 30 : 6)));
            spread = touched ? spread + (1 - spread) * (1 - (float) Math.exp(-seconds * 14)) : glow < 0.02f ? 0 : spread;
            final boolean moves = Math.abs(bent - bend) > 0.003f || Math.abs(bendSpeed) > 0.03f || Math.abs(pressed - press) > 0.003f
                    || Math.abs(pressSpeed) > 0.03f || Math.abs(pressed - glow) > 0.01f || touched && flash > 0.02f;
            if (!moves) {
                bend = bent;
                press = glow = pressed;
                bendSpeed = pressSpeed = 0;
            }
            // The end of a touch is not told in all cases.
            running = moves || touched || bent < 1 && steady <= 0.1f;
            // The icon swells with the glass. The scale is left alone if the app sets its own.
            if (host.getScaleX() == 1 && host.getScaleY() == 1) scale = 1;
            if (extent > 0 && host.getScaleX() == scale && host.getScaleY() == scale) {
                if (scale == 1 && touched) {
                    final float room = room(host);
                    swell = Math.min(0.1f, Math.min(room, 3.5f * host.getResources().getDisplayMetrics().density) / extent);
                    if (pressReports++ < 2) {
                        Log.i("LiquidGlassNavigation", "v12.41 player button pressed; room=" + Math.round(room) + " swell="
                                + Math.round(swell * 100) + "%");
                    }
                }
                scale = running ? 1 + press * swell : 1;
                host.setScaleX(scale);
                host.setScaleY(scale);
            }
            Drawable background = host.getBackground();
            if (background != null && bend + press + glow + spread + flash != before) background.invalidateSelf();
            return running;
        }

        /** How far a view can be drawn beyond its bounds until a layout above cuts it off. */
        private static float room(View view) {
            float room = Float.MAX_VALUE;
            int left = 0, top = 0, right = view.getWidth(), bottom = view.getHeight();
            for (int i = 0; i < 5 && view.getParent() instanceof ViewGroup parent; i++) {
                final int x = view.getLeft() - parent.getScrollX(), y = view.getTop() - parent.getScrollY();
                left += x;
                right += x;
                top += y;
                bottom += y;
                if (!(parent.getParent() instanceof ViewGroup above) || above.getClipChildren()) {
                    room = Math.min(room, Math.min(Math.min(left, top),
                            Math.min(parent.getWidth() - right, parent.getHeight() - bottom)));
                }
                view = parent;
            }
            return Math.max(0, room);
        }

        /** A damped spring, of a frequency in radians a second. */
        private static float pull(float distance, float speed, float frequency, float damping) {
            return frequency * (frequency * distance - 2 * damping * speed);
        }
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
