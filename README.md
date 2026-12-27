# Dejvax City Decoration — 0.3.0 BETA

**Urban Infrastructure & Creative Inventory · Minecraft Java 26.3 · Fabric**

**42 dekorací a samostatný Decoration Editor**. Měřítko modelů je
**1 blok = 1 metr**. Verze zachovává ID a geometrii všech 30 dekorací z 0.2.0
i názvy zastávek uložené ve starších světech. Ostatní Dejvax mody nejsou
povinnou závislostí.

## Instalace a aktualizace

1. Minecraft Java **26.3**, **Java 25**, **Fabric Loader 0.20.1 nebo novější**.
2. Do `mods` vlož **Fabric API 0.170.0+26.3** a
   `dejvax-city-decoration-0.3.0-beta.jar` z GitHub Release nebo `build/libs`.
3. Na multiplayeru nainstaluj mod i Fabric API na server a všechny klienty.
4. Odstraň předchozí JAR tohoto modu. Více verzí nesmí být načtených zároveň.

Zdrojový JAR s příponou `-sources.jar` do hry nepatří.

## Vlastní kreativní inventář

Všechny dekorace a nástroje jsou v kategorii **Dejvax City Decoration**
s vlastní ikonou editoru. Pořadí: nástroj, informace, přístřešky, lavičky,
koše, stojany, ochranné prvky, vybavení, světla a tramvajové díly.
Mod nepřidává položky do vanilla kategorií. Všechny položky jsou nadále
dostupné v globálním Creative vyhledávání, například přes
`dejvax_city_decoration:`. Názvy a ovládání jsou česky a anglicky.

## Nový obsah 0.3.0 — 12 dekorací

| Objekt | ID |
| --- | --- |
| Prosklený autobusový přístřešek | `glass_bus_shelter` |
| Parková lavička | `park_bench` |
| Ocelový odpadkový koš | `steel_litter_bin` |
| Dvojitý stojan na kola | `double_bicycle_rack` |
| Ochranné zábradlí | `protective_railing` |
| Reflexní silniční sloupek | `reflective_bollard` |
| Parkovací automat | `parking_meter` |
| Závorový stojan | `barrier_base` |
| Rameno závory – modul | `barrier_arm` |
| Přístřešek pro nákupní vozíky | `trolley_shelter` |
| LED pouliční osvětlení | `led_street_lamp` |
| Dvojité pouliční osvětlení | `twin_street_lamp` |

Přístřešky a ramena závor jsou metrové moduly. Závora a parkovací automat
jsou dekorativní; neprovádějí platby ani automatický průjezd. Nová i původní
pouliční světla skutečně osvětlují okolí úrovní **15** z hlavy ve výšce 3 bloků.
Modely a textury jsou ručně definované a reprodukovatelné Pythonem, bez AI
generování a externích modelových balíčků.

## Decoration Editor

1. Ve vlastní Creative kategorii vyber **Editor dekorací** (`decoration_editor`).
2. Pravým tlačítkem klikni na libovolnou dekoraci. Na tabuli lze také kliknout
   prázdnou rukou. Otevře se grafický editor.
3. U tabulí uprav čtyři řádky textu. Každý podporuje **48 Unicode znaků**,
   včetně češtiny. Dlouhé řádky se zmenší, aby se vešly na tabuli.
4. Vyber barvu (původní / modrá / červená / zelená) a natočení po 90°.
5. Potvrď **Uložit**. **Zrušit** neprovede změny světa.

Barevná varianta mění kovové a lakované části. Piktogramy, reflexní pruhy,
dřevo a podobné materiály si zachovávají vlastní vzhled.

**Kopírovat** uloží rozpracovanou konfiguraci na server. U kompatibilního
objektu otevři editor a použij **Vložit**, zkontroluj výsledek a Uložit.
Tabule jsou kompatibilní mezi sebou. Ostatní objekty v rámci skupiny:
lavičky, koše, stojany, přístřešky, ochranné prvky, vybavení, světla a tramvaj.
Schránka platí pro hráče a herní připojení; po odpojení se vymaže.

Server při každé změně kontroluje dosah **8 bloků**, oprávnění stavět,
vanilla ochranu místa, celý objekt a souběžné změny. Spectator a adventure
režimy neumožňují editaci. Při souběžné změně editor odmítne přepsání;
zavři jej a otevři znovu. Přímá integrace s claim mody není součástí verze.
Žádné příkazy nejsou pro editor nutné. Staré `/transport` zůstává jako
volitelné kompatibilní rozhraní.

## Zachování konfigurace

Texty se ukládají do světa a synchronizují hráčům. Při běžném rozbití,
odpadnutí podkladu nebo rozbití horní části se konfigurace přenese do jednoho
odpadlého předmětu. Po položení se obnoví text, barva i natočení.
Creative pick-block konfiguraci kopíruje. Creative rozbití standardně
nevydává předměty. Příkazy bez dropů, ztracené item entity nebo potlačený
loot nemohou zachovat předmět, který nevznikne.

## Automatické aktualizace

Zdroj: https://dejvax-city-building.dejvax.workers.dev/api/updates

