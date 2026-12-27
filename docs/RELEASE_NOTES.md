# Dejvax City Decoration — 0.3.0 BETA

**Urban Infrastructure & Creative Inventory · Minecraft Java 26.3 / Fabric**

42 dekorací a samostatný **Decoration Editor** ve vlastní Creative kategorii
**Dejvax City Decoration**. Kategorie má původní ikonu editoru, logické řazení
a CZ/EN lokalizaci. Položky se již nepřidávají do vanilla kategorií a zůstávají
dostupné přes globální hledání.

## Nový obsah

12 nových dekorací: prosklený autobusový přístřešek, parková lavička,
ocelový odpadkový koš, dvojitý stojan na kola, ochranné zábradlí, reflexní
silniční sloupek, parkovací automat, závorový stojan a rameno, přístřešek pro
nákupní vozíky, LED a dvojité pouliční osvětlení. Nová světla svítí úrovní 15.
Vlastní modely a textury jsou ručně definované a reprodukovatelné bez AI.

## Grafický editor a zachování konfigurace

Použij editor na objekt nebo klikni prázdnou rukou na tabuli. V GUI uprav
název zastávky, čtyři informační řádky, barvu a natočení. Kopírovat / Vložit
přenáší rozpracovanou konfiguraci mezi kompatibilními objekty. Žádné příkazy
nejsou nutné. Server kontroluje dosah, oprávnění a souběžné úpravy.

Při běžném rozbití, odpadnutí podkladu nebo rozbití horní části tabule se
konfigurace přenese do jednoho odpadlého předmětu. Opětovné položení ji obnoví.
Creative pick-block konfiguraci kopíruje. Způsoby odstranění bez dropu nemají
předmět, ve kterém by se data zachovala.

## Kontrola aktualizací

Asynchronní kontrola kompatibilních vydání z
https://dejvax-city-building.dejvax.workers.dev/api/updates. Nejvýše jedna zpráva
za spuštění nabízí klikatelné Download update a Changelog. Automatické
kontroly lze vypnout v GUI (editor použij do vzduchu) nebo v konfiguraci
`config/dejvax-city-decoration-client.json`. HTTP neběží na herním vlákně.
Mod nestahuje ani nepřepisuje JAR; výměnu provádí hráč ručně.

## Instalace a ověření

Vyžaduje **Minecraft 26.3, Java 25, Fabric Loader 0.20.1+ a Fabric API
0.170.0+26.3**. Nahraď starý JAR distribučním 0.3.0-beta na serveru i klientech.
ID a geometrie všech 30 starších dekorací i uložené názvy zůstávají zachované.

Ověřeno: 19 JUnit testů, 8 serverových Fabric GameTests, skutečný klientský
test kreativní kategorie a globálního hledání, GUI a kopírování, restartu světa,
HTTP mimo herní vlákno a klikacích aktualizačních odkazů. Součástí vydání je
distribuční JAR a SHA256SUMS.txt. Podrobnosti jsou v README a docs/VALIDATION.md.

Závory, parkovací automaty a dopravní infrastruktura jsou dekorativní;
verze nepřidává simulaci veřejné dopravy, platby ani automatický průjezd.
