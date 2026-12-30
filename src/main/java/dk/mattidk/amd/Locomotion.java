package dk.mattidk.amd;

/** Visual timeline only. Gameplay and network state are never advanced here. */
final class Locomotion {
    enum Phase { IDLE, LOOK, MOVE, TAKEOFF, RISE, FALL, LAND, HEAVY }
    Phase phase=Phase.IDLE;
    private float fromAir,fromRun,fromLook,runTarget,drop;
    private int ticks,blendTicks;
    private boolean airborne;

    static float ease(float x){
        x=Math.clamp(x,0f,1f);
        return x*x*(3-2*x);
    }
    private float mix(float from,float to,float dt){
        return from+(to-from)*ease((blendTicks+dt)/4);
    }
    float air(float dt){return mix(fromAir,airborne?1:0,dt);}
    float run(float dt){return mix(fromRun,runTarget,dt);}
    float look(float dt){return mix(fromLook,phase==Phase.LOOK?1:0,dt);}
    float time(float dt){return (ticks+dt)*.05f;}
    float landing(float dt){
        if(phase!=Phase.LAND && phase!=Phase.HEAVY)return 0;
        boolean hard=phase==Phase.HEAVY;
        float t=time(dt)/(hard?.733f:.30f);
        return (hard?.98f:.54f)*ease(t*6)*(1-ease((t-.16f)/.84f));
    }

    void update(boolean air,boolean ground,float vertical,float fall,boolean moving,boolean sprint,boolean busy){
        ticks++;
        blendTicks++;
        Phase next=phase;
        if(air){
            drop=Math.max(drop,fall);
            if(!airborne)next=vertical>.02f?Phase.TAKEOFF:Phase.FALL;
            else if(vertical<-.025f)next=Phase.FALL;
            else if(ticks>=8 && phase==Phase.TAKEOFF)next=Phase.RISE;
        }else{
            if(ground && airborne)next=drop>2.5f?Phase.HEAVY:Phase.LAND;
            else if(!ground || !(phase==Phase.LAND && ticks<6 || phase==Phase.HEAVY && ticks<15)){
                if(moving || busy || !ground)next=Phase.MOVE;
                else if(phase==Phase.IDLE && ticks>=54)next=Phase.LOOK;
                else if(phase!=Phase.LOOK || ticks>=67)next=Phase.IDLE;
            }
            drop=0;
        }
        float target=moving && sprint?1:0;
        if(air!=airborne || target!=runTarget || (phase==Phase.LOOK)!=(next==Phase.LOOK)){
            fromAir=air(0);fromRun=run(0);fromLook=look(0);
            blendTicks=0;
        }
        if(next!=phase)ticks=0;
        phase=next; airborne=air; runTarget=target;
    }
}
