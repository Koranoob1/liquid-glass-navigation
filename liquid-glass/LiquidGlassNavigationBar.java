package app.morphe.extension.youtube.patches;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.Property;
import android.view.HapticFeedbackConstants;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.shared.ui.glass.GlassCapsuleDrawable;
import app.morphe.extension.shared.ui.glass.GlassNavigationBarLayout;
import app.morphe.extension.shared.ui.glass.LiquidGlassBar;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassSettings;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;

/**
 * V12.52: the Liquid Glass of the navigation bar, apart from the official {@link YouTubeGlassNavigationBar}, which
 * still lays the bar out and only calls this class. The drawing is in {@link LiquidGlassBar}; here are the settings,
 * the touches, hiding on scroll and when the bar is drawn again.
 */
@SuppressWarnings("unused")
public final class LiquidGlassNavigationBar {
    /** The state of one bar, by its official drawable. Held by a listener of its view. */
    private static final Map<GlassCapsuleDrawable, WeakReference<State>> states = new WeakHashMap<>();
    /** The last bar and its view. */
    private static WeakReference<LiquidGlassBar> currentBar = new WeakReference<>(null);
    private static WeakReference<View> currentView = new WeakReference<>(null);
    private static boolean tabsWatched;

    private LiquidGlassNavigationBar() {
    }

    /** Set to true when the patch is included. */
    @SuppressWarnings("SameReturnValue")
    public static boolean isPatchIncluded() {
        return false;
    }

    /**
     * V12.70: if the liquid glass of Morphe was chosen when the app started. None of ours is drawn then, so there are
     * never two kinds of liquid glass at once. Read once, as the glass of Morphe also changes with a restart.
     */
    static final boolean OFFICIAL_CHOSEN = LiquidGlassSettings.isLiquidGlassChosen();

    public static boolean isActive() {
        return !OFFICIAL_CHOSEN && isPatchIncluded() && Settings.LIQUID_GLASS_ENABLED.get();
    }

    /**
     * V12.72: ours is shown whenever it is on, whatever the glass settings of Morphe are.
     *
     * @param official If the glass navigation bar is turned on in the settings of Morphe.
     */
    static boolean isShown(boolean official) {
        return official || isActive();
    }

