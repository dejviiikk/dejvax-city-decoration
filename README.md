# Dejvax City Decoration — 0.1.0 ALPHA

**Urban Furniture · Minecraft Java 26.3 · Fabric**

První sada objektů, které dodají městu realistický vzhled. Obsahuje **15 objektů**
ve 12 kategoriích. Originální pixelové textury a modely používají společné
měřítko **1 blok = 1 metr**, navazující na blokovou geometrii místních Dejvax
modů. Ostatní Dejvax mody nejsou povinnou závislostí.

## Instalace

1. Minecraft Java **26.3**, **Java 25**, **Fabric Loader 0.20.1 nebo novější**.
2. Do `mods` vlož **Fabric API 0.170.0+26.3** a
   `dejvax-city-decoration-0.1.0-alpha.jar` z `build/libs`.
3. Na multiplayeru nainstaluj mod i Fabric API na server a všechny klienty.

Zdrojový JAR s příponou `-sources.jar` do hry nepatří.

## Obsah

| Objekt | ID | Výška obsazených buněk |
| --- | --- | ---: |
| Dřevěná lavička | `wooden_bench` | 1 |
| Betonová lavička | `concrete_bench` | 1 |
| Odpadkový koš | `litter_bin` | 1 |
| Koš na tříděný odpad | `recycling_bin` | 1 |
| Městské zábradlí | `railing` | 1 |
| Klasická pouliční lampa | `street_lamp` | 3 |
| Moderní pouliční lampa | `modern_street_lamp` | 3 |
| Kanalizační poklop | `manhole` | 1 |
| Silniční patník | `roadside_post` | 1 |
| Ochranný sloupek | `bollard` | 1 |
| Městský květináč | `planter` | 1 |
| Stojan na kola | `bicycle_rack` | 1 |
| Elektrická rozvodná skříň | `electrical_cabinet` | 2 |
| Autobusový přístřešek – modul | `bus_shelter` | 3 |
| Poštovní schránka | `mailbox` | 1 |

Objekty najdeš v Creative nabídce **Funkční bloky** nebo přes vyhledávání.
Příklad příkazu: `/give @s dejvax_city_decoration:street_lamp`.
V survivalu lze každý objekt vyrobit v kameníku z jednoho železného bloku.
Názvy jsou česky a anglicky podle jazyka hry.

## Pokládání a světla

- Pravým kliknutím polož objekt na pevný podklad. Orientuje se směrem k hráči.
- Vícedílné objekty se pokládají jedním předmětem. Vyžadují volné a suché místo
  po celé výšce. Pokládání nenahrazuje pevné bloky ani kapaliny.
- Rozbití libovolné části odstraní celý sloupec a v survivalu vydá jeden předmět.
  Při odstranění podkladu objekt také odpadne. Písty s objekty nepohybují.
- Obě pouliční lampy **trvale svítí úrovní 15** z horní části. Osvětlují okolí
  prostřednictvím běžného Minecraft světelného systému; nevyžadují shader,
  redstone ani palivo.
- Přístřešek je otevřený modul široký 1 metr a vysoký přibližně 2,5 metru.
  Polož několik modulů vedle sebe a vytvoř zastávku požadované délky.
- Zábradlí je rovný modul: sousední části stejné orientace na sebe navazují.

## Rozsah ALPHA

Lavičky, koše, květináče, rozvodné skříně a schránky jsou dekorativní objekty.
Tato verze neobsahuje sezení, inventáře, elektrickou síť, automatické rohy
zábradlí, otevírání schránek, vodou zaplnitelné bloky ani vypínač lamp.
Poklop je nízký blok na povrchu, nevytváří automaticky šachtu.
Speciální integrace s claim mody není součástí ALPHA; pokládání kontroluje
vanilla oprávnění a hranici světa. Pro automatické odstranění celého sloupce
po ručním `/setblock` je potřeba aktualizace sousedních bloků.

## Sestavení a kontrola

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build.ps1
```

Skript použije `java` z PATH, spustí Gradle `build` včetně integračních Fabric
GameTests, JUnit kontrolu modelů klientským parserem Minecraftu 26.3 a pak
ověří resource vazby i obsah výsledného JARu. Testovací server
používá izolovaný svět; jeho konfigurace přijímá Minecraft EULA (`eula = true`).
Žádné testy neotevírají herní okno. Zdroje vyžadují JDK 25.

```powershell
python scripts/generate_assets.py
python scripts/verify_assets.py
```

Generátor ze společného katalogu reprodukovatelně vytváří modely, původní PNG
textury, kolize, překlady, recepty a loot tabulky. Ruční změny generovaných
souborů přepiš také v katalogu `scripts/generate_assets.py`.

Soukromý repozitář: https://github.com/dejviiikk/dejvax-city-decoration

Copyright © 2026 Dejvax. Všechna práva vyhrazena.
