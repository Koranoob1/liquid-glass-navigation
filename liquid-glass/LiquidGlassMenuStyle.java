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
        // One-sample convex glass lens; a slightly clearer center and stronger rounded-edge bevel.
        private static final String SHADER="""
            uniform shader content;
            uniform float2 size;
            uniform float2 corners;
            uniform float edge;
            uniform float strength;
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
                float bend=t*t*(3.0-2.0*t)*strength;
                float2 sampleAt=clamp(centerSample-n*bend,float2(0.5),max(float2(0.5),size-float2(0.5)));
                return content.eval(sampleAt);
            }
            """;
        static RenderEffect effect(int w,int h,float top,float bottom,float density,RenderEffect blur){
            RuntimeShader shader=new RuntimeShader(SHADER);
            shader.setFloatUniform("size",(float)w,(float)h);
            shader.setFloatUniform("corners",Math.max(0f,top),Math.max(0f,bottom));
            shader.setFloatUniform("edge",Math.max(1f,Math.min(24f*density,Math.min(w,h)*0.30f)));
            shader.setFloatUniform("strength",Math.min(20f*density,Math.min(w,h)*0.18f));
            RenderEffect lens=RenderEffect.createRuntimeShaderEffect(shader,"content");
            return blur==null?lens:RenderEffect.createChainEffect(lens,blur);
        }
    }
    private LiquidGlassMenuStyle(){}
}
