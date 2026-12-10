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
import android.view.ViewGroup;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import android.widget.ImageView;
import android.widget.FrameLayout;
import android.graphics.Matrix;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Utils;

/**
 * V12.7 separate Shorts glass drawing layer. Native click targets and icon/label content are unchanged.
 * No screen capture, video sampling, RenderEffect or animation callback is used here.
 */
public final class LiquidGlassButtons {
    private LiquidGlassButtons() {}

    public static boolean isPatchIncluded() { return false; } // Patched by optional feature.

    // SHORTS_DIAG2 (V12.10.5, temporary): why Shorts image posts get no circles.
    // Only the overlay that is on screen is reported. At most 16 lines per process, only when
    // the result changes, at most one check per second. No pixel reads, no extra frames.
    // Remove once the cause is known.
    private static int diagLines;
    private static long diagLastCheck = -10000L;
    private static String diagLast;
    private static int diagBudget;
    private static final Rect diagRect = new Rect();

    private static void diagLog(String line) {
        if (diagLines >= 16) return;
        diagLines++;
        android.util.Log.d("LiquidGlassNavigation", "SHORTS_DIAG2 " + line);
    }

    public static void diagShortsButtons(ViewGroup overlay, List<View> buttons) {
        if (!isPatchIncluded() || diagLines >= 16 || overlay == null) return;
        try {
            if (!overlay.isShown() || !overlay.getGlobalVisibleRect(diagRect)
                    || diagRect.height() < overlay.getHeight() / 2) return; // Neighbouring Short.
            long now = android.os.SystemClock.uptimeMillis();
            if (now - diagLastCheck < 1000L) return;
            diagLastCheck = now;
            float d = overlay.getResources().getDisplayMetrics().density;
            StringBuilder sb = new StringBuilder();
            sb.append("v2 overlay=").append(overlay.getWidth()).append('x').append(overlay.getHeight())
                    .append(" top=").append(diagRect.top).append(" ch=").append(overlay.getChildCount())
                    .append(" d=").append(d).append(" n=").append(buttons.size());
            for (View b : buttons) {
                View img = diagImage(b, 0);
                sb.append(" | ").append(b.getClass().getSimpleName()).append(' ')
                        .append(b.getWidth()).append('x').append(b.getHeight())
                        .append(" img=").append(img == null ? "none"
                                : img.getClass().getSimpleName() + " " + img.getWidth() + "x" + img.getHeight());
            }
            if (!buttons.isEmpty()) {
                // Stale buttons kept from a previous Short are detached or not shown.
                int shown = 0;
                for (View b : buttons) if (b.isAttachedToWindow() && b.isShown()) shown++;
                sb.append(" shown=").append(shown).append(" id=")
                        .append(Integer.toHexString(System.identityHashCode(buttons.get(0))));
                diagZOrder(overlay, buttons.get(0), sb);
            }
            String line = sb.toString();
            if (line.equals(diagLast)) return;
            diagLast = line;
            diagLog(line);
            if (buttons.isEmpty()) {
                // Where are the action buttons of this screen? Search the whole window,
                // right half of the screen, with the size range of an action button.
                View root = overlay.getRootView();
                diagBudget = 6;
                diagWindow(root, root, overlay, d, 0);
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static View diagImage(View v, int depth) {
        if (v instanceof ImageView) return v;
        if (depth < 8 && v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = diagImage(g.getChildAt(i), depth + 1);
                if (r != null) return r;
            }
        }
        return null;
    }

    // V12.10.4: Shorts image posts keep their action buttons under posts_content_root,
    // outside reel_player_overlay_container. Report the path from a button up to that root,
    // with the large siblings at each level, to choose where a glass layer can be drawn.
    // At most 12 lines per process, one check per second, only for a new post root.
    private static int postLines, postId = -1;
    private static long postLastCheck = -10000L;
    private static WeakReference<View> postLast = new WeakReference<>(null);
    private static int postLastCount = -1;
    private static View postFound;

    private static void postLog(String line) {
        if (postLines >= 12) return;
        postLines++;
        android.util.Log.d("LiquidGlassNavigation", "SHORTS_DIAG2 post " + line);
    }

    public static void diagPosts(View root) {
        if (!isPatchIncluded() || postLines >= 12 || root == null) return;
        try {
            long now = android.os.SystemClock.uptimeMillis();
            if (now - postLastCheck < 1000L) return;
            postLastCheck = now;
            if (postId == -1) {
                postId = root.getResources().getIdentifier("posts_content_root", "id", root.getContext().getPackageName());
            }
            if (postId == 0) return;
            postFound = null;
            diagFindPost(root, 0);
            View post = postFound;
            postFound = null;
            if (post == null) return;
            float d = post.getResources().getDisplayMetrics().density;
            post.getLocationInWindow(diagA);
            int px = diagA[0], py = diagA[1];
            List<View> found = new ArrayList<>();
            diagPostButtons(post, post, px, py, d, found, 0);
            // Report a post again once its buttons are mounted (V12.10.4 saw n=0 mid-swipe).
            if (post == postLast.get() && found.size() == postLastCount) return;
            postLast = new WeakReference<>(post);
            postLastCount = found.size();
            StringBuilder sb = new StringBuilder();
            sb.append("root=").append(post.getClass().getSimpleName()).append(' ').append(post.getWidth()).append('x')
                    .append(post.getHeight()).append(" at=").append(px).append(',').append(py).append(" n=").append(found.size());
            for (View b : found) {
                b.getLocationInWindow(diagA);
                View img = diagImage(b, 0);
                sb.append(" | ").append(b.getClass().getSimpleName()).append(' ').append(diagA[0]).append(',').append(diagA[1])
                        .append(' ').append(b.getWidth()).append('x').append(b.getHeight())
                        .append(" img=").append(img == null ? "none" : img.getClass().getSimpleName() + " " + img.getWidth() + "x" + img.getHeight());
            }
            postLog(sb.toString());
            if (found.isEmpty()) return;
            long area = (long) post.getWidth() * post.getHeight();
            View child = found.get(0);
            for (int level = 0; level < 8 && child != post && child.getParent() instanceof ViewGroup parent; level++) {
                int index = parent.indexOfChild(child);
                StringBuilder l = new StringBuilder();
                l.append("L").append(level).append(' ').append(diagName(parent)).append(' ')
                        .append(parent.getWidth()).append('x').append(parent.getHeight())
                        .append(" clip=").append(parent.getClipChildren() ? 1 : 0)
                        .append(" idx=").append(index).append('/').append(parent.getChildCount()).append(" sibs:");
                int listed = 0;
                for (int i = 0; i < parent.getChildCount() && listed < 6; i++) {
                    View c = parent.getChildAt(i);
                    if (c == child || (long) c.getWidth() * c.getHeight() * 10 < area) continue;
                    listed++;
                    l.append(' ').append(i).append('=').append(diagName(c)).append(' ')
                            .append(c.getWidth()).append('x').append(c.getHeight())
                            .append(c.getVisibility() == View.VISIBLE ? "" : " vis=" + c.getVisibility())
                            .append(c.getBackground() != null ? " bg" : "")
                            .append(c instanceof ViewGroup g ? " ch=" + g.getChildCount() : "")
                            .append(c instanceof ImageView ? " img" : "");
                }
                postLog(l.toString());
                child = parent;
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static String diagName(View v) {
        String name = v.getClass().getSimpleName();
        if (v.getId() != View.NO_ID) {
            try { name += "#" + v.getResources().getResourceEntryName(v.getId()); }
            catch (RuntimeException e) { name += "#" + Integer.toHexString(v.getId()); }
        }
        return name;
    }

    private static void diagFindPost(View v, int depth) {
        if (postFound != null || depth > 30 || v.getVisibility() != View.VISIBLE) return;
        if (v.getId() == postId && v.isShown() && v.getGlobalVisibleRect(diagRect)
                && diagRect.height() >= v.getHeight() / 2) {
            postFound = v;
            return;
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount() && postFound == null; i++) diagFindPost(g.getChildAt(i), depth + 1);
        }
    }

    // Upstream action button rules relative to the post root, except the 25% top limit:
    // the post like button was seen at 21% of the root height.
    private static void diagPostButtons(View post, View v, int px, int py, float d, List<View> found, int depth) {
        if (found.size() >= 6 || depth > 30 || v.getVisibility() != View.VISIBLE) return;
        if (v != post && (v.isClickable() || v.getContentDescription() != null)
                && v.getWidth() <= 110 * d && v.getHeight() >= 28 * d && v.getHeight() <= 140 * d) {
            v.getLocationInWindow(diagA);
            int right = diagA[0] - px + v.getWidth();
            if (right >= post.getWidth() - 48 * d && diagA[1] - py >= 0) {
                found.add(v);
                return;
            }
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) diagPostButtons(post, g.getChildAt(i), px, py, d, found, depth + 1);
        }
    }

    // V12.10.3: is anything large drawn between the glass layer and the buttons?
    private static void diagZOrder(ViewGroup overlay, View button, StringBuilder sb) {
        int layer = -1, host = -1;
        View v = button;
        while (v != null && v.getParent() != overlay)
            v = v.getParent() instanceof View p ? p : null;
        for (int i = 0; i < overlay.getChildCount(); i++) {
            View c = overlay.getChildAt(i);
            if (c instanceof ShortsLayer) layer = i;
            if (c == v) host = i;
        }
        sb.append(" z=").append(layer).append('/').append(host).append(" cov:");
        long area = (long) overlay.getWidth() * overlay.getHeight();
        for (int i = layer + 1; layer >= 0 && i < host; i++) {
            View c = overlay.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE || (long) c.getWidth() * c.getHeight() * 4 < area) continue;
            sb.append(' ').append(i).append('=').append(c.getClass().getSimpleName()).append(' ')
                    .append(c.getWidth()).append('x').append(c.getHeight())
                    .append(" a=").append(c.getAlpha()).append(c.getBackground() != null ? " bg" : "")
                    .append(c instanceof ViewGroup g ? " ch=" + g.getChildCount() : "");
        }
    }

    private static final int[] diagA = new int[2];
    private static void diagWindow(View root, View v, ViewGroup overlay, float d, int depth) {
        if (diagBudget <= 0 || diagLines >= 16 || depth > 40 || !v.isShown()) return;
        if (v.getWidth() > 0 && v.getHeight() > 0
                && (v.isClickable() || v.getContentDescription() != null)
                && v.getWidth() <= 110 * d && v.getHeight() >= 28 * d && v.getHeight() <= 140 * d) {
            v.getLocationInWindow(diagA);
            int rw = root.getWidth(), rh = root.getHeight();
            if (diagA[0] >= rw / 2 && diagA[1] >= rh / 4 && diagA[1] + v.getHeight() <= rh) {
                diagBudget--;
                StringBuilder sb = new StringBuilder("v2 cand ");
                sb.append(v.getClass().getSimpleName()).append(' ').append(diagA[0]).append(',').append(diagA[1])
                        .append(' ').append(v.getWidth()).append('x').append(v.getHeight())
                        .append(v.isClickable() ? " clk" : "").append(v.getContentDescription() != null ? " desc" : "");
                View img = diagImage(v, 0);
                sb.append(" img=").append(img == null ? "none" : img.getClass().getSimpleName() + " " + img.getWidth() + "x" + img.getHeight());
                // Ancestors with an id, nearest first; "IN_OVERLAY" if inside this overlay.
                sb.append(" path:");
                int named = 0;
                for (android.view.ViewParent p = v.getParent(); p instanceof View pv && named < 6; p = pv.getParent()) {
                    if (pv == overlay) { sb.append(" IN_OVERLAY"); break; }
                    int id = pv.getId();
                    if (id != View.NO_ID) {
                        String name;
                        try { name = pv.getResources().getResourceEntryName(id); }
                        catch (RuntimeException e) { name = Integer.toHexString(id); }
                        sb.append(' ').append(name);
                        named++;
                    }
                }
                diagLog(sb.toString());
                return; // One line per button, not for its children.
            }
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount() && diagBudget > 0; i++) diagWindow(root, g.getChildAt(i), overlay, d, depth + 1);
        }
    }
    private static int diagHideLines;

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
        if (view.getBackground() instanceof ButtonBackground background) {
            background.surface.refreshShortsLayout();
        }
    }


