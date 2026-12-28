# Almost Minecraft Dungeons

Et uofficielt Fabric-mod til **Minecraft Java 1.21.1** med egne bevægelses- og kamerafunktioner inspireret af Minecraft Dungeons II. Moddet indeholder ingen grafik, animationer eller lydfiler fra Dungeons II.

## Installation

1. Installer Java 21, [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 eller nyere og [Fabric API](https://modrinth.com/mod/fabric-api/versions?g=1.21.1) 0.116.1 eller nyere til Minecraft 1.21.1.
2. Hent JAR-filen fra [Releases](https://github.com/0304mattidk-source/Almost-minecraft-dungeons/releases) og læg den sammen med Fabric API i mappen `mods`.
3. I multiplayer installeres begge mods også på Fabric-serveren. Genstart spillet og serveren.

## Taster

| Tast | Funktion |
| --- | --- |
| V | Skift mellem skråt kamera, frit tredjepersonskamera og den oprindelige visning |
| WASD | Bevæg dig i forhold til skærmen i skrå visning |
| Mus | Flyt markøren frit i skrå visning. Drej kameraet i fri visning |
| R | Dash i bevægelsesretningen eller fremad, hvis du står stille |
| ↑ / ↓ | Zoom ind og ud i de to kameratilstande |
| O | Åbn indstillinger for kamera, sigte, rulning, partikler og dashbjælke |

## Byg og kæmp med markøren

Tryk **V** for at åbne den skrå visning. Markøren følger musen i hele spilvinduet.

- Vælg en blok, peg på en synlig blokflade og højreklik for at placere. Venstreklik for at angribe eller grave. Minecrafts normale rækkevidde gælder.
- Hold højre museknap nede med bue eller trefork. Flyt markøren hen over et synligt væsen og slip, når omridset lyser. Moddet sigter mod kroppen og anslår projektilfald. Bevægelse, spredning, ladetid og forhindringer kan påvirke skuddet. Våbnene bruger Minecrafts normale regler for ammunition, holdbarhed og fortryllelser.
- Se sværdhug, buespænding, treforkkast og rulninger i tredjeperson.

## Interface

Den nye hotbar viser de ni normale pladser i midten, liv til venstre og dash til højre. Den er aktiv i alle normale kameravisninger. Lyseblå og orange streger viser rustning og sult. Den lilla bjælke viser XP.

Åbn **O** for at tilpasse kamera, effekter og interface. Klik på en fane eller tryk Tab. Træk i skyderne eller brug piletasterne til at ændre en værdi. R nulstiller den aktive fane. Esc lukker menuen. Slå **Eventyrbjælke** fra under Interface for at bruge den normale hotbar.

Du kan ændre tasterne i Minecrafts tastaturindstillinger. Lokale valg gemmes i `config/amd-client.properties`. Zoom og vinkler kan justeres, mens du spiller. Rulningen er synlig i tredjeperson og for andre spillere med moddet. Et dash giver ingen usårlighed.

## Regler for verdenen

Skriv `/amd` for at se de aktive værdier. I singleplayer kan værten ændre dem. På en dedikeret server kan OP-spillere og serverkonsollen ændre dem. Reglerne gemmes i `amd.properties` i verdensmappen.

| Kommando med standardværdi | Gyldige værdier |
| --- | --- |
| `/amd enabled 1` | 0 deaktiverer dash, 1 aktiverer det |
| `/amd cooldown 40` | 10–400 ticks. 20 ticks svarer normalt til et sekund |
| `/amd speed 115` | 40–180 i hundrededele blok pr. tick som starthastighed |
| `/amd air 0` | 0 kræver jordkontakt, 1 tillader også dash i luften |

Serveren kontrollerer ventetiden og spillerens tilstand. Dash er blokeret under flyvning, søvn, ridning og i vand eller lava.

## Byg med Gradle Wrapper

Brug JDK 21. Kør `./gradlew clean build` på Linux/macOS eller `gradlew.bat clean build` på Windows. Opgaven `checkDash` afprøver retninger og diagonal hastighed. Den færdige JAR ligger i `build/libs/`.

MIT-licens. Projektet er uafhængigt af Mojang og Microsoft.

## Kamera og grafik i 0.3

**O → Kamera → Udton blokke** er slået til som standard. I begge modkameraer toner terrænet mellem dig og kameraet ud i et blødt afgrænset felt. I feltets klare midte kan markøren pege gennem taget. Minecraft kontrollerer stadig rækkevidde og fri sigtelinje fra spilleren.

Effekten anvender Minecrafts normale terrænshadere og et fint punktmønster i overgangen. Med Sodium eller Iris bruger kameraet i stedet almindelig kamerakollision. Ressourcepakker, som erstatter shadere, kan påvirke effekten. Kister og andre separat tegnede objekter kan stadig dække figuren.

Grafikken er tegnet til moddet med udgangspunkt i brugerens skærmbilleder. Se også [den officielle præsentation](https://www.minecraft.net/en-us/about-dungeons-ii) og [opdelingen af UI-lag i Default-Dungeons](https://github.com/Faithful-Pack/Default-Dungeons/tree/dungeons-latest/Content/UI/Materials/HotBar). Ingen filer fra Default-Dungeons følger med. Kør eventuelt `node design/paint.mjs` med Inkscape og DejaVu Sans installeret for at genskabe PNG-filerne. Skriften Liberation Sans Bold følger med under SIL Open Font License i `assets/almost_minecraft_dungeons/font/license.txt`.
