/*
 * Lens SDF, circular refraction and spectral weights adapted from AndroidLiquidGlass 2.0.2
 * Copyright 2025 Kyant. Apache-2.0; see liquid-glass/LICENSE-APACHE-2.0.
 * Blur/effect reuse and subtle noise/tint inspired by Haze 2.2.0
 * Copyright 2026 Christopher Banes and the Haze project contributors, Apache-2.0.
 * Modified for Android Views and Morphe; not the original Compose library.
 */
package app.morphe.extension.shared.ui.glass;

import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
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
    // Adapted from Kyant's RoundedRectRefraction[WithDispersion]ShaderString.
    private static final String SHADER = """
        uniform shader content;
        uniform float4 capsule;
        uniform float radius;
        uniform float2 size;
        uniform float refractionHeight;
        uniform float refractionAmount;
        uniform float chromaticAberration;
        uniform float grain;
        uniform float edgeLight;
        float2 safeNormalize(float2 v) {
            return v / max(length(v), 0.0001);
        }
        float sdRoundedRect(float2 coord, float2 halfSize, float radius) {
            float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
            return length(max(cornerCoord, 0.0)) - radius
                   + min(max(cornerCoord.x, cornerCoord.y), 0.0);
        }
        float2 gradSdRoundedRect(float2 coord, float2 halfSize, float radius) {
            float2 cornerCoord = abs(coord) - (halfSize - float2(radius));
            if (cornerCoord.x >= 0.0 || cornerCoord.y >= 0.0) {
                return sign(coord) * safeNormalize(max(cornerCoord, 0.0));
            }
            float gradX = step(cornerCoord.y, cornerCoord.x);
            return sign(coord) * float2(gradX, 1.0 - gradX);
        }
        float circleMap(float x) {
            return 1.0 - sqrt(max(0.0, 1.0 - x*x));
        }
        half4 sampleContent(float2 p) {
            return content.eval(clamp(p, float2(0.5), max(float2(0.5),size-0.5)));
        }
        half4 main(float2 coord) {
            float2 halfSize = (capsule.zw - capsule.xy) * 0.5;
            float2 centeredCoord = coord - (capsule.xy + capsule.zw)*0.5;
            float sd = sdRoundedRect(centeredCoord, halfSize, radius);
            half4 color = sampleContent(coord);
            if (refractionHeight > 0.01 && -sd < refractionHeight) {
                sd = min(sd, 0.0);
                float d = circleMap(clamp(1.0 + sd/refractionHeight,0.0,1.0)) * -refractionAmount;
                float gradRadius = min(radius*1.5, min(halfSize.x,halfSize.y));
                float2 grad = safeNormalize(gradSdRoundedRect(centeredCoord,halfSize,gradRadius));
                float2 refractedCoord = coord + d*grad;
                color = sampleContent(refractedCoord);
                if (chromaticAberration > 0.001) {
                    float dispersionIntensity = chromaticAberration *
                        centeredCoord.x*centeredCoord.y/max(1.0,halfSize.x*halfSize.y);
                    float2 dispersion = d*grad*dispersionIntensity;
                    half4 red = sampleContent(refractedCoord+dispersion);
                    half4 orange = sampleContent(refractedCoord+dispersion*(2.0/3.0));
                    half4 yellow = sampleContent(refractedCoord+dispersion*(1.0/3.0));
                    half4 green = color;
                    half4 cyan = sampleContent(refractedCoord-dispersion*(1.0/3.0));
                    half4 blue = sampleContent(refractedCoord-dispersion*(2.0/3.0));
                    half4 purple = sampleContent(refractedCoord-dispersion);
                    color = half4((red.r+orange.r+yellow.r)/3.5+purple.r/7.0,
                        orange.g/7.0+(yellow.g+green.g+cyan.g)/3.5,
                        (cyan.b+blue.b+purple.b)/3.0,
                        (red.a+orange.a+yellow.a+green.a+cyan.a+blue.a+purple.a)/7.0);
                }
            }
            // A broad, directional optical bevel, distinct from a painted outline.
            // Evaluate the SDF at the original coordinate so lighting stays attached to the lens.
            float surfaceSd = sdRoundedRect(centeredCoord,halfSize,radius);
            float2 normal = gradSdRoundedRect(centeredCoord,halfSize,radius);
            float depth = max(0.0,-surfaceSd);
            float rim = exp(-depth/max(1.0,refractionHeight*0.16));
            float directional = max(0.0,dot(normal,safeNormalize(float2(-0.75,-1.0))));
            float opposite = max(0.0,dot(normal,safeNormalize(float2(0.75,1.0))));
            float spec = edgeLight*rim*(0.68*directional + 0.32*opposite);
            color.rgb = mix(color.rgb,half3(color.a),half(clamp(spec,0.0,0.55)));
            // Haze-inspired very fine, stable grain; no texture allocation or frame-dependent noise.
            float n = fract(sin(dot(floor(coord),float2(12.9898,78.233)))*43758.5453)-0.5;
            color.rgb = clamp(color.rgb + half(n*grain)*color.a, half3(0.0), half3(color.a));
            return color;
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
    boolean hasLiveSource() { return ready && rawSources; }
    private boolean rawSources;
    private float density = 1f, cachedDensity = -1f, previousProgress = -1f;
    private RenderEffect cachedBlur;
    private RenderEffect cachedVibrancy;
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
        density = target.getResources().getDisplayMetrics().density;
        final int w = bounds.width(), h = bounds.height();
        final float l = capsule.left - bounds.left, t = capsule.top - bounds.top;
        final float r = capsule.right - bounds.left, b = capsule.bottom - bounds.top;
        if (w != lastWidth || h != lastHeight || radius != lastRadius || rawSources != hasSources || cachedDensity != density
                || lastCapsule.left != l || lastCapsule.top != t
                || lastCapsule.right != r || lastCapsule.bottom != b) {
            shader.setFloatUniform("size", (float) w, (float) h);
            shader.setFloatUniform("capsule", l, t, r, b);
            shader.setFloatUniform("radius", Math.max(1f, Math.min(radius, Math.min(r-l,b-t)/2)));
            node.setPosition(0, 0, w, h);
            // Clear variant of the supplied LiquidBottomTabs lens: smaller blur, stronger optical rim.
            shader.setFloatUniform("refractionHeight", Math.min(18f*density, (b-t)*0.42f));
            shader.setFloatUniform("refractionAmount", Math.min(22f*density, (b-t)*0.48f));
            shader.setFloatUniform("chromaticAberration", 0f);
            shader.setFloatUniform("grain", 0.004f);
            shader.setFloatUniform("edgeLight", 0.33f);
            RenderEffect lens = RenderEffect.createRuntimeShaderEffect(shader, "content");
            if (hasSources) {
                // Haze-inspired effect-slot reuse; only rebuild blur for density changes.
                if (cachedBlur == null || cachedDensity != density) {
                    float blur = Math.max(1f, 2.2f*density);
                    cachedBlur = RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP);
                    ColorMatrix cm = new ColorMatrix();
                    cm.setSaturation(1.08f);
                    cachedVibrancy = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(cm));
                }
                lens = RenderEffect.createChainEffect(lens,
                        RenderEffect.createChainEffect(cachedBlur,cachedVibrancy));
            }
            cachedDensity = density;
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
            android.util.Log.i("LiquidGlassNavigation", "v5 renderer active; overlapping sources=" + sources.size());
            reported = true;
        }
        return true;
    }

    /** A second independent lens, clipped to the animated selected tab. */
    boolean drawSelection(Canvas canvas, Rect bounds, RectF rect, float radius, float progress) {
        if (!ready || !canvas.isHardwareAccelerated() || GlassBackdrop.isRecording()) return false;
        int w = bounds.width(), h = bounds.height();
        if (w <= 0 || h <= 0 || rect.isEmpty()) return false;
        if (!previousSelection.equals(rect) || radius != previousSelectionRadius
                || w != selectionW || h != selectionH || previousProgress != progress) {
            selectionShader.setFloatUniform("size", (float) w, (float) h);
            selectionShader.setFloatUniform("capsule", rect.left - bounds.left, rect.top - bounds.top,
                    rect.right - bounds.left, rect.bottom - bounds.top);
            selectionShader.setFloatUniform("radius", Math.max(1f, radius));
            selectionShader.setFloatUniform("refractionHeight", Math.min((7f+3f*progress)*density,rect.height()*0.48f));
            selectionShader.setFloatUniform("refractionAmount", (6f+8f*progress)*density);
            selectionShader.setFloatUniform("chromaticAberration", 0.15f+0.45f*progress);
            selectionShader.setFloatUniform("edgeLight", 0.22f+0.18f*progress);
            selectionShader.setFloatUniform("grain", 0f);
            previousProgress = progress;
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
