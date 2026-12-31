/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE.
 * The lens is adapted from Kyant0/AndroidLiquidGlass (Apache License 2.0), see THIRD_PARTY.md. That it only shows while
 * the bar is held, and bends what is outside of it inwards, follows southstar21dev/southstar21-patches (GPLv3).
 */
package app.morphe.extension.shared.ui.glass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.util.ArrayList;
import java.util.List;

/**
 * V12.69: the pill of the selected tab while the bar is held, as a drop of clear glass over the bar and its icons.
 * It is a little taller than the bar, so it is in the overlay of the parent, above the clip of the bar.
 * Nothing is drawn or recorded for it while the bar is not held.
 */
@RequiresApi(33)
final class LiquidGlassDrop extends Drawable {
    /** How far the drop is out of the bar, how wide the bent edge is, and how far it bends. In density pixels. */
    static final float OUT = 5f;
    private static final float BAND = 11f, BEND = 15f;
    /** How far apart the colors are at the edge. */
    private static final float COLORS = 0.45f;
    /** How far around the bar the page has to be known, in density pixels. */
    static final float REACH = OUT + BEND * (1f + COLORS) + 3f;

    private static final String SHADER = LiquidGlassLook.SHADER + """
        uniform shader content;
        uniform float2 center;
        uniform float2 halfSize;
        uniform float radius;
        uniform float band;
        uniform float bend;
        uniform float colors;
        uniform float shown;
        uniform float light;
        uniform float dp;
        half4 main(float2 coord) {
            float2 c = coord - center;
            float2 corner = abs(c) - (halfSize - float2(radius));
            float sd = length(max(corner, 0.0)) - radius + min(max(corner.x, corner.y), 0.0);
            float coverage = clamp(0.5 - sd, 0.0, 1.0);
            if (coverage <= 0.0) return half4(0.0);
            float depth = max(0.0, -sd);
            // The direction to the edge, from a larger radius, so it does not jump where the round ends begin.
            float soft = min(radius*1.5, min(halfSize.x, halfSize.y));
            float2 k = abs(c) - (halfSize - float2(soft));
            float2 n = k.x >= 0.0 || k.y >= 0.0 ? max(k, 0.0) : (k.x > k.y ? float2(1.0, 0.0) : float2(0.0, 1.0));
            n = sign(c)*n/max(length(n), 0.0001);
            half4 color;
            if (depth >= band) {
                color = content.eval(coord);
            } else {
                float x = 1.0 - depth/band;
                float2 d = n*bend*(1.0 - sqrt(max(0.0, 1.0 - x*x)));
                float2 split = d*colors*(c.x*c.y)/(halfSize.x*halfSize.y);
                half4 a = content.eval(coord + d + split);
                half4 b = content.eval(coord + d + split*0.5);
                half4 m = content.eval(coord + d);
                half4 e = content.eval(coord + d - split*0.5);
                half4 f = content.eval(coord + d - split);
                color = half4((2.0*a.r + b.r)/3.0, (b.g + 2.0*m.g + e.g)/4.0, (e.b + 2.0*f.b)/3.0,
                    (a.a + b.a + m.a + e.a + f.a)/5.0);
            }
            // A soft shade just inside, so the drop is round, and the edge of the other glass.
            float shade = 0.22*shown*exp(-depth/(3.5*dp));
            color.rgb *= half(1.0 - shade);
            float edge = darkEdge(depth, n, dp)*light*shown;
            float3 lit = float3(color.rgb) + edge*(float3(EDGE*1.6) + EDGE_COLOR*float3(color.rgb));
            color.a = half(clamp(max(float(color.a), edge*EDGE*1.6), 0.0, 1.0));
            color.rgb = min(half3(lit), half3(color.a));
            return color*half(coverage);
        }
        """;

    private final View bar;
    private final RenderNode node = new RenderNode("LiquidGlassDrop");
    private final RuntimeShader shader = new RuntimeShader(SHADER);
    private final Paint film = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ViewGroup parent;
    /** The layouts that no longer cut the drop off while it is seen. */
    private final List<ViewGroup> opened = new ArrayList<>();
    private boolean seen;

    LiquidGlassDrop(View bar) {
        this.bar = bar;
        film.setColor(Color.WHITE);
    }

