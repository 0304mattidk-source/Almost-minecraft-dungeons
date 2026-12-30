package dk.mattidk.amd;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL32.*;

/** Optional real-driver regression test. Requires a display (Xvfb is sufficient). */
public final class PixelUploadTest {
    public static void main(String[] args) {
        if (!glfwInit()) throw new AssertionError("GLFW unavailable");
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        long window=glfwCreateWindow(64,64,"texture test",0,0);
        if (window==0) throw new AssertionError("No OpenGL context");
        try {
            glfwMakeContextCurrent(window);
            GL.createCapabilities();
            System.out.println(glGetString(GL_RENDERER));
            test(false);
            test(true);
        } finally {
            glfwDestroyWindow(window);
            glfwTerminate();
        }
    }

    private static void test(boolean useBuffer) {
        int[] fields={GL_UNPACK_ALIGNMENT,GL_UNPACK_ROW_LENGTH,GL_UNPACK_SKIP_ROWS,
            GL_UNPACK_SKIP_PIXELS,GL_UNPACK_IMAGE_HEIGHT,GL_UNPACK_SKIP_IMAGES,GL_UNPACK_SWAP_BYTES};
        int[] values={8,576,11,3,544,1,1};
        for(int i=0;i<fields.length;i++) glPixelStorei(fields[i],values[i]);
        int pbo=useBuffer?glGenBuffers():0;
        glBindBuffer(GL_PIXEL_UNPACK_BUFFER,pbo);
        glActiveTexture(GL_TEXTURE1);
        int texture=glGenTextures();
        byte[] expected=Canopy.make();
        var input=BufferUtils.createByteBuffer(expected.length).put(expected).flip();
        try (var upload=new PixelUpload()) {
            glActiveTexture(GL_TEXTURE4);
            glBindTexture(GL_TEXTURE_2D_ARRAY,texture);
            if(glGetInteger(GL_PIXEL_UNPACK_BUFFER_BINDING)!=0)throw new AssertionError("PBO");
            for(int field:fields)if(glGetInteger(field)!=(field==GL_UNPACK_ALIGNMENT?1:0))
                throw new AssertionError("Unsafe pixel layout");
            upload.canopy(input);
            var result=BufferUtils.createByteBuffer(expected.length);
            glGetTexImage(GL_TEXTURE_2D_ARRAY,0,GL_RGBA,GL_UNSIGNED_BYTE,result);
            if(!result.equals(input))throw new AssertionError("Canopy readback differs");
        }
        for(int i=0;i<fields.length;i++)if(glGetInteger(fields[i])!=values[i])
            throw new AssertionError("Pixel state leaked");
        if(glGetInteger(GL_ACTIVE_TEXTURE)!=GL_TEXTURE1 || glGetInteger(GL_PIXEL_UNPACK_BUFFER_BINDING)!=pbo)
            throw new AssertionError("Binding leaked");
        glDeleteTextures(texture);
        if(useBuffer)glDeleteBuffers(pbo);
        if(glGetError()!=GL_NO_ERROR)throw new AssertionError("GL error");
        System.out.println("Verified "+expected.length+" bytes, state restored, PBO="+useBuffer);
    }
}