Při prvním připojení do světa proběhne jednou za spuštění klienta kontrola
metadat na samostatném vlákně. Vybere pouze vyšší semver pro tento mod,
repozitář, Minecraft a Fabric Loader. Nejvýše jedna zpráva za spuštění nabízí
klikatelné **Download update** a **Changelog**. Změny světa a opětovné
připojení limit neobnovují. Chyba sítě neblokuje hru a nevyvolá smyčku požadavků.

Nastavení otevři použitím editoru **do vzduchu** nebo tlačítkem v editoru.
Automatickou kontrolu lze vypnout a nastavení přetrvá v
`config/dejvax-city-decoration-client.json` (`updateNotifications: false`).
Tím se vypnou automatické požadavky i zprávy. Tlačítko **Zkontrolovat nyní**
umožňuje výslovnou ruční kontrolu. Server žádnou kontrolu neprovádí.
Odkazy používají standardní potvrzení Minecraftu. Mod **nestahuje ani
nepřepisuje JAR**; instalaci provádí hráč ručně.

## Zachovaný obsah 0.1.0 a 0.2.0

Urban Furniture: dřevěná a betonová lavička, dva koše, zábradlí, dvě funkční
lampy, poklop, patník, ochranný sloupek, květináč, stojan na kola, rozvodná
skříň, původní přístřešek a poštovní schránka.

Dopravní infrastruktura: český a moderní autobusový označník, moderní a starší
přístřešek, zastávková lavice, jízdní řád, elektronický odjezdový panel,
terminálová střecha a označení stanoviště, silniční kolejnicový pás,
trolejový sloup a vedení, nástupištní dlažba a hrana, tramvajová informační tabule.
Úplný katalog ID a geometrie je v `docs/catalog.json`.

Tabule a označníky mají editovatelný text na přední straně. Elektronické
panely zobrazují jantarový text i za tmy. Odjezdy a jízdní řády jsou ručně
zadané informace, ne živá dopravní data.

## Stavba a získávání

V survivalu lze každou dekoraci vyrobit v kameníku z jednoho železného bloku.
Editor má shapeless recept: papír + železný ingot + modré barvivo.
Vícedílné objekty se pokládají jedním předmětem. Vyžadují volné a suché místo
po celé výšce a pevný podklad; výjimkou jsou vedení a zavěšená ramena závor.
Rozbití libovolné části odstraní celý sloupec. Písty s objekty nepohybují.

Přístřešky a terminálové střechy se skládají z metrových modulů. Starší
varianty jsou otevřené, nový prosklený modul má zadní výplň.
Nástupištní díly jsou **0,5 m vysoké**, hrana má žlutý varovný pás.

Kolejnicový pás vlož místo povrchového bloku silnice. Dva pásy vedle sebe,
z nichž jeden je otočený o 180°, vytvoří rozchod **1,435 m**. Pro severojižní
trať použij vlevo NORTH a vpravo SOUTH; pro východozápadní EAST a WEST.
Objekty se při pokládání obracejí k hráči. Koleje jsou rovné dekorativní pásy
bez výhybek, oblouků nebo fyziky jízdy.

Trolejové sloupy jsou stylizované třímetrové díly. Vedení řetěz po metrech
v horní buňce sloupu. Nemá kolizi, nepotřebuje podklad a po odstranění sloupu
zůstává viset. Výška je zjednodušená, bez prověšení a elektrické sítě.

## Rozsah BETA

Mod slouží ke stavbě infrastruktury. Neobsahuje provoz autobusů a tramvají,
simulaci dopravy, odbavení, výpočet jízdních řádů nebo napájení trolejí.
Lavice nemají sezení, dekorace nemají inventáře a lampy nemají vypínače.
Tabule mají čtyři textové řádky, nikoli import kompletního jízdního řádu.

## Sestavení a kontrola

Vyžaduje JDK 25. Úplná kontrola včetně skutečného klienta:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build.ps1 -ClientTests
```

Bez `-ClientTests` proběhne Gradle build, JUnit a serverové testy bez okna
a následná Python kontrola. Klientský test ověřuje inventář, GUI, kopírování,
uložení světa a aktualizační odkazy. Testovací okno se před zobrazením přesune
na zjištěný vedlejší monitor a zobrazí se bez aktivace. Pokud je dostupný jen
jeden monitor, použije jej. Testovací server používá izolovaný svět
a konfigurace přijímá Minecraft EULA (`eula = true`).

```powershell
python scripts/generate_assets.py
python scripts/verify_assets.py
```

Společný katalog reprodukovatelně vytváří modely, původní PNG textury, kolize,
překlady, recepty a loot tabulky. Základ je v `scripts/generate_assets.py`,
doprava v `scripts/transport_assets.py` a novinky v `scripts/urban_assets.py`.
Podrobné ověření: `docs/VALIDATION.md`. Historie: `CHANGELOG.md`.

Soukromý repozitář: https://github.com/dejviiikk/dejvax-city-decoration

Copyright © 2026 Dejvax. Všechna práva vyhrazena.