    /** Before the bar is drawn: a drop can be drawn from now on. */
    void prepare() {
        if (parent == bar.getParent() || !(bar.getParent() instanceof ViewGroup group)) return;
        remove();
        parent = group;
        setBounds(0, 0, group.getWidth(), group.getHeight());
        // Stays there. It only refers to the node, which is empty while there is no drop.
        group.getOverlay().add(this);
    }

    void remove() {
        hide();
        if (parent != null) parent.getOverlay().remove(this);
        parent = null;
    }

    boolean canDraw() {
        return parent != null && parent == bar.getParent();
    }

    /**
     * @param rect  The drop, in the coordinates of the bar.
     * @param shown From 0, the resting pill, to 1.
     * @param alpha That of the white film in the drop.
     * @param page  What is behind the bar and around it, or null.
     * @param body  The bar without its buttons.
     */
    void update(RectF rect, float shown, float alpha, float light, float density, @Nullable RenderNode page,
                float pageLeft, float pageTop, RenderNode body) {
        if (!seen) open(rect);
        seen = true;
        final float bend = BEND * density * shown, band = BAND * density;
        final int pad = (int) Math.ceil(bend * (1f + COLORS) + 2f * density);
        final int left = (int) Math.floor(rect.left) - pad, top = (int) Math.floor(rect.top) - pad;
        final int width = (int) Math.ceil(rect.right) + pad - left, height = (int) Math.ceil(rect.bottom) + pad - top;
        final float radius = Math.min(rect.width(), rect.height()) / 2f;
        shader.setFloatUniform("center", rect.centerX() - left, rect.centerY() - top);
        shader.setFloatUniform("halfSize", rect.width() / 2f, rect.height() / 2f);
        shader.setFloatUniform("radius", radius);
        shader.setFloatUniform("band", Math.min(band, radius));
        shader.setFloatUniform("bend", bend);
        shader.setFloatUniform("colors", COLORS);
        shader.setFloatUniform("shown", shown);
        shader.setFloatUniform("light", light);
        shader.setFloatUniform("dp", density);
        node.setRenderEffect(RenderEffect.createRuntimeShaderEffect(shader, "content"));
        final int x = Math.round(bar.getX()) - parent.getScrollX(), y = Math.round(bar.getY()) - parent.getScrollY();
        node.setPosition(x + left, y + top, x + left + width, y + top + height);

        RecordingCanvas canvas = node.beginRecording(width, height);
        try {
            canvas.translate(-left, -top);
            if (page != null) {
                canvas.translate(pageLeft, pageTop);
                canvas.drawRenderNode(page);
                canvas.translate(-pageLeft, -pageTop);
            }
            canvas.drawRenderNode(body);
            film.setAlpha(Math.round(alpha));
            canvas.drawRoundRect(rect, radius, radius, film);
            if (bar instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    View child = group.getChildAt(i);
                    if (child.getVisibility() != View.VISIBLE || child.getAlpha() <= 0f) continue;
                    final int save = canvas.save();
                    canvas.translate(child.getX() - group.getScrollX() - child.getScrollX(),
                            child.getY() - group.getScrollY() - child.getScrollY());
                    GlassBackdrop.drawWithoutSurfaceViews(canvas, child);
                    canvas.restoreToCount(save);
                }
            }
        } finally {
            node.endRecording();
        }
    }

    void hide() {
        if (!seen) return;
        seen = false;
        node.setRenderEffect(null);
        node.discardDisplayList();
        for (ViewGroup group : opened) group.setClipChildren(true);
        opened.clear();
    }

    /** The layouts above cut off what is out of their bounds, and so the top of the drop. */
    private void open(RectF rect) {
        View view = parent;
        float top = bar.getY() + rect.top - 2 * OUT * bar.getResources().getDisplayMetrics().density;
        for (int i = 0; i < 4 && top < 0 && view.getParent() instanceof ViewGroup above; i++) {
            if (above.getClipChildren()) {
                above.setClipChildren(false);
                opened.add(above);
            }
            top += view.getY() - above.getScrollY();
            view = above;
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        if (canvas.isHardwareAccelerated()) canvas.drawRenderNode(node);
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
