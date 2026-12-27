# Changelog

## 0.3.0-beta — Urban Infrastructure & Creative Inventory

- Vlastní FabricCreativeModeTab „Dejvax City Decoration“, původní ikona,
  CZ/EN názvy a logické řazení 42 dekorací a editoru. Mod již neregistruje
  předměty do vanilla kategorií. Globální Creative vyhledávání zůstává.
- 12 nových dekorací: prosklený autobusový přístřešek, parková lavička,
  ocelový koš, dvojitý stojan na kola, ochranné zábradlí, reflexní sloupek,
  parkovací automat, závorový stojan a rameno, přístřešek pro vozíky,
  LED a dvojité pouliční světlo.
- Decoration Editor jako samostatný předmět: grafická editace čtyř textových
  řádků, čtyř barev a natočení po 90°. Kopírování a vkládání mezi kompatibilními
  objekty; kontrola dosahu, oprávnění a souběžných úprav na serveru.
- Zachování textů, barvy a natočení v odpadlých předmětech a při opětovném
  položení. Záloha v základně chrání text při zničení horní části tabule.
  Creative pick-block přenáší konfiguraci. Bez dropu nelze zachovat předmět.
- Asynchronní klientský update checker s kompatibilitou Minecraftu a Fabricu,
  vypínatelnými automatickými kontrolami a nejvýše jedním oznámením za spuštění.
  Download update a Changelog používají klikatelné HTTPS odkazy. Mod žádný JAR
  nestahuje ani nepřepisuje.
- Zachovaná ID a geometrie všech 30 starších objektů, světla a textová data
  starých světů. Nová vlastnost `variant` při načtení starého stavu použije 0.
- Reprodukovatelné vlastní modely a textury bez AI a externích modelových balíčků.
- Automatické serverové, JUnit a skutečné klientské testy inventáře, GUI,
  kopírování, restartu světa a aktualizačních odkazů.

## 0.2.0-alpha — Public Transport Infrastructure

15 dopravních objektů, české a moderní označníky, editovatelné informační
tabule, terminálové a tramvajové komponenty. Celkem 30 dekorací.

## 0.1.0-alpha — Urban Furniture

Prvních 15 městských dekorací s funkčními pouličními lampami.
