package dk.mattidk.amd;

import java.io.*;

/** Indexed triangles in block units, Y up. Positions retain the model's pivot. */
record CampMesh(Vertex[] vertices) {
    record Vertex(float x,float y,float z,float u,float v,float light){}
    static CampMesh read(InputStream stream)throws IOException{
        var in=new DataInputStream(new BufferedInputStream(stream));
        if(in.readInt()!=0x414d4401)throw new IOException("Unknown foliage mesh");
        int count=in.readInt(),size=in.readInt();
        if(count<3 || count>65536 || size<3 || size>150000 || size%3!=0)
            throw new IOException("Invalid mesh dimensions");
        var points=new Vertex[count];
        for(int i=0;i<count;i++){
            float x=in.readFloat(),y=in.readFloat(),z=in.readFloat();
            float u=in.readFloat(),v=in.readFloat(),light=in.readFloat();
            if(!Float.isFinite(x+y+z+u+v+light) || light<0 || light>1)
                throw new IOException("Invalid vertex");
            points[i]=new Vertex(x,y,z,u,v,light);
        }
        var vertices=new Vertex[size];
        for(int i=0;i<size;i++){
            int index=in.readUnsignedShort();
            if(index>=count)throw new IOException("Missing vertex");
            vertices[i]=points[index];
        }
        return new CampMesh(vertices);
    }
}
