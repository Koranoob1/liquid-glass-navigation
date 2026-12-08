/*
 * Lens SDF, circular refraction and spectral weights adapted from AndroidLiquidGlass 2.0.2
 * Copyright 2025 Kyant. Apache-2.0; see liquid-glass/LICENSE-APACHE-2.0.
 * Blur/effect reuse and subtle noise/tint inspired by Haze 2.2.0
 * Copyright 2026 Christopher Banes and the Haze project contributors, Apache-2.0.
 * Modified for Android Views and Morphe; not the original Compose library.
 */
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
import android.os.SystemClock;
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
        uniform float edgeLight;
        uniform float darkTheme;
        uniform float tintStrength;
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
            float depth = max(0.0,-sd);
            float rimWidth = max(1.0,refractionHeight*0.18);
            // Interior pixels do not need SDF normals or optical lighting.
            bool optical = (refractionHeight > 0.01 && -sd < refractionHeight)
                    || (edgeLight > 0.0 && depth < rimWidth);
            float2 normal = float2(0.0);
            if (optical) normal = gradSdRoundedRect(centeredCoord,halfSize,radius);
            float2 refractedCoord = coord;
            float2 dispersion = float2(0.0);
            if (refractionHeight > 0.01 && -sd < refractionHeight) {
                float d = circleMap(clamp(1.0+min(sd,0.0)/refractionHeight,0.0,1.0)) * -refractionAmount;
                refractedCoord += d*normal;
                dispersion = normal*d*chromaticAberration *
                    centeredCoord.x*centeredCoord.y/max(1.0,halfSize.x*halfSize.y);
            }
            // One sample for the resting bar; two extra channel samples only during a press.
            half4 color = sampleContent(refractedCoord);
            if (chromaticAberration > 0.001 && -sd < refractionHeight) {
                color.r = min(sampleContent(refractedCoord+dispersion).r,color.a);
                color.b = min(sampleContent(refractedCoord-dispersion).b,color.a);
            }
            if (edgeLight > 0.0 && depth < rimWidth) {
                float rim = 1.0-smoothstep(0.0,rimWidth,depth);
                float directional = max(0.0,dot(normal,float2(-0.6,-0.8)));
                float opposite = max(0.0,dot(normal,float2(0.6,0.8)));
                float spec = edgeLight*rim*(0.68*directional+0.32*opposite);
                color.rgb = mix(color.rgb,half3(color.a),half(spec));
            }
            // Preserve dark or light icons against opposite-brightness images.
            // Operate on premultiplied RGB and bound all channels, including after specular lighting.
            half a = color.a;
            if (darkTheme > 0.5) {
                half peak = max(color.r,max(color.g,color.b));
                color.rgb *= min(half(1.0), half(0.46+(0.25-tintStrength)*0.22)*a/max(peak,half(0.001)));
            } else {
                half low = min(color.r,min(color.g,color.b));
                half lift = max(half(0.0),half(0.63+(tintStrength-0.25)*0.16)*a-low);
                color.rgb = min(color.rgb+lift,half3(a));
            }
            return color;
        }
        """;
    private final float blurDp, bend, shine, tint;
    LiquidGlassRenderer(float blurDp, float bend, float shine, float tint) {
        this.blurDp = blurDp;
        this.bend = bend;
        this.shine = shine;
        this.tint = tint;
    }
    private final RuntimeShader shader = new RuntimeShader(SHADER);
    private final RenderNode node = new RenderNode("LiquidGlassNavigation");
    private RenderNode selectionNode;
    private RuntimeShader selectionShader;
    private final Rect selectionCrop = new Rect();
    private final Rect previousCrop = new Rect();
    private final Path selectionClip = new Path();
    private final RectF previousSelection = new RectF();
    private float previousSelectionRadius = -1;
    private float selectionDensity = -1f;
    private boolean nativeDirty = true;
    private long lastNativeRecord = -10000L;
    private Drawable lastNativeBackground;
    private final Rect lastNativeBounds = new Rect();
    private final RectF lastNativeCapsule = new RectF();
    void invalidateNative() { nativeDirty = true; }
    private boolean ready, reported;
    boolean isReady() { return ready; }
    private boolean rawSources;
    private float density = 1f, cachedDensity = -1f, previousProgress = -1f;
    private RenderEffect cachedBlur;
    private boolean lastDark, selectionDark;
    private long lastRawRecord = Long.MIN_VALUE;
    private int lastRawX, lastRawY;
    private final RectF rawBounds = new RectF();
    void reset() { ready = false; }
    private final RectF lastCapsule = new RectF();
    private int lastWidth, lastHeight;
    private float lastRadius = -1;

    private final int[] targetLocation = new int[2];
    private final int[] sourceLocation = new int[2];
    private final Rect visible = new Rect();
    private final Rect targetVisible = new Rect();
    private final List<View> sources = new ArrayList<>();

    boolean draw(Canvas canvas, Drawable background, View target, Rect bounds, RectF capsule, float radius, boolean dark) {
        ready = false;
        if (GlassBackdrop.isRecording()) return false;
        // Reuse the native backdrop when available: never record it and the view tree together.
        // Raw sibling capture is a bounded fallback, not a second background pass.
        final long now = SystemClock.uptimeMillis();
        if (background == null) target.getLocationInWindow(targetLocation);
        boolean geometryChanged = lastRawX != targetLocation[0] || lastRawY != targetLocation[1]
                || !rawBounds.equals(capsule) || lastWidth != bounds.width() || lastHeight != bounds.height();
        boolean refreshRaw = background == null && (!rawSources || !node.hasDisplayList()
                || geometryChanged || now-lastRawRecord >= 34);
        if (background != null) sources.clear();
        else if (refreshRaw) collectSources(target);
        if (sources.isEmpty() && background == null) return false;
        final boolean hasSources = background == null;
        density = target.getResources().getDisplayMetrics().density;
        final int w = bounds.width(), h = bounds.height();
        final float l = capsule.left - bounds.left, t = capsule.top - bounds.top;
        final float r = capsule.right - bounds.left, b = capsule.bottom - bounds.top;
        if (w != lastWidth || h != lastHeight || radius != lastRadius || rawSources != hasSources || cachedDensity != density || lastDark != dark
                || lastCapsule.left != l || lastCapsule.top != t
                || lastCapsule.right != r || lastCapsule.bottom != b) {
            shader.setFloatUniform("size", (float) w, (float) h);
            shader.setFloatUniform("capsule", l, t, r, b);
            shader.setFloatUniform("radius", Math.max(1f, Math.min(radius, Math.min(r-l,b-t)/2)));
            node.setPosition(0, 0, w, h);
            // Clear variant of the supplied LiquidBottomTabs lens: smaller blur, stronger optical rim.
            shader.setFloatUniform("refractionHeight", Math.min(18f*density*bend, (b-t)*0.46f));
            shader.setFloatUniform("refractionAmount", Math.min(22f*density*bend, (b-t)*0.60f));
            shader.setFloatUniform("chromaticAberration", 0f);
            shader.setFloatUniform("edgeLight", Math.min(0.42f,0.20f*shine));
            shader.setFloatUniform("tintStrength", tint);
            shader.setFloatUniform("darkTheme", dark ? 1f : 0f);
            lastDark = dark;
            RenderEffect lens = RenderEffect.createRuntimeShaderEffect(shader, "content");
            // Native backgrounds are already blurred. Add blur only above the balanced value.
            float effectiveBlur = hasSources ? blurDp : Math.max(0f,blurDp-2.8f);
            if (effectiveBlur > 0.01f) {
                if (cachedBlur == null || cachedDensity != density || rawSources != hasSources) {
                    float blur = Math.max(0.5f, effectiveBlur*density);
                    cachedBlur = RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP);
                }
                lens = RenderEffect.createChainEffect(lens,cachedBlur);
            }
            cachedDensity = density;
            node.setRenderEffect(lens);
            rawSources = hasSources;
            lastWidth = w; lastHeight = h; lastRadius = radius;
            lastCapsule.set(l,t,r,b);
        }
        // Keep native invalidations immediate, but reuse an unchanged display list across
        // closely spaced redraws on high-refresh-rate screens. Never schedule extra frames.
        boolean refreshNative = !hasSources && (nativeDirty || lastNativeBackground != background
                || !node.hasDisplayList() || !lastNativeBounds.equals(bounds)
                || !lastNativeCapsule.equals(capsule) || now-lastNativeRecord >= 16L);
        if (hasSources || refreshNative) {
        // Raw recordings already have their own 34 ms bound; preserve it.
        if (hasSources ? refreshRaw : refreshNative) {
        RecordingCanvas recording = node.beginRecording(w,h);
        try {
            recording.translate(-bounds.left, -bounds.top);
            if (background != null) {
                // Clear before drawing so a callback during draw remains pending.
                nativeDirty = false;
                background.draw(recording);
            }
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
        if (hasSources) {
            lastRawRecord = now;
            lastRawX = targetLocation[0]; lastRawY = targetLocation[1];
            rawBounds.set(capsule);
            lastNativeBackground = null;
            nativeDirty = true;
        } else {
            lastNativeRecord = now;
            lastNativeBackground = background;
            lastNativeBounds.set(bounds);
            lastNativeCapsule.set(capsule);
        }
        }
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
            android.util.Log.i("LiquidGlassNavigation", "v8 renderer active; overlapping sources=" + sources.size());
            reported = true;
        }
        return true;
    }

    /** A second independent lens. Allocate only on interaction and process a padded tab-sized region. */
    boolean drawSelection(Canvas canvas, Rect bounds, RectF rect, float radius, float progress) {
        if (progress < 0.02f || !ready || !canvas.isHardwareAccelerated() || GlassBackdrop.isRecording()) return false;
        final int fullW = bounds.width(), fullH = bounds.height();
        if (fullW <= 0 || fullH <= 0 || rect.isEmpty()) return false;
        if (selectionNode == null) {
            selectionNode = new RenderNode("LiquidGlassSelection");
            selectionShader = new RuntimeShader(SHADER);
        }
        progress = Math.max(0.05f,Math.round(progress*20f)/20f);
        // Reserve enough source pixels for maximum refraction and chromatic displacement.
        // Keep padding constant over the press animation to avoid unnecessary size changes.
        final int pad = (int)Math.ceil(14f*density*bend*1.25f + 2f);
        selectionCrop.set((int)Math.floor(rect.left-bounds.left)-pad,
                (int)Math.floor(rect.top-bounds.top)-pad,
                (int)Math.ceil(rect.right-bounds.left)+pad,
                (int)Math.ceil(rect.bottom-bounds.top)+pad);
        if (!selectionCrop.intersect(0,0,fullW,fullH)) return false;
        final int w=selectionCrop.width(), h=selectionCrop.height();
        final boolean cropChanged=!previousCrop.equals(selectionCrop);
        if (cropChanged || !previousSelection.equals(rect) || radius != previousSelectionRadius
                || previousProgress != progress || selectionDark != lastDark || selectionDensity != density) {
            selectionShader.setFloatUniform("size",(float)w,(float)h);
            selectionShader.setFloatUniform("capsule",
                    rect.left-bounds.left-selectionCrop.left, rect.top-bounds.top-selectionCrop.top,
                    rect.right-bounds.left-selectionCrop.left, rect.bottom-bounds.top-selectionCrop.top);
            selectionShader.setFloatUniform("radius",Math.max(1f,radius));
            selectionShader.setFloatUniform("refractionHeight",Math.min((7f+3f*progress)*density*bend,rect.height()*0.48f));
            selectionShader.setFloatUniform("refractionAmount",(6f+8f*progress)*density*bend);
            selectionShader.setFloatUniform("chromaticAberration",bend>0f?0.25f*progress:0f);
            selectionShader.setFloatUniform("edgeLight",Math.min(0.42f,(0.12f+0.10f*progress)*shine));
            selectionShader.setFloatUniform("tintStrength",tint);
            selectionShader.setFloatUniform("darkTheme",lastDark?1f:0f);
            selectionDark=lastDark;
            selectionDensity=density;
            previousProgress=progress;
            selectionNode.setPosition(0,0,w,h);
            selectionNode.setRenderEffect(RenderEffect.createRuntimeShaderEffect(selectionShader,"content"));
            previousSelection.set(rect);
            previousSelectionRadius=radius;
        }
        // The nested RenderNode references the current bar display list. Re-record only
        // when its crop/translation changes, not for every press animation frame.
        if (cropChanged || !selectionNode.hasDisplayList()) {
            RecordingCanvas recording=selectionNode.beginRecording(w,h);
            try {
                recording.translate(-selectionCrop.left,-selectionCrop.top);
                recording.drawRenderNode(node);
            } finally {
                selectionNode.endRecording();
            }
            previousCrop.set(selectionCrop);
        }
        int save=canvas.save();
        try {
            selectionClip.reset();
            selectionClip.addRoundRect(rect,radius,radius,Path.Direction.CW);
            canvas.clipPath(selectionClip);
            canvas.translate(bounds.left+selectionCrop.left,bounds.top+selectionCrop.top);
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
