package dk.mattidk.amd;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.FileImageInputStream;

/** Disk-only part of the loading gallery. No OpenGL calls on the decoder thread. */
record LoadingArt(String file, BufferedImage pixels) {
    private static final List<String> BUILTIN=List.of("valley","canyon","fjord");

    static LoadingArt choose(Path folder,String previous){
        var files=new ArrayList<Path>();
        try(var entries=Files.list(folder)){
            entries.filter(path->Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS))
                .filter(path->path.getFileName().toString().toLowerCase(Locale.ROOT).matches(".+\\.(png|jpe?g)"))
                .forEach(files::add);
        }catch(IOException|RuntimeException e){
            System.err.println("Cannot list camp backgrounds: "+e.getMessage());
        }
        Collections.shuffle(files);
        files.sort(Comparator.comparing(path->path.getFileName().toString().equals(previous)));
        for(Path path:files){
            try{
                if(Files.size(path)>32L*1024*1024)continue;
                try(var input=new FileImageInputStream(path.toFile())){
                    var readers=ImageIO.getImageReaders(input);
                    if(!readers.hasNext())continue;
                    var reader=readers.next();
                    try{
                        String format=reader.getFormatName();
                        if(!"PNG".equalsIgnoreCase(format) && !"JPEG".equalsIgnoreCase(format))continue;
                        reader.setInput(input,true,true);
                        int w=reader.getWidth(0),h=reader.getHeight(0);
                        if(w<1||h<1||w>4096||h>4096||(long)w*h>10_000_000)continue;
                        return new LoadingArt(path.getFileName().toString(),reader.read(0));
                    }finally{reader.dispose();}
                }
            }catch(IOException|RuntimeException e){
                System.err.println("Skipping camp background "+path.getFileName()+": "+e.getMessage());
            }
        }
        var available=new ArrayList<>(BUILTIN);
        available.remove(previous);
        Collections.shuffle(available);
        return new LoadingArt(available.getFirst(),null);
    }
}
