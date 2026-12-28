**Almost Minecraft Dungeons 0.8.0-alpha** til Minecraft Java 1.21.1

- Solstråler kræver nu skygge i nærheden. På åbne arealer er der mindre dis og mindre lys ved fødderne. Sollyset fortsætter ud over den lokale skyggegrænse.
- **O → Grafik → Alle shaders** slår moddens lyseffekter og blokudtoning fra eller til uden at nulstille dine skydere. Når kontakten er slået fra, bruger kameraet Minecrafts normale kollision.
- Lyseffekterne virker også i Minecrafts egne kameravisninger.
- I mørke huler med et loft bliver områder bag massive vægge sorte i modkameraerne. Det synlige område beregnes ud fra spillerens øjne.

Kræver Minecrafts standardrendering. Shader og blokudtoning er fortsat deaktiveret med Sodium og Iris. Huleafgrænsningen er lokal og tager udgangspunkt i massive blokke.

Udskift den gamle JAR på klient og server. Brug Java 21, Fabric Loader 0.16.14+ og Fabric API 0.116.1+ til 1.21.1.

[Installation og styring](https://github.com/0304mattidk-source/Almost-minecraft-dungeons#readme)
