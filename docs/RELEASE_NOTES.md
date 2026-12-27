# Dejvax City Decoration — 0.2.0 ALPHA

**Public Transport Infrastructure · Minecraft Java 26.3 / Fabric**

15 nových objektů, celkem 30 včetně původní sady Urban Furniture.

- České a moderní autobusové označníky s vlastním názvem zastávky.
- Moderní a starší otevřené přístřešky, zastávková lavice.
- Tabule jízdních řádů a elektronický panel s ručně zadanými odjezdy.
- Terminálová střecha a editovatelné označení stanoviště.
- Silniční kolejnicové pásy: dva protilehlé sousední díly dávají rozchod 1,435 m.
- Sloupy a rovné díly dekorativního trolejového vedení.
- Nástupištní dlažba, hrana s varovným pásem a tramvajová informační tabule.
- Čtyři editovatelné řádky na každé tabuli, český text do 48 znaků na řádek.
  Pravé kliknutí prázdnou rukou otevře chatové ovládání; text je viditelný
  na objektu a ukládá se do světa.

Vyžaduje Java 25, Fabric Loader 0.20.1+ a Fabric API 0.170.0+26.3. Nainstaluj
JAR na server i klienty a odstraň předchozí JAR 0.1.0 ze složky `mods`.
ID i geometrie všech 15 původních dekorací a funkční osvětlení jsou zachované.

Tato fáze je stavební: bez simulace provozu, živých odjezdů, sezení nebo
elektrické sítě. Trolejové vedení má zjednodušenou výšku a neřeší prověšení.
Tabule mají text pouze na přední straně a při rozbití jej ztratí.

Ověření: Gradle build, 8 Fabric GameTests, JUnit kontrola textů a parsování
všech modelů klientským parserem Minecraftu 26.3, Python kontrola assets,
kompatibility původní geometrie a distribučního JARu. Vizuální test v herním
klientu zatím nebyl proveden.

SHA256SUMS.txt obsahuje kontrolní součet přiloženého distribučního JARu.
