# Almost Minecraft Dungeons

Et uofficielt Fabric-mod til **Minecraft Java 1.21.1** med egne bevægelses- og kamerafunktioner inspireret af Minecraft Dungeons II. Lejrens blokplaceringer er tilpasset ud fra brugerens delte lobbydata. Moddet indeholder ingen Unreal-filer, animationsklip eller lydfiler fra Dungeons II.

## Installation

1. Installer Java 21, [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 eller nyere og [Fabric API](https://modrinth.com/mod/fabric-api/versions?g=1.21.1) 0.116.1 eller nyere til Minecraft 1.21.1.
2. Hent JAR-filen fra [Releases](https://github.com/0304mattidk-source/Almost-minecraft-dungeons/releases) og læg den sammen med Fabric API i mappen `mods`.
3. I multiplayer installeres begge mods også på Fabric-serveren. Genstart spillet og serveren.

## Lejren

Lejren erstatter Minecrafts panorama på titelskærmen og i bl.a. Indstillinger, Multiplayer og Ny verden. Hovedmenuen og Singleplayer har samme tekstknapper til venstre. Sprog og tilgængelighed findes nederst til højre på startskærmen. Tryk **Singleplayer** i hovedmenuen for at starte figurens entré. Dit skin følger stien rundt om bålet til træstammen og sætter sig ved bålet. Du kan klikke med det samme eller bruge Tab og Enter.

Terrænet omkring bålet følger et udsnit på 22 × 22 felter af den delte lobbymodel. Lejrens lys, græstuer og buske bruger placeringer fra lobbyens blueprint. Kameraet følger Camera_Lobby i Menu_Spicewood. Første spillerplads, 65 planteplaceringer på terrænet og 10 træpositioner i dalen er omregnet til lejrens lokale koordinater. Moddet tegner selv blomsterne. De 19 buske har fire varianter. Kameraet viser kun de dele, som er i billedet og ikke ligger bag terrænet.

Ved stammen følger to korte græstuer placeringerne fra BP_Lobby3D. Ved stammen følger størrelse og teksturudsnit SM_GrassShort_01 og SM_GrassShort_02. Farverne ved rod og spids er omregnet fra MI_Grass_Camp. Bakkernes jordsider bruger samme farver som stien, med lys afhængigt af retningen. Græsset på bakkerne ligger lavt mod jorden. Farven skifter fra rod til spids. Materialet bruger den grønne kanal fra T_FoliageGrass_MRE til at variere glansen. Vinden bevæger spidserne, mens rødderne står stille.

Bålet belyser græs, sti og granplanker med en radius på syv blokke. Moddets egen shader bruger farven `#FFCA7D`. De tre pulsers hastigheder fortolkes som cyklusser pr. sekund. Eksponering, flimmerkurver og tågelag er tilpasset til Minecraft. Slår du shaders fra, bruges Minecrafts standardprogram til lejrens blokteksturer, og landskabet vises uden bevægelige effekter.

Fra version 0.34 er fjernbaggrundene egne Blender-renderinger. Månedalen er standard. Vælg **Vinterdal** under **Indstillinger → Lejr og effekter → Menu** for at få sne på granerne. Baggrundens kamera peger 18° ned, mens kameraet ved bålet er uændret. Minecraft tegner himmel, dis, lys og møllevinger over landskabet. De tidligere landskabsteksturer fra 0.33 er fjernet.

Genskab billederne med Blender 4.3 fra projektets rod. Kør `blender -b -t 2 -P tools/valley/render.py -- /tmp/moon 2` og derefter samme kommando med `/tmp/snow`. Kopiér de to PNG-filer til `src/main/resources/assets/almost_minecraft_dungeons/lobby/`.

Fra version 0.26 følger lejrens træer og buske med i JAR-filen. Den separate ressourcepakke fra 0.24 kan deaktiveres. Materialerne kan fortsat udskiftes via ressourcepakker. De syv modeller og fire teksturer under `assets/almost_minecraft_dungeons/camp/` er konverteret fra brugerens filer fra Minecraft Dungeons II. Projektets MIT-licens for koden dækker ikke disse tredjepartsfiler.

Bålet knitrer, og der høres lave skridt og et dæmpet knirk, når figuren sætter sig. Justér lydstyrken under Minecrafts lydindstillinger under **Omgivelser/Miljø**.

Under **Indstillinger → Lejr og effekter → Menu** kan du vælge knapper, lejrbålsbaggrund og indlæsningsskærme hver for sig. **Skin ved opstart** starter figurens entré på titelskærmen. Som standard kommer figuren først ind ved Singleplayer. Derefter bliver den i lejren, også når du går tilbage. Med Minecrafts panorama vises ingen figur.

| Valg | Funktion |
| --- | --- |
| Spil | Vis gemte verdener oven på lejren |
| Ny verden | Gå til Minecrafts skærm for en ny verden |
| Indstillinger | Åbn Minecrafts almindelige indstillinger |
| Tilbage eller Esc | Vend tilbage til hovedmenuen |

Vælg en verden under **Spil**. Brug musehjulet eller pilene ved lange lister. Under nedtællingen kan du klikke på **Annuller** nederst til venstre eller trykke **Esc** for at vende tilbage til lejren. Slå ventetiden fra under **O → Menu → Nedtælling i lejren**. **Administrer** åbner Minecrafts almindelige verdensliste til bl.a. sikkerhedskopiering. Minecrafts egne advarsler vises stadig før indlæsning.

### Søg i indstillinger

Åbn **Indstillinger** og klik i feltet øverst, eller tryk **Ctrl+F**. Søg fx efter `lyd`, `lys` eller `nedtælling`. Du kan justere mange Minecraft-valg direkte i søgeresultaterne. Enkelte valg åbner den tilhørende menu, så du stadig får Minecrafts advarsler. Brug musehjulet eller pilene til at skifte side. **Esc** rydder søgningen.

**Lejr og effekter** åbner moddets indstillinger fra hovedmenuen. Brug også **O** i en verden. Moddets sider opbygges automatisk ud fra de registrerede valg og deres kategorier.

### Dine egne indlæsningsbilleder

Klik på **Indstillinger → Lejr og effekter → Menu → Baggrunde til indlæsning → Åbn mappe**. Læg dine PNG- eller JPEG-billeder direkte i den mappe, der åbnes. Den ligger i spilprofilens `almost-minecraft-dungeons/backgrounds/`. Vælg derefter en verden i lejren. Du behøver ikke genstarte spillet.

- Vælg helst et vandret motiv i 16:9. Billedet fylder skærmen og beskæres fra midten efter behov.
- Brug højst 4096 pixels på hver led, 10 millioner pixels i alt og 32 MiB pr. billede.
- Moddet vælger blandt dine egne billeder og undgår gentagelser, når der er flere brugbare filer. Flyt dem ud af mappen for at vende tilbage til de tre indbyggede landskaber.

## Frit tredjepersonskamera

Du starter i fri tredjeperson, når du går ind i en verden. Drej musen for at se dig omkring uden at dreje en stillestående figur. Figuren vender i den retning, du går. Den lille prik over figuren viser, hvor du sigter, når du angriber, placerer blokke eller bruger et våben.

Kig helt ned for at mine lodret. Sigtet glider ind mod midten fra 66° og peger ved 90° direkte ned fra spillerens øjne. Minecrafts normale rækkevidde gælder stadig.

## Taster

| Tast | Funktion |
| --- | --- |
| V | Skift fra frit kamera til skråt kamera, dernæst oprindelig visning og tilbage til frit kamera |
| WASD | Bevæg dig i forhold til skærmen i begge modkameraer |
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

Minecraft tegner selv hotbar, liv, rustning, sult og XP. Dashmåleren viser nedkøling og markerer kort, når dash igen er klar. Den følger serverens ventetid. Justér dens placering under **Visning**.

Åbn **O** og vælg en kategori til venstre med musen eller Tab. Klik i søgefeltet eller brug Ctrl+F. Skriv f.eks. “vand” og vælg resultatet med musen eller piletasterne og Enter. Esc rydder søgningen. Træk i skyderne eller brug piletasterne. R nulstiller den aktive kategori, når søgefeltet ikke har fokus.

Under **O → Taster** kan du vælge en handling og trykke på en tast eller museknap. Esc afbryder tildelingen. En konflikt giver en advarsel og bevarer den gamle tast. Taster gemmes også i Minecrafts tastaturindstillinger. Lokale valg gemmes i `config/amd-client.properties`. Zoom og vinkler kan justeres, mens du spiller. Rulningen er synlig i tredjeperson og for andre spillere med moddet. Et dash giver ingen usårlighed.

## Scene og bevægelse i 0.13

Under **O → Scene** ændrer du seks lokale valg. Døgnfarver følger Minecrafts solopgang, middag, solnedgang og midnat. Tågebanker bevæger sig tæt ved spillerens højde og stopper ved synlige overflader. Vandfarve bygger på op til fem vandblokke under overfladen og skifter gradvist i Deep Dark. Himmelglans giver et farvet skær ved lave synsvinkler.

**Spillerzone** udvider udtoningen i området mellem kameraet og spilleren efter zoom. **Dekorationer** lader kæder og lanterner tone ud. Begge kræver **Kamera → Udton blokke**. Jord, vægge og lofter stopper kameraet som før.

Med kamp- og ledanimationer aktiveret får hver spiller sin egen bevægelsestilstand. Efter ca. 2,7 sekunders stilstand kigger figuren sig omkring. Har den et sværd, en økse eller en stridskølle, løfter den våbnet. Et registreret fald på over 2,5 blokke giver en længere landing. Det er en visuel grænse valgt til dette mod. Du kan stadig bevæge dig og angribe under landingen.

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

Brug JDK 21. Kør `./gradlew clean build` på Linux/macOS eller `gradlew.bat clean build` på Windows. Opgaven `checkDash` afprøver retninger og diagonal hastighed. `checkFade` tester synlighedsgrænser og overgangen fra centrum til kant. `checkSun` tester skyggeretning, åbninger og adskillelsen af blade og massive blokke. Opgaven `checkEffects` tester kamerabevægelse, slagserier, ringe, kølvand, bevægelsestilstande, spillerzone og døgnfarver. Den færdige JAR ligger i `build/libs/`.

MIT-licens. Projektet er uafhængigt af Mojang og Microsoft.

## Nye effekter i 0.11

- **O → Miljø** indeholder grafikprofilerne Performance, Balanced, High og Cinematic. Venstreklik går frem, højreklik går tilbage. Profilen ændrer solkvalitet, stråler, skygger, glød, skyer, jordtåge, støv, gløder, stænk, skum, bundlys og vandafstand. Derefter kan hver indstilling finjusteres. Navnet viser den sidst valgte profil. Performance slår de dyreste ekstraeffekter fra. Hovedkontakten for shaders findes stadig under Grafik.
- **O → Vand** justerer klarhed og bevægelse i normalt Minecraft-vand. Lysmønstre på bunden og bølgebevægelser bruger en lokal blokmåling og toner ud med afstanden. Skum vises kun ved vandfald. Bølger dæmpes ved bredden og omkring åkander. Højere vandafstand bevarer overfladedetaljer længere. Vandoverfladens bevægelse er visuel. Vandringene følger den oprindelige vandhøjde, så de kan svæve lidt ved kraftig bølgegang. Stænk ved vandfald opspores stikprøvevis i nærheden af spilleren. Slå Vandringe og kølvand til under Visning for stænk ved nedslag og vandfald.
- **O → Figur → Ledanimation** bøjer arme og ben på spillermodellen og tilpasser håndens greb. Animationerne supplerer Minecrafts grundbevægelser ved gang, sprint, hop, landing, spisning, våbenskift, skud og rul. Slå dem fra ved konflikter med andre spillermodeller. Kræver Kampbevægelser under Kamp.
- **O → Figur** styrer også kameraafstand ved høj fart og om natten. Rystelser ved hårde landinger og eksplosioner aftager med tiden og undertrykkes under sigte. Indstil Rystelser til 0 for at slå dem fra.
- **O → HUD** kan vise små livsbjælker over fjendtlige mobs i nærheden med fri sigtelinje fra spilleren. De er slået fra som standard. Bossbjælker har markeringer ved hvert kvart liv.

## Kamera og grafik

- **O → Effekt** styrer udjævning af kameravinkler og zoom, ekstra synsfelt ved fart, signalfarve, dashsignal og brugstips. Sæt udjævning og ekstra synsfelt til 0 for direkte kamerastyring uden moddens ekstra zoom ved fart. Minecrafts egen indstilling for synsfelteffekter skalerer også ændringen.
- **O → Kamp → Slagserie** viser et skråt hug, et baghåndsslag og et lodret hug. Næste slag skal startes inden for 22 spilticks. I luften vises et særskilt hug. Dette er visuelle variationer på spillermodellen og kræver **Kampbevægelser**. Serverens kampregler er uændrede.
- **O → Sol → Områdelys** tilpasser farver, dis og solstråler. Profilerne følger biom, himmellys og løv over spilleren. Overgange foregår løbende i begge modkameraer og i normal visning. Vælg 0 for at beholde grundlyset uden profiler.
- Vandringe og kølvand har et gitter på 8 × 8 pixels pr. blok. Farve og synlighed ændrer sig, mens bølgen breder sig.

Under **O → Visning** styrer **Faldende blade** og **Vandringe og kølvand** to separate effekter. De virker også med **Alle shaders** slået fra. Skygger findes nu under **O → Lys**.

Blade daler fra undersiden af løvblokke og hvirvler med vinden. Et spring i vand laver to voksende ringe. Svømmere ved overfladen og både trækker kølvand efter sig. Effekterne beregnes lokalt for spillere og både inden for cirka 32 blokke. De ændrer ikke vandets fysik og er beregnet til åbne vandoverflader. Strømmende vand, vandplanter og højdeforskelle kan give afbrudte bølger.

**O → Grafik → Alle shaders** styrer alle moddens shader-effekter. Slå kontakten fra for at bruge Minecrafts normale rendering og kamerakollision. Kameraet kan stadig drejes frit, og dine skyderværdier bevares.

Kameraet måler afstanden fra spilleren til terrænet langs ni linjer. Det rykker ind foran gulve, vægge og lofter, også i dagslys og ved lave vinkler. Der er ingen sort hulemaske. I snævre passager kan kameraet komme meget tæt på spilleren.

**O → Kamera → Udton blokke** lader løv og fritstående træstammer med løv ovenover tone ud hver for sig. Under **O → Kamera → Udtoning (ms)** vælger du varigheden for en fuld overgang fra 100 til 1500 ms. Standard er 500 ms i hver retning. Hvis kameraet skifter retning undervejs, fortsætter blokken fra sin nuværende synlighed. De mest gennemsigtige blokke kan passeres af musemarkøren, men Minecraft kontrollerer stadig rækkevidde og fri sigtelinje fra spilleren.

Under **O → Sol**, **O → Grafik**, **O → Lys** og **O → Visning** kan du ændre effekterne lokalt. Shaderen behandler verdenen før Minecraft tegner brugerfladen.

| Indstilling | Standard | Virkning |
| --- | --- | --- |
| Lysstyrke | 80 % | Blander Minecrafts normale terrænfarver med varme højlys, blålige skygger og lokalt lys. Vælg 0 for at slå farveeffekten fra. |
| Sollys | 85 % | Direkte lys på terrænet følger Minecrafts sol |
| Solstråler | 85 % | Stråler gennem huller og trækroner |
| Bladlys | 95 % | Uregelmæssige lyspletter under blade. Vælg 0 for ensartet løvskygge |
| Dis i luften | 55 % | Højdeafhængig dis langs synslinjen |
| Blødhed | 65 % | Bredden af overgangen fra sol til skygge. Vælg 0 for skarpe skygger |
| Solkvalitet | 2 | Vælg 1, 2 eller 3 under Lys. Højere trin bruger flere prøver til stråler og skygger |
| Dis | 45 % | Blålig dis over fjerne blokke |
| Lyskilder | 90 % | Varmt lys fra bl.a. fakler og lanterner, koldt lys fra sjælelys og havlanterner |
| Slagskygger | 85 % | Lad massive blokke dæmpe lyset lokalt |
| Blå toner | 80 % | Køligere farver væk fra spilleren |
| Lys ved fødder | 0 % | Valgfri varme på jorden ved fødderne |
| Glød | 65 % | Spreder lys fra f.eks. lanterner over omgivelserne |
| Kontaktskygge | 70 % | Bruger billedets dybde til at fremhæve hjørner og samlinger |
| Vignet | 45 % | Toner kanterne af billedet mørkere |
| Skygger | 45 % | Mørkere flader på skyggesiden af blokkene |
| Område | 3 | Bredden af området med blokudtoning |
| Synlighed | 15 % | Minimum for hvor synlig en ellers massiv blok forbliver, fra 5 til 45 % |

De ekstra lyskilder ændrer kun det gengivne terræn. De ændrer hverken spillets lysniveauer eller hvor monstre kan dukke op. Shaderen vælger op til seks nærliggende lys i et område på 24 × 24 × 24 blokke. Massive blokke kan skærme for lokale lyskilder. Ved mange lyskilder kan lyset skifte, når du går. Vand og lokale skygger deler den samme blokmåling.

Solens vinkel følger tiden i verdenen. Regn dæmper solen, og solstrålerne slukker om natten. Moddet beregner lokale skygger fra blade og massive blokke i et felt på 32 × 25 × 32 blokke omkring spilleren. To lag bladformede skygger følger træernes placering og solens retning. Bladspidserne kan rage ud i lysåbningerne. Former og placering er simuleret og følger ikke teksturpakken. Blokke uden for feltet, figurer og detaljer som hegn kaster ikke præcise solskygger. Strålerne beregnes i halv opløsning ved at følge synslinjen gennem sollys og skygge. Direkte sollys fortsætter uden for feltet, mens lokale skygger toner ud. Solstrålerne bliver synlige tæt ved forhindringer og dæmpes under åben himmel.

Lyset virker i alle kameravisninger, også i første person. Blokudtoning gælder kun for de to modkameraer. Effekterne bruger Minecrafts standardrendering og er slået fra med Sodium eller Iris. Ressourcepakker med egne terrænshadere kan give konflikter. Kister og andre separat tegnede objekter kan stadig dække figuren. Ved mange lag kan gennemsigtigheden lægge sig oven i hinanden. Udtoning og efterbehandling kan påvirke billedhastigheden. Ved lav FPS kan du sænke solkvaliteten eller slå Alle shaders fra.

Brugerfladens grafik er tegnet til moddet med udgangspunkt i brugerens skærmbilleder. Se også [den officielle præsentation](https://www.minecraft.net/en-us/about-dungeons-ii) og [opdelingen af UI-lag i Default-Dungeons](https://github.com/Faithful-Pack/Default-Dungeons/tree/dungeons-latest/Content/UI/Materials/HotBar). Ingen filer fra Default-Dungeons følger med. Kør eventuelt `node design/paint.mjs` med Inkscape og DejaVu Sans installeret for at genskabe PNG-filerne. Skriften Liberation Sans Bold følger med under SIL Open Font License i `assets/almost_minecraft_dungeons/font/license.txt`.

### Test af teksturoverførsel

Kør `./gradlew checkPixelUpload` med adgang til en skærm eller Xvfb. Testen indstiller en afvigende rækkeafstand og startposition i OpenGL, overfører løvskyggerne og sammenligner hele teksturen med originalen. Den kontrollerer også gendannelse af OpenGL-tilstanden med og uden en tilknyttet pixelbuffer.
