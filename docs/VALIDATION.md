# Ověření 0.1.0 ALPHA

Prostředí: Windows, JDK 25.0.5, Minecraft 26.3, Fabric Loader 0.20.1,
Fabric API 0.170.0+26.3, Loom 1.20.2. Datum: 2026-12-27.

Příkaz: `powershell -ExecutionPolicy Bypass -File scripts/build.ps1`.

Ověřeno automaticky:

- JUnit: všechny modely světa i inventáře načte skutečný klientský deserializér
  `CuboidModel` z Minecraftu 26.3.
- Fabric GameTests: 4 projektové testy a 1 test Fabricu, celkem 5 úspěšných.
- Všech 15 předmětů lze položit přes skutečné `BlockItem.place`; správné části
  přežijí následnou validaci a mají neprázdné kolize v rozsahu vlastní buňky.
- Všech 15 receptů je přítomno ve skutečném serverovém správci receptů.
- Obě lampy mají ve světě světlo úrovně 15 u hlavy a alespoň 14 v sousedním
  vzduchu. Rozbití horní části klasické lampy odstraní sloupec a vydá jeden kus.
- Pokládání přístřešku odmítne pevný blok i vodu v horní buňce bez změny okolí.
- Odstranění podkladu přístřešku odstraní sloupec a vydá jeden předmět;
  rotace stavu odpovídá rotaci asymetrické kolize.
- Python kontrola: JSON vazby, modely, textury, hranice geometrie, oba jazyky,
  podmínka dropu základní části, existence receptů a přítomnost všech resources
  ve výsledném JARu. Testovací třídy nejsou součástí distribučního JARu.

Loot tabulky používají formát Minecraftu 26.3: `condition` s typem
`minecraft:match_block` a `state.segment = "0"`.

Vizuální vzhled ve spuštěném klientu ani společná herní relace s dalšími
Dejvax mody nebyly ručně testovány. Kontrola klientského parseru je bez okna
a nepotvrzuje vizuální výsledek na GPU. Sezení, kontejnery a redstone ovládání
nejsou součástí této verze.