    /** Blur, refraction, opacity and reflection in percent. */
    private static int[] parameters() {
        return switch (Settings.LIQUID_GLASS_PRESET.get()) {
            case CLEAR -> new int[]{16, 85, 10, 64};
            case TINTED -> new int[]{90, 45, 65, 40};
            case CUSTOM -> new int[]{
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_BLUR),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_REFRACTION),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_OPACITY),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_HIGHLIGHT)};
            default -> new int[]{28, 65, 25, 50};
        };
    }

    /**
     * V12.60: the look of the bar, but always blurred and dark enough to read small text over the text of the page.
     * V12.61: in the dark theme less blurred, since V12.63 as little as the bar. Blurred that much, the text of a black page was gone and nothing was left
     * to see through the glass.
     */
    static int[] snackbarParameters() {
        final int[] parameters = parameters();
        parameters[0] = Math.max(parameters[0], Utils.isDarkModeEnabled() ? 28 : 80);
        parameters[2] = Math.max(parameters[2], 25);
        return parameters;
    }

    /**
     * Called for a new bar, in place of adding the official listener, which this one calls. While Liquid Glass is off
     * only the official listener is added.
     */
    static void addPreDrawListener(View view, GlassCapsuleDrawable.Host host, GlassCapsuleDrawable glass,
                                   ViewTreeObserver.OnPreDrawListener official) {
        if (!isActive()) {
            view.getViewTreeObserver().addOnPreDrawListener(official);
            return;
        }
        final LiquidGlassBar bar = new LiquidGlassBar(view, host, glass);
        bar.configure(parameters(), Settings.LIQUID_GLASS_POWER_SAVER.get(), Settings.LIQUID_GLASS_TOUCH.get(),
                Settings.LIQUID_GLASS_QUALITY.get().ordinal());
        resetHidden();
        final State state = new State(bar);
        states.put(glass, new WeakReference<>(state));
        currentBar = new WeakReference<>(bar);
        currentView = new WeakReference<>(view);
        Log.i("LiquidGlassNavigation", "v12.52 navigation bar glass");

        watchTabs();
        watchPlayer();
        final LiquidGlassTabClip clip = new LiquidGlassTabClip();
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(@NonNull View v) {
            }

            @Override public void onViewDetachedFromWindow(@NonNull View v) {
                clip.clear();
                if (v.getBackground() == glass) state.bar.resetMotion();
                clearGesture(v);
                if (v == currentView.get()) resetHidden();
            }
        });
        view.getViewTreeObserver().addOnGlobalLayoutListener(() -> state.laidOut = true);
        view.getViewTreeObserver().addOnPreDrawListener(() -> {
            // V12.25.1: nothing to keep up to date while the bar is shrunk away.
            if (hidden >= 1f) return true;
            final boolean was = view.getBackground() == glass;
            final boolean draw = official.onPreDraw();
            final boolean is = view.getBackground() == glass;
            if (was != is) {
                if (was) resetHidden();
                bar.onAppBackgroundChanged();
            }
            if (is) bar.redrawIfStale();
            // Clip the entire render node of the bar: background, children, foreground,
            // and its own overlay. A child-only outline misses native pressed effects.
            try {
                if (is && view.isAttachedToWindow()) clip.sync(view, host, glass.getBounds());
                else clip.clear();
            } catch (Exception ex) {
                clip.clear();
                Logger.printException(() -> "Liquid Glass capsule clip failure", ex);
            }
            return draw;
        });
    }

    private static void watchTabs() {
        if (tabsWatched) return;
        tabsWatched = true;
        NavigationBar.addOnNavigationButtonChangedListener(button -> Utils.runOnMainThread(() -> {
            LiquidGlassBar bar = currentBar.get();
            if (bar != null) bar.onSelectedTabChanged();
        }));
    }

    /** @return If the capsule was drawn. If not, the official drawable draws it. */
    static boolean draw(GlassCapsuleDrawable glass, Canvas canvas, RectF capsule) {
        State state = stateOf(glass);
        if (state == null) return false;
        if (small == 0f || state.bar != currentBar.get()) {
            state.bar.draw(canvas, capsule);
        } else {
            smallCapsule.set(capsule);
            shrink(currentView.get(), smallCapsule);
            state.bar.drawSmall(canvas, capsule, smallCapsule, small, smallShift);
        }
        return true;
    }

    /** @return Null if the official class draws the bar. */
    @Nullable
    private static State stateOf(GlassCapsuleDrawable glass) {
        WeakReference<State> reference = states.get(glass);
        return reference == null ? null : reference.get();
    }

    /** The tint of the app over its blurred background, lighter than with the official glass. */
    static boolean lightenBlurTint(Paint tint, float opacityScale) {
        if (!isActive()) return false;
        final int alpha = tint.getAlpha();
        // Only the translucent tint, not a solid bar color.
        if (alpha > 0 && alpha < 255) {
            tint.setAlpha(Math.round(255 * GlassCapsuleDrawable.scaledAlpha(
                    Utils.isDarkModeEnabled() ? 0.18f : 0.24f, opacityScale)));
        }
        return true;
    }

    // The buttons.

    /**
     * A bar, and when its buttons were measured. V12.25.2: they are measured again after a layout of the window,
     * when another button is selected, the theme changes or the app replaces the background of a button,
     * and otherwise a few times a second. They were measured on every frame drawn in the window, while their
     * size only changes with a layout.
     */
    private static final class State {
        private static final long MAX_AGE_MILLISECONDS = 250;
        final LiquidGlassBar bar;
        boolean laidOut = true;
        private long measured;
        private boolean dark;
        private View selected;
        private List<View> buttons = Collections.emptyList();

        State(LiquidGlassBar bar) {
            this.bar = bar;
        }

        boolean isMeasureDue() {
            if (laidOut || dark != bar.getGlass().isDark() || selected != bar.getSelectedTab()
                    || SystemClock.uptimeMillis() - measured >= MAX_AGE_MILLISECONDS) return true;
            for (int i = 0, count = buttons.size(); i < count; i++) {
                if (!(buttons.get(i).getBackground() instanceof GlassCapsuleDrawable.ButtonRipple)) return true;
            }
            return false;
        }

        void measured(List<View> measuredButtons) {
            laidOut = false;
            measured = SystemClock.uptimeMillis();
            // The app made new buttons.
            if (small != 0f && bar == currentBar.get() && !measuredButtons.equals(moved)) placeTabs(measuredButtons);
            dark = bar.getGlass().isDark();
            selected = bar.getSelectedTab();
            buttons = measuredButtons;
        }
    }

    static boolean isMeasureDue(GlassCapsuleDrawable glass) {
        State state = stateOf(glass);
        return state == null || state.isMeasureDue();
    }

    /**
     * Called after the buttons were measured.
     *
     * @param appBackgrounds The backgrounds the app gave the buttons, which the official class puts back.
     * @return If the buttons have their touch feedback. If not, the official class gives it to them.
     */
    static boolean setButtonRipples(List<View> buttons, GlassCapsuleDrawable glass,
                                    Map<View, Drawable> appBackgrounds) {
        State state = stateOf(glass);
        if (state == null) return false;
        state.measured(buttons);
        final boolean dark = glass.isDark();
        for (View button : buttons) {
            Drawable background = button.getBackground();
            if (background instanceof GlassCapsuleDrawable.ButtonRipple ripple) {
                if (ripple.matches(dark)) continue;
            } else {
                appBackgrounds.put(button, background);
            }
            button.setBackground(new LiquidGlassBar.Ripple(button, state.bar, dark, isDestination(button)));
        }
        return true;
    }

    /** Only regular navigation destinations, not action buttons. */
    private static final NavigationButton[] DESTINATIONS = {NavigationButton.HOME, NavigationButton.SHORTS,
            NavigationButton.SUBSCRIPTIONS, NavigationButton.LIBRARY, NavigationButton.NOTIFICATIONS};

    private static boolean isDestination(View view) {
        for (NavigationButton button : DESTINATIONS) {
            if (YouTubeGlassNavigationBar.getTabView(button) == view) return true;
        }
        return false;
    }

    // V12.25: when the official patch hides the bar on scroll, the bar shrinks and fades away
    // instead of sliding out, and grows back when it is shown. Only the drawing is changed: the app
    // finds the touched tab from unscaled tab sizes and screen locations, so View.setScaleX()
    // would make touches select the wrong tab.
    private static final float HIDDEN_SCALE = 0.6f;
    private static final long HIDE_MILLISECONDS = 250;
    private static final Matrix hideMatrix = new Matrix();
    private static final Interpolator HIDE_INTERPOLATOR = new PathInterpolator(0.3f, 0f, 0.2f, 1f);
    /** 0 is shown at full size, 1 is gone. */
    private static float hidden;
    private static long growDrawn;
    private static WeakReference<View> hiddenContainer = new WeakReference<>(null);

    private static final Property<View, Float> HIDDEN = new Property<View, Float>(Float.class, "liquidHidden") {
        @Override public Float get(View container) {
            return hidden;
        }

        @Override public void set(View container, Float value) {
            showHidden(container, value);
        }
    };

    /**
     * A bar that was hidden one way is always shown again the same way.
     *
     * @param drawBlurAgain Draws the blurred background of the app again.
     * @param shown         Called when the bar is shown again.
     * @return Shrinks the bar away or grows it back, or null if the official patch slides it.
     */
    @Nullable
    static ObjectAnimator shrinkAnimator(View container, boolean hide, Runnable drawBlurAgain, Runnable shown) {
        if (smallAnimator != null) smallAnimator.cancel();
        if (hide ? hidden == 0f && container.getTranslationY() == 0f && canBeSmall()
                && belongsTo(currentView.get(), container) : small != 0f || smallNext) {
            // Only if the app itself removed the bar: the official patch then moves it down first, to slide it.
            container.setTranslationY(0f);
            return smallAnimator = smallAnimator(hide, () -> {
                if (hide) return;
                drawBlurAgain.run();
                shown.run();
            });
        }
        if (hide) {
            setSmall(0f);
            if (Build.VERSION.SDK_INT < 29 || !YouTubeGlassNavigationBar.isEnabled() || !isActive()
                    || !Settings.LIQUID_GLASS_MINIMIZE.get() || container.getTranslationY() != 0f) return null;
            View view = currentView.get();
            LiquidGlassBar bar = currentBar.get();
            if (view == null || bar == null || view.getBackground() != bar.getGlass()
                    || !belongsTo(view, container)) return null;
        } else {
            if (hidden <= 0f) return null;
            LiquidGlassBar bar = currentBar.get();
            if (bar != null) bar.refresh();
            // Only if the app itself removed the hidden bar: the official patch then moves it down first, to slide it.
            container.setTranslationY(0f);
        }
        ObjectAnimator animator = ObjectAnimator.ofFloat(container, HIDDEN, hide ? 1f : 0f);
        animator.setDuration(HIDE_MILLISECONDS);
        animator.setInterpolator(HIDE_INTERPOLATOR);
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override public void onAnimationEnd(Animator animation) {
                if (cancelled) return;
                if (hide) {
                    // V12.25.1: the bar keeps its place in the layout while it is shrunk away, so the page is not laid
                    // out again in the middle of a scroll. The page is already behind the glass bar.
                    container.setVisibility(View.INVISIBLE);
                } else {
                    // Shrinking does not move the bar over the page, so its blur is drawn again only at the end.
                    drawBlurAgain.run();
                    shown.run();
                }
            }
        });
        return animator;
    }

    private static void showHidden(View container, float value) {
        if (Build.VERSION.SDK_INT < 29) return;
        final boolean growing = value > 0f && value < hidden;
        hidden = value;
        hiddenContainer = new WeakReference<>(container);
        // Shrinks a little before it fades, so the shrinking is seen.
        container.setTransitionAlpha(value <= 0.2f ? 1f : Math.max(0f, 1f - (value - 0.2f) / 0.8f));
        View view = currentView.get();
        if (view == null) return;
        final float scale = 1f - (1f - HIDDEN_SCALE) * value;
        final float pivotX = view.getWidth() / 2f;
        final float pivotY = view.getHeight() - view.getPaddingBottom();
        if (value == 0f) {
            view.setAnimationMatrix(null);
        } else {
            hideMatrix.setScale(scale, scale, pivotX, pivotY);
            view.setAnimationMatrix(hideMatrix);
        }
        LiquidGlassBar bar = currentBar.get();
        if (bar == null) return;
        bar.setVisualScale(scale, pivotX, pivotY);
        // V12.25.3: the page and the miniplayer move while the bar grows back, so the backdrop of the
        // first frame would stay dark where the miniplayer was. A few redraws, not one per frame.
        final long now = SystemClock.uptimeMillis();
        if (value == 0f || (growing && now - growDrawn >= 80L)) {
            growDrawn = now;
            bar.refresh();
        }
    }

    // V12.74: instead of going away, the bar can shrink to a round glass at its left end, with the icon of the selected
    // tab. A touch on it, or scrolling back, opens it again. As above only the drawing is changed, not the layout.
    /** Follows the design: a spring of 250 and 23, which swings about 4 % too far. */
    private static final long SMALL_MILLISECONDS = 440;
    private static final Interpolator SMALL_INTERPOLATOR = input -> {
        if (input >= 1f) return 1f;
        final double time = input * SMALL_MILLISECONDS / 1000d, swing = Math.sqrt(250d - 11.5d * 11.5d);
        return (float) (1d - Math.exp(-11.5d * time) * (Math.cos(swing * time) + 11.5d / swing * Math.sin(swing * time)));
    };
    /** 0 is the whole bar, 1 is the round glass. */
    private static float small;
    /** If the bar is small, or on the way there. */
    private static boolean smallNext;
    private static float smallShift;
    @Nullable
    private static ObjectAnimator smallAnimator;
    private static final RectF smallCapsule = new RectF(), wholeCapsule = new RectF();
    /** The buttons that are drawn away from their place. */
    private static List<View> moved = Collections.emptyList();

    private static final Property<View, Float> SMALL = new Property<View, Float>(Float.class, "liquidSmall") {
        @Override public Float get(View view) {
            return small;
        }

        @Override public void set(View view, Float value) {
            setSmall(value);
        }
    };

    /** If scrolling makes the bar small. Without a selected tab there is no icon to show, and it goes away instead. */
    private static boolean canBeSmall() {
        if (Build.VERSION.SDK_INT < 29 || !YouTubeGlassNavigationBar.isEnabled() || !isActive()
                || !Settings.LIQUID_GLASS_MINIMIZE.get() || !Settings.LIQUID_GLASS_MINIMIZE_CIRCLE.get()) return false;
        View view = currentView.get();
        LiquidGlassBar bar = currentBar.get();
        if (view == null || bar == null || view.getBackground() != bar.getGlass()) return false;
        View selected = bar.getSelectedTab();
        return selected != null && selected.getWidth() > 0
                && !Float.isNaN(GlassNavigationBarLayout.getLeftIn(selected, view));
    }

    /**
     * The app puts the miniplayer and the snackbars above the height it keeps for the bar, which the official patch
     * sets to none while the bar is hidden. They would cover the round glass.
     */
    static boolean keepsRoom() {
        return smallNext || hidden == 0f && canBeSmall();
    }

    private static ObjectAnimator smallAnimator(boolean shrink, Runnable end) {
        smallNext = shrink;
        // The view only holds the animator: there is one bar.
        ObjectAnimator animator = ObjectAnimator.ofFloat(currentView.get(), SMALL, shrink ? 1f : 0f);
        animator.setDuration(SMALL_MILLISECONDS);
        animator.setInterpolator(SMALL_INTERPOLATOR);
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override public void onAnimationEnd(Animator animation) {
                if (cancelled) return;
                LiquidGlassBar bar = currentBar.get();
                if (bar != null) bar.refresh();
                end.run();
            }
        });
        return animator;
    }

    /** Changes the capsule of the whole bar to what is drawn of it now. */
    static void shrink(View view, RectF capsule) {
        if (small == 0f || view != currentView.get()) return;
        if (!wholeCapsule.equals(capsule)) {
            // The first frame, or the window has another size.
            wholeCapsule.set(capsule);
            placeTabs(moved);
        }
        final float size = capsule.height();
        // The round glass is as high as the bar. Swinging too far makes it a little smaller, never narrower than high.
        capsule.right += (capsule.left + size - capsule.right) * Math.min(1f, small);
        if (small > 1f) {
            final float inset = (small - 1f) * size * 0.75f;
            capsule.inset(inset, inset);
        }
    }

    private static void setSmall(float value) {
        if (Build.VERSION.SDK_INT < 29 || value == small) return;
        small = value;
        LiquidGlassBar bar = currentBar.get();
        State state = bar == null ? null : stateOf(bar.getGlass());
        placeTabs(value == 0f || state == null ? Collections.emptyList() : state.buttons);
        // Also asks for the frame in which the bar is clipped to its new shape.
        if (bar != null) bar.redraw();
    }

    /** Draws the buttons where the glass is now: the icon of the selected tab in the round glass, the others fade. */
    private static void placeTabs(List<View> buttons) {
        if (Build.VERSION.SDK_INT < 29) return;
        for (View old : moved) {
            if (!buttons.contains(old)) placeTab(old, null, 0f, 0f, 0f);
        }
        moved = buttons;
        smallShift = 0f;
        View view = currentView.get();
        LiquidGlassBar bar = currentBar.get();
        if (buttons.isEmpty() || view == null || bar == null || wholeCapsule.isEmpty()) return;
        final float amount = Math.max(0f, Math.min(1f, small));
        final float centerX = wholeCapsule.left + wholeCapsule.height() / 2f, centerY = wholeCapsule.centerY();
        View selected = bar.getSelectedTab();
        for (View tab : buttons) {
            final float left = GlassNavigationBarLayout.getLeftIn(tab, view);
            if (Float.isNaN(left)) continue;
            final float x = (centerX - left - tab.getWidth() / 2f) * amount;
            View icon = iconOf(tab);
            final float y = icon == null ? 0f : (centerY - GlassNavigationBarLayout.getTopIn(icon, view)
                    - icon.getHeight() / 2f) * amount;
            if (tab == selected) smallShift = x;
            placeTab(tab, tab == selected ? 1f : Math.max(0f, 1f - 2.4f * amount), x, y, amount);
        }
    }

    /** @param alpha Null puts the button back. */
    private static void placeTab(View tab, @Nullable Float alpha, float x, float y, float amount) {
        if (Build.VERSION.SDK_INT < 29) return;
        View label = tab.findViewById(YouTubeGlassNavigationBar.BUTTON_LABEL);
        if (alpha == null) {
            tab.setAnimationMatrix(null);
            tab.setTransitionAlpha(1f);
            if (label != null) label.setTransitionAlpha(1f);
            return;
        }
        final float scale = alpha == 1f ? 1f : 1f - 0.3f * amount;
        tabMatrix.setScale(scale, scale, tab.getWidth() / 2f, tab.getHeight() / 2f);
        tabMatrix.postTranslate(x, y);
        tab.setAnimationMatrix(tabMatrix);
        tab.setTransitionAlpha(alpha);
        if (label != null) label.setTransitionAlpha(Math.max(0f, 1f - 2.4f * amount));
    }

    private static final Matrix tabMatrix = new Matrix();

    @Nullable
    private static View iconOf(View tab) {
        for (int id : YouTubeGlassNavigationBar.BUTTON_ICONS) {
            View icon = id == 0 ? null : tab.findViewById(id);
            if (icon != null && icon.getVisibility() == View.VISIBLE && icon.getHeight() > 0) return icon;
        }
        return null;
    }

    /** The official patch shows the bar again at once, such as when another tab or page is opened. */
    static void showAgain() {
        View view = currentView.get();
        if (small == 0f || view == null || !view.isShown() || ShortsPlayerState.isOpen()) {
            resetHidden();
            return;
        }
        if (smallAnimator != null) smallAnimator.cancel();
        smallAnimator = smallAnimator(false, () -> {});
        smallAnimator.start();
    }

    // The touches of the round glass. The app still sees the whole bar there, so it gets none of them.
    private static boolean smallTouched, taken = true;

    /** Asked after a touch that the bar does not get. If not taken, it goes to the page behind the bar. */
    public static boolean isTouchTaken() {
        return taken;
    }

    /** @return If the touch is not for the bar. */
    private static boolean onSmallTouch(View navigationBar, MotionEvent event) {
        taken = true;
        final int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            smallTouched = false;
            if (!smallNext || navigationBar != currentView.get()) return false;
            smallTouched = isOnSmall(navigationBar, event);
            taken = smallTouched;
            return true;
        }
        if (!smallTouched) return false;
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            smallTouched = false;
            if (action == MotionEvent.ACTION_UP && isOnSmall(navigationBar, event)) {
                NavigationBarPatch.showNavigationBarHiddenOnScroll();
            }
        }
        return true;
    }

    /** At least as large as a button should be to be touched. */
    private static boolean isOnSmall(View view, MotionEvent event) {
        final float density = view.getResources().getDisplayMetrics().density;
        final float reach = Math.max(4f * density, 24f * density - wholeCapsule.height() / 2f);
        return event.getX() >= wholeCapsule.left - reach
                && event.getX() <= wholeCapsule.left + wholeCapsule.height() + reach
                && event.getY() >= wholeCapsule.top - reach && event.getY() <= wholeCapsule.bottom + reach;
    }

    /** Full size at once. */
    static void resetHidden() {
        if (smallAnimator != null) smallAnimator.cancel();
        smallNext = false;
        setSmall(0f);
        if (hidden == 0f) return;
        View container = hiddenContainer.get();
        if (container != null) showHidden(container, 0f);
        hidden = 0f;
    }

    /** V12.25.3: how far a list scrolls one way before the bar is hidden or shown. A moving finger hid and showed it. */
    static int scrollDistance(View list, int touchSlop) {
        if (!isActive() || !Settings.LIQUID_GLASS_MINIMIZE.get()) return touchSlop;
        return Math.max(touchSlop, Math.round(32f * list.getResources().getDisplayMetrics().density));
    }

    // V12.25.3: the page behind the bar is hidden, moved and shown again while the player opens, is
    // minimized or closed, and nothing draws the bar again afterwards. Three redraws after the last change.
    private static final long[] SETTLE_DELAYS = {120L, 250L, 400L};
    private static final Handler settleHandler = new Handler(Looper.getMainLooper());
    private static final Runnable SETTLE = LiquidGlassNavigationBar::settle;
    private static boolean playerWatched;
    private static PlayerType playerType = PlayerType.NONE;
    private static int settleStep;

    private static void settle() {
        View view = currentView.get();
        LiquidGlassBar bar = currentBar.get();
        if (view != null && bar != null && view.isShown() && hidden == 0f) bar.refresh();
        if (++settleStep < SETTLE_DELAYS.length) settleHandler.postDelayed(SETTLE, SETTLE_DELAYS[settleStep]);
    }

    private static void watchPlayer() {
        if (playerWatched) return;
        playerWatched = true;
        PlayerType.getOnChange().addObserver(type -> settleHandler.post(() -> {
            final PlayerType old = playerType;
            playerType = type;
            // The videos that play in the feed do not move the page.
            if (type == PlayerType.INLINE_MINIMAL || old == PlayerType.INLINE_MINIMAL) return;
            settleHandler.removeCallbacks(SETTLE);
            settleStep = 0;
            settleHandler.postDelayed(SETTLE, SETTLE_DELAYS[0]);
        }));
    }

    // Touches: the pill follows a press on a tab, and can be dragged to another tab.
    private static final int[] barLocation = new int[2], tabLocation = new int[2];
    private static WeakReference<View> gestureBar = new WeakReference<>(null);
    private static WeakReference<View> hoverTab = new WeakReference<>(null);
    private static float startX, startY, grabOffset;
    private static long startTime;
    private static boolean candidate, holding, dragging, synthetic;
    private static int gestureGeneration;

    private static void clearGesture(View bar) {
        if (gestureBar.get() != bar) return;
        candidate = false;
        dragging = false;
        holding = false;
        hoverTab.clear();
        gestureBar.clear();
        gestureGeneration++;
    }

    private static boolean belongsTo(View child, View ancestor) {
        ViewParent parent = child.getParent();
        while (parent instanceof View v) {
            if (v == ancestor) return true;
            parent = v.getParent();
        }
        return false;
    }

    private static View tabAt(View bar, float rawX, float rawY) {
        for (NavigationButton button : DESTINATIONS) {
            View tab = YouTubeGlassNavigationBar.getTabView(button);
            if (tab == null || !tab.isShown() || !tab.isEnabled() || !belongsTo(tab, bar)) continue;
            tab.getLocationOnScreen(tabLocation);
            if (rawX >= tabLocation[0] && rawX < tabLocation[0] + tab.getWidth()
                    && rawY >= tabLocation[1] && rawY < tabLocation[1] + tab.getHeight()) return tab;
        }
        return null;
    }

    private static MotionEvent cancelled(MotionEvent event) {
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        return cancel;
    }

    /**
     * @param longPressed If the touched tab was already long pressed, which opens something else.
     * @return The touch for the app: the same one, a cancel while the pill is dragged, or null if it is not for the bar.
     */
    @Nullable
    static MotionEvent onTouch(View navigationBar, MotionEvent event, boolean longPressed) {
        if (!synthetic && onSmallTouch(navigationBar, event)) return null;
        if (synthetic || !isActive() || !Settings.LIQUID_GLASS_TOUCH.get()) return event;
        LiquidGlassBar glass = currentBar.get();
        View bar = currentView.get();
        if (glass == null || bar == null || bar.getBackground() != glass.getGlass() || !bar.isShown()) return event;
        bar.getLocationOnScreen(barLocation);
        final float x = event.getRawX(), y = event.getRawY();
        final float barX = x - barLocation[0];
        final int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            gestureGeneration++;
            gestureBar = new WeakReference<>(bar);
            View tab = tabAt(bar, x, y), selected = glass.getSelectedTab();
            candidate = tab != null && tab == selected;
            dragging = false;
            hoverTab.clear();
            startX = x;
            startY = y;
            startTime = event.getEventTime();
            if (candidate) {
                tab.getLocationOnScreen(tabLocation);
                grabOffset = tabLocation[0] + tab.getWidth() / 2f - x;
            }
            // V12.24: only the pressed tab reacts. Create, Search and Settings keep their own feedback.
            holding = tab != null && !candidate && selected != null;
            if (holding) {
                tab.getLocationOnScreen(tabLocation);
                glass.hold(tabLocation[0] + tab.getWidth() / 2f - barLocation[0]);
            } else {
                glass.hold(Float.NaN);
            }
            if (tab != null) glass.onTouch(action, barX);
            return event;
        }
        if (gestureBar.get() != bar) return event;
        if (action == MotionEvent.ACTION_MOVE) {
            final float dx = Math.abs(x - startX), dy = Math.abs(y - startY);
            final int slop = ViewConfiguration.get(bar.getContext()).getScaledTouchSlop();
            if (holding && (dx > slop || dy > slop)) {
                // No longer a tap: the pill goes back to the selected tab.
                holding = false;
                glass.onTouch(MotionEvent.ACTION_CANCEL, barX);
            }
            if (!dragging && candidate) {
                if (longPressed || event.getEventTime() - startTime >= ViewConfiguration.getLongPressTimeout()
                        || dy > slop && dy > dx) candidate = false;
                else if (dx > slop && dx > dy * 1.2f) dragging = true;
            }
            if (!dragging) return event;
            glass.onTouch(action, barX + grabOffset);
            View hover = tabAt(bar, x, y);
            if (hover != hoverTab.get()) {
                hoverTab = new WeakReference<>(hover);
                if (hover != null && Settings.LIQUID_GLASS_HAPTIC.get()) {
                    hover.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                }
            }
            return cancelled(event);
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_POINTER_DOWN) {
            final boolean dragged = dragging;
            View destination = dragged && action == MotionEvent.ACTION_UP && !longPressed ? tabAt(bar, x, y) : null;
            // A long press opens something else and does not select the tab.
            if (longPressed) glass.hold(Float.NaN);
            // V12.69: the pill stays at the tab it was dragged to. It went back until the app had selected that tab.
            if (destination != null && destination != glass.getSelectedTab()) {
                destination.getLocationOnScreen(tabLocation);
                glass.hold(tabLocation[0] + destination.getWidth() / 2f - barLocation[0]);
            }
            glass.onTouch(action, barX);
            clearGesture(bar);
            if (!dragged) return event;
            if (destination != null && destination != glass.getSelectedTab()) select(bar, destination);
            return cancelled(event);
        }
        return event;
    }

    /**
     * Runs a native tap after the original drag is cancelled. The synthetic pair must go through the bar itself,
     * which owns its tab dispatch.
     */
    private static void select(View bar, View destination) {
        final int generation = gestureGeneration;
        bar.post(() -> {
            if (generation != gestureGeneration || currentView.get() != bar || !bar.isAttachedToWindow()
                    || !destination.isShown() || !destination.isEnabled() || !belongsTo(destination, bar)) return;
            bar.getLocationOnScreen(barLocation);
            destination.getLocationOnScreen(tabLocation);
            final float x = tabLocation[0] + destination.getWidth() / 2f;
            final float y = tabLocation[1] + destination.getHeight() / 2f;
            final long now = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
            MotionEvent up = MotionEvent.obtain(now, now, MotionEvent.ACTION_UP, x, y, 0);
            // Dispatch expects bar-local coordinates; preserve screen-space raw
            // coordinates for Morphe's own tab hit testing.
            down.offsetLocation(-barLocation[0], -barLocation[1]);
            up.offsetLocation(-barLocation[0], -barLocation[1]);
            down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            synthetic = true;
            try {
                bar.dispatchTouchEvent(down);
                bar.dispatchTouchEvent(up);
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Liquid Glass drag selection failure", ex);
            } finally {
                synthetic = false;
                down.recycle();
                up.recycle();
            }
        });
    }
}
