/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE. 2026-12-27.
 *
 * How the app behind a menu is recorded is from AppBackdropDrawable:
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches
 */
package app.morphe.extension.shared.patches.glassmenus;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import androidx.annotation.RequiresApi;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.glass.GlassBackdrop;

/**
 * V12.54: draws the glass of the menus. The official Glass menus patch finds the menus, their panel and what is
 * behind them, and calls this as its backdrop renderer. The lens itself is in {@link LiquidGlassMenuStyle.Optics}.
 */
@RequiresApi(33)
final class LiquidGlassMenuBackdrop implements GlassMenusPatch.BackdropRenderer {
    /** The app behind an open menu is recorded this often at most. */
    private static final long RECORD_INTERVAL_MS = 50L;
    private static final long POWER_CHECK_INTERVAL_MS = 500L;
    /** The lens needs a clear picture, so it uses only this part of the blur of the settings. */
    private static final float LENS_BLUR = 0.40f, DARK_LENS_BLUR = 0.22f;

    private static final Map<View, Backdrop> backdrops = new WeakHashMap<>();
    private static boolean reported;

    private boolean active;
    private long nextPowerCheck = Long.MIN_VALUE;

    @Override
    public boolean isActive() {
        if (!LiquidGlassMenuStyle.isOn()) return false;
        final long now = SystemClock.uptimeMillis();
        if (now >= nextPowerCheck) {
            nextPowerCheck = now + POWER_CHECK_INTERVAL_MS;
            active = LiquidGlassMenuStyle.isPowerAllowed();
        }
        return active;
    }

    @Override
    public boolean useSystemBlur(View menu) {
        return false;
    }

    @Override
    public boolean onAppDraw(View menu) {
        return true;
    }

    /** The method of the interface since v2.9.0-dev.4. No annotation on both, as each version has only one of them. */
    public boolean drawBackdrop(Canvas canvas, Rect bounds, View menu, View app, Matrix appToMenu,
                                boolean systemBlurred, boolean overlayMenu, float dimAmount,
                                float cornerRadius, boolean roundTop, boolean roundBottom) {
        return drawBackdrop(canvas, bounds, menu, app, appToMenu, systemBlurred, dimAmount,
                cornerRadius, roundTop, roundBottom);
    }

    /** The method of the interface until v2.9.0-dev.3. */
    public boolean drawBackdrop(Canvas canvas, Rect bounds, View menu, View app, Matrix appToMenu,
                                boolean systemBlurred, float dimAmount,
                                float cornerRadius, boolean roundTop, boolean roundBottom) {
        if (systemBlurred) return false;
        Backdrop backdrop = backdrops.get(menu);
        if (backdrop == null) {
            backdrop = new Backdrop(menu.getResources().getDisplayMetrics().density);
            backdrops.put(menu, backdrop);
            menu.addOnAttachStateChangeListener(backdrop);
        }
        // V12.64: the dark glass has light of its own, which the dim of the page behind the menu must not take away.
        final boolean dark = Utils.isDarkModeEnabled();
        backdrop.record(bounds, app, appToMenu, dark ? dimAmount : 0f, roundTop ? cornerRadius : 0f, roundBottom ? cornerRadius : 0f);

        final int saveCount = canvas.save();
        canvas.clipRect(bounds);
        canvas.drawRenderNode(backdrop.node);
        if (!dark) canvas.drawColor(Color.argb(dimAmount, 0f, 0f, 0f));
        canvas.restoreToCount(saveCount);
        // The tint is drawn over it, see LiquidGlassMenuTint.
        return true;
    }

    /** The app behind one menu, seen through the lens. */
    private static final class Backdrop implements View.OnAttachStateChangeListener {
        final RenderNode node = new RenderNode("LiquidGlassMenu");
        /** V12.64: the page alone. The dim over it changes in each frame while the menu opens, the page is not drawn again. */
        private final RenderNode page = new RenderNode("LiquidGlassMenuPage");
        private final float density;
        private final float blur = Dim.dp(SeekBarPreference.clampToRange(SharedYouTubeSettings.GLASS_MENUS_BLUR));
        private final Rect recordedBounds = new Rect();
        private final Matrix recordedAppToMenu = new Matrix();
        private long lastRecord;
        private float top, bottom, recordedDim;
        private int effectWidth = -1, effectHeight = -1;
        private boolean failed;

        Backdrop(float density) {
            this.density = density;
        }

        void record(Rect bounds, View app, Matrix appToMenu, float dim, float top, float bottom) {
            final long now = SystemClock.uptimeMillis();
            final boolean refresh = !page.hasDisplayList() || now - lastRecord >= RECORD_INTERVAL_MS
                    || !recordedBounds.equals(bounds) || !recordedAppToMenu.equals(appToMenu);
            if (refresh) {
                page.setPosition(0, 0, bounds.width(), bounds.height());
                RecordingCanvas recording = page.beginRecording();
                try {
                    // Without a color below, blurred text would be mostly clear and the sharp text would show.
                    recording.drawColor(ThemeUtils.getAppBackgroundColor());
                    recording.translate(-bounds.left, -bounds.top);
                    recording.concat(appToMenu);
                    GlassBackdrop.drawWithoutSurfaceViews(recording, app);
                } finally {
                    page.endRecording();
                }
                recordedBounds.set(bounds);
                recordedAppToMenu.set(appToMenu);
                lastRecord = now;
            }
            if (refresh || !node.hasDisplayList() || recordedDim != dim) {
                node.setPosition(bounds);
                RecordingCanvas recording = node.beginRecording();
                recording.drawRenderNode(page);
                if (dim > 0f) recording.drawColor(Color.argb(dim, 0f, 0f, 0f));
                node.endRecording();
                recordedDim = dim;
            }
            if (effectWidth != bounds.width() || effectHeight != bounds.height()
                    || this.top != top || this.bottom != bottom) {
                this.top = top;
                this.bottom = bottom;
                effectWidth = bounds.width();
                effectHeight = bounds.height();
                node.setRenderEffect(createEffect());
            }
        }

        private RenderEffect createEffect() {
            if (!failed && effectWidth > 0 && effectHeight > 0) {
                try {
                    RenderEffect lens = LiquidGlassMenuStyle.Optics.effect(effectWidth, effectHeight, top, bottom,
                            density, Utils.isDarkModeEnabled(),
                            blurEffect(blur * (Utils.isDarkModeEnabled() ? DARK_LENS_BLUR : LENS_BLUR)));
                    if (!reported) {
                        reported = true;
                        Log.d("LiquidGlassNavigation", "v12.54 menu glass");
                    }
                    return lens;
                } catch (RuntimeException | LinkageError ex) {
                    failed = true;
                    Log.w("LiquidGlassNavigation", "Menu optics fallback", ex);
                }
            }
            return blurEffect(blur);
        }

        private static RenderEffect blurEffect(float radius) {
            return radius > 0 ? RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP) : null;
        }

        @Override
        public void onViewAttachedToWindow(View menu) {
        }

        @Override
        public void onViewDetachedFromWindow(View menu) {
            menu.removeOnAttachStateChangeListener(this);
            backdrops.remove(menu);
            node.discardDisplayList();
            page.discardDisplayList();
        }
    }
}
