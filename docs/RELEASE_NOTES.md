# Dejvax City Decoration — 0.1.0 ALPHA

První vydání Urban Furniture pro **Minecraft Java 26.3 / Fabric**.

15 objektů: dvě lavičky, dva koše, zábradlí, dvě funkční pouliční lampy,
kanalizační poklop, silniční patník, ochranný sloupek, květináč, stojan na kola,
rozvodná skříň, modulární autobusový přístřešek a poštovní schránka.

- Originální modely a textury, měřítko 1 blok = 1 metr.
- Lampy trvale osvětlují okolí úrovní 15 z hlavy ve výšce 3 bloků.
- Automatické pokládání vícedílných objektů a odstranění celého sloupce.
- České i anglické názvy, Creative nabídka Funkční bloky, recepty v kameníku.
- Vyžaduje Java 25, Fabric Loader 0.20.1+ a Fabric API 0.170.0+26.3.
- Na multiplayeru patří mod i Fabric API na server a klienty.

Instalace: vlož distribuční `.jar` do složky `mods`. `SHA256SUMS.txt` obsahuje
kontrolní součet tohoto JARu.

Ověření: úspěšný Gradle build, 5 Fabric GameTests, JUnit parsování všech
modelů klientským parserem Minecraftu 26.3 a kontrola assets i distribučního JARu.
Vizuální test ve spuštěném klientu nebyl proveden.

ALPHA omezení: dekorace nemají inventáře ani sezení. Lampy nemají vypínač.
Přístřešek je otevřený modul; zábradlí nemá automatické rohy. Další podrobnosti
obsahuje README a docs/VALIDATION.md v repozitáři.
