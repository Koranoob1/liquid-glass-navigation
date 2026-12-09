package app.morphe.extension.youtube.patches;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import java.lang.ref.WeakReference;
import android.widget.ImageView;

import app.morphe.extension.shared.Utils;

/**
 * V12.4 larger circular button surfaces. Native click targets and icon/label content are unchanged.
 * No screen capture, video sampling, RenderEffect or animation callback is used here.
 */
public final class LiquidGlassButtons {
    private LiquidGlassButtons() {}

    public static boolean isPatchIncluded() { return false; } // Patched by optional feature.

    public static void onToolbarButton(String enumName, View parent, ImageView icon) {
        if (!isPatchIncluded() || parent == null || icon == null) return;
        // Exclude avatars, navigation/back arrows, logos and unknown action types.
        if (enumName == null) return;
        String name = enumName.toUpperCase(java.util.Locale.ROOT);
        if (name.contains("SEARCH") || name.contains("NOTIFICATION") || name.contains("BELL")
                || name.equals("TAB_ACTIVITY_CAIRO") || name.equals("TAB_ACTIVITY")
                || name.contains("SETTINGS") || name.contains("CAST") || name.contains("COMPANION")
                || name.contains("CREATION_ENTRY") || name.contains("FAB_CAMERA")
                || name.contains("MESSAGE_BUBBLE") || name.contains("MICROPHONE")
                || name.contains("OVERFLOW") || name.contains("MORE_VERT")) {
            styleToolbar(parent, icon);
        }
    }

    public static void styleToolbar(View view) { styleToolbar(view, view); }

    private static void styleToolbar(View view, View icon) {
        if (!isPatchIncluded() || view == null) return;
        // The native renderer can finish setting its background after the icon hook.
        // One posted retry, not a frame loop.
        install(view, icon, false);
        view.post(() -> install(view, icon, false));
    }

    public static void styleShorts(View view, View icon) {
        if (!isPatchIncluded() || view == null || !(icon instanceof ImageView)) return;
        install(view, icon, true);
        // Enlarge only the separate icon view, not the count/label or native click target.
        // Do not override an active native transform or enlarge the sound/album cell.
        if (view == icon || icon.isClickable() || icon.isLongClickable()
                || icon.getScaleX() != 1f || icon.getScaleY() != 1f) return;
        float density = view.getResources().getDisplayMetrics().density;
        int iw = icon.getWidth(), ih = icon.getHeight();
        if (iw < 20f*density || ih < 20f*density || iw > 40f*density || ih > 40f*density) return;
        if (view.getWidth() < iw * 1.20f || view.getHeight() < ih * 1.20f) return;
        icon.setScaleX(1.20f);
        icon.setScaleY(1.20f);
    }

    private static boolean safeBackground(Drawable original) {
        if (original == null) return true;
        if (original instanceof ColorDrawable color) return (color.getColor() >>> 24) == 0;
        if (original instanceof RippleDrawable ripple) {
            // Do not wrap a ripple that also draws a nontransparent native button fill.
            for (int i = 0; i < ripple.getNumberOfLayers(); i++) {
                if (ripple.getId(i) == android.R.id.mask) continue;
                Drawable content = ripple.getDrawable(i);
                if (!(content instanceof ColorDrawable color) || (color.getColor() >>> 24) != 0) return false;
            }
            return true;
        }
        return false;
    }

    private static void install(View view, View icon, boolean shorts) {
        if (!isPatchIncluded() || view == null) return;
        try {
            Drawable original = view.getBackground();
            if (original instanceof ButtonBackground current) {
                current.surface.setAnchor(icon);
                return;
            }
            if (view.getBackgroundTintList() != null) return;
            boolean safe = safeBackground(original);
            // Recognized toolbar actions may have a native decorative background.
            // Keep it below the circle rather than replacing it. Shorts still
            // use the conservative transparent/ripple background policy.
            if (shorts && !safe) return;
            boolean relative = view.isPaddingRelative();
            int left = relative ? view.getPaddingStart() : view.getPaddingLeft();
            int right = relative ? view.getPaddingEnd() : view.getPaddingRight();
            int top = view.getPaddingTop(), bottom = view.getPaddingBottom();
            GlassSurface glass = new GlassSurface(view.getResources().getDisplayMetrics().density,
                    shorts, shorts || Utils.isDarkModeEnabled(), view, icon);
            ButtonBackground background = new ButtonBackground(glass, original, safe);
            view.setBackground(background);
            // View.setBackground detaches the old callback; it is now the ripple layer's callback.
            if (original != null) original.setCallback(background);
            if (relative) view.setPaddingRelative(left, top, right, bottom);
            else view.setPadding(left, top, right, bottom);
        } catch (RuntimeException ex) {
            android.util.Log.w("LiquidGlassNavigation", "Button surface fallback", ex);
        }
    }

