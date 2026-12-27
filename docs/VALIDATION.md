# Ověření 0.3.0 BETA

Windows, JDK 25.0.5, Minecraft 26.3, Fabric Loader 0.20.1,
Fabric API 0.170.0+26.3, Loom 1.20.2.

Úplný příkaz: `powershell -ExecutionPolicy Bypass -File scripts/build.ps1 -ClientTests`.
Testy používají izolované světy. Testovací klient má vlastní mixin, který
vytvoří okno skryté, přesune je na zjištěný vedlejší monitor a poté je zobrazí
bez aktivace. Mixin se nepřibaluje do distribučního JARu.

## JUnit — 19 testů

- 1 test parsování všech world a inventory modelů skutečným klientským
  parserem `CuboidModel` Minecraftu 26.3.
- 3 testy češtiny, Unicode limitu, neplatného textu a výchozích řádků.
- 8 testů katalogu aktualizací: semver a prerelease pořadí, Minecraft / loader
  / prostředí, vlastní mod a repozitář, neplatná metadata a bezpečné HTTPS odkazy.
- 5 testů limitu jedné kontroly a zprávy za spuštění, vypnutí, chyb a nastavení.
- 2 testy skutečného HTTP transportu na lokálním serveru: úspěch, HTTP chyby,
  odmítnutí redirectu a odpovědí nad 1 MiB, nedostupný server / timeout.

## Fabric server — 8 testů

7 projektových testů + 1 test Fabricu.

- Všech 42 dekorací se položí přes `BlockItem.place`, části přežijí následnou
  validaci, mají geometrii uvnitř buňky a server načte všechny recepty.
- Původní i nové lampy reálně šíří světlo úrovně 15 / 14. Test čeká na
  asynchronní propagaci světla, nepředpokládá její dokončení v pevném ticku.
- Přístřešek odmítne překážku a vodu. Po ztrátě podkladu odpadne s jedním dropem.
- České texty přežijí serializaci block entity. Zničení horní části uloží text
  do odpadlého předmětu; opětovné položení obnoví název.
- Starý stav z 0.2.0 bez vlastnosti `variant` se načte s variantou 0 a staré
  `line_N` fields zůstávají čitelné.
- Příkazy i GUI backend ověřují dosah a oprávnění. Test ověřuje celé nastavení,
  copy/paste, nekompatibilní vložení, zastaralou konfiguraci a opakovaný token.
- Vedení bez podkladu, povrch kolejí a rozchod 1,435 m zůstávají funkční.

## Skutečný klientský GameTest

- Výběr vlastní kategorie přes `CreativeModeInventoryScreen`.
- Přesný obsah a pořadí všech 43 položek bez duplikátů.
- Žádná modová položka v žádné vanilla kategorii.
- Všech 43 položek v globálním hledání, včetně skutečného zadání namespace.
- Pravý klik editorovým itemem → server → open packet → grafický editor.
- Editace českého názvu, barvy a natočení, copy/paste do druhého typu označníku.
- Malé okno 854 × 480: ovládací prvky v okně a zachování rozpracovaného textu.
- Uložení na server, klientská synchronizace a opětovné otevření uloženého světa.
- HTTP fixture ověřuje běh mimo render thread, jednu zprávu a jeden požadavek
  přes opakované připojení, dva OPEN_URL odkazy, standardní potvrzení odkazu,
  uložení vypnutí a filtrování nekompatibilní verze Minecraftu.

## Resources a kompatibilita

Python ověřuje JSON vazby, 48 stavových variant každého objektu, textury,
geometrii, překlady, recepty, podmínky dropu, klientský entrypoint a JAR.
Fingerprint původních 30 objektů z 0.2.0:
`c4e61dd5e027b92471401dc8a232e1df4286c738133004d146e30285a70d0fe9`.
Původních 15 objektů z 0.1.0 má samostatnou kontrolu fingerprintu.

Živý update endpoint byl ověřen s User-Agent aplikace a vracel schemaVersion 1
s modId, repozitářem, verzemi, kompatibilitou a HTTPS odkazy. Síťové chyby
testuje lokální fixture; veřejný endpoint není závislostí automatických testů.

## Meze ověření

Integrace s claim mody a současný běh se všemi dalšími Dejvax mody nejsou
součástí tohoto testu. Migrační kontrola používá starý formát dat, nikoli kopii
uživatelova světa. Client GameTest používá integrovaný server a vlastní testovací
svět. Odstranění bez dropů, ztracené item entity nebo potlačený loot nemají
výstupní předmět, který by konfiguraci uchoval.
