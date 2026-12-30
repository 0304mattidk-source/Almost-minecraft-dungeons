package dk.mattidk.amd;

import java.nio.ByteBuffer;
import static org.lwjgl.opengl.GL32.*;

/** Minecraft's last atlas upload may have left a stride or source rectangle.
 * These are context-wide, even when uploading to another texture unit. */
final class PixelUpload implements AutoCloseable {
    private static final int[] FIELDS = {
        GL_UNPACK_ROW_LENGTH, GL_UNPACK_IMAGE_HEIGHT, GL_UNPACK_SKIP_PIXELS,
        GL_UNPACK_SKIP_ROWS, GL_UNPACK_SKIP_IMAGES, GL_UNPACK_SWAP_BYTES, GL_UNPACK_ALIGNMENT
    };
    private final int[] saved = new int[FIELDS.length];
    private final int buffer = glGetInteger(GL_PIXEL_UNPACK_BUFFER_BINDING);
    private final int unit = glGetInteger(GL_ACTIVE_TEXTURE);

    PixelUpload() {
        if (buffer != 0) glBindBuffer(GL_PIXEL_UNPACK_BUFFER, 0);
        for (int i=0; i<FIELDS.length; i++) {
            int field = FIELDS[i];
            saved[i] = glGetInteger(field);
            int packed = field == GL_UNPACK_ALIGNMENT ? 1 : 0;
            if (saved[i] != packed) glPixelStorei(field, packed);
        }
    }

    void canopy(ByteBuffer pixels) {
        int n = Canopy.SIZE;
        if (!pixels.isDirect() || pixels.remaining() != n*n*4)
            throw new IllegalArgumentException("Expected a complete RGBA canopy");
        glTexImage3D(GL_TEXTURE_2D_ARRAY,0,GL_RGBA8,n,n,1,0,GL_RGBA,GL_UNSIGNED_BYTE,0L);
        glTexSubImage3D(GL_TEXTURE_2D_ARRAY,0,0,0,0,n,n,1,GL_RGBA,GL_UNSIGNED_BYTE,pixels);
    }

    @Override public void close() {
        for (int i=0; i<FIELDS.length; i++) {
            int packed = FIELDS[i] == GL_UNPACK_ALIGNMENT ? 1 : 0;
            if (saved[i] != packed) glPixelStorei(FIELDS[i], saved[i]);
        }
        if (buffer != 0) glBindBuffer(GL_PIXEL_UNPACK_BUFFER, buffer);
        glActiveTexture(unit);
    }
}
