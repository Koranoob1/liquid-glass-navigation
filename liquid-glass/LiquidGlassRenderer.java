package app.morphe.extension.shared.ui.glass;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.SurfaceView;
import android.view.TextureView;
import java.util.ArrayList;
import java.util.List;
import androidx.annotation.RequiresApi;

/** Original experimental renderer. Samples the native glass or safe, overlapping sibling content. */
@RequiresApi(33)
final class LiquidGlassRenderer {
    private static final String SHADER = """
        uniform shader content;
        uniform float4 capsule;
        uniform float radius;
        uniform float2 size;
        half4 main(float2 p) {
            float2 center = (capsule.xy + capsule.zw) * 0.5;
            float2 halfSize = (capsule.zw - capsule.xy) * 0.5;
            float2 delta = p - center;
            float2 q = abs(delta) - max(halfSize - radius, float2(0.0));
            float2 outside = max(q, float2(0.0));
            float distance = length(outside) + min(max(q.x, q.y), 0.0) - radius;
            float2 normal = sign(delta) * outside;
            if (length(normal) < 0.001) {
                normal = q.x > q.y ? float2(sign(delta.x), 0.0)
                                   : float2(0.0, sign(delta.y));
            }
            normal = normal / max(length(normal), 0.001);
            float band = max(2.0, min(radius * 0.95, halfSize.y * 0.9));
            float edge = 1.0 - smoothstep(0.0, band, abs(distance));
            float bend = min(radius * 0.72, halfSize.y * 0.60) * edge * edge;
            float2 samplePos = clamp(p - normal * bend, float2(0.5),
                                     max(float2(0.5), size - 0.5));
            half4 c = content.eval(samplePos);
            half4 red = content.eval(clamp(samplePos - normal * edge * 1.6, float2(0.5), size - 0.5));
            half4 blue = content.eval(clamp(samplePos + normal * edge * 1.6, float2(0.5), size - 0.5));
            return half4(min(red.r, c.a), c.g, min(blue.b, c.a), c.a);
        }
        """;
    private final RuntimeShader shader = new RuntimeShader(SHADER);
    private final RenderNode node = new RenderNode("LiquidGlassNavigation");
    private final RectF lastCapsule = new RectF();
    private int lastWidth, lastHeight;
    private float lastRadius = -1;

    private final int[] targetLocation = new int[2];
    private final int[] sourceLocation = new int[2];
    private final Rect visible = new Rect();
    private final Rect targetVisible = new Rect();
    private final List<View> sources = new ArrayList<>();

    boolean draw(Canvas canvas, Drawable background, View target, Rect bounds, RectF capsule, float radius) {
        if (GlassBackdrop.isRecording()) return false;
        // Do not draw the target, its ancestors, or sibling video surfaces. Prefer real content
        // behind the capsule when it exists; otherwise keep the native drawable.
        collectSources(target);
        if (sources.isEmpty() && background == null) return false;
        final int w = bounds.width(), h = bounds.height();
        final float l = capsule.left - bounds.left, t = capsule.top - bounds.top;
        final float r = capsule.right - bounds.left, b = capsule.bottom - bounds.top;
        if (w != lastWidth || h != lastHeight || radius != lastRadius
                || lastCapsule.left != l || lastCapsule.top != t
                || lastCapsule.right != r || lastCapsule.bottom != b) {
            shader.setFloatUniform("size", (float) w, (float) h);
            shader.setFloatUniform("capsule", l, t, r, b);
            shader.setFloatUniform("radius", Math.max(1f, Math.min(radius, Math.min(r-l,b-t)/2)));
            node.setPosition(0, 0, w, h);
            node.setRenderEffect(RenderEffect.createRuntimeShaderEffect(shader, "content"));
            lastWidth = w; lastHeight = h; lastRadius = radius;
            lastCapsule.set(l,t,r,b);
        }
        RecordingCanvas recording = node.beginRecording(w,h);
        try {
            recording.translate(-bounds.left, -bounds.top);
            if (background != null) background.draw(recording);
            if (!sources.isEmpty()) {
                target.getLocationInWindow(targetLocation);
                for (View source : sources) {
                    source.getLocationInWindow(sourceLocation);
                    int save = recording.save();
                    try {
                        recording.translate(sourceLocation[0] - targetLocation[0],
                                            sourceLocation[1] - targetLocation[1]);
                        recording.translate(-source.getScrollX(), -source.getScrollY());
                        GlassBackdrop.drawWithoutSurfaceViews(recording, source);
                    } finally {
                        recording.restoreToCount(save);
                    }
                }
            }
        } finally {
            node.endRecording();
        }
        int save = canvas.save();
        try {
            canvas.translate(bounds.left,bounds.top);
            canvas.drawRenderNode(node);
        } finally {
            canvas.restoreToCount(save);
        }
        return true;
    }

    private void collectSources(View target) {
        sources.clear();
        if (!target.getGlobalVisibleRect(targetVisible)) return;
        // Traverse from the outermost relevant parent to the target. Only earlier siblings
        // intersecting the target's visible area are considered; never record an ancestor.
        collectEarlierSiblings(target, 0);
    }

    private void collectEarlierSiblings(View branch, int depth) {
        if (depth >= 12 || !(branch.getParent() instanceof ViewGroup group)) return;
        collectEarlierSiblings(group, depth + 1);
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == branch) break;
            if (sources.size() >= 12) break;
            if (child instanceof SurfaceView || child instanceof TextureView
                    || !child.isShown() || child.getAlpha() <= 0
                    || child.getZ() > branch.getZ()
                    || !child.getGlobalVisibleRect(visible)
                    || !Rect.intersects(visible, targetVisible)) continue;
            sources.add(child);
        }
    }
}
