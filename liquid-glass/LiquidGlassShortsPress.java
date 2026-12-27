/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE. 2026-12-27.
 */
package app.morphe.extension.youtube.patches;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.ui.WindowTouchInterceptor;

/**
 * V12.55: a held action button of a Short swells into a large clear drop of glass, and swings back when it is let go.
 * <p>
 * RenderNext can draw all action buttons in one view, which does not tell which of them is touched. So the touches of
 * the window are watched. They are never taken: every touch goes on to the app as before.
 * Frames are only requested while a circle changes its size.
 */
final class LiquidGlassShortsPress implements WindowTouchInterceptor.TouchHandler {
    /** A swipe can begin on a button too, so the circle waits a moment. A shorter tap still shows for a moment. */
    private static final long WAIT_MS = 60L, TAP_MS = 90L;
    /** If the end of a touch is not told, such as when another patch takes the rest of it. */
    private static final long LONGEST_MS = 6000L;

    private static final LiquidGlassShortsPress instance = new LiquidGlassShortsPress();
    private static final Map<Window, Boolean> windows = new WeakHashMap<>();
    private static final Map<LiquidGlassButtons.ShortsLayer, Boolean> layers = new WeakHashMap<>();
    private static boolean reported;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable begin = this::begin, end = this::end;
    private final Choreographer.FrameCallback frame = this::onFrame;
    private final List<Swell> moving = new ArrayList<>();
    private Swell touched;
    private float downX, downY;
    private boolean scheduled;
    private long lastFrame;

    private LiquidGlassShortsPress() {}

    /** @return If touches of the window of the layer are seen. */
    static boolean watch(LiquidGlassButtons.ShortsLayer layer) {
        try {
            Activity activity = Utils.findActivity(layer.getContext());
            if (activity == null) activity = Utils.getActivity();
            Window window = activity == null ? null : activity.getWindow();
            if (window == null || window.peekDecorView() != layer.getRootView() || window.getCallback() == null) return false;
            if (windows.put(window, Boolean.TRUE) == null) WindowTouchInterceptor.install(window, instance, null);
            layers.put(layer, Boolean.TRUE);
            return true;
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Shorts press failure", ex);
            return false;
        }
    }

    static void forget(LiquidGlassButtons.ShortsLayer layer) {
        layers.remove(layer);
    }

    @Override
    public boolean onWindowTouchEvent(WindowTouchInterceptor source, MotionEvent event) {
        try {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> down(event.getX(), event.getY());
                case MotionEvent.ACTION_MOVE -> {
                    if (touched != null && isMoved(event)) {
                        handler.removeCallbacks(begin);
                        end();
                    }
                }
                case MotionEvent.ACTION_UP -> {
                    if (touched == null) break;
                    if (touched.held) {
                        end();
                    } else {
                        // A tap. It ends by itself.
                        handler.removeCallbacks(begin);
                        begin();
                        handler.removeCallbacks(end);
                        handler.postDelayed(end, TAP_MS);
                    }
                }
                case MotionEvent.ACTION_CANCEL -> {
                    handler.removeCallbacks(begin);
                    end();
                }
            }
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Shorts press failure", ex);
        }
        return false;
    }

    private void down(float x, float y) {
        handler.removeCallbacks(begin);
        end();
        for (LiquidGlassButtons.ShortsLayer layer : layers.keySet()) {
            Swell found = layer == null ? null : layer.touched(x, y);
            if (found == null) continue;
            touched = found;
            touched.layer = layer;
            downX = x;
            downY = y;
            handler.postDelayed(begin, WAIT_MS);
            return;
        }
    }

    private boolean isMoved(MotionEvent event) {
        final float x = event.getX() - downX, y = event.getY() - downY;
        final int slop = ViewConfiguration.get(touched.layer.getContext()).getScaledTouchSlop();
        return x * x + y * y > slop * slop;
    }

    private void begin() {
        if (touched == null) return;
        touched.held = true;
        handler.removeCallbacks(end);
        handler.postDelayed(end, LONGEST_MS);
        move(touched);
        if (!reported) {
            reported = true;
            Log.i("LiquidGlassNavigation", "v12.55 Shorts button pressed");
        }
    }

    private void end() {
        handler.removeCallbacks(end);
        Swell last = touched;
        touched = null;
        if (last == null || !last.held) return;
        last.held = false;
        move(last);
    }

    private void move(Swell swell) {
        if (!moving.contains(swell)) moving.add(swell);
        if (scheduled) return;
        scheduled = true;
        lastFrame = 0L;
        Choreographer.getInstance().postFrameCallback(frame);
    }

    private void onFrame(long nanos) {
        scheduled = false;
        final float seconds = lastFrame == 0L ? 0.008f : Math.max(0f, Math.min(0.034f, (nanos - lastFrame) / 1e9f));
        lastFrame = nanos;
        for (int i = moving.size() - 1; i >= 0; i--) {
            Swell swell = moving.get(i);
            LiquidGlassButtons.ShortsLayer layer = swell.layer;
            final boolean shown = layer != null && layer.isAttachedToWindow() && layer.isShown();
            if (!shown) swell.stop();
            final boolean more = shown && swell.step(seconds);
            if (layer != null) layer.redraw();
            if (more) continue;
            moving.remove(i);
            if (!swell.held) swell.layer = null;
        }
        if (moving.isEmpty()) return;
        scheduled = true;
        Choreographer.getInstance().postFrameCallback(frame);
    }

    /** How far one circle has swollen. */
    static final class Swell {
        private static final float STEP = 0.004f;
        private LiquidGlassButtons.ShortsLayer layer;
        private boolean held;
        private float size, speed, light;

        /** 0 at rest, 1 while held, and a bit beyond both as it swings. */
        float size() { return Math.max(-0.12f, Math.min(1.06f, size)); }

        /** How clear the glass is, 0 to 1. */
        float clear() { return Math.max(0f, Math.min(1f, size)); }

        /** The light of the touch, 0 to 1. */
        float light() { return light; }

        boolean isAtRest() { return size == 0f && light == 0f; }

        private void stop() {
            held = false;
            size = speed = light = 0f;
        }

        /** @return If it still moves. */
        private boolean step(float seconds) {
            final float to = held ? 1f : 0f, frequency = held ? 20f : 17f, damping = held ? 0.72f : 0.5f;
            if (ValueAnimator.areAnimatorsEnabled()) {
                for (float left = seconds; left > 0f; left -= STEP) {
                    final float time = Math.min(left, STEP);
                    speed += frequency * (frequency * (to - size) - 2f * damping * speed) * time;
                    size += speed * time;
                }
                light += (to - light) * (1f - (float) Math.exp(-seconds * (held ? 24f : 8f)));
                if (Math.abs(to - size) > 0.004f || Math.abs(speed) > 0.05f || Math.abs(to - light) > 0.01f) return true;
            }
            size = light = to;
            speed = 0f;
            return false;
        }
    }
}
