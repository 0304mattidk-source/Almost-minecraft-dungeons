**Almost Minecraft Dungeons 0.13.1-alpha** til Fabric 1.21.1

Denne version retter en mulig læsning uden for teksturdata ved åbning af en verden. Fejlen blev rapporteret i AMD's OpenGL-driver under indlæsning af løvskygger. Moddet sætter nu selv rækkeafstand, startposition og bufferbinding under overførslen og gendanner de tidligere værdier bagefter. Løvskygger og de øvrige funktioner fra 0.13.0 er bevaret.

Luk Minecraft, fjern den tidligere Almost Minecraft Dungeons-JAR fra profilens `mods`-mappe og læg den nye JAR i stedet. Du kan beholde verden og indstillinger. Rettelsen er på klientsiden.

Hvis spillet stadig lukker, kan du sætte `SHADERS=0` i profilens `config/amd-client.properties` før næste start for at springe moddets skyggeteksturer over. Gem den nye crashlog til fejlsøgning.

[Installation og styring](https://github.com/0304mattidk-source/Almost-minecraft-dungeons#readme)