    /**
     * Native Shorts controls sit in a FrameLayout overlay above the video. Draw
     * behind them in that overlay, rather than clipping the lens to the icon cell.
     * The layer is noninteractive and never requests animation frames.
     */
    public static final class ShortsLayer extends View {
        private final float density;
        private final List<Target> targets = new ArrayList<>();
        private final int[] layerLocation = new int[2], location = new int[2];
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix gradientMatrix = new Matrix();
        private final LinearGradient fillGradient = new LinearGradient(0,0,1,1,
                new int[]{0x66FFFFFF,0x45151515,0x73101010,0x48FFFFFF},
                new float[]{0f,0.30f,0.76f,1f},Shader.TileMode.CLAMP);
        private final LinearGradient rimGradient = new LinearGradient(0,0,1,1,
                new int[]{0xB0FFFFFF,0x48FFFFFF,0x18FFFFFF,0x78FFFFFF},
                new float[]{0f,0.25f,0.70f,1f},Shader.TileMode.CLAMP);

        // Same proportions as the YTXTube reference (ShortsAction): a fixed circle with the
        // icon centered in it, a 3dp gap, then the count/label below the circle.
        private static final float CIRCLE_DIAMETER_DP = 38f;
        private static final float LABEL_GAP_DP = 3f;
        // Upper bound for how far the native label may be moved down to clear the circle.
        private static final float MAX_LABEL_SHIFT_DP = 10f;

