# Dejvax City Decoration — 0.2.0 ALPHA

**Public Transport Infrastructure · Minecraft Java 26.3 · Fabric**

Autobusové zastávky, terminály a dekorativní tramvajová infrastruktura.
Verze přidává **15 nových objektů** a zachovává všech 15 dekorací Urban Furniture
z 0.1.0: celkem **30 předmětů**. Modely používají měřítko **1 blok = 1 metr**.
Ostatní Dejvax mody nejsou povinnou závislostí.

## Instalace a aktualizace

1. Minecraft Java **26.3**, **Java 25**, **Fabric Loader 0.20.1 nebo novější**.
2. Do `mods` vlož **Fabric API 0.170.0+26.3** a
   `dejvax-city-decoration-0.2.0-alpha.jar` z vydání nebo `build/libs`.
3. Na multiplayeru nainstaluj mod i Fabric API na server a všechny klienty.
4. Při aktualizaci odstraň starý JAR 0.1.0; obě verze nesmí být načtené zároveň.
   ID, geometrie i světla původních 15 objektů zůstávají zachované.

Zdrojový JAR s příponou `-sources.jar` do hry nepatří.

## Novinky 0.2.0 — 15 objektů

| Objekt | ID | Výška buněk | Editovatelný text |
| --- | --- | ---: | --- |
| Český autobusový označník | `czech_bus_stop` | 2 | Ano |
| Moderní autobusový označník | `modern_bus_stop` | 2 | Ano |
| Moderní zastávkový přístřešek | `modern_bus_shelter` | 3 | — |
| Starší zastávkový přístřešek | `legacy_bus_shelter` | 3 | — |
| Zastávková lavice | `stop_bench` | 1 | — |
| Tabule jízdních řádů | `timetable_board` | 2 | Ano |
| Elektronický odjezdový panel | `departure_display` | 2 | Ano |
| Terminálové zastřešení – modul | `terminal_canopy` | 3 | — |
| Označení terminálového stanoviště | `terminal_bay_sign` | 2 | Ano |
| Tramvajový kolejnicový pás v silnici | `tram_road_track` | 1 | — |
| Sloup trolejového vedení | `catenary_pole` | 3 | — |
| Trolejové vedení – rovný díl | `overhead_wire` | 1 | — |
| Nástupištní dlažba | `platform_paving` | 1 | — |
| Nástupištní hrana s varovným pásem | `platform_edge` | 1 | — |
| Tramvajová informační tabule | `tram_information_board` | 2 | Ano |

Označníky mají původní autobusový piktogram a červený nebo modrý rám.
Moderní přístřešek má subtilní kovový rám a střechu, starší typ červený rám
a silnější betonovou střechu. Přístřešky i terminálové střechy jsou otevřené
moduly široké jeden metr: delší zastávku sestav z několika sousedních dílů.

## Název zastávky, jízdní řád a odjezdy

1. Polož označník nebo informační panel.
2. **Prázdnou rukou klikni pravým tlačítkem na libovolnou část objektu.**
3. V chatu klikni na jeden ze čtyř řádků. Připraví se příkaz s jeho obsahem.
4. Uprav text a potvrď Enter. Text se zobrazí přímo na přední straně tabule,
   uloží do světa a synchronizuje hráčům.

Každý řádek podporuje **48 znaků**, včetně češtiny. Dlouhé řádky se zmenší,
aby se vešly na tabuli. Formátovací a řídicí znaky nejsou povolené.
Elektronický panel zobrazuje jantarové texty čitelné i za tmy; neosvětluje okolí.
Jízdní řády a odjezdy jsou **ručně zadané informace**, ne živá dopravní data.

Příkazy (souřadnice základny nebo hlavy označují stejný objekt):

```text
/transport
/transport set <x> <y> <z> <1–4> <text>
/transport clear <x> <y> <z> <1–4>
```

Příklad názvu zastávky: `/transport set 10 65 20 1 Náměstí Míru`.
Příklad odjezdu: `/transport set 10 65 20 3 135 | Centrum | 14:32`.

Upravovat může hráč s oprávněním stavět v dosahu **8 bloků** v aktuální dimenzi.
Server při každé změně ověřuje celý objekt a vanilla ochranu místa; spectator
a adventure režimy úpravy neumožňují. Přímá integrace s claim mody není součástí
této verze. Text je prostý; neobsahuje spustitelné klikací příkazy.
Rozbitím tabule se její text smaže, odpadne jeden čistý předmět.

