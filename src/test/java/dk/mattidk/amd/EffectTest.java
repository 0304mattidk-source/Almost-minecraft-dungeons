package dk.mattidk.amd;

public class EffectTest {
    private static void check(boolean ok,String name) {
        if(!ok) throw new AssertionError(name);
    }
    public static void main(String[] args) {
        for(int fps:new int[]{20,60,144}) {
            float value=0;
            for(int i=0;i<fps/4;i++) value+=(1-value)*EffectMath.follow(1.0/fps,50);
            check(Math.abs(value-(1-Math.exp(-.25/.06)))<.00001,"frame-independent easing");
        }
        check(EffectMath.follow(.01,0)==1,"direct control");
        check(EffectMath.nextCut(0,12,false)==1 && EffectMath.nextCut(1,14,false)==2
              && EffectMath.nextCut(2,20,false)==0,"swing cycle");
        check(EffectMath.nextCut(1,23,false)==0 && EffectMath.nextCut(1,10,true)==0,"reset combo");
        for(int r=1;r<=26;r++) {
            for(int x=-r;x<=r;x++) {
                int z=(int)Math.round(Math.sqrt(r*r-x*x));
                check(EffectMath.ring(x,z,r)==0 && EffectMath.ring(-z,x,r)==0,"unbroken pixel ring");
            }
            check(EffectMath.ring(0,r+1,r)<0,"outside");
            if(r>2) check(EffectMath.ring(0,0,r)<0,"hollow centre");
        }
        check(EffectMath.wake(8,3,9,0,1)&&EffectMath.wake(-8,3,9,0,1),"two arms");
        check(!EffectMath.wake(0,-9,9,0,1),"no front wave");
    }
}