        private static final class Target {
            final WeakReference<View> cell, icon;
            WeakReference<View> label = new WeakReference<>(null);
            // Label we have translated, and the translationY we applied (0 when untouched).
            WeakReference<View> shifted = new WeakReference<>(null);
            float labelOffset, iconOffset;
            float x, y, radius, opacity;
            boolean diagHidden;
            Target(View cell, View icon) {
                this.cell = new WeakReference<>(cell);
                this.icon = new WeakReference<>(icon);
            }
        }

        // Undo only our own translation; a label whose translationY was changed by the
        // app in the meantime is left alone.
        private static void releaseLabel(Target t) {
            View v = t.shifted.get();
            if (v != null && t.labelOffset != 0f && v.getTranslationY() == t.labelOffset) v.setTranslationY(0f);
            t.shifted = new WeakReference<>(null);
            t.labelOffset = 0f;
        }

        // Restore only our own icon translation, never a native animation.
        private static void releaseIcon(Target t) {
            View icon=t.icon.get();
            if(icon!=null && t.iconOffset!=0f && icon.getTranslationY()==t.iconOffset)
                icon.setTranslationY(0f);
            t.iconOffset=0f;
        }

        // The Litho icon-only wrappers are unclipped on the measured device.
        // Check the actual ancestry rather than disabling clipping globally.
        private float iconRoomAbove(View icon, View cell, float baseTop) {
            if(icon==cell || icon.isClickable() || icon.isLongClickable()) return 0f;
            View v=icon;
            for(int depth=0;v!=cell && depth<8;depth++) {
                if(!(v.getParent() instanceof ViewGroup parent)) return 0f;
                if(parent!=cell && (parent.getClipChildren() || parent.getClipToPadding())) return 0f;
                v=parent;
            }
            if(v!=cell) return 0f;
            return Math.max(0f,Math.min(7.5f*density,baseTop-cell.getPaddingTop()-density));
        }

