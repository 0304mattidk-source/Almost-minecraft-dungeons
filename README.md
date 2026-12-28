# Almost Minecraft Dungeons

Et uofficielt Fabric-mod til **Minecraft Java 1.21.1** med egne bevægelses- og kamerafunktioner inspireret af Minecraft Dungeons II. Første alfa fokuserer på styring, rulning og sigte. Moddet indeholder ingen grafik, animationer eller lydfiler fra Dungeons II.

## Installation

1. Installer Java 21, [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 eller nyere og [Fabric API](https://modrinth.com/mod/fabric-api/versions?g=1.21.1) 0.116.1 eller nyere til Minecraft 1.21.1.
2. Hent JAR-filen fra [Releases](https://github.com/0304mattidk-source/Almost-minecraft-dungeons/releases) og læg den sammen med Fabric API i mappen `mods`.
3. I multiplayer installeres begge mods også på Fabric-serveren. Genstart spillet og serveren.

## Taster

| Tast | Funktion |
| --- | --- |
| V | Skift mellem skråt kamera, frit tredjepersonskamera og den oprindelige visning |
| WASD | Bevæg dig i forhold til skærmen i skrå visning |
| Mus | Drej figuren mod den gyldne markør i skrå visning. Drej kameraet i fri visning |
| R | Dash i bevægelsesretningen eller fremad, hvis du står stille |
| ↑ / ↓ | Zoom ind og ud i de to kameratilstande |
| O | Åbn indstillinger for kamera, sigte, rulning, partikler og dashbjælke |

Vælg først den retning, du vil se banen fra, og tryk V. I skrå visning styrer markøren den vandrette sigteretning. Højdevinklen vælges i menuen under **Sigte**. Markøren er en retningsviser og vælger ikke en bestemt blok. Brug frit kamera til præcis lodret sigtning. Minecraft håndterer stadig rækkevidde og kollisioner.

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
