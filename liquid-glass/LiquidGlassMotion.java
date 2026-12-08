package app.morphe.extension.shared.ui.glass;

/** Frame-rate independent damped springs (semi-implicit Euler, bounded substeps). */
final class LiquidGlassMotion {
    private final Axis center=new Axis(),width=new Axis(),press=new Axis();
    private long last;
    private boolean initialized,pressed,moving;
    private float stretch;
    private static final class Axis {
        float value,velocity;
        void snap(float target){value=target;velocity=0f;}
        void step(float target,float dt,float stiffness,float damping){
            velocity+=(stiffness*(target-value)-damping*velocity)*dt;
            value+=velocity*dt;
        }
        boolean settle(float target,float posEps,float velEps){
            if(Math.abs(target-value)<=posEps&&Math.abs(velocity)<=velEps){snap(target);return true;}
            return false;
        }
    }
    void press(boolean on){pressed=on;}
    void reset(){initialized=false;pressed=false;moving=false;stretch=0f;last=0;}
    float center(){return center.value;}
    float width(){return Math.max(1f,width.value);}
    float pressValue(){return Math.max(0f,Math.min(1.12f,press.value));}
    float stretch(){return stretch;}
    boolean isMoving(){return moving;}
    void step(long now,float targetCenter,float targetWidth,float density,boolean animate){
        float targetPress=pressed?1f:0f;
        if(!initialized||!animate||now-last>250){
            center.snap(targetCenter);width.snap(targetWidth);press.snap(targetPress);
            stretch=0f;last=now;initialized=true;moving=false;return;
        }
        // Fixed-size substeps keep numerical integration stable at 60/120 Hz.
        float dt=Math.max(0f,Math.min(0.05f,(now-last)*0.001f));last=now;
        int steps=Math.max(1,(int)Math.ceil(dt/0.004f));
        float sub=dt/steps;
        for(int i=0;i<steps;i++){
            center.step(targetCenter,sub,pressed?720f:410f,pressed?44f:29f);
            width.step(targetWidth,sub,360f,28f);
            press.step(targetPress,sub,380f,29f);
        }
        boolean centerDone=center.settle(targetCenter,0.15f,3f);
        boolean widthDone=width.settle(targetWidth,0.15f,3f);
        boolean pressDone=press.settle(targetPress,0.002f,0.025f);
        stretch=Math.min(1f,Math.abs(center.velocity)/Math.max(1f,1600f*density));
        moving=!(centerDone&&widthDone&&pressDone);
    }
}
