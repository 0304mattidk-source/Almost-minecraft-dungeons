package dk.mattidk.amd;

public class FadeTest {
    public static void main(String[] args) {
        for(int fps:new int[]{20,60,144}) {
            var f=new FadeMath.Transition();
            for(int i=1;i<=fps/2;i++) {
                f.target=1;
                f.advance(1f/fps,500,15);
                if(i==fps/4 && Math.abs(f.value-.425f)>.001) throw new AssertionError("Wrong midpoint");
            }
            if(Math.abs(f.value-.85f)>.001) throw new AssertionError("Wrong final fade");
            f.advance(1f/fps,500,15);
            if(f.value<.8f || f.value>=.85f) throw new AssertionError("Jump on reverse");
            for(int i=0;i<fps;i++) f.advance(1f/fps,500,15);
            if(f.value!=0) throw new AssertionError("Opacity did not recover");
        }
        for(int opacity=5;opacity<=45;opacity+=5) {
            for(int width=1;width<=6;width++) {
                float last=1;
                for(int i=0;i<=100;i++) {
                    float fade=FadeMath.coverage(FadeMath.position(width*i/100.0,width),opacity);
                    if(fade<0 || fade>=1 || fade>last || Math.round(255*fade)>=255)
                        throw new AssertionError("Invalid coverage "+fade);
                    if(i==0 && Math.abs(1-fade-opacity*.01)>1e-6)
                        throw new AssertionError("Wrong centre opacity");
                    last=fade;
                }
                if(last!=0) throw new AssertionError("Outside edge must be opaque");
            }
        }
    }
}
