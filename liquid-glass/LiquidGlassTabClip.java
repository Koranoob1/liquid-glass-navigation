package app.morphe.extension.youtube.patches;

import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewOutlineProvider;

import app.morphe.extension.shared.ui.glass.GlassCapsuleDrawable;

/**
 * Constrain the native tab content (including unbounded pressed/ripple effects)
 * to the floating glass capsule. The capsule drawable and its exterior shadow
 * remain on the parent and are not clipped. Does not alter touch dispatch.
 */
final class LiquidGlassTabClip {
    private final RectF capsule = new RectF();
    private final Rect local = new Rect();
    private final Rect last = new Rect();
    private float radius = -1f;
    private View target;
    private ViewOutlineProvider previousProvider;
    private boolean previousClip;
    private final ViewOutlineProvider outline = new ViewOutlineProvider() {
        @Override public void getOutline(View view, Outline out) {
            if (last.isEmpty()) {
                out.setEmpty();
                return;
            }
            out.setRoundRect(last, radius);
            // Clipping does not require an additional elevation shadow.
            out.setAlpha(0f);
        }
    };

    void sync(View bar, View tabs, GlassCapsuleDrawable.Host host, Rect bounds) {
        if (bounds.isEmpty() || tabs.getWidth() <= 0 || tabs.getHeight() <= 0
                || tabs.getScaleX() != 1f || tabs.getScaleY() != 1f || tabs.getRotation() != 0f
                || tabs.getRotationX() != 0f || tabs.getRotationY() != 0f) {
            clear();
            return;
        }
        host.getCapsule(bounds, capsule);
        if (capsule.isEmpty()) {
            clear();
            return;
        }
        // Convert drawable-local coordinates to the direct child coordinates.
        // Include translation and parent scroll; no per-frame allocations.
        final float x = tabs.getX() - bar.getScrollX();
        final float y = tabs.getY() - bar.getScrollY();
        local.set((int)Math.ceil(capsule.left - x), (int)Math.ceil(capsule.top - y),
                (int)Math.floor(capsule.right - x), (int)Math.floor(capsule.bottom - y));
        if (local.isEmpty()) {
            clear();
            return;
        }
        final float r = Math.max(0f, Math.min(host.getCornerRadius(capsule),
                Math.min(local.width(), local.height()) * 0.5f));
        if (target != tabs) {
            clear();
            target = tabs;
            previousProvider = tabs.getOutlineProvider();
            previousClip = tabs.getClipToOutline();
        } else if (tabs.getOutlineProvider() != outline) {
            // If YouTube replaced the provider, preserve its newest value for restoration.
            previousProvider = tabs.getOutlineProvider();
            previousClip = tabs.getClipToOutline();
        }
        boolean changed = !last.equals(local) || radius != r;
        last.set(local);
        radius = r;
        if (tabs.getOutlineProvider() != outline) {
            tabs.setOutlineProvider(outline);
            changed = true;
        }
        if (!tabs.getClipToOutline()) {
            tabs.setClipToOutline(true);
            changed = true;
        }
        if (changed) tabs.invalidateOutline();
    }

    void clear() {
        if (target != null && target.getOutlineProvider() == outline) {
            target.setOutlineProvider(previousProvider);
            target.setClipToOutline(previousClip);
        }
        target = null;
        previousProvider = null;
        last.setEmpty();
        radius = -1f;
    }
}
