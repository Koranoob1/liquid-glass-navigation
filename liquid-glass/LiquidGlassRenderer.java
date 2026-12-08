package app.morphe.extension.shared.ui.glass;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.drawable.Drawable;
import androidx.annotation.RequiresApi;

/** Original experimental renderer. Samples only the existing app glass background. */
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
            float band = max(2.0, min(radius * 0.7, halfSize.y * 0.65));
            float edge = 1.0 - smoothstep(0.0, band, abs(distance));
            float bend = min(radius * 0.30, halfSize.y * 0.24) * edge * edge;
            float2 samplePos = clamp(p - normal * bend, float2(0.5),
                                     max(float2(0.5), size - 0.5));
            return content.eval(samplePos);
        }
        """;
    private final RuntimeShader shader = new RuntimeShader(SHADER);
    private final RenderNode node = new RenderNode("LiquidGlassNavigation");
    private final RectF lastCapsule = new RectF();
    private int lastWidth, lastHeight;
    private float lastRadius = -1;

    void draw(Canvas canvas, Drawable background, Rect bounds, RectF capsule, float radius) {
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
            background.draw(recording);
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
    }
}