## Tramvajová trať a nástupiště

- Kolejnicový pás je celý asfaltový blok s jednou zapuštěnou kolejnicí.
  Vlož ho místo povrchového bloku silnice; jeho horní hrana je ve stejné výšce.
- Pro dvojici kolejnic polož **dva pásy vedle sebe, druhý otočený o 180°**.
  U severojižní tratě má levý díl orientaci NORTH a pravý SOUTH; u východozápadní
  tratě obdobně EAST a WEST. Kolejnice jsou od sebe **1,435 m**.
  Při pokládání se objekt obrací k hráči, protější díl tedy pokládej z opačné
  strany. Stavitel s příkazy může také nastavit `facing` přes `/setblock`.
- Koleje jsou rovné dekorativní pásy, bez fyziky jízdy, výhybek a oblouků.
- Trolejové sloupy jsou třímetrové stylizované díly. Vedení pokládej po metrech
  do stejné výškové buňky jako horní část sloupu. Otoč sloup tak, aby jeho
  příčné rameno vedlo nad trať. Vedení se dá řetězit bez podkladu a nemá kolizi.
  Po odstranění sloupu zůstane viset; neprovádí simulaci prověšení ani napájení.
  Výška trolejí je v této ALPHA zjednodušená.
- Nástupištní díly jsou **0,5 m vysoké**, hrana má žlutý varovný pás.
  Potřebují pevný podklad. Orientací vyber, na kterou stranu bude pás směřovat.

## Urban Furniture z 0.1.0 — 15 zachovaných objektů

Dřevěná a betonová lavička (`wooden_bench`, `concrete_bench`), dva koše
(`litter_bin`, `recycling_bin`), zábradlí (`railing`), dvě funkční lampy
(`street_lamp`, `modern_street_lamp`), poklop (`manhole`), patník
(`roadside_post`), ochranný sloupek (`bollard`), květináč (`planter`), stojan
na kola (`bicycle_rack`), rozvodná skříň (`electrical_cabinet`), původní
přístřešek (`bus_shelter`) a poštovní schránka (`mailbox`).

Obě lampy stále trvale svítí úrovní **15** z hlavy ve výšce tří bloků.

## Získávání a pokládání

Všechny předměty jsou v Creative nabídce **Funkční bloky** a mají české
i anglické názvy. V survivalu lze každý vyrobit v kameníku z jednoho
železného bloku. Příklad: `/give @s dejvax_city_decoration:czech_bus_stop`.

Vícedílné objekty se pokládají jedním předmětem. Vyžadují volné a suché místo
po celé výšce a pevný podklad; výjimkou je zavěšené vedení. Rozbití libovolné
části odstraní celý sloupec a v survivalu vydá jeden předmět. Odstranění
podkladu způsobí odpadnutí objektu. Písty s objekty nepohybují.

## Rozsah ALPHA

Jde o **stavbu infrastruktury**. Mod neobsahuje provoz autobusů a tramvají,
AI dopravu, odbavení, výpočet jízdních řádů, reálné odjezdy ani napájení trolejí.
Lavice nemají sezení, dekorace nemají inventáře, lampy nemají vypínače.
Přístřešky jsou otevřené bez skleněných stěn. Tabule mají čtyři řádky textu,
nikoli import kompletního jízdního řádu. Text je pouze na přední straně.

## Sestavení a kontrola

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build.ps1
```

Vyžaduje JDK 25. Skript spustí Gradle `build`: JUnit ověření textů a modelů
skutečným klientským parserem Minecraftu 26.3, serverové Fabric GameTests
a následně Python kontrolu resources, kompatibility původních dekorací
a obsahu distribučního JARu. Testovací server používá izolovaný svět
a konfigurace přijímá Minecraft EULA (`eula = true`). Testy neotevírají okno.

```powershell
python scripts/generate_assets.py
python scripts/verify_assets.py
```

Společný katalog reprodukovatelně vytváří modely, původní PNG textury, kolize,
překlady, recepty a loot tabulky. Původní objekty jsou v
`scripts/generate_assets.py`, nové v `scripts/transport_assets.py`.
Vizuální výsledek ve spuštěném klientu zatím nebyl ručně ověřen.

Soukromý repozitář: https://github.com/dejviiikk/dejvax-city-decoration

Copyright © 2026 Dejvax. Všechna práva vyhrazena.
