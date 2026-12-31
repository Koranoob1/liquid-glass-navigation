package app.morphe.extension.youtube.patches;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.WindowListeners;
import app.morphe.extension.shared.ui.glass.GlassBackdrop;
import app.morphe.extension.shared.ui.glass.GlassCapsuleDrawable;
import app.morphe.extension.shared.ui.glass.LiquidGlassBar;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.EngagementPanel;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

/**
 * V12.60: the message at the bottom of the screen, such as "Saved to playlist", as the same glass as the navigation bar.
 * The official {@link SnackbarPatch} finds the message, colors its text and asks this for the background.
 * Nothing is drawn or watched while no message is shown, and the video is never copied for it.
 */
final class LiquidGlassSnackbar {
    /**
     * If the official patch uses this glass. Custom colors that were chosen in its settings are kept.
     * V12.70: off while the liquid glass of Morphe is chosen.
     */
    static final boolean ENABLED = Build.VERSION.SDK_INT >= 33 && LiquidGlassNavigationBar.isPatchIncluded()
            && !LiquidGlassNavigationBar.OFFICIAL_CHOSEN
            && Settings.LIQUID_GLASS_UI_SNACKBAR.get() && !Settings.HIDE_SNACKBAR.get()
            && !Settings.CUSTOM_SNACKBAR_THEME.get();

    /** A message of one line is a pill. */
    static final int CORNER_RADIUS = Dim.dp(24);

    private LiquidGlassSnackbar() {
    }

    /** @return The glass of the message, which is kept while the same view is shown again. */
    static Drawable glassOf(View snackbar) {
        if (snackbar.getBackground() instanceof GlassCapsuleDrawable glass) {
            glass.updateStyle();
            return glass;
        }
        Log.i("LiquidGlassNavigation", "v12.60 snackbar glass: " + snackbar.getClass().getSimpleName());
        return new GlassCapsuleDrawable(snackbar, new Host(snackbar), 1);
    }

    private static final class Host implements GlassCapsuleDrawable.Host {
        /** After the last scroll. The page is recorded less often than it moves, so the last record can be old. */
        private static final long SETTLE_MILLISECONDS = 80;

        private final View snackbar;
        private final int[] location = new int[2];
        private final List<View> viewsBehind = new ArrayList<>();
        private int lastX, lastY;
        @Nullable
        private LiquidGlassBar bar;
        @Nullable
        private GlassBackdrop backdrop;
        private final Runnable settle = () -> {
            if (bar != null) bar.refresh();
        };

        Host(View snackbar) {
            this.snackbar = snackbar;
            // As the official glass: in a layer of its own, a message that fades in would show the sharp page.
            snackbar.forceHasOverlappingRendering(false);
            ViewTreeObserver.OnScrollChangedListener onScroll = () -> {
                snackbar.invalidate();
                snackbar.removeCallbacks(settle);
                snackbar.postDelayed(settle, SETTLE_MILLISECONDS);
            };
            ViewTreeObserver.OnPreDrawListener onPreDraw = () -> {
                snackbar.getLocationInWindow(location);
                if (location[0] != lastX || location[1] != lastY) {
                    lastX = location[0];
                    lastY = location[1];
                    snackbar.invalidate();
                } else if (bar != null) {
                    bar.redrawIfStale();
                }
                return true;
            };
            WindowListeners.addWhileAttached(snackbar,
                    observer -> {
                        observer.addOnScrollChangedListener(onScroll);
                        observer.addOnPreDrawListener(onPreDraw);
                    },
                    observer -> {
                        observer.removeOnScrollChangedListener(onScroll);
                        observer.removeOnPreDrawListener(onPreDraw);
                        snackbar.removeCallbacks(settle);
                    });
        }

        @Override
        public void getCapsule(Rect bounds, RectF capsule) {
            capsule.set(bounds);
        }

        @Nullable
        @Override
        public View getSelectedTabView() {
            return null;
        }

        @Override
        public float getCornerRadius(RectF capsule) {
            return Math.min(CORNER_RADIUS, capsule.height() / 2);
        }

        @Override
        public boolean drawCapsule(GlassCapsuleDrawable drawable, Canvas canvas, RectF capsule) {
            if (bar == null) {
                bar = new LiquidGlassBar(snackbar, this, drawable);
                bar.setSharedLook();
                bar.configure(LiquidGlassNavigationBar.snackbarParameters(), Settings.LIQUID_GLASS_POWER_SAVER.get(),
                        false, Settings.LIQUID_GLASS_QUALITY.get().ordinal());
            }
            // V12.62: the video is not in the views, but the title and the buttons on it are. Through the film that was used
            // here they were sharp behind the message. A panel over the video, such as the comments, is a page again.
            bar.setAboveVideo(ShortsPlayerState.isOpen() ? EngagementPanel.getLastOpenedShortsPanelId() == null
                    : PlayerType.getCurrent() == PlayerType.WATCH_WHILE_FULLSCREEN
                    && EngagementPanel.getLastOpenedPanelId() == null);
            bar.draw(canvas, capsule);
            return true;
        }

        /** Without the lens, such as while saving power: the blurred page, as the official glass. */
        @Override
        public void drawBackdrop(Canvas canvas) {
            final int background = ThemeUtils.getAppBackgroundColor();
            if (!canvas.isHardwareAccelerated()) {
                canvas.drawColor(background);
                return;
            }
            try {
                GlassBackdrop.collectViewsBehind(snackbar, null, viewsBehind);
                if (backdrop == null) backdrop = new GlassBackdrop("LiquidGlassSnackbar", Dim.dp20);
                backdrop.draw(canvas, snackbar, viewsBehind, background);
            } catch (Exception ex) {
                Logger.printException(() -> "Liquid Glass snackbar backdrop failure", ex);
                canvas.drawColor(background);
            } finally {
                viewsBehind.clear();
            }
        }
    }
}
