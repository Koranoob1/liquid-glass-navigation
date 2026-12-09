/*
 * Menu lens profile adapted from AndroidLiquidGlass 2.0.2:
 * Copyright 2025 Kyant, licensed under Apache-2.0.
 * Clear diffusion design informed by Haze 2.2.0:
 * Copyright 2026 Christopher Banes and the Haze project contributors.
 * See THIRD_PARTY.md and LICENSE-APACHE-2.0 for attribution and license.
 */
package app.morphe.extension.shared.patches.glassmenus;

import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.os.Build;
import android.os.PowerManager;
import android.view.View;
import androidx.annotation.RequiresApi;

/** Separate optional patch marker; ordinary navigation and menu behavior stay independent. */
public final class LiquidGlassMenuStyle {
    public static boolean isPatchIncluded(){return false;}

    static boolean enabled(View menu){
        if(!isPatchIncluded()||Build.VERSION.SDK_INT<33)return false;
        PowerManager pm=menu.getContext().getSystemService(PowerManager.class);
        return pm==null||(!pm.isPowerSaveMode()&&pm.getCurrentThermalStatus()<PowerManager.THERMAL_STATUS_SEVERE);
    }

    @RequiresApi(33)
    static final class Optics {
        // V11.2: shallow diffusion, circular edge refraction and analytic bevel lighting.
        private static final String SHADER="""
            uniform shader content;
            uniform float2 size;
            uniform float2 corners;
            uniform float edge;
            uniform float strength;
            uniform float bevel;
            half4 main(float2 xy){
                float2 p=xy-size*0.5;
                float r=min(p.y<0.0?corners.x:corners.y,min(size.x,size.y)*0.5);
                float2 q=abs(p)-size*0.5+r;
                float sd=length(max(q,float2(0.0)))+min(max(q.x,q.y),0.0)-r;
                if(sd>0.0)return content.eval(xy);
                // Very subtle central magnification, with the edge band handling refraction.
                float2 centerSample=xy-p*0.025;
                if(sd< -edge)return content.eval(centerSample);
                float2 n;
                if(q.x>0.0&&q.y>0.0)n=normalize(max(q,float2(0.0)))*sign(p);
                else n=q.x>q.y?float2(sign(p.x),0.0):float2(0.0,sign(p.y));
                float t=clamp(1.0+sd/edge,0.0,1.0);
                // Kyant-inspired circular lens curve, blended with a smooth
                // shoulder to keep the transition into the center continuous.
                float circular=1.0-sqrt(max(0.0,1.0-t*t));
                float shoulder=t*t*(3.0-2.0*t);
                float bend=mix(shoulder,circular,0.55)*strength;
                float2 sampleAt=clamp(centerSample-n*bend,float2(0.5),max(float2(0.5),size-float2(0.5)));
                half4 c=content.eval(sampleAt);
                // Analytic bevel: no extra backdrop sample or render pass.
                float band=1.0-smoothstep(0.0,bevel,-sd);
                float direction=dot(n,float2(-0.70710678,-0.70710678));
                float front=max(direction,0.0);
                float back=max(-direction,0.0);
                float glint=band*(0.035+0.17*front*front+0.065*back*back);
                float shade=band*(1.0-band)*0.20*back;
                c.rgb=mix(c.rgb,half3(c.a),half(glint));
                c.rgb*=half(1.0-shade);
                return c;
            }
            """;
        static RenderEffect effect(int w,int h,float top,float bottom,float density,RenderEffect blur){
            RuntimeShader shader=new RuntimeShader(SHADER);
            shader.setFloatUniform("size",(float)w,(float)h);
            shader.setFloatUniform("corners",Math.max(0f,top),Math.max(0f,bottom));
            shader.setFloatUniform("edge",Math.max(1f,Math.min(32f*density,Math.min(w,h)*0.34f)));
            shader.setFloatUniform("strength",Math.min(26f*density,Math.min(w,h)*0.22f));
            shader.setFloatUniform("bevel",Math.max(1f,Math.min(5f*density,Math.min(w,h)*0.12f)));
            RenderEffect lens=RenderEffect.createRuntimeShaderEffect(shader,"content");
            return blur==null?lens:RenderEffect.createChainEffect(lens,blur);
        }
    }
    private LiquidGlassMenuStyle(){}
}