        // Spare height the label may move into. If the parent clips children the moved
        // text would be cut off, so only its unused height is allowed there.
        private float shiftRoom(View label) {
            float cap = MAX_LABEL_SHIFT_DP * density;
            if (!(label.getParent() instanceof ViewGroup parent)) return 0f;
            return parent.getClipChildren() ? Math.max(0f, Math.min(cap, parent.getHeight() - label.getBottom())) : cap;
        }

        public ShortsLayer(ViewGroup overlay) {
            super(overlay.getContext());
            density = getResources().getDisplayMetrics().density;
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            setWillNotDraw(false);
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(Math.max(0.8f,0.85f*density));
            fill.setShader(fillGradient);
            rim.setShader(rimGradient);
            overlay.addView(this, 0, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        public void setTargets(List<View> cells, List<View> icons) {
            // Preserve the same target objects on ordinary 250ms scans.
            boolean same = cells.size() == targets.size();
            for (int i=0; same && i<cells.size(); i++)
                same = targets.get(i).cell.get()==cells.get(i) && targets.get(i).icon.get()==icons.get(i);
            if (!same) {
                for (Target t:targets) { releaseLabel(t); releaseIcon(t); }
                targets.clear();
                for (int i=0; i<cells.size() && i<8; i++)
                    targets.add(new Target(cells.get(i),icons.get(i)));
                invalidate();
            }
            for (Target t:targets) {
                View cell=t.cell.get(), icon=t.icon.get();
                if(cell==null||icon==null) continue;
                icon.getLocationInWindow(location);
                int center=location[1]+icon.getHeight()/2;
                labelBudget=48;
                nearestLabel=null;
                nearestTop=Integer.MAX_VALUE;
                findLabel(cell,icon,center);
                if(t.label.get()!=nearestLabel) {
                    releaseLabel(t);
                    t.label=new WeakReference<>(nearestLabel);
                }
                nearestLabel=null;
            }
        }

        private int labelBudget, nearestTop;
        private View nearestLabel;
        private void findLabel(View v, View icon, int center) {
            if(labelBudget--<=0||v==icon||v.getVisibility()!=View.VISIBLE) return;
            if(v instanceof ViewGroup group) {
                for(int i=0;i<group.getChildCount()&&labelBudget>0;i++) findLabel(group.getChildAt(i),icon,center);
            } else if(!(v instanceof ImageView)&&v.getWidth()>0&&v.getHeight()>0) {
                v.getLocationInWindow(location);
                if(location[1]>=center&&location[1]<nearestTop) {
                    nearestTop=location[1]; nearestLabel=v;
                }
            }
        }

        private static float visibleAlpha(View v, View ancestor) {
            float a=1f;
            while(v!=ancestor) {
                if(v==null||v.getVisibility()!=View.VISIBLE||!v.isAttachedToWindow()) return 0f;
                a*=v.getAlpha();
                if(!(v.getParent() instanceof View parent)) return 0f;
                v=parent;
            }
            return a;
        }

        public void updateGeometry() {
            if(!(getParent() instanceof ViewGroup overlay)||getWidth()<=0||getHeight()<=0) return;
            getLocationInWindow(layerLocation);
            boolean changed=false;
            for(Target t:targets) {
                View cell=t.cell.get(), icon=t.icon.get();
                float a=cell==null||icon==null?0f:visibleAlpha(icon,overlay);
                if(a<=0.01f||icon.getWidth()<=0||icon.getHeight()<=0) {
                    releaseIcon(t);
                    if(t.opacity!=0f) {t.opacity=0f;changed=true;}
                    continue;
                }
                icon.getLocationInWindow(location);
                float x=location[0]-layerLocation[0]+icon.getWidth()/2f;
                float nativeY=location[1]-layerLocation[1]+icon.getHeight()/2f;
                boolean ownsIcon=icon.getTranslationY()==t.iconOffset;
                if(!ownsIcon) t.iconOffset=0f;
                float baseY=nativeY-t.iconOffset;
                float stroke=rim.getStrokeWidth()/2f;
                float gap=LABEL_GAP_DP*density;
                // Fixed-size circle, always concentric with the native icon (the icon is
                // centered in it, like YTXTube's Box(contentAlignment = Center)).
                float want=CIRCLE_DIAMETER_DP*density/2f;
                float y=nativeY;
                float radius=Math.min(want,Math.min(
                        Math.min(x-stroke,getWidth()-x-stroke),
                        Math.min(y-stroke,getHeight()-y-stroke)));
                // Lowest y the rim's outer edge may reach before touching the label.
                // Without a usable label view, keep clear of the icon's lower edge instead
                // (the count may be drawn by Litho and cannot be moved).
                float limit=baseY+icon.getHeight()/2f+3.5f*density-gap-stroke;
                View label=t.label.get();
                boolean labelUsable=label!=null&&label.getHeight()>0&&visibleAlpha(label,cell)>0.01f;
                if(labelUsable) {
                    if(t.iconOffset!=0f) {
                        releaseIcon(t);
                        nativeY=baseY;
                        y=baseY;
                    }
                    label.getLocationInWindow(location);
                    float nowTop=location[1]-layerLocation[1];
                    float ty=label.getTranslationY();
                    // We only move a label while its translation is the one we set (or 0).
                    boolean owned=t.labelOffset==0f ? ty==0f : (t.shifted.get()==label && ty==t.labelOffset);
                    float baseTop=owned?nowTop-ty:nowTop;
                    if(baseTop>nativeY) {
                        float shift=0f;
                        if(owned) {
                            // Like YTXTube: circle, 3dp gap, then the label. Move the label down
                            // just enough for the full circle; bounded by the spare room.
                            float need=nativeY+want+stroke+gap-baseTop;
                            float room=shiftRoom(label);
                            shift=Math.max(0f,Math.min(need,room));
                            float applied=Math.abs(shift-ty)>0.5f?shift:ty;
                            if(applied!=ty) label.setTranslationY(applied);
                            t.labelOffset=applied;
                            t.shifted=applied!=0f?new WeakReference<>(label):new WeakReference<>(null);
                            shift=applied;
                        }
                        limit=baseTop+shift-gap-stroke;
                    }
                } else if(t.shifted.get()!=null) {
                    releaseLabel(t);
                }
                // Litho mounts text as drawable content rather than a child View.
                // The real device log shows 8dp above the 24dp icon, 60dp cell pitch,
                // and no label View. Keep that text untouched; lift the icon and circle
                // together using only available space above the icon in its own cell.
                float liftRoom=0f;
                if(!labelUsable && ownsIcon && cell.getClass().getName().equals("com.facebook.litho.ComponentHost")
                        && icon.getHeight()>=20f*density && icon.getHeight()<=32f*density
                        && cell.getHeight()>=58f*density) {
                    cell.getLocationInWindow(location);
                    float baseTop=baseY-icon.getHeight()/2f+layerLocation[1]-location[1];
                    liftRoom=iconRoomAbove(icon,cell,baseTop);
                    // Integral pixels avoid oscillation from getLocationInWindow rounding.
                    float need=Math.max(0f,baseY+want-limit);
                    float lift=Math.min((float)Math.ceil(need),(float)Math.floor(liftRoom));
                    float offset=-lift;
                    if(icon.getTranslationY()!=offset) icon.setTranslationY(offset);
                    t.iconOffset=offset;
                    y=baseY+offset;
                } else if(t.iconOffset!=0f) {
                    releaseIcon(t);
                    y=baseY;
                }
                radius=Math.min(want,Math.min(Math.min(x-stroke,getWidth()-x-stroke),
                        Math.min(y-stroke,getHeight()-y-stroke)));
                radius=Math.min(radius,limit-y);
                // Avoid neighbouring action labels/circles if their pitch is unusually small.
                for(Target other:targets) {
                    if(other==t) continue;
                    View otherIcon=other.icon.get();
                    if(otherIcon==null||visibleAlpha(otherIcon,overlay)<=0.01f) continue;
                    otherIcon.getLocationInWindow(location);
                    float otherY=location[1]-layerLocation[1]+otherIcon.getHeight()/2f;
                    float otherBase=otherY-(otherIcon.getTranslationY()==other.iconOffset?other.iconOffset:0f);
                    if(otherBase<baseY && baseY-otherBase<=64f*density) {
                        // For the measured 60dp Litho pitch, the preceding label occupies
                        // the area below its original center, not below the shifted icon.
                        float reserve=other.label.get()==null?32f*density:14f*density;
                        radius=Math.min(radius,Math.max(0f,y-otherBase-reserve));
                    }
                }
                if(radius<10f*density) {
                    if(!t.diagHidden && diagHideLines<6) {
                        t.diagHidden=true; diagHideLines++;
                        android.util.Log.d("LiquidGlassNavigation","SHORTS_DIAG2 hidden radius="+(radius/density)
                                +"dp limitGap="+((limit-y)/density)+"dp label="+(labelUsable?"view":"none")
                                +" icon="+icon.getWidth()+"x"+icon.getHeight()+" cell="+cell.getClass().getSimpleName()
                                +" "+cell.getWidth()+"x"+cell.getHeight());
                    }
                    a=0f;
                }
                if(t.x!=x||t.y!=y||t.radius!=radius||t.opacity!=a) {
                    t.x=x;t.y=y;t.radius=radius;t.opacity=a;changed=true;
                }
            }
            if(changed) invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            for(Target t:targets) {
                if(t.opacity<=0f||t.radius<=0f) continue;
                float diameter=2f*t.radius;
                gradientMatrix.setScale(diameter,diameter);
                gradientMatrix.postTranslate(t.x-t.radius,t.y-t.radius);
                fillGradient.setLocalMatrix(gradientMatrix);
                rimGradient.setLocalMatrix(gradientMatrix);
                int alpha=Math.round(255f*Math.min(1f,t.opacity));
                fill.setAlpha(alpha); rim.setAlpha(alpha);
                canvas.drawCircle(t.x,t.y,t.radius,fill);
                canvas.drawCircle(t.x,t.y,t.radius,rim);
            }
        }

        @Override protected void onDetachedFromWindow() {
            for (Target t:targets) { releaseLabel(t); releaseIcon(t); }
            targets.clear();
            super.onDetachedFromWindow();
        }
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
        private final int[] labelBudget = new int[1];
        private float labelTop = Float.NaN, cachedIconTop = Float.NaN;
        private int cachedHostW = -1, cachedHostH = -1, cachedIconH = -1;
        private float ownedScale = 1f;
        private WeakReference<View> shiftedLabel = new WeakReference<>(null);
        private View measuredLabel;
        private int labelCount;
        private float iconOffset, labelOffset;
        private float labelBottom;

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
            View old = anchor.get();
            if (old != null && ownedScale != 1f && old.getScaleX() == ownedScale && old.getScaleY() == ownedScale) {
                old.setScaleX(1f);
                old.setScaleY(1f);
            }
            ownedScale = 1f;
            restoreOffset(old,iconOffset);
            restoreOffset(shiftedLabel.get(),labelOffset);
            iconOffset = labelOffset = 0f;
            shiftedLabel.clear();
            anchor = new WeakReference<>(icon);
            cachedHostW = -1;
            invalidateSelf();
        }

        private static float topInHost(View child, View host) {
            float top = 0f;
            View current = child;
            while (current != host && current.getParent() instanceof View parent) {
                top += current.getTop()+current.getTranslationY()-parent.getScrollY();
                current = parent;
            }
            return current == host ? top : Float.NaN;
        }

        // Search only the recognized action cell, not the window or video hierarchy.
        // TextView labels and custom leaf label views below the icon are obstacles.
        private void findLabelTop(View child, View host, View icon, float iconCenter) {
            if (labelBudget[0]-- <= 0 || child == icon || child.getVisibility() != View.VISIBLE) return;
            if (child != host && (child instanceof TextView
                    || (!(child instanceof ViewGroup) && !(child instanceof ImageView)))) {
                float top = topInHost(child, host);
                if (child.getHeight() > 0 && child.getWidth() > 0 && top >= iconCenter) {
                    labelCount++;
                    if (Float.isNaN(labelTop) || top < labelTop) {
                        labelTop = top;
                        labelBottom = top+child.getHeight();
                        measuredLabel = child instanceof TextView ? child : null;
                    }
                }
                return;
            }
            if (child instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount() && labelBudget[0] > 0; i++)
                    findLabelTop(group.getChildAt(i), host, icon, iconCenter);
            }
        }