    private static final class ButtonBackground extends LayerDrawable {
        final GlassSurface surface;
        ButtonBackground(GlassSurface surface, Drawable original, boolean safe) {
            super(original == null ? new Drawable[]{surface}
                    : safe ? new Drawable[]{surface, original} : new Drawable[]{original, surface});
            this.surface = surface;
            setPaddingMode(PADDING_MODE_STACK);
        }
    }

    private static final class GlassSurface extends Drawable {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF shape = new RectF();
        private final float density;
        private final boolean shorts, dark;
        private final WeakReference<View> owner;
        private WeakReference<View> anchor;
        private float radius;
        private int alpha = 255;

        GlassSurface(float density, boolean shorts, boolean dark, View owner, View icon) {
            this.density = density;
            this.shorts = shorts;
            this.dark = dark;
            this.owner = new WeakReference<>(owner);
            this.anchor = new WeakReference<>(icon);
            rim.setStyle(Paint.Style.STROKE);
        }

        void setAnchor(View icon) {
            if (anchor.get() == icon) return;
            anchor = new WeakReference<>(icon);
            invalidateSelf();
        }

        @Override protected void onBoundsChange(Rect b) {
            super.onBoundsChange(b);
            updateShape(b);
        }

        private void updateShape(Rect b) {
            float w = b.width(), h = b.height();
            View host = owner.get(), icon = anchor.get();
            if (host == null || icon == null || w < 24f*density || h < 24f*density
                    || w > 100f*density || h > 130f*density) {
                shape.setEmpty();
                return;
            }
            float cx = icon.getWidth()/2f, cy = icon.getHeight()/2f;
            View current = icon;
            // Follow the icon rather than the entire label/count cell.
            while (current != host && current.getParent() instanceof View parent) {
                cx += current.getLeft()+current.getTranslationX()-parent.getScrollX();
                cy += current.getTop()+current.getTranslationY()-parent.getScrollY();
                current = parent;
            }
            if (current != host || icon.getWidth() <= 0 || icon.getHeight() <= 0) {
                shape.setEmpty();
                return;
            }
            float diameter = Math.min(Math.min(w,h)-3f*density,(shorts ? 48f : 44f)*density);
            if (shorts) diameter = Math.min(diameter,Math.min(icon.getWidth(),icon.getHeight())+16f*density);
            if (diameter <= 0f) { shape.setEmpty(); return; }
            float r = diameter/2f;
            cx = Math.max(b.left+r,Math.min(b.right-r,b.left+cx));
            cy = Math.max(b.top+r,Math.min(b.bottom-r,b.top+cy));
            float left=cx-r, top=cy-r, right=cx+r, bottom=cy+r;
            if (shape.left==left && shape.top==top && shape.right==right && shape.bottom==bottom) return;
            shape.set(left,top,right,bottom);
            radius = r;
            fill.setShader(new LinearGradient(shape.left,shape.top,shape.right,shape.bottom,
                    dark ? (shorts ? new int[]{0x55FFFFFF,0x40151515,0x73101010,0x48FFFFFF}
                                   : new int[]{0x40FFFFFF,0x33151515,0x64101010,0x38FFFFFF})
                         : new int[]{0xBCFFFFFF,0x65FFFFFF,0x30000000,0x90FFFFFF},
                    new float[]{0f,0.30f,0.76f,1f}, Shader.TileMode.CLAMP));
            rim.setStrokeWidth(Math.max(0.8f,0.85f*density));
            rim.setShader(new LinearGradient(shape.left,shape.top,shape.right,shape.bottom,
                    dark ? new int[]{0xB0FFFFFF,0x48FFFFFF,0x18FFFFFF,0x78FFFFFF}
                         : new int[]{0xE8FFFFFF,0x7AFFFFFF,0x36000000,0xA8FFFFFF},
                    new float[]{0f,0.25f,0.70f,1f},Shader.TileMode.CLAMP));
        }

        @Override public void draw(Canvas canvas) {
            updateShape(getBounds());
            if (shape.isEmpty()) return;
            canvas.drawCircle(shape.centerX(),shape.centerY(),radius,fill);
            canvas.drawCircle(shape.centerX(),shape.centerY(),radius,rim);
        }
        @Override public void setAlpha(int value) {
            if (alpha == value) return;
            alpha=value; fill.setAlpha(value); rim.setAlpha(value); invalidateSelf();
        }
        @Override public void setColorFilter(ColorFilter filter) {
            fill.setColorFilter(filter); rim.setColorFilter(filter); invalidateSelf();
        }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
