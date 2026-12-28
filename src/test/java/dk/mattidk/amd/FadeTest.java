package dk.mattidk.amd;

public class FadeTest {
    public static void main(String[] args) {
        for(int opacity=5;opacity<=45;opacity+=5) {
            for(int width=1;width<=6;width++) {
                float last=1;
                for(int i=0;i<=100;i++) {
                    float fade=FadeMath.target(width*i/100.0,width,opacity);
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