        private void measureLabels(View host, View icon, float top) {
            cachedHostW = host.getWidth();
            cachedHostH = host.getHeight();
            cachedIconH = icon.getHeight();
            cachedIconTop = top;
            labelTop = Float.NaN;
            measuredLabel = null;
            labelCount = 0;
            labelBudget[0] = 48;
            findLabelTop(host, host, icon, top+icon.getHeight()/2f);
        }

        private float safeBottom(View host, View icon, float top) {
            // If a Litho label is not a separate view, reserve the native icon's
            // lower edge. A circle must never be pushed down into the count.
            return Float.isNaN(labelTop) ? top+icon.getHeight()
                    : Math.min(host.getHeight(), labelTop-3f*density);
        }

        private static void restoreOffset(View v, float offset) {
            if (v != null && offset != 0f && v.getTranslationY() == offset) v.setTranslationY(0f);
        }

        // Only move a native child when we own its translation and its parent has room.
        private static float roomBelow(View v, float owned) {
            if (!(v.getParent() instanceof View parent) || v.getTranslationY() != owned) return 0f;
            return Math.max(0f,parent.getHeight()-v.getBottom());
        }

        void refreshShortsLayout() {
            if (!shorts) return;
            View host = owner.get(), icon = anchor.get();
            if (host == null || icon == null || host == icon || icon.getHeight() <= 0) return;
            float top = topInHost(icon,host);
            if (Float.isNaN(top)) return;
            float oldLabel = labelTop;
            measureLabels(host,icon,top);
            View label = measuredLabel;
            // Never retain a strong reference to a recycled child.
            measuredLabel = null;
            View previousLabel = shiftedLabel.get();
            if (previousLabel != label || labelCount != 1) {
                restoreOffset(previousLabel,labelOffset);
                labelOffset = 0f;
                shiftedLabel.clear();
            }
            if (labelCount == 1 && label != null && icon.getTranslationY() == iconOffset
                    && label.getTranslationY() == labelOffset) {
                // Allocate an icon slot and a label slot from existing vertical slack.
                // Native positions are recovered by removing only our own offsets.
                float baseTop = top-iconOffset;
                float baseCenter = baseTop+icon.getHeight()/2f;
                float baseLabel = labelTop-labelOffset;
                float baseLabelBottom = labelBottom-labelOffset;
                float stroke = Math.max(0.8f,0.85f*density)/2f;
                float desired = Math.min(22f*density,Math.min(host.getWidth()/2f-stroke,
                        (Math.min(icon.getWidth(),icon.getHeight())+16f*density)/2f));
                float labelRoom = Math.min(10f*density,Math.min(roomBelow(label,labelOffset),
                        Math.max(0f,host.getHeight()-baseLabelBottom-2f*density)));
                float iconRoom = Math.min(10f*density,roomBelow(icon,iconOffset));
                float bottomLimit = baseLabel+labelRoom-3f*density-stroke;
                float fit = Math.min(desired,Math.min(bottomLimit/2f-stroke,
                        Math.min(baseCenter+iconRoom-stroke,bottomLimit-baseCenter)));
                if (fit > 0f) {
                    float center = Math.max(baseCenter,fit+stroke);
                    float moveIcon = Math.max(0f,Math.min(iconRoom,center-baseCenter));
                    float moveLabel = Math.max(0f,Math.min(labelRoom,
                            baseCenter+moveIcon+fit+stroke+3f*density-baseLabel));
                    if (Math.abs(moveIcon-iconOffset)>0.01f) icon.setTranslationY(moveIcon);
                    if (Math.abs(moveLabel-labelOffset)>0.01f) label.setTranslationY(moveLabel);
                    iconOffset = moveIcon;
                    labelOffset = moveLabel;
                    shiftedLabel = new WeakReference<>(label);
                    top = baseTop+iconOffset;
                    measureLabels(host,icon,top);
                    measuredLabel = null;
                }
            }
            if (Float.compare(oldLabel,labelTop) != 0) invalidateSelf();
            if (icon.isClickable() || icon.isLongClickable()
                    || icon.getScaleX() != ownedScale || icon.getScaleY() != ownedScale) return;
            float iw = icon.getWidth(), ih = icon.getHeight();
            if (iw < 20f*density || ih < 20f*density || iw > 40f*density || ih > 40f*density) return;
            float cy = top+ih/2f;
            float available = Math.min(cy, safeBottom(host,icon,top)-cy);
            float scale = Math.max(1f,Math.min(1.20f,
                    Math.min(2f*available/ih,host.getWidth()/iw)));
            if (Math.abs(scale-ownedScale) > 0.01f) {
                ownedScale = scale;
                icon.setScaleX(scale);
                icon.setScaleY(scale);
            }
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
            if (shorts) {
                float top = cy-icon.getHeight()/2f;
                if (cachedHostW != host.getWidth() || cachedHostH != host.getHeight()
                        || cachedIconH != icon.getHeight() || cachedIconTop != top) {
                    measureLabels(host,icon,top);
                    measuredLabel = null;
                }
                // Keep the icon center; shrink the rim instead of clamping the
                // center downward. Include half the stroke in the clearance.
                float clearance = Math.max(0.8f,0.85f*density)/2f;
                r = Math.min(r,Math.min(Math.min(cx,w-cx),Math.min(cy,safeBottom(host,icon,top)-cy))-clearance);
                if (r <= 0f) { shape.setEmpty(); return; }
                cx += b.left;
                cy += b.top;
            } else {
                cx = Math.max(b.left+r,Math.min(b.right-r,b.left+cx));
                cy = Math.max(b.top+r,Math.min(b.bottom-r,b.top+cy));
            }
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
