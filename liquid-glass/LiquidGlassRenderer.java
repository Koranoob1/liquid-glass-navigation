package app.morphe.extension.shared.ui.glass;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Path;
import android.graphics.Shader;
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
        uniform float lensStrength;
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
            float band = max(2.0, min(radius * 1.2, halfSize.y * 0.98));
            float edge = 1.0 - smoothstep(0.0, band, abs(distance));
            // Circular cross-section: maximum displacement near the rim, smooth at the center.
            float bend = band * lensStrength * (1.0 - sqrt(max(0.0, 1.0 - edge * edge)));
            float2 samplePos = clamp(center + delta * (1.0 - 0.09 * lensStrength) - normal * bend, float2(0.5),
                                     max(float2(0.5), size - 0.5));
            half4 c = content.eval(samplePos);
            half4 red = content.eval(clamp(samplePos - normal * edge * 2.0 * lensStrength, float2(0.5), size - 0.5));
            half4 blue = content.eval(clamp(samplePos + normal * edge * 2.0 * lensStrength, float2(0.5), size - 0.5));
            return half4(min(red.r, c.a), c.g, min(blue.b, c.a), c.a);
        }
        """;
    private final RuntimeShader shader = new RuntimeShader(SHADER);
    private final RenderNode node = new RenderNode("LiquidGlassNavigation");
    private final RenderNode selectionNode = new RenderNode("LiquidGlassSelection");
    private final RuntimeShader selectionShader = new RuntimeShader(SHADER);
    private final Path selectionClip = new Path();
    private final RectF previousSelection = new RectF();
    private float previousSelectionRadius = -1;
    private int selectionW, selectionH;
    private boolean ready, reported;
    private boolean rawSources;
    void reset() { ready = false; }
    private final RectF lastCapsule = new RectF();
    private int lastWidth, lastHeight;
    private float lastRadius = -1;

    private final int[] targetLocation = new int[2];
    private final int[] sourceLocation = new int[2];
    private final Rect visible = new Rect();
    private final Rect targetVisible = new Rect();
    private final List<View> sources = new ArrayList<>();

    boolean draw(Canvas canvas, Drawable background, View target, Rect bounds, RectF capsule, float radius) {
        ready = false;
        if (GlassBackdrop.isRecording()) return false;
        // Do not draw the target, its ancestors, or sibling video surfaces. Prefer real content
        // behind the capsule when it exists; otherwise keep the native drawable.
        collectSources(target);
        if (sources.isEmpty() && background == null) return false;
        final boolean hasSources = !sources.isEmpty();
        final int w = bounds.width(), h = bounds.height();
        final float l = capsule.left - bounds.left, t = capsule.top - bounds.top;
        final float r = capsule.right - bounds.left, b = capsule.bottom - bounds.top;
        if (w != lastWidth || h != lastHeight || radius != lastRadius || rawSources != hasSources
                || lastCapsule.left != l || lastCapsule.top != t
                || lastCapsule.right != r || lastCapsule.bottom != b) {
            shader.setFloatUniform("size", (float) w, (float) h);
            shader.setFloatUniform("capsule", l, t, r, b);
            shader.setFloatUniform("radius", Math.max(1f, Math.min(radius, Math.min(r-l,b-t)/2)));
            node.setPosition(0, 0, w, h);
            shader.setFloatUniform("lensStrength", 0.95f);
            RenderEffect lens = RenderEffect.createRuntimeShaderEffect(shader, "content");
            // A low blur preserves edge detail; the native background is already blurred.
            if (hasSources) {
                float blur = Math.max(1f, target.getResources().getDisplayMetrics().density * 2f);
                lens = RenderEffect.createChainEffect(lens,
                        RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP));
            }
            node.setRenderEffect(lens);
            rawSources = hasSources;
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
        ready = true;
        if (!reported) {
            android.util.Log.i("LiquidGlassNavigation", "v3 renderer active; overlapping sources=" + sources.size());
            reported = true;
        }
        return true;
    }

    /** A second independent lens, clipped to the animated selected tab. */
    boolean drawSelection(Canvas canvas, Rect bounds, RectF rect, float radius) {
        if (!ready || !canvas.isHardwareAccelerated() || GlassBackdrop.isRecording()) return false;
        int w = bounds.width(), h = bounds.height();
        if (w <= 0 || h <= 0 || rect.isEmpty()) return false;
        if (!previousSelection.equals(rect) || radius != previousSelectionRadius
                || w != selectionW || h != selectionH) {
            selectionShader.setFloatUniform("size", (float) w, (float) h);
            selectionShader.setFloatUniform("capsule", rect.left - bounds.left, rect.top - bounds.top,
                    rect.right - bounds.left, rect.bottom - bounds.top);
            selectionShader.setFloatUniform("radius", Math.max(1f, radius));
            selectionShader.setFloatUniform("lensStrength", 1.25f);
            selectionNode.setPosition(0, 0, w, h);
            selectionNode.setRenderEffect(RenderEffect.createRuntimeShaderEffect(selectionShader, "content"));
            previousSelection.set(rect);
            previousSelectionRadius = radius;
            selectionW = w;
            selectionH = h;
        }
        RecordingCanvas recording = selectionNode.beginRecording(w, h);
        try {
            recording.drawRenderNode(node);
        } finally {
            selectionNode.endRecording();
        }
        int save = canvas.save();
        try {
            selectionClip.reset();
            selectionClip.addRoundRect(rect, radius, radius, Path.Direction.CW);
            canvas.clipPath(selectionClip);
            canvas.translate(bounds.left, bounds.top);
            canvas.drawRenderNode(selectionNode);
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
