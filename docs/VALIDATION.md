# Ověření 0.2.0 ALPHA

Windows, JDK 25.0.5, Minecraft 26.3, Fabric Loader 0.20.1,
Fabric API 0.170.0+26.3, Loom 1.20.2. Datum: 2026-12-27.

Příkaz: `powershell -ExecutionPolicy Bypass -File scripts/build.ps1`.

## Automatické kontroly

- JUnit parsuje všechny world i inventory modely skutečným klientským
  deserializérem `CuboidModel` Minecraftu 26.3.
- JUnit ověřuje češtinu, Unicode limit 48 znaků, prázdné řádky,
  odmítnutí řídicích a formátovacích znaků a platné výchozí texty tabulí.
- Fabric GameTests: 7 projektových testů + 1 test Fabricu, celkem 8.
- Všech 30 předmětů se pokládá přes `BlockItem.place`, části přežijí následnou
  validaci, mají geometrii uvnitř buňky a server načte všech 30 receptů.
- Původní lampy reálně šíří světlo úrovně 15 / 14. Horní část nemá loot;
  rozbití horní části odstraní celý sloupec a vydá právě jeden předmět.
- Přístřešek odmítne překážku a vodu v horní buňce. Po odstranění podkladu
  odpadne s jedním dropem; asymetrická kolize se otáčí se stavem.
- Název označníku s českými znaky přežije skutečnou serializaci block entity
  a `BlockEntity.loadStatic`; update tag obsahuje text pro klienty.
  Základna nemá duplicitní data. Rozbití hlavy odstraní data i sloupec.
- Editorové příkazy mění text z blízkosti, odmítají spectator režim, vzdálenost
  nad 8 bloků a příliš dlouhý text; smazání vybraného řádku funguje.
- Vedení přežije bez podkladu a nemá kolizi. Povrch kolejového dílu je přesně
  ve výšce jednoho bloku; geometrie dvojice protilehlých pásů má rozchod 1,435 m.
- Python kontroluje všechna JSON data, modelové vazby, textury, bounds,
  překlady, recepty, podmínky dropu a distribuční JAR.
- SHA256 geometrie a světelných flagů 15 původních objektů odpovídá 0.1.0:
  `a1eff8112959ef4f62e5e0c523155bea6dfc4a228e9f485c55fd942c1042fe8b`.

## Meze ověření

Vizuální vzhled modelů a vykreslení textu na GPU ve spuštěném klientu nebyly
ručně ověřeny. Test klientského parseru je bez okna. Serverové testy potvrzují
serializaci a update data, nikoli síťovou relaci dvou skutečných klientů.
Společný běh s dalšími Dejvax mody a s claim mody nebyl testován. Ověření
zachování starých objektů porovnává registry ids a geometrická data, nejde
o migrační test konkrétního existujícího hráčského světa.
