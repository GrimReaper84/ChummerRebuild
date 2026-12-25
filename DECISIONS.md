# Designentscheidungen

Kurze Entscheidungsprotokolle (ADRs): was entschieden wurde und warum, wo der Code allein es nicht zeigt. Details
eines Features stehen im Code, seinem Javadoc und den Tests.

**Regeln für diese Datei**
- Ein Eintrag kommt hinzu, wenn eine Entscheidung am Code schwer erkennbar ist, eine echte Wahl war oder eine Lücke
  im Grundregelwerk (GRW) füllt. Routine-Details der UI nicht aufnehmen.
- Alte Entscheidungen nie umschreiben: als **überholt** markieren und einen neuen Eintrag anlegen.
- Regeln mit GRW-Seite und kurzem Wortlaut belegen (Projektregeln Abschnitt 4).

Die Einträge bis 2026-11-11 wurden aus Abschnitt 13 der archivierten Pläne (`docs/plaene/archiv/`) und den
Projekt-Notizen zusammengetragen. **Warum (r)** kennzeichnet eine nachträglich aus dem Zusammenhang rekonstruierte
Begründung; bitte korrigieren, wenn die ursprüngliche anders war.

## Projekt und Vorgehen

### ADR-001: Das GRW entscheidet, nicht das C#-Original (2026-08-04)
Jede Fachregel und jeder Katalogwert wird gegen das deutsche SR4-Grundregelwerk geprüft, bevor er gilt.
**Warum:** Das Original enthält Bugs, Hausregeln und viel Zusatzband-Inhalt.

### ADR-002: GRW-Kern zuerst, Zusatzbände später per Regelwerk-Schalter (2026-08-04, 2026-09-27)
Inhalte ohne GRW-Beleg werden zurückgestellt und dem Nutzer vorgelegt. Regelwerke sollen später einzeln zuschaltbar
werden; bis dahin `source`/`page` je Katalogeintrag sauber pflegen.
**Warum:** Nur Geprüftes soll als „fertig“ gelten; der Schalter braucht saubere Quellenangaben.

### ADR-003: Alles Deutsch, Bezeichner englisch (2026-08-04, bestätigt 2026-11-11)
UI, Daten, Kommentare, Javadoc, Skills und Projektdokumente sind deutsch; Klassen- und Methodennamen folgen dem
bestehenden englischen Stil.
**Warum (r):** Zielgruppe und Regelwerk sind deutsch; englische Bezeichner passen zu Java-Konventionen und Bibliotheken.

### ADR-004: Kataloge klein und verifiziert starten (2026-08-08)
Neue Kataloge beginnen mit einer am GRW geprüften Teilmenge (z.B. 2+ Einträge je Kategorie); die Vervollständigung
ist ein eigener Auftrag (Zauber, Qualities, Komplexe Formen, Cyberware).
**Warum:** Fehlerfreie Daten sind wichtiger als Vollständigkeit; das Übertragen ist der größte Aufwand.

### ADR-005: Keine Halbfunktionen (2026-09-27)
Lieber eine Kategorie ganz weglassen, als sie ohne Kernmechanik anzubieten (z.B. keine Cybergliedmaßen ohne
Attributersatz).
**Warum:** Halbe Funktionen erzeugen falsche Charakterwerte.

### ADR-006: Code nur auf ausdrücklichen Auftrag, Git nur lesend (dauerhaft)
Pläne sind keine Umsetzungsfreigabe; schreibende Git-Aktionen macht nur der Nutzer.
**Warum:** Der Nutzer will steuern, wann Code entsteht, und Zwischenstände prüfen.

### ADR-007: Abschluss-Review im frischen Kontext (2026-09-30)
Nach jeder Umsetzung prüft ein eigener Agent den Diff auf Komplexität, Überabstraktion und Duplikate und berichtet nur.
**Warum:** Wer den Code geschrieben hat, stellt die eigenen Entscheidungen kaum infrage.

### ADR-008: Verschlankter Feature-Ablauf (2026-11-11)
Ein gemeinsamer Plan mit Analysen, eine Freigabe, alle Schritte am Stück, ein Review pro Feature (aus dem
Fallout2d20-Projekt übernommen).
**Warum:** Getrennte Analysedokumente und Reviews pro Teilschritt waren die größten Tokenkosten.

### ADR-009: Keine Live-GUI-Prüfung durch den Agenten (2026-08)
Verifikation ist `./gradlew build`; die App wird nicht gestartet.
**Warum:** Das Display ist der echte Desktop des Nutzers, es gibt keine Klick-Automatisierung.

### ADR-047: Kataloge: GRW zuerst, Zusatzbände draußen (2026-11-12) — Metavarianten teilweise überholt durch ADR-074
Kataloge werden einer nach dem anderen gegen das GRW vervollständigt; das GRW ist die erste Quelle, das C#-Original
die zweite (Vollständigkeitskontrolle, Struktur). Inhalte aus Zusatzbänden bleiben draußen, auch wenn das C# sie als
SR4 führt oder sie schon im Katalog standen: Die fünf Metavarianten und ihre fünf Qualities aus dem Runner-Kompendium
sind entfernt (überholt den Teil von ADR-044, der sie behielt); der Loader kennt `<variant>` weiterhin. Zauber aus
Straßenmagie kommen nicht hinein. Zauber mit Platzhalter im Namen ([Attribut], [Critter], [Lebensform], [Objekt])
stehen vorerst als je ein Eintrag. Kleidung (S. 373) ist eine eigene Rüstungskategorie: Der Spieler wählt den
Kleidungspreis aus 20–100.000 ¥, Feedback-Kleidung und Lederjacke kosten diesen Preis plus ihren Aufschlag.
**Warum:** Nutzerentscheidungen 2026-11-12 (Metavarianten raus, Kleidung wie im GRW mit Preisspanne, GRW vor C#).

### ADR-048: Implantate vollständig nach GRW (2026-11-12)
Cyber- und Bioware-Katalog mit allen GRW-Einträgen ohne Cybergliedmaßen (51 + 25, S. 386–389, 394). Cyberaugen und
Cyberohren sind Basissysteme mit Kapazität (Stufe × 4); Zubehör kostet darin Kapazität statt Essenz und hat die Grade
des Basissystems (wie im C#), einzeln im natürlichen Organ kostet es Essenz; beides zugleich ist gesperrt (S. 386/387).
Dauerhafte Wirkungen rechnen (`<effect>`, `ImplantEffectType`): Attributboni bis zum augmentierten Maximum zusammen mit
Adeptenkräften, Initiativedurchgänge, Panzerung (zählt wie Mystischer Panzer nicht zur Behinderung, die nur getragene
Panzerung rechnet, S. 190), Poolboni (Athletik, sozial, körperlich verbundene Fertigkeiten, Wissen, Reflexrekorder) und
Schadenskompensator (addiert sich mit Schmerzresistenz, Annahme); situative Wirkungen stehen nur als Hinweis.
Unverträglichkeiten (`<excludes>`, `<excludescategory>`, Gesteigerte Reflexe ↔ technische Initiativesteigerung, S. 230)
sperren in beide Richtungen, ebenso Hohe Schmerztoleranz gegen Schmerzeditor und Schadenskompensator (S. 116);
eine Kategorie sperrt nur Organmodifikationen (Basissystem, Zubehör), Schutzgläser bleiben neben Katzenaugen erlaubt.
Je Fertigkeit nur ein Reflexrekorder, auch nicht einer für die Fertigkeit und einer für ihre Gruppe; er gibt einen
Zusatzwürfel, keine Stufe. Die Hyperschilddrüse gilt nicht als technische Initiativesteigerung (Annahme). Gekauft wird
über `Implants#add`, das die Regeln prüft; der Ladepfad bleibt nachsichtig. Ohne `<multiple/>` ist ein Implantat nur
einmal kaufbar. Kosmetische
Modifikation mit Preiseingabe (200–10.000 ¥); in die Kommlink-Headware wird ein Kommlink-Modell aus dem
Ausrüstungskatalog eingebaut, sein Preis kommt ohne Grade-Aufschlag dazu. Wertlisten je Stufe in `RatingFormula`
(`"2; 3; 5"`, Semikolon, weil ein Komma als deutsches Dezimalzeichen weiter ein Fehler bleiben soll). Kaufregeln und
Wirkungssummen liegen in `Implants` (Unterobjekt von `Character`), die Implantatliste bleibt in `Equipment`.
**Warum:** Nutzerentscheidungen 2026-11-12 (Kapazität und Einzelkauf, dauerhafte Wirkungen, sperren statt warnen,
Preise wie im C#, Kommlink mit Einbau); `docs/plaene/archiv/implantate_plan.md`.

### ADR-049: UI-Rework: Seitenleiste, Status-Panel, Kartenstil (2026-11-12) — teilweise überholt durch ADR-065, ADR-082, ADR-092 und ADR-101
Der Charakterbogen hat statt Tabs eine gruppierte Seitenleiste (Charakter, Magie & Resonanz, Ausrüstung, Netzwerk &
Protokoll; die Ebene Straßenausrüstung entfällt), eine schmale Kopfzeile (Name, Metatyp, Ressourcen-BP, Abschließen)
und eine Fußzeile `BP | Nuyen | Essenz` bei der Erschaffung bzw. `Karma | Nuyen | Essenz` in der Karriere. Die
Status-Übersicht liegt wie im Fallout2d20-Projekt in einem Slide-Panel mit verschiebbarem Knopf; Einstellungen ›
„Status statisch anzeigen“ (seit ADR-061 im Einstellungsdialog) macht sie zum obersten Bereich unter „Charakter“ (Java-Preferences, gilt für alle
Charaktere). Magie, Adeptenkräfte und Technomancer bleiben ohne Gabe sichtbar und deaktiviert (ADR-033). Optik dunkel
mit Grau-Blau-Tönen, Türkis als Akzent, dunklem Petrol als Akzent-Hintergrund, alle Farben als CSS-Variablen; Schriften
Inter und Chakra Petch (SIL OFL) im Projekt. Das App-Icon nutzt dieselben Farben. Zahlen ohne Tausenderpunkt wie bisher.
Die Kästchen des Monitors sind im Status wie im Bereich „Zustand“ nur im Karrieremodus klickbar. Eingabe-, Rückfrage-
und Hinweisdialoge zeigen statt der Java-Symbole Font-Awesome-Icons in der Akzentfarbe (`TabServices.applyDialogStyle`).
Fußzeile und Status werden an einer Stelle aktualisiert (`CharacterViewController#updateSummary`); ob die Erschaffung
überzogen ist, entscheidet `Character#isCreationOverspent`.
Überholt den Teil von ADR-034, der den Aufbau nach den Designer.cs vorgab; Inhalte und Bedienung innerhalb der Bereiche
bleiben.
**Warum:** Nutzerentscheidungen 2026-11-12 nach klickbarem Entwurf; `docs/plaene/archiv/ui_rework_plan.md`.

### ADR-050: Rüstung mit Zubehör, Modifikationen und Schild-Regeln (2026-11-12)
Zubehör der Ganzkörperpanzerung und des Urban Explorer Overalls sowie die sechs Panzerungsmodifikationen (S. 373) stehen
in `armor_mods.xml` und werden in ein Teil eingebaut (`Armor#install`): Zubehör nur an seinem Teil, Modifikationen an
Panzerung und Lederjacke, an Schilden nur Chemische und Elektrische Isolierung sowie Feuerresistenz (S. 372), jede
einmal, keine Kapazität (das GRW kennt keine). Zubehör-Boni erhöhen den Wert ihres Teils und zählen zur Behinderung.
Sonderschutz gegen Elektrizität, Feuer und Kälte = normaler Schutz + höchste Modifikationsstufe dieser Art unter den
angelegten Teilen (Annahme zu „nur eine zählt“); Chemische Isolierung als Würfelbonus auf den Toxinwiderstand (Kontakt,
an der Ganzkörperpanzerung auch Inhalation; Tabelle „Schutz vor Chemikalien“) und gegen Säure zur Panzerung (S. 194),
Wärmedämpfung als Würfelbonus. Die Anzeigezeilen liefert das Modell (`Equipment#getSpecialProtections`). Ein angelegter Schild gibt −1 auf Fertigkeiten mit körperlichem Attribut
und körperliche Attributproben. Schutz- und Taserschild sowie Schockstreifen stehen als Waffen in `weapons.xml`
(`<fromarmor/>`, seit ADR-051 `<builtin/>`, nicht kaufbar) und erscheinen im Waffenbereich, solange ihr Teil angelegt ist. Die Rüstung ist ein
Master-Detail-Bereich wie die Waffen (`ArmorTabBuilder`). Rüstungskapazität und eingebaute Waffen (Arsenal) bleiben
draußen.
**Warum:** Nutzerentscheidungen 2026-11-12; `docs/plaene/archiv/ruestung_plan.md`.

### ADR-051: Cybergliedmaßen (2026-11-12)
Die 14 Glieder aus S. 391 sind Cyberware mit Kapazität, Körperstelle (`BodyLocation`) und Zustand angeschlossen/
abgenommen wie Rüstung, damit Ersatzglieder möglich sind; eine harte Stellenbegrenzung gibt es nicht, weil Surge später
zusätzliche Glieder erlaubt, nur eine Warnung bei mehrfach belegten Stellen. Ein neues Glied an einer belegten Stelle
kommt abgenommen dazu. Essenz zählt je Stelle nur das teuerste Glied, egal ob angeschlossen. Grundwerte 3, beim Kauf
maßgefertigt bis zum natürlichen Maximum (je Punkt Verfügbarkeit +1 und 1.500 ¥ als Endkosten ohne Grade-Aufschlag),
darüber Verbesserungen bis zum augmentierten Maximum, über Stufe 3 nur mit angeschlossenem Cybertorso (S. 390).
Werte je Glied; Waffen in einem Glied rechnen mit seiner STR. Der Durchschnitt über die fünf Körperteile (zwei Arme,
zwei Beine, Torso; das Rechenbeispiel S. 390 geht nur so auf) wird angezeigt, Pools und Monitor rechnen weiter mit
den Charakterattributen. Gliedpanzerung zählt als Summe aller angeschlossenen Glieder wie im C# (das GRW regelt
mehrere gepanzerte Glieder nicht; später per Einstellung umschaltbar auf den Durchschnitt über die fünf Teile, umgesetzt in ADR-061) und
nicht zur Behinderung. Jedes angeschlossene Glied gibt ein Kästchen im Körperlichen Monitor (S. 390, Archetyp S. 135).
Verbesserungen, Zubehör, Cyber-Nahkampfwaffen und Head-/Bodyware mit eckigem Kapazitätswert (S. 385, 388) werden
gegen Kapazität eingebaut; Head- und Bodyware in Gliedern zählt bei Doppelkauf und Unverträglichkeiten mit; die Sprunghydraulik geht mit einem Kauf (Stufe × 2.000 ¥) in beide Cyberbeine, ohne
zweites Bein ist sie gesperrt. Cyber-Nahkampfwaffen gibt es auch in der natürlichen Hand gegen Essenz; Klingen über
Klingenwaffen (S. 148), die Schockhand über Waffenlosen Kampf (S. 149). Cyberguns bleiben draußen, weil das GRW keine
Essenz, Kapazität und Preise nennt. Eingebaute Waffen aus Rüstung und Implantaten tragen `<builtin/>`.
**Warum:** Nutzerentscheidungen 2026-11-12; `docs/plaene/archiv/cybergliedmassen_plan.md`.

### ADR-052: Initiation und Wandlung (2026-11-12) — teilweise überholt durch ADR-093 und ADR-094
Ein Bereich in der Seitenleiste heißt bei Magie „Initiation“, bei Resonanz „Wandlung“ (`model.character.initiation`,
Teilobjekt `Initiation` von `Character`). Nur im Karrieremodus (S. 112); jeder Grad kostet 10 + neuer Grad × 3 Karma
und darf den wirksamen Magie- bzw. Resonanzwert (nach Essenzverlust) nicht übersteigen; das natürliche Maximum steigt
auf 6 + Grad (über `SpecialAttribute#setMaxBonus`). Je Grad eine Technik, nachholbar (Anzahl ≤ Grad), kein
Rückgängigmachen. Sechs Metamagien (S. 232/233; reine Adepten nur vier, Adeptenzentrierung nur mit Adeptenkräften) und
fünf Echos (S. 284; drei davon bis zu dreimal) in `metamagic.xml`; ihre Wirkung steht als Hinweis mit Grad bzw.
Anzahl, gerechnet wird nichts (keine Lebende Persona, keine Entzugspools). Sinkt der wirksame Wert unter den Grad,
gibt es nur einen Hinweis im Bereich und im Status, Grade und Techniken bleiben. Gruppeninitiation und Prüfungen
(Straßenmagie, nur im C#) bleiben draußen.
**Warum:** Nutzerentscheidungen 2026-11-12; `docs/plaene/archiv/initiation_wandlung_plan.md`.

### ADR-053: Geister und Sprites (2026-11-12)
Geister stehen als Abschnitt im Bereich Magie (nur mit Zauberei, also Zauberer und Magieradepten), Sprites im Bereich
Technomancer (`model.character.spirit`, Teilobjekt `Spirits`). Ein Eintrag hat Art, Kraft bzw. Stufe, Dienste und ist
gebunden/registriert oder nur herbeigerufen/kompiliert; ungebundene sind Merkzettel ohne BP und zählen nicht gegen
Charisma. Erschaffung (S. 112/113): 1 BP je Dienst, Kraft bzw. Stufe = wirksame Magie bzw. Resonanz, 1 bis Herbeirufen-
bzw. Kompilieren-Stufe Dienste, gebundene bzw. registrierte ≤ Charisma. Im Spiel wird nur eingetragen (kein Material,
kein Karma), Dienste lassen sich verbrauchen und erhöhen. Geisterarten nur die fünf der eigenen Tradition (S. 213).
`spirits.xml` enthält sechs Geister (S. 347/348) und fünf Sprites (S. 282) mit Werteblock als Formeln, Fertigkeiten,
Kräften und optionalen Kräften bzw. Komplexen Formen (je 3 volle Punkte eine); die Oberfläche zeigt sie, gerechnet
wird damit sonst nichts. Watcher, Fessellose und Freie Geister bleiben draußen. Passen eingetragene Einträge nach
späteren Änderungen (Charisma, Magie/Resonanz, Fertigkeit) nicht mehr, gibt es nur einen Hinweis im Abschnitt und im
Status (wie bei der Initiation), nichts wird automatisch geändert.
**Warum:** Nutzerentscheidungen 2026-11-12; `docs/plaene/archiv/geister_sprites_plan.md`.

### ADR-054: Matrix und Kommlinks (2026-11-13)
Ein Kommlink nimmt Betriebssystem, Hardware-Module (Prozessor, Signal), Softwarepakete (Firewall, System), Programme und
ein Sim-Modul auf (`GearData.accepts` ist eine Menge). Ein Modul ersetzt den Ausgangswert durch seine Stufe, Hardware
höchstens +2, je Attribut eins (S. 260/261); das System bleibt höchstens beim aufgerüsteten Prozessor. Programme gibt es
einzeln nach GRW (S. 271–273), sie laufen höchstens mit dem System; laufende Programme senken den Prozessor je volles
Prozessorlimit um 1 (S. 261, Schalter „läuft“). Die Rechnung steht nur in `MatrixStats`/`MatrixUpgrades` und gilt auch
für Fahrzeuge (Gerätestufe als Ausgangswert). Ein aktives Kommlink je Charakter (ohne Wahl das einzige; gewählt im
Status-Panel, das alle Kommlinks samt Headware kennt; gespeichert wird nur die ausdrückliche Wahl) liefert die
Matrixinitiative: AR körperlich, VR nur mit Sim-Modul und Direktem Neuralinterface, kalt Prozessor + INT / 2, heiß + 1 /
3 (S. 258, 265, 276); Technomancer über die Lebende Persona (S. 279). Mit dem Betriebssystem gehen die Softwarepakete.
Agenten zählen als gewöhnliche Programme (kein eigenes Merkmal). Smartlink-Bonus und Programmpakete bleiben draußen.
**Warum:** Nutzerentscheidungen 2026-11-13; `docs/plaene/archiv/matrix_kommlinks_plan.md`.

### ADR-055: Foki, Schutzpatrone, situative Würfelpools (2026-11-13)
Foki werden im Detail des Gegenstands gebunden (Erschaffung 1 BP je Kraft, Karriere Kraft × Faktor der Tabelle S. 234
Karma; Lösen gibt bei der Erschaffung die BP frei, erstattet im Karrieremodus kein Karma) und aktiviert; höchstens Magie gebundene Foki mit zusammen Kraft 5 × Magie, höchstens
Logik aktive (S. 233/234), Überschreitungen nach späteren Änderungen nur als Hinweis. Zauberkategorie, Geisterart und
Nahkampffertigkeit (statt einer bestimmten Waffe) sind Auswahl statt Freitext. Die Gabe Schutzpatron wählt aus 19
GRW-Patronen; „nach Wahl“-Vorteile stehen als „Katze (Infiltration)“ in der Auswahl. Situative Boni (aktive Foki,
Patron, sieben Adeptenkräfte) bilden eine eigene Liste „Situative Würfelpools“ (`model.character.situation`); die festen
Pools bleiben unverändert. Je Probe zählt nur der stärkste Fokus; Patron-Zauberboni gelten für Spruch- und
Ritualzauberei, Geisterboni für Herbeirufen, Binden und Verbannen; der Kraftfokus für alle Magiefertigkeiten außer
Antimagie. Grundpools ohne Fertigkeit nach GRW (Verteidigung, Schadens-, Toxin-, Zauberwiderstand, Heilung). Der
Anlass einer situativen Adeptenkraft steht an ihrer Wirkung (`AdeptPowerEffect.getSituation()`). Jeder Charakter hat im
Waffen-Tab die feste, nicht kaufbare Zeile „Waffenloser Angriff“ ((STR÷2)G, S. 188), an der Kritischer Schlag sichtbar wird.
**Warum:** Nutzerentscheidungen 2026-11-13 und 2026-11-15 (Review-Befund 5, Option a); `docs/plaene/archiv/magie_abrunden_plan.md`.

### ADR-056: Kampfwerte: Waffenpool, Munition, Rigger-/Drohnenpools, Fahrzeugschaden (2026-11-15)
Jede Waffe zeigt den Pool ihrer Fertigkeit; Fernkampf mit Smartgunsystem + Smartlink +2, sonst Lasermarkierer +1, nicht
kumulativ (S. 180). Ein Smartlink zählt als Cyberware immer, im Gerät nur mit Bildverbindung im selben Gerät (S. 380).
Je Waffe ist eine Munitionssorte aus der Ausrüstung geladen (gleiche Waffenklasse; Leuchtspur nur Vollautomatik);
Schaden, PB und Panzerung folgen der Tabelle S. 369 (`AmmoEffect`), Munition für feste Waffen ist nicht ladbar.
Fahrzeugpools nach der Tabelle S. 287 in drei Spalten (`VehiclePools`): hineingesprungen nur mit Riggeradapter, mit
Riggerkontrolle +2 auch auf Geschütze; autonom nur Drohnen, Angriff nur mit Zielerfassung, sonst Pilot allein ohne
passende Autosoft; Fernsteuerung mit dem laufenden Befehl des aktiven Kommlinks. Der Verletzungsmodifikator des Riggers
gilt hineingesprungen und ferngesteuert; Implantat- und Adeptenwürfel und der Schild-Malus des Riggers zählen dort
nicht, die Sperren der Fertigkeit (Inkompetenz, ahnungslos) schon. Die Fahrzeugfertigkeit steht je Fahrzeug im Katalog. Fahrzeugschaden nur im
Karrieremodus, ohne Verletzungsmodifikator.
**Warum:** Nutzerentscheidungen 2026-11-15; `docs/plaene/archiv/kampfwerte_plan.md`.

### ADR-057: Status-Panel: Edgepunkte und Edge verheizen (2026-11-15)
Edgepunkte werden im Status-Panel ausgegeben (−), zurückgewonnen (+) und aufgefrischt (S. 98/99), nur im Karrieremodus;
gespeichert werden die ausgegebenen Punkte. Edge verheizen senkt das Attribut dauerhaft um 1, auch unter das
Metatyp-Minimum bis 0; die verheizten Punkte senken die Untergrenze und werden gespeichert, ein Rückkauf läuft über die
normale Karma-Steigerung. Kein Log-Eintrag. Der Kopf nennt den Modus nur bei der Erschaffung; der Zustandsmonitor im
Panel trennt die Kästchen dort, wo der Verletzungsmodifikator steigt (S. 193; je drei, mit Schmerztoleranz u.Ä.
verschoben).
**Warum:** Nutzerwünsche und -entscheidungen 2026-11-15; `docs/plaene/archiv/status_panel_plan.md`.

### ADR-058: Karrieremodus: Arten im Log, Rückgängig, Lebensstil, Verkauf (2026-11-15)
Jeder Log-Eintrag hat eine von zehn Arten (`LogCategory`, Kontakte eigene Art); Einträge alter Dateien gelten als
„Manuell“. Alle Buchungen
laufen über `TabServices.book`, die vor dem Eintrag den Stand des Charakters merkt (`CharacterStore.snapshot`);
„Rückgängig“ stellt den Stand vor der letzten Buchung wieder her, beliebig oft, nur in der laufenden Sitzung, und setzt
dabei auch Änderungen ohne Buchung seitdem zurück (die Rückfrage sagt das). Der Abschluss der Erschaffung samt
Startkapital ist nicht rückgängig zu machen. Lebensstil im Karrieremodus: Monat bezahlen und Stufe wechseln buchen Nuyen (S. 310), eine kostenlose Stufe
wechselt ohne Buchung; versäumte Zahlungen sind
für spätere Einstellungen vorgemerkt (umgesetzt in ADR-061). Verkauf von Waffen, Rüstung, Ausrüstung und Fahrzeugen über ein Zahlenfeld, mit 30 %
vorbelegt und änderbar (S. 358), keine Cyberware.
**Warum:** Nutzerentscheidungen 2026-11-15; `docs/plaene/archiv/karrieremodus_plan.md`. Ein Stand je Buchung ersetzt die
rund 40 Umkehr-Fälle des C#-Originals und kann keine Abhängigkeiten späterer Schritte übersehen.

### ADR-059: Restliche GRW-Inhalte (2026-11-15)
Bewegungsweiten am Metatyp (S. 177) mit Sprint-Pool im Tab Zustand. Im Karrieremodus sind Adept, Zauberer,
Magieradept und Technomancer gesperrt (S. 313, zentral in `getQualityBlockReason`; die Aufhebung für latente
Charaktere kommt als Einstellung, umgesetzt in ADR-061), Beidhändigkeit bleibt frei. Ruf im Tab Kontakte: Straßenruf aus dem verdienten
Karma (Summe der Gutschriften) ÷ 10 gerundet, Schlechter Ruf aus `<notoriety>` an 23 Gaben/Handicaps, Prominenz daraus
÷ 3; Spielleiter-Punkte, Opfern und Prominenz-Anpassung sind keine Buchungen. Exotische Fertigkeiten als Instanzen
„Grundfertigkeit (Ziel)“ in der normalen Fertigkeitsliste (gleiche Kosten- und Sperrregeln), die Grundzeile bleibt
ohne Wert; keine Spezialisierung; im Karrieremodus 4 Karma für Wert 1. Talentsofts mit Schalter „geladen“:
Aktionssofts nur mit Talentleitungen, Stufe höchstens die der Leitungen (sonst wirkungslos, das C# deckelte),
geladen zusammen höchstens das Doppelte (bei Überlast, etwa nach dem Senken der Leitungsstufe, wirkt keine);
Lingua-/Wissenssofts brauchen ein Neuralinterface; der höhere Wert aus Fertigkeit und Soft zählt
(`getEffectiveSkillRating`). Eine Exotik-Instanz lässt sich nur bei der Erschaffung und nur ohne Gabe/Handicap mit
ihr als Wahl entfernen. Vorschläge für Wissensfertigkeiten und ihre Spezialisierungen in `knowledge_skills.xml`
(GRW S. 110/155/156 plus die C#-Sprachen). Portrait in der Biografie, auf 512 px verkleinert als PNG.
**Warum:** Nutzerentscheidungen 2026-11-15 (Ruf im Tab Kontakte, Schalter „geladen“, nur die vier Gaben, Vorschläge
GRW + Sprachen); `docs/plaene/archiv/grw_reste_plan.md`.

### ADR-060: Spielleiter-Modus (2026-11-15)
Menü Einstellungen → „Spielleiter-Modus“ (Rückfrage beim Einschalten, Banner im Kopf, nie gespeichert, bleibt bei
Rückgängig an). Käufe und Steigerungen kosten nichts und werden nicht gebucht (`TabServices.chargeFailed`, die
+/−-Zeilen in beide Richtungen über `IncrementWiring.wireGm`); Regelsperren entfallen an ihrer Stelle im Modell
(`Character.isGmMode`: Erschaffungsgrenzen, nur steigern, Zugang, Gaben-Voraussetzungen, Erwachen, Verfügbarkeit).
Es bleiben die GRW-Obergrenzen, strukturelle Regeln (Gaben nur durch den Metatyp, schon gewählt, Stapelregeln wie
Hohe Schmerztoleranz mit Schmerzresistenz, Gruppen bei doppelten Kosten durch Ungebildet usw., Gruppen auflösen und
gekoppelte Mitglieder spezialisieren bei der Erschaffung, S. 109) und der einseitige Abschluss der Erschaffung. Verkauf,
Lebensstil-Zahlungen und manuelle Einträge bleiben echte Buchungen.
**Warum:** Nutzerwunsch 2026-11-15 nach Vorbild des Fallout-Builders (dort „GM free edit“); Korrekturen am Tisch
sollen nicht an Regelsperren oder Guthaben scheitern. `docs/plaene/archiv/gm_modus_plan.md`.

### ADR-061: Einstellungen und Regelwerke (2026-11-18) — teilweise überholt durch ADR-065
Menü Einstellungen → „Einstellungen…“ öffnet einen Dialog mit zwei Bereichen. **Anzeige** gilt für alle Charaktere
(Java-Preferences): Tausender gruppieren an/aus, Dezimalkomma oder -punkt (das jeweils andere Zeichen gruppiert die Tausender),
„Status statisch anzeigen“ (zieht aus dem Menü in den Dialog, ADR-049) und sieben Proben für eine Karte „PROBEN“ im
Status (vier Attributproben, Sprinten, Wahrnehmung, Ausweichen; anfangs keine). Alle Zahlen der Anzeige laufen über
`utils.Numbers` mit statischem Stil, weil auch das Modell Anzeigetexte baut; der Standard ist das bisherige Format, nur
die Preisspannen von Kleidung und Cyberware, die bisher fest gruppiert waren, folgen jetzt ebenfalls der Einstellung.
**Regeln** stehen im Charakter (`RuleOptions`, in der Datei unter `rules`), anfangs alle aus: Gliedpanzerung als
Durchschnitt der fünf Körperteile statt Summe (Auslegung zu S. 390, natürliche Teile 0, abgerundet), spätes Erwachen
(hebt die Sperre aus S. 313 auf), versäumte Lebensstilzahlungen. Diese führen im Karrieremodus zu „Monat aussetzen“:
die App würfelt 1W6; ist der Wurf höchstens die Zahl der ausgesetzten Monate in Folge, sinkt der Lebensstil um eine
Stufe und ein Monat der alten Stufe wird Schuld (S. 312). Danach beginnt der Rückstand neu, die bezahlten Monate bleiben;
eine Zahlung oder ein Stufenwechsel hebt den Rückstand auf, „Schulden tilgen“ bucht die Schuld. Aussetzen steht als
Log-Eintrag ohne Betrag im Log und ist rückgängig zu machen. Regeländerungen werden nicht gebucht.
**Regelwerke:** `books.xml` nach Vorbild des C#, zunächst nur SR4 (Grundregelwerk, immer aktiv). Katalogeinträge mit
Quelle implementieren `Sourced`; Einträge ohne Quelle (Adeptenkräfte, Metatypen, Fertigkeiten) gelten als GRW. Je
Charakter sind Zusatzbände zuschaltbar, neue Charaktere haben nur das GRW. Die Auswahldialoge **blenden** Einträge
abgeschalteter Regelwerke **aus** (bewusste Ausnahme von ADR-033, die innerhalb aktiver Regelwerke weiter gilt); der
Filter sitzt einmal in `CatalogSelectDialogController` und wird in `TabServices#openDialog` gesetzt. Vorhandener
Bestand aus abgeschalteten Regelwerken bleibt und wirkt, der Status zeigt dazu einen Hinweis. Jedes `<source>`-Kürzel
der Kataloge muss in `books.xml` stehen (Test). Setzt den Regelwerk-Schalter aus ADR-002 um.
**Warum:** Nutzerentscheidungen 2026-11-18 (drei Fragerunden); Regeln reisen mit der Datei, damit ein weitergegebener
Charakter überall dieselben Werte zeigt. `docs/plaene/archiv/einstellungen_plan.md`.

### ADR-062: NSCs als Schergengruppen (2026-11-18)
Neben Charakteren gibt es Schergengruppen als zweite Dateiart (JSON mit Feld `kind: "npcGroup"`; Dateien ohne das Feld
sind Charaktere). Eine Gruppe hat Name, Professionalitätsstufe 0–6, 1–20 Mitglieder, einen Werteblock für die Schergen
und optional einen für den Anführer. Jeder Werteblock ist intern ein `Character` im Spielleiter-Modus, damit Pools,
Initiative, Panzerung und Essenz aus dem vorhandenen Modell kommen; gezeigt wird er auf einem schlanken Bogen im Stil der
GRW-Werteblöcke, Waffen, Panzerung, Implantate, Zauber und Kräfte kommen aus den Katalogen, sonstige Ausrüstung ist
Text. Regeln (S. 324/325): ein gemeinsamer Monitor je Mitglied mit 8 + ⌈max(KON, WIL)/2⌉ Kästchen (wirksame Werte),
−1 je 3 Kästchen, Gruppen-Edge = Professionalitätsstufe (am Bild S. 325 bestätigt), gelungene Führungsprobe +1 Stufe für
den Kampf (nicht gespeichert), Flucht bei mehr als ¼ (0), ½ (1–2), ¾ (3–4) Ausgeschalteten, Elite nie; Anführer-Richtwert
+4 auf Attribut- und Fertigkeitssumme als Hinweis. Schaden und verbrauchtes Edge werden gespeichert. „Neu“ bietet die
sieben Beispielgruppen des GRW (S. 325–328) als Vorlage (`npcs.xml`, Bericht `docs/analysen/schergen_katalog.md`).
Panzerungsbehinderung wirkt auch bei Schergen, obwohl die GRW-Werteblöcke sie nicht einrechnen. Top-Runner baut man als
normalen Charakter.
**Warum:** Nutzerentscheidungen 2026-11-18 (eigener Bogen, nur Schergen, Kampfverwaltung, Kataloge statt Text, eigene
Datei); `docs/plaene/archiv/schergen_plan.md`. Critter folgen als zweiter Teil auf demselben Bogen.

### ADR-063: Beta-Modus und Vorlagen (2026-11-19)
Der Dialog „Neu“ hat drei Wahlen: Charakter und Schergengruppe legen immer leer an, „Vorlagen“ zeigt alle Vorlagen der
aktiven Regelwerke an einer Stelle (`Templates`, `DocumentTemplate`, `TemplateKind`), gruppiert nach Art, als
„Name (SR4)“ mit Tooltip „Grundregelwerk, S. …“. Vorlagen sind die 16 Archetypen des GRW (S. 124–139,
`archetypes.xml`), die in der normalen Erschaffung öffnen, und die Beispiel-Schergen; Critter kommen später als
weitere Art dazu. Archetypen und Schergen nutzen dieselbe Bauanleitung (`CharacterSpec`, `CharacterSpecReader`) mit
`BuildMode.GM` bzw. `CREATION`; was kein Katalog abbildet, steht als Notiz am Charakter. Ein Test baut jeden Archetyp
und verlangt genau 400 GP mit den Teilsummen des GRW (alle 16 gehen auf). Das Menü „Beta“ erscheint nur, wenn der
Gradle-Task `run` die Systemeigenschaft `chummer.beta` setzt (nicht `applicationDefaultJvmArgs`, das käme in
Startskripte und Installer); es öffnet Archetypen, Schergengruppen und die Testfälle aus
`src/test/resources/samples` als ungespeicherte Kopie mit „(Beta)“ im Titel. Die Testfälle erzeugt
`./gradlew generateSamples` von Hand; sie werden eingecheckt. Durchgeklickt wird nach `docs/beta_checkliste.md`.
**Warum:** Vor dem Release jeden Bereich mit fertigen Charakteren prüfen, ohne Testdateien zu überschreiben; die
Archetypen sind zugleich Startpunkte für Spieler (S. 105) und ein Abnahmetest der Erschaffungsregeln. Vorbild:
Fallout-Projekt, ADR-018.

### ADR-064: Critter (2026-11-19)
Critter sind Werteblöcke auf dem Schergen-Bogen (ADR-062): einzeln eine Gruppe mit einem Mitglied, als Rudel mit
mehreren (Schergenregeln für Critter-Gruppen, S. 337). Der Werteblock ist ein `Character` im Spielleiter-Modus mit einem
Metatyp, der aus dem Katalog entsteht: jedes Attribut und Edge in der Spanne Wert ±3, nicht unter 0 (S. 337; dafür
erlaubt `AttributeRange` jetzt 0). Die Critter-Merkmale (`CritterTraits`) halten Kräfte und Schwächen als Text mit
Zusatz in Klammern und Sonderfertigkeiten ohne Eintrag in `skills.xml` (Fliegen). Erwachte Critter haben Magie ohne
Gabe; Initiativedurchgänge und Essenz kommen aus dem Katalog, ohne Essenzabzug auf die Magie; Würfelangaben wie
„2W6 − 1“ stehen als Text da. Rechnerisch wirken Natürliche Waffe (Schaden und PB aus dem Zusatz, Pool aus Waffenloser
Kampf, S. 340), Panzer und Verstärkter Panzer (zur Panzerung addiert, S. 340/342); alle übrigen Kräfte sind
Beschreibung mit Tooltip. Fertigkeiten bis Katalogwert + 3, übrige bis 3; die Grenze wertet `Character` zentral aus,
damit Gaben sie nicht zurücksetzen. Erwachte Critter haben für ihre magischen Fertigkeiten einen Pool auch ohne Gabe
(wie im C#-Original); ohne die Gabe Zauberer zeigt der Bogen nur den Hinweis, dass Zauber, Beschwörung und Projektion
fehlen (S. 337). Wendigo und Dracoformen bringen die Gabe Zauberer aus der Vorlage mit (S. 347/348). Kataloge: `critters.xml` (19 Critter
S. 343–351, Geister bleiben in `spirits.xml`), `critter_powers.xml` (48 Kräfte inkl. Sprite- und Drachenkräften, auch
Grundlage der Geister-Tooltips), `critter_weaknesses.xml`. Gespeichert wird der Crittername; beim Laden entsteht der
Metatyp neu. Critter erscheinen in der gemeinsamen Vorlagenliste (ADR-063) und im Beta-Menü. Dracoformen: Magie gleich
Essenz (6 + 1W6), angesetzt mit 9.
**Warum:** Ein Bogen für alle NSCs, kein eigener Charaktertyp; die Spielleitung passt Critter im Rahmen des GRW an und
führt Rudel wie Schergen. Nur die Kräfte zu rechnen, die Pools und Panzerung ändern, hält die übrigen Regeln dort, wo
sie hingehören: bei der Spielleitung.

### ADR-065: Status-Panel und Cheat-Sheet statt Bereich „Zustand“ (2026-11-19) — Attributproben überholt durch ADR-083, Darstellung des Status-Panels teilweise überholt durch ADR-101
Zustandsmonitor und Initiative stehen nur noch im Status-Panel (überholt den eigenen Tab aus ADR-045). Die
Überzahl-Kästchen (S. 192/193) hängen dort hinter „‖“ an der körperlichen Reihe, sind gestrichelt und im Karrieremodus
klickbar. Die vier Attributproben (S. 166/167) stehen fest als Karte im Status. Der Höchstwert der Initiative steht im
Tooltip. Der Bereich „Zustand“ heißt jetzt „Cheat-Sheet“ und zeigt nur, was in den Einstellungen gewählt ist:
Wahrnehmung, Ausweichen und Bewegung (Gehen, Laufen, Sprinten, S. 177). Sprinten hat keinen eigenen Haken mehr, die
Karte „PROBEN“ im Status entfällt (überholt die Proben im Status aus ADR-061). Ohne Auswahl zeigt der Bereich einen
Hinweis. Der Einstellungsdialog hat drei Tabs: Anzeige, Cheat-Sheet, Regeln. Die Preferences-Schlüssel der Haken
bleiben (`display.statusTest.<Konstante>`), damit Wahrnehmung und Ausweichen gewählt bleiben.
**Warum:** Nutzerbefund und -entscheidungen 2026-11-19: Beide Stellen zeigten weitgehend dasselbe. Der Status ist von
jedem Bereich aus erreichbar und damit der Ort für das, was man am Tisch ständig braucht. Weitere optionale Anzeigen
sollen in einem eigenen Einstellungs-Tab Platz haben. `docs/plaene/archiv/status_entdoppeln_plan.md`.

### ADR-066: Mehrere Dokumente als Tabs (2026-11-19)
Das Hauptfenster zeigt jedes offene Dokument (Charakter, Schergengruppe, Critter) in einem eigenen Tab. „Neu“, „Öffnen“
und das Beta-Menü öffnen neue Tabs. Ist eine Datei schon offen, wechselt „Öffnen“ nur zu ihrem Tab. Speichern unter auf
eine Datei, die ein anderer Tab hält, wird mit Hinweis abgebrochen. Ungespeichert ist ein Dokument, wenn sein Stand im
Speicherformat (`CharacterStore`/`NpcGroupStore.serialize`) vom zuletzt geladenen oder gespeicherten abweicht. Nie
gespeicherte Dokumente (Neu, Vorlage, Beta-Kopie) gelten immer als ungespeichert. Tab und Fenstertitel tragen dann
„*“. Der Stern wird nach jedem Maus- bzw. Tastenloslassen im Dokument neu geprüft und, für Änderungen über modale
Dialoge, wenn das Hauptfenster den Fokus zurückbekommt. Die Rückfrage beim Schließen vergleicht immer frisch. Rückfrage „Speichern / Verwerfen / Abbrechen“ bei ✕, Datei › Schließen (Strg+W), Beenden und
Fenster-X. Beim Beenden kommt sie je Dokument nacheinander, Abbrechen oder eine abgebrochene Dateiauswahl stoppt den
Vorgang. Der Spielleiter-Modus gilt je Tab und zählt nicht als Änderung. Die Anzeige-Einstellungen wirken auf alle
Tabs, die Regeln auf den aktiven Charakter.
**Warum:** Nutzerwunsch und -entscheidungen 2026-11-19. Der Vergleich ersetzt das Änderungs-Flag, das das alte Chummer
an über 450 Stellen setzte, und kann keine Änderung übersehen. Eine Liste zuletzt geöffneter Dateien ist
zurückgestellt. `docs/plaene/archiv/mehrere_dokumente_plan.md`.

### ADR-067: Charakterbogen als PDF (2026-11-19)
Datei › „Charakterbogen exportieren (PDF) …“ (Strg+P, nur für Charaktere) schreibt einen eigenen Bogen mit PDFBox.
Anordnung nach dem GRW-Bogen (PDF-Seiten 407/408, gedruckt S. 406/407), ohne dessen Artwork, schwarz-weiß und
druckfreundlich, mit eingebetteten Schriften Inter und Chakra Petch:
- **Seite 1:** Charakterdaten, Portrait oder leerer Rahmen, vier Attributblöcke, Fertigkeiten mit Würfelpool, Gaben &
  Handicaps, Aussehen, Attributproben, Zustandsmonitor mit Marker im Kästchen und gestrichelter Überzahl.
- **Seite 2:** Connections, Implantate, Kommlink mit Programmen, Ausrüstung, Fern- und Nahkampf mit Pool, Panzerung,
  Fahrzeug, Zauber/Adeptenkräfte/Komplexe Formen, Geister/Sprites.
- **Fortsetzungsseiten:** Listenreste, situative Pools, Foki, Initiation und Notizen; eine gekürzte Beschreibung steht
  dort vollständig.

Bleistiftfelder bleiben leer: Nuyen, Karma aktuell, aktuelles Edge und die Schadenskästchen. Karma gesamt und Ruf
werden eingetragen. Die Werte stammen von einer schadenfreien Kopie des Charakters, auf dem Bogen stehen nur
Fertigkeiten mit Wert. Der Export von Schergengruppen und Crittern kommt später.
**Warum:** Nutzerentscheidungen 2026-11-19. Der Fallout-Bogen (dort ADR-039) hat sich bewährt, und das GRW-Layout
kennen Spieler. `docs/plaene/archiv/charakterbogen_plan.md`.

### ADR-068: Optionale Kräfte von Geistern und Sprites, aufklappbare Einträge (2026-11-19)
Beim Hinzufügen eines Geistes bzw. Sprites werden die optionalen Kräfte bzw. Komplexen Formen gewählt, je 3 volle Punkte
Kraft bzw. Stufe eine (GRW S. 347, 282). Jede Option höchstens einmal, nur aus der Liste der Art; die Grenze gilt auch im
Spielleiter-Modus. Gewählte Optionen stehen danach fest und haben keinen Entfernen-Knopf. Fehlen Optionen (Dateien von
vorher), lassen sie sich im aufgeklappten Eintrag nachtragen, bis die Zahl erreicht ist. Gespeichert in
`SpiritEntry.options`; unbekannte Namen fallen beim Laden weg. Der große Tooltip am Namen entfällt: Jeder Eintrag lässt
sich aufklappen (nicht gespeichert) und zeigt Werteblock, Bewegung, Fertigkeiten, Kräfte und Optionen, jede Kraft mit
ihrer Wirkung als eigenem Tooltip. Der PDF-Bogen zeigt die Optionen im Namen, z.B. „Feuergeist (Grauen)“.
**Warum:** Beta-Befund und Nutzerentscheidung 2026-11-19: Der Tooltip zeigte alle Kräfte samt Wirkung und war zu groß;
das GRW lässt die Optionen bei der Beschwörung wählen. Das C#-Original kennt keine Optionen.
`docs/plaene/archiv/geister_optionen_plan.md`.

### ADR-069: Gesperrt immer mit Grund, einheitliche BP-Grenze (2026-11-19)
- **+/−-Zeilen:** `RowModel.incrementProblem()` liefert den Grund statt nur ja/nein; die Prüfungen in `Character`
  (`getAttributeRaiseProblem`, `getSkillRaiseProblem`, `getGroupRaiseProblem`, `getKnowledgeSkillRaiseProblem`,
  `getComplexFormRaiseProblem`) nennen die Regel mit GRW-Seite. `IncrementWiring` ergänzt Höchstwert, BP und Karma.
  Ein gesperrter +-Knopf trägt `:blocked` (sieht deaktiviert aus) und den Grund als Tooltip, ein Klick zeigt ihn als
  Hinweis. JavaFX zeigt an deaktivierten Controls keinen Tooltip, deshalb nicht `setDisable`.
- **Auswahldialoge:** Nicht wählbare Einträge sind abgeblendet (`:blocked`), aber auswählbar; der Detailbereich nennt
  den Grund, OK ist gesperrt.
- **BP-Grenze:** Käufe über Dialoge (Gaben, Zauber, Komplexe Formen, Kontakte, gebundene Geister und deren Dienste,
  Fokusbindung) sind bei der Erschaffung gesperrt, wenn die BP nicht reichen, wie die +/−-Knöpfe
  (`Character.getBpShortfallProblem`). Das Modell selbst lässt Überziehen zu, weil Vorlagen und Ladepfad schrittweise
  aufbauen. Den Abschluss sperren überzogene BP (GRW S. 104) und negatives Restgeld (S. 111), beide in
  `getFinalizeProblems`; Essenz unter 0 bleibt eine Warnung.
- **Fertigkeiten alphabetisch:** Standardansicht, die Wahl steht in den Preferences. Die rechte Liste enthält alle
  Fertigkeiten; die einer noch gekoppelten Gruppe stehen mit dem Gruppenwert und gesperrt mit Grund da (überholt den
  Alphabet-Modus aus `docs/plaene/archiv/skills_sortierung_plan.md`, Abschnitt 13).

**Warum:** Beta-Befunde und Nutzerentscheidung 2026-11-19: Gesperrte Knöpfe und Einträge nannten keinen Grund, und
Dialogkäufe konnten anders als die Knöpfe BP überziehen.

### ADR-070: Käufe im Spielleiter-Modus bei der Erschaffung gratis (2026-11-20)
Beim Einschalten des Spielleiter-Modus bei der Erschaffung merkt sich der Charakter die Kosten jedes Eintrags
(`GmAllowance`). Jeder spätere Zuwachs (Neukauf, Einbau, Steigerung von Connection/Loyalität, Stufe einer Komplexen
Form, Diensten, Lebensstil) wird dem Eintrag als Gratis-Anteil gutgeschrieben (`gmFreeNuyen` bzw. `gmFreeBp`, Fokusbindung
`gmFreeBindingBp`, Zauber als Namensliste) und zählt nie gegen BP bzw. Restgeld, auch nach dem Ausschalten nicht.
Gutgeschrieben wird vor jeder BP- und Restgeld-Rechnung, beim Ausschalten und beim Speichern. Der Ausgangsstand je
Eintrag steigt nur, Senken und erneutes Steigern im Modus schenkt also nichts. Der Gratis-Anteil deckt bis zum
Höchststand im Modus: Wird ein Eintrag danach ohne Modus gesenkt und wieder gesteigert, bleibt das bis dahin gratis
(Spielleiter-Werkzeug, bewusst einfach). Gaben und Handicaps: Der Gratis-Haken ist im Modus vorbelegt, ein vom
Spielleiter vergebenes Handicap bringt also keine BP (Eingriffe belasten das Budget weder, noch stocken sie es auf).
Die Oberfläche fragt nach jeder Änderung `consumeGmCredit()` ab und baut bei einer Gutschrift einmal neu auf, weil die
Tabs beim Aufbau schon vor der Gutschrift lesen. Attribut-, Fertigkeits- und Wissenspunkte zählen weiter. Eine
Kennzeichnung am Eintrag gibt es seit ADR-071 nicht mehr. In der Karriere bucht der Modus Käufe mit 0 (ADR-071). Alte
Dateien: Anteil 0.
**Warum:** Beta-Befund und Nutzerentscheidungen 2026-11-20: Im Modus kostete die Erschaffung weiter BP und Restgeld.
`docs/plaene/archiv/gm_gratis_plan.md`.

### ADR-071: Gratis-Käufe in der Karriere, mitgeliefertes Zubehör ersetzen und ausbauen (2026-11-24)
- **Gratis-Kauf:** Der Kaufdialog der Karriere (`TabServices.chargeFailed`, Karma und Nuyen, auch Schuldentilgung)
  hat einen Haken „Gratis“. Gratis bucht einen Eintrag mit dem normalen Text und 0, ohne Zusatz; Rückgängig greift wie
  bei jeder Buchung. Bei zu wenig Guthaben geht nur gratis. Gaben mit Gratis-Haken buchen in der Karriere ebenfalls
  0 Karma. Der Spielleiter-Modus bucht Käufe in der Karriere ohne Dialog mit 0 (vorher gar nicht); Steigern und Senken
  über die ±-Knöpfe bleibt im Modus ohne Buchung.
- **Keine Gratis-Kennzeichnung:** „(gratis)“ am Namen und der Hinweis im Detail (ADR-070) entfallen; nachvollziehbar
  ist ein Geschenk über das Protokoll.
- **Mitgeliefertes Zubehör ersetzen:** Ein Teil mit Einmal-Regel (Gasventil, Smartgun, Schockpolster) ersetzt ein
  mitgeliefertes derselben Regel nach Rückfrage; es sitzt an dessen Stelle (keine Halterung), kostet den vollen Preis,
  und die RK des alten Teils (`<included rc>`) fällt weg. Ein Gasventil nur durch ein stärkeres: GRW S. 367 verbietet
  ein zweites und den Ausbau, nicht das Aufrüsten; der Archetyp Straßensamurai rüstet selbst von 2 auf 3 auf. Das
  interne Gasventil der White Knight ist laut Waffentext nicht aufwertbar (`replaceable="false"`). Ein gleiches Teil
  wie ein mitgeliefertes (z.B. zweiter Schallunterdrücker) ist erlaubt, mit Ja/Nein-Rückfrage.
- **Ausbauen:** Regel-Option „Mitgelieferte Teile von Waffen ausbauen“ (`RuleOptions.removeIncludedParts`), für
  Gasventile eine Hausregel gegen S. 367; ohne Erstattung. Gekaufte Gasventile bleiben fest eingebaut.
- **Mitgelieferte Lasermarkierer** tragen jetzt die Regel `LASER_SIGHT` und geben +1 (vorher wirkungslos).
- **Deutsche Kürzel:** Attribute zeigen KON/GES … wie im GRW (Anzeigename „Konstitution“); der Enum-Name bleibt der
  Schlüssel in XML und Speicherdatei. **Deutsche Dialogknöpfe** über `DialogButtons` statt der JavaFX-Standardknöpfe.
- **Knöpfe nach Ort:** Leisten und Detailbereiche Icon + Text (`iconTextButton`), kompakte Zeilenknöpfe nur Icon.

**Warum:** Beta-Befunde Lauf 3 und Nutzerentscheidungen 2026-11-23/24 (E1–E9). Das C#-Original erlaubt das Aufrüsten
faktisch über RK-Gruppen (nur das stärkste Gasventil zählt). `docs/plaene/archiv/beta_lauf3_befunde_plan.md`.

### ADR-072: Fertigkeiten-Tab vertikal geteilt, Fertigkeitsgruppen klappbar (2026-11-28) — Teilung und Umsetzung des Klappens überholt durch ADR-084
- **Teilung:** links Sortierung und aktive Fertigkeiten, rechts Wissensfertigkeiten über die volle Höhe (vorher fest
  220 px unten). Beide Spalten stehen linksbündig in Inhaltsbreite, freier Raum erst rechts daneben
  (`view.grid.ContentWidthColumns`). Reicht die Breite nicht, teilen sie 2/3 zu 1/3, keine Spalte bekommt mehr als
  ihren Bedarf oder weniger als ihre Mindestbreite. Kein verschiebbarer Trenner: Ein zuerst geplanter `SplitPane`
  mit Start 2/3 hätte den freien Raum zwischen die Spalten gelegt.
- **Gruppen klappen:** In der Ansicht nach Kategorie hat jede Fertigkeitsgruppe einen Pfeil vor dem Namen; zugeklappt
  bleibt die Kopfzeile mit Gruppenwert, die Mitglieder verschwinden. Nur Gruppen, nicht Kategorien. Zugeklappte Gruppen
  gelten global (`display.skillGroupsCollapsed`), Standard alles aufgeklappt. Die Mitgliedszeilen werden aus dem Grid
  genommen statt ausgeblendet, weil die Zeilen-Refresher die Sichtbarkeit einzelner Knöpfe selbst steuern.
- **Alphabet-Ansicht:** Gruppen und Fertigkeiten untereinander mit einer Bildlaufleiste statt zwei Spalten; ohne
  gekoppelte Gruppe entfällt der Gruppenblock. Inhalt der Listen wie ADR-069.
- **Kostenspalte optional:** Einstellungen → Anzeige, Standard an, global (`display.costColumnShown`). Gilt für alle
  +/−-Zeilen (Attribute, Fertigkeiten, Gruppen, Wissensfertigkeiten, Kontakte, Komplexe Formen): `IncrementWiring`
  blendet das Kostenlabel jeder verdrahteten Zeile aus, die Spalte fällt über `hidemode 3` weg, die Überschrift bleibt
  leer. Die Kosten stehen weiter in der Kaufbestätigung und in der Fußzeile. Nicht betroffen sind Nuyen-Preise,
  Gaben-BP und Kraftpunkte, weil sie keine +/−-Kosten je Stufe sind.

**Warum:** Erstes Nutzerfeedback zu Chummer Reborn: Der Tab verschwendete Platz und wirkte auf kleinen Bildschirmen
klobig. Nutzerentscheidungen 2026-11-28, `docs/plaene/archiv/fertigkeiten_layout_plan.md`.

### ADR-073: Runner-Kompendium als erster Zusatzband, Gaben mit Zahlenwirkung (2026-11-29)
- **Buch `RC`:** Eintrag in `books.xml`, je Charakter zuschaltbar, für neue Charaktere aus (ADR-061). Paket 1 bringt
  die allgemeinen Gaben und Handicaps (RK S. 102–116, 121 Einträge, am Seitenbild geprüft). Nicht aufgenommen:
  Mafiasoldat, Feind und Vendetta (brauchen Connections, späteres Paket), Verhaltenskodex (Optionalregel). Gelöscht und
  Pazifist bleiben in der GRW-Fassung. Adrenalinschub kostet 15 GP wie in der Beschreibung S. 102 (die Übersicht S. 129
  nennt 5).
- **`QualityModifier`:** Wirkungen mit Art, Ziel und Zahl (`<modifier kind target value>` in `<bonus>`), weil die
  bisherigen Bonus-Tags weder Ziel noch Wert tragen. Ziele: Fertigkeit, `group:<Gruppe>`, `select` (Auswahl beim
  Kauf), Wissenskategorie, Lebensstilstufe. Werte stehen je Stufe ausdrücklich im Katalog statt Wert × Stufe.
  Feste Zahlen rechnen (Werte, Pools, Monitor, Ressourcen, Verfügbarkeit, Lebensstil), Situatives bleibt Kurzwirkung
  (wie ADR-044).
- **Modifizierter Fertigkeitswert (GRW S. 91):** Gaben-Boni auf Fertigkeiten höchstens bis zum 1,5-Fachen des
  natürlichen Werts (abgerundet); Katzenhafts „erst ab Stufe 2“ folgt daraus. Karma-Steigerungskosten in der Karriere
  nach dem neuen modifizierten Wert (Seitenbild: das GRW sagt ausdrücklich „modifizierter Wert“); Erschaffung
  unverändert. Wissensfertigkeiten: Bonus nur mit eigenem Wert, höchstens 6. Aktionssofts ersetzen weiter nur den Wert.
- **Erschaffungswerte:** Reiche Eltern 60 BP Ressourcen; beim Entfernen sinken die Ressourcen auf 50 (steht in der
  Rückfrage). Verschuldet: Startgeld außerhalb der Grenze, Schuld = Startgeld + 50 %, bei jedem Lebensstil-Ereignis
  (Monat bezahlen, aussetzen, Stufe wechseln) +10 % auf die Restschuld, Tilgung in frei wählbaren Beträgen; die
  Restschuld wird gespeichert. Mit Treuhandfonds gibt es keine Lebensstil-Ereignisse und damit keinen Zins.
  Treuhandfonds: Lebensstil fest und kostenlos, Taschengeld nur als Hinweis. Spezialausrüstung als Stufen 1–3: so viele
  ganze Gegenstände über Verfügbarkeit 12 bis 20 bei der Erschaffung; Einbauten (Zubehör, Modifikationen, Geräte in
  Geräten) bleiben bei 12, weil sie keine Ausnahme belegen.
- **Gaben-Maximum und Gruppen:** Begrenzt eine Gabe ein Gruppenmitglied (Analphabet: Computer 1), kann die Gruppe
  nicht darüber steigen, auch nicht im Spielleiter-Modus. Blitzreflexe entfallen neben jeder anderen Reaktions- oder
  Initiativesteigerung, auch Gesteigertes körperliches Attribut.
- **Ohne Rechnung, nur Kurzwirkung:** Geistige Behinderung, Manisch-depressiv, Computer-Analphabet und weitere Würfelmali
  auf Attributproben oder ganze Probenarten, weil es dafür noch keine Wirkungsart gibt.

**Warum:** Erster Zusatzband nach dem Release; Paket 1 ist die Grundlage für Metavarianten und Connections.
Nutzerentscheidungen 2026-11-28/29, `docs/plaene/archiv/rk_paket1_gaben_plan.md`.

### ADR-074: Metavarianten und metagenetische Gaben, Dialog „Neu“ als Wizard (2026-11-29)
- **Metavarianten zurück (überholt ADR-047 für RK-Charaktere):** Die 17 Varianten des Runner-Kompendiums (S. 75–77)
  stehen als `<variant>` mit Quelle `RC` in `metatypes.xml`. Sie übernehmen Spannen, Edge und Bewegung ihres
  Grundmetatyps und haben eigene GP und angeborene Qualities, auch mit Auswahl (`<quality choice="AGI">`).
  Angeborene Qualities kosten keine eigenen GP und zählen nicht gegen die 35 GP. „Resistenz gegen Pathogene und
  Toxine (2)“ und „+1 Reichweite“ fehlen wie schon beim Grundmetatyp.
- **Metagenetisch (`<metagenetic/>`):** 47 Gaben und 26 Handicaps (S. 118–127) mit Stufen und Varianten. Gaben wählen
  nur Metavarianten (S. 117), Handicaps nur die Spielleitung (Wechselbälger seit ADR-075, S. 124). In der
  Karriere sind beide nicht abbaubar. Gekaufte metagenetische Gaben zählen normal gegen die 35 GP. Die RK-Gaben
  Restlichtverstärkung und Infrarotsicht heißen „… (metagenetisch)“, weil die gleichnamigen GRW-Fähigkeiten der
  Metatypen im Katalog stehen.
- **Rechnende Wirkungen:**
  - Attributgrenzen (`ATTRIBUTE_MIN/MAX`): Metagenetische Verbesserung, Behindertes Attribut. Das verstärkte Maximum
    verschiebt sich um denselben Wert und wird nicht neu mit 1,5 gerechnet. Ändert sich das Minimum, verschiebt sich der Wert mit,
    damit gekaufte Punkte und BP gleich bleiben.
  - Neotenie (−2 Kästchen).
  - Feste Würfel: Glamour, Böse Ausstrahlung, Affenfüße, Satyrbeine, Schwimmhäute, Ruderschwanz.
  - Bewegung in Prozent (`MOVEMENT_PERCENT`, Schnelligkeit/Satyrbeine +50, Fettsucht −50; mehrere addieren sich,
    das Buch sagt dazu nichts).
  - Lebensstilkosten in Prozent (`LIFESTYLE_COST_PERCENT`: Ogermagen, Photometabolismus, Schnabel).

  Natürliche Panzerung, Waffen und Reichweite sowie Fremdbuch-Mechanik bleiben Kurzwirkung.
- **Dialog „Neu“:** Für einen Charakter fragt er je Zusatzband aus `books.xml` (`<description>`), ob damit gespielt wird
  (Ja/Nein). Erst danach erscheint die Metatyp-Auswahl, mit Ja einschließlich der Varianten. Die gewählten Bücher sind
  am neuen Charakter eingeschaltet. Die Kopfzeile zeigt Varianten nur bei aktivem Runner-Kompendium; eine gewählte
  Variante bleibt beim Abschalten und erscheint als Inhalt aus abgeschaltetem Regelwerk.

**Warum:** Paket 2 des Runner-Kompendiums. Den Wizard hat der Nutzer vorgeschlagen, er ist für weitere Bücher
erweiterbar. Nutzerentscheidungen 2026-11-29, `docs/plaene/archiv/rk_paket2_metavarianten_plan.md`.

### ADR-075: Wechselbälger und Drakes (2026-11-29)
- **Wechselbalg (Klasse I–III, RK S. 77–78):** Die Gabe öffnet einen Rahmen (`CHANGELING_GIFT_BUDGET`/
  `CHANGELING_HANDICAP_BUDGET`: 10/5, 20/10, 30/15 GP). Mit ihr sind metagenetische Gaben und Handicaps wählbar, auch
  für Grundmetatypen. Metagenetische und als metagenetisch zulässige Einträge (`<metageneticOption/>`, 15 Grundeinträge
  aus GRW und RK laut S. 117) zählen bis zur Höhe des Rahmens nicht gegen die 35 GP, der Überschuss schon; die Gabe
  selbst zählt mit. Die BP kosten alle weiter. Ein nicht ausgeschöpfter Rahmen sperrt den Abschluss und steht im Status.
  Wird der Wechselbalg entfernt, bleiben die metagenetischen Einträge (Hinweis in der Vorschau); Gaben oder Handicaps
  über 35 GP sperren dann allgemein den Abschluss (`Character.getQualityProblems`).
  Handicaps darf der Spieler selbst wählen (das RK lässt die Spielleitung aussuchen, die App erzwingt das nicht).
- **Ruhende Metagene (5 GP Mensch, 10 GP andere) und Latente Dracomorphose (5 GP):** nur Kurzwirkung und Ausschlüsse.
  5 GP nur für die menschliche Grundform (`<baseFormOnly/>`), die Menschenvariante Nartaki zahlt 10 GP; `<metatypes>`
  darf dazu auch eine Variante selbst nennen.
  SURGE und Dracomorphose im Spiel baut die Spielleitung von Hand im Spielleiter-Modus um (120 Karma über das Log).
- **Drake (65 GP, je Dracoform ein Eintrag, Gruppe „Drake“):** `<outsidequalitylimit/>` nimmt ihn aus der 35-GP-Grenze
  (S. 79). Er bringt Magie 1 und Astralzugang (Askennen, Astralkampf), Zauberei nicht. Ohne Adept, Magieradept oder
  Zauberer sind Initiation (auch in der Seitenleiste) und Foki gesperrt (`Character.getDrakeMagicProblem`), auch im
  Spielleiter-Modus, weil das Buch keinen Weg dazu kennt; verliert ein initiierter Drake die Gabe, nennen Vorschau und
  Status die Sperre. Erkannt wird der Drake an der Gruppe „Drake“. Die
  Attribute der Drake-Gestalt (`DRACOFORM_ATTRIBUTE`, S. 80) zeigt eine Hinweiskarte im Attribut-Tab: natürlicher Wert
  plus Adeptenkräfte plus Änderung, ohne Implantate (S. 79); die metamenschliche Gestalt bleibt unverändert. Kräfte,
  Flug und Reichweite bleiben Kurzwirkung.

**Warum:** Paket 3 des Runner-Kompendiums. Nutzerentscheidungen 2026-11-29,
`docs/plaene/archiv/rk_paket3_wechselbaelger_drakes_plan.md`.

### ADR-076: Gruppen- und virtuelle Connections, Feinde (2026-11-29, teilweise ersetzt durch ADR-086)
- **Art und Modifikatoren (RK S. 132, 137):** `Contact` hat eine Art (`ContactKind`: Person, Gruppe, virtuell).
  Gruppen haben die vier Modifikatoren aus `GroupModifier` (Mitglieder, Einfluss, Magie, Matrix), virtuelle nur
  Mitglieder und Matrix und dazu eine Netzwerkart (nur Angabe). Die BP rechnen nach der modifizierten Stufe
  (Beispiel S. 134: 2 + 4 + 1 = 7, mit Loyalität 2 also 9 BP). Harte Grenze 14 für Grundstufe und Modifikatoren,
  der Spielleiter-Modus darf darüber; sein Gratis-Anteil (ADR-070) rechnet ebenfalls mit der modifizierten Stufe
  (`Contact.getRatingPoints`). Art, Modifikatoren und Feinde zeigt der Kontakte-Tab nur mit aktivem RK; geladene
  Feinde erscheinen auch ohne, dann ohne Art und Modifikatoren.
- **Feinde (RK S. 110, 140):** eigene Liste (`Enemy` mit einer `Contact` als Connection und Feindschaftsstufe 1–6).
  Das Handicap Feind ist kein Katalogeintrag, sondern eine abgeleitete Zeile im Gaben-Tab. Sein Wert ist die Summe
  aus modifizierter Connection und Feindschaftsstufe, höchstens 25 GP. Er zählt gegen die 35 GP aus Handicaps und
  bringt BP; jeder Feind gibt +1 Schlechten Ruf. In der Karriere ändert nur der Spielleiter-Modus die Feinde.
- **Mafiasoldat (S. 106):** Die Gabe erzeugt die Gruppen-Connection „Verbrechersyndikat“ mit Connection 2,
  Mitglieder +4 und Einfluss +2 (zusammen 8, die Aufteilung nennt das Buch nicht) und Loyalität 4, kostenlos.
  Stufen, Art und Entfernen sind gesperrt, Name und Beschreibung frei. Mit der Gabe entfällt sie; die Rückfrage
  nennt das.
- **Vendetta (S. 115):** wählbar nur mit einem Feind ab Feindschaftsstufe 4; fällt der Feind weg, sperrt das den
  Abschluss.

**Warum:** Paket 4 des Runner-Kompendiums. Nutzerentscheidungen 2026-11-29,
`docs/plaene/archiv/rk_paket4_connections_plan.md`.

### ADR-077: Erweiterter Lebensstil, Lebensstilgaben, Mitbewohner (2026-11-29) — teilweise überholt durch ADR-089
- **Einfach oder erweitert:** Mit aktivem Runner-Kompendium ist der Lebensstil je Charakter einfach (GRW-Stufe) oder
  erweitert (RK S. 160–166).
  - Erweitert gibt es fünf Kategorien (`LifestyleCategory`) mit Stufen (`LifestyleGrade`, Wohngegend zusätzlich
    Z-Zone/Barrens 0 und Luxus-AAA 7 LP) und Lebensstilgaben (`lifestyle_qualities.xml`, 31 Gaben und 37 Handicaps,
    S. 169–173).
  - Die LP-Summe ergibt über `LifestylePoints` (Tabelle S. 160) die Kosten.
  - `Lifestyle.getLevel()` liefert erweitert die höchste GRW-Stufe, deren LP-Summe die eigene nicht übersteigt.
    Startkapital, Bogen und Abschluss bleiben so unverändert.
  - Der Wechsel nach erweitert behält die Kosten; der Wechsel zurück verliert die Lebensstilgaben. Der Modus ist nur
    bei der Erschaffung wählbar; in der Karriere ändert „Lebensstil ändern“ mit Buchung.
  - Ein Treuhandfonds legt auch den erweiterten Lebensstil auf seine Stufe fest.
- **Mitbewohner (beide Modi, GRW S. 312, RK S. 167):** +10 % je Person, addiert mit den Prozenten aus Gaben (Ogermagen).
- **Zahlungsverzug erweitert (RK S. 168):**
  - Gezahlter Betrag → gedeckte LP. Bei Prozenten (Mitbewohner, Ogermagen) wird der Betrag erst auf Grundkosten
    umgerechnet, weil die Tabelle für Grundkosten gilt (das RK regelt das nicht). Unbezahlte LP × 2 Würfel, Vermieter
    ±2; die Erfolge sind editierbar.
  - Der Nutzer wählt je Kategorie die neue Stufe, bis jeder Erfolg 1 LP gekostet hat (mehr wegen der Stufensprünge ist
    erlaubt, weniger nur, wenn nichts mehr tiefer kann); die Lebensstilgaben bleiben.
  - Der Rest des Monats wird Schuld, die bezahlten Monate bleiben wie beim GRW-Aussetzen. Tilgen stellt die Kategorien
    von vor dem Verzug wieder her.
  - Der einfache Modus behält GRW S. 312.
- **Karriere:** Kategorien und Lebensstilgaben ändern sich mit „Lebensstil ändern“ wie ein Stufenwechsel (erster Monat
  gebucht). Mitbewohner gelten ab dem nächsten Monat; ihre Änderung steht als Log-Eintrag ohne Betrag (Rückgängig).
- **SIN-Hinweise (RK S. 168):** Nur Statushinweis, nur mit RK und ohne Handicap SIN-Mensch. Ohne gefälschte SIN
  höchstens 7 LP; mit gefälschter SIN der Stufe s jede Kategorie höchstens s + 1 LP.
- **Kleinausrüstung:** Grenzkontroll-Ausrüstung RK S. 38 (drei neue Kategorien im Bereich Sicherheit) sowie die
  Haushaltsdrohnen (S. 159) und der Renraku Infiltrator (S. 38) stehen mit Quelle RC im Katalog.
  - Post-Mortem-Modifikationen und die MDA-Subdermalschicht fehlen, weil es keine Cybergliedmaßen gibt (ADR-048).
  - Die Haushalts-Autosofts stehen nur in der Notiz, weil sie keine GRW-Autosofts sind.

**Warum:** Paket 5a des Runner-Kompendiums (Version 1.1). Nutzerentscheidungen 2026-11-29,
`docs/plaene/archiv/rk_paket5a_erweiterter_lebensstil_plan.md`; mehrere Lebensstile und permanenter Kauf folgen mit 5b.

### ADR-078: Mehrere Lebensstile, permanenter Kauf ganz und teilweise (2026-12-07) — teilweise überholt durch ADR-089
- **Permanenter Kauf (GRW S. 312, für alle):** Der ganze Lebensstil kostet einmal 100 Monatskosten, danach keine Monate
  mehr (Monate, „Monat bezahlen“ und „Aussetzen“ gesperrt mit Grund). Der Kaufpreis wird beim Kauf gemerkt; spätere
  Prozente (Ogermagen) ändern ihn nicht. Bei der Erschaffung zählt er gegen das Ressourcengeld und lässt sich
  zurücknehmen, in der Karriere wird er gebucht.
  - Permanent Gekauftes lässt sich nicht steigern (RK S. 167): Stufe, Kategorien, Gaben und Mitbewohner sind gesperrt,
    bis verkauft ist; Stufenwechsel und „Lebensstil ändern“ verweigert auch das Modell.
  - Solange Schulden oder ein Verzug offen sind, ist kein Kauf möglich: Er würde die gesenkten Stufen bezahlen, und
    „Schulden tilgen“ brächte die alten kostenlos zurück.
  - Verkauf nur in der Karriere und ab Mittelschicht: 2W6 × 10 % des Kaufpreises, 1W6 ohne SIN-Mensch oder in Eile;
    der Wurf ist editierbar (`LifestyleSaleDialog`), der Erlös wird als Verkauf gebucht. Danach bleibt der Lebensstil
    als normaler mit einem bezahlten Monat (das Buch sagt nichts dazu).
- **Teilkauf (RK S. 167, nur erweitert):** Eine Kategorie kostet ihren Anteil an allen LP × Monatskosten aller LP × 100
  (Beispiel Kat: Unterhaltung 4 von 20 LP → 200.000 ¥). Danach rechnen die Monatskosten nur die übrigen LP;
  Lebensstilgaben und Mitbewohner bleiben laufend. Die gekaufte Kategorie ist gesperrt und sinkt beim Verzug nicht. Der
  Verkauf einer Kategorie folgt der Regel des ganzen Lebensstils, „ab Mittelschicht“ bezogen auf ihre Stufe. Ein späterer
  Kauf des ganzen Lebensstils kostet nur den Rest und schließt die Kategorien in den Kaufpreis ein.
- **Mehrere Lebensstile (RK S. 167, nur mit RK):** `Equipment` hält eine Liste, der **Hauptlebensstil steht vorn**
  (`getMainLifestyle()`). Nur er bestimmt Startkapital (GRW S. 114) und Treuhandfonds (RK S. 107); solange ein
  Treuhandfonds zahlt, lässt sich die Markierung nicht verschieben. Kosten addieren sich in ¥; Gaben mit
  Kostenprozenten gelten für jeden Lebensstil. Ein neuer Lebensstil beginnt als Straße (kostenlos). Anlegen,
  Umbenennen, Hauptlebensstil wechseln und Entfernen schreiben in der Karriere einen Log-Eintrag ohne Betrag
  (Rückgängig). Ein Lebensstil mit offenen Schulden lässt sich nicht entfernen. Ohne RK bleibt es bei einem; vorhandene Zusatzlebensstile bleiben und melden das
  abgeschaltete Regelwerk (ADR-061).
- **Datei:** `lifestyles` (Liste, Hauptlebensstil zuerst) mit Name, permanent, Kaufpreis und gekauften Kategorien; das
  alte Feld `lifestyle` wird nur noch gelesen und als einziger Lebensstil übernommen.

**Warum:** Paket 5b des Runner-Kompendiums (Version 1.1). Nutzerentscheidungen 2026-11-29,
`docs/plaene/archiv/rk_paket5b_lebensstile_permanent_plan.md`.

### ADR-079: Karma-Erschaffung (2026-12-07)
- **Erschaffungsart:** Im Dialog „Neu“ wählt man für einen Charakter BP (GRW) oder Karma (RK S. 44–47); Karma nur mit
  angehaktem Runner-Kompendium. Die Art steht danach fest (`CreationMethod`, gespeichert als `creationMethod`, alte
  Dateien sind BP). Archetypen und Vorlagen bleiben BP-Charaktere.
- **Startkarma:** 500 (einfach), 750 (normal, vorausgewählt), 1.000 (fortgeschritten) oder eine eigene Zahl
  (100–5.000). Die Spielleitung legt es fest (RK S. 44), deshalb ist es bei der Erschaffung im Spielleiter-Modus im
  Kopf des Charakters änderbar.
- **Kosten:** Die Tabelle des RK (S. 45) ist die Steigerungstabelle der Karriere. Die Summe entsteht aus dem Stand wie
  bei BP (`Character.getSpentKarmaAtCreation`), die +/−-Zeilen zeigen die Kosten des nächsten Schritts und geben bei
  „−“ das Karma zurück. Abweichungen von der Karriere: Connections kosten (Stufe + Loyalität) × 2, Geister bzw. Sprites
  2 je Dienst, Attribute ohne den Zuschlag aus Adeptenkräften. Der Metatyp kostet Karma in Höhe seiner GP (RK
  Schritt 1 und Tabelle; der Kasten „Umrechnung“ mit × 2 gilt für fertige Charaktere, das C#-Chummer berechnet
  standardmäßig nichts).
- **Grenzen:** Attribute samt Edge, Magie und Resonanz höchstens halbes Startkarma (aufgerundet) + 2 × Metatyp-GP; das
  Beispiel des Buchs (455, Magie und Edge außerhalb) gilt als Druckfehler. Gaben und Handicaps je 70 Karma, intern
  weiter 35 GP, damit die rassischen Ausnahmen (ADR-073/075) gleich greifen. Ressourcen 1 Karma = 2.500 ¥, höchstens
  100 Karma (Reiche Eltern +20). Die übrigen Erschaffungsgrenzen gelten wie bei BP; die Verdopplungsgrenze des
  Wissenspools entfällt.
- **Wissen:** Nur die Muttersprache ist kostenlos (RK S. 45). Die Regel-Einstellung „Karma-Erschaffung: freie
  Wissenspunkte“ gibt die Punkte des GRW ((INT + LOG) × 3) wie das alte Chummer: Sie decken die billigsten Stufen
  (erst alle Stufen 1, dann 2 …), Spezialisierungen bleiben bezahlt.
- **Abschluss:** Startkapital wie GRW S. 114. Vom Restkarma gehen höchstens 5 als „Startkarma“ ins Karma-Log (RK
  S. 46), der Rest verfällt; der Abschlussdialog nennt beides.
- **Spielleiter-Gratisanteile (ADR-070)** stehen in der Einheit der Erschaffungsart.
- **Eine Quelle je Wert:** Die Karma-Werte stehen nur in `KarmaCreationCosts`; die Karrierekosten verweisen darauf. Die
  Summen je Bereich (Gaben, Connections, Zauber, Formen, Geister, Foki) gelten für BP und Karma gemeinsam. Ein Test
  sichert ab, dass jeder angezeigte Schritt die Summe genau um seine Kosten erhöht. Anzeigen nennen die Einheit der
  Erschaffungsart, auch beim Metatyp („Elf (30 Karma)“); nach dem Abschluss stehen GP wie bisher als BP.
- **Nicht umgesetzt:** „Das Karmasystem frisieren“ (Initiation, Wandlung usw. bei der Erschaffung, RK S. 46),
  Prioritätensystem, Umrechnung fertiger BP-Charaktere.

**Warum:** Letzter Baustein der Charaktererschaffung aus dem Runner-Kompendium; Release 1.1 erst mit vollständigem RK
(Nutzerentscheidung 2026-12-07). Entscheidungen 2026-12-07, `docs/plaene/archiv/karma_erschaffung_plan.md`.

### ADR-080: Gaben-Wirkungen des Runner-Kompendiums (2026-12-08)
- **Natürliche Panzerung:** Dermalablagerungen (1/1) und Borkenhaut (Stoß +2) kommen wie Dermalpanzerung zur
  Panzerung hinzu (`ARMOR_BALLISTIC`/`ARMOR_IMPACT`). Elefantenhaut (2/5) und Granithaut (3/3) zählen wie ein weiteres
  angelegtes Rüstungsteil (`SKIN_ARMOR_*`): je Ballistik und Stoß gilt der höhere Wert (GRW S. 190), und ihre Werte
  zählen zur Behinderung (RK S. 120). Der Tooltip des Schutzwerts nennt die Gaben, bei Granithaut (`<hardenedarmor/>`)
  mit dem Hinweis auf Verstärkten Panzer (GRW S. 342).
- **Natürliche Waffen:** Fangzähne, Klauen, Hauer, Greifvogelschnabel (Waffenlos), Stachelschwanz, Hörner, Stacheln
  (Exotische Nahkampfwaffe) und Spucken (Exotische Fernkampfwaffe, Säure) stehen als nicht kaufbare RK-Einträge in
  `weapons.xml`; die Gabe verweist mit `NATURAL_WEAPON` darauf. Sie erscheinen wie Implantatwaffen im Waffen-Tab und
  im Bogen (`Equipment.getNaturalWeapons`, alle Waffen außer dem Grundangriff über `getAllWeapons`). Der Schadenscode
  kennt dafür `(STR÷2−N)`. Spucken lädt keine Munition und geht gegen Stoßpanzerung. Der Rüssel bleibt Hinweis.
- **Reichweite und Schaden:** `REACH` ändert die Reichweite aller Nahkampfangriffe (Verlängerte Gliedmaßen +1, Kurze
  Arme −1); `UNARMED_DAMAGE` erhöht wie Kritischer Schlag jeden waffenlosen Angriff, auch natürliche Waffen dieser
  Kategorie (Knochenlanzen +2, Dornen +1). Die Waffen-Hinweise nennen die Gaben.
- **Dauerhafte Würfelmali:** `TEST_DICE` zielt auf Attribute und wirkt auf Fertigkeits- (verbundenes Attribut), Wissens-
  und Attributproben; eine Gabe zählt je Probe nur einmal (Geistige Behinderung, Progerie, Fettsucht, Dornen).
  „Körperliche Probe“ heißt wie beim Schild: Probe mit einem körperlichen Attribut. `SKILL_DICE` kennt zusätzlich
  `category:<SkillCategory>` (Zyklopenauge, Missbildungen); Computer-Analphabet trifft die Gruppen Elektronik und
  Cracken. Die Aufschlüsselung trennt Boni und Mali der Gaben.
- **Manisch-depressiv:** Die Phase (stabil, manisch, depressiv, `ManicPhase`) stellt der Spieler im Status-Panel ein;
  sie wird gespeichert (`manicPhase`, Standard stabil) und wirkt nur mit dem Handicap.
- **Nicht umgesetzt:** situative Mali (Drachen-/Walhaut, Grabklauen, Kurze Arme außerhalb des Kampfs, elektrische
  Geräte bei Computer-Analphabet) bleiben Kurzwirkung; ebenso Mindestwurf-Änderungen und Mali für andere.

**Warum:** Teil des vollständigen Runner-Kompendiums für Release 1.1 (Nutzerentscheidung 2026-12-07). Entscheidungen
2026-12-07/08, `docs/plaene/archiv/rk_gaben_wirkungen_plan.md`.

### ADR-081: Verfügbarkeit, Hotels und Fahrzeuge im Lebensstil (2026-12-08)
- **Verfügbarkeit (RK S. 167):** Je Lebensstil gibt es den Schalter „nicht legal / ohne SIN“ (`illegal`, gespeichert).
  Mit ihm gilt die Hälfte der Kategorie-LP (aufgerundet) plus die LP der Lebensstilgaben minus die der Handicaps; ein
  legaler Lebensstil ist ohne Gaben jederzeit verfügbar, mit ihnen zählt nur deren Anteil. Nie unter 0. Die Kategorie-LP
  sind die LP ohne Gaben (das Beispiel teilt die 10 LP vor den Gaben); einfach die Stufe in allen fünf Kategorien. Das
  Intervall folgt dem Monatspreis aller LP (Tabelle GRW S. 358, `AvailabilityInterval`).
- **Erschaffung:** Über Verfügbarkeit 12 blockiert der Abschluss mit Grund, wie bei Ausrüstung (GRW S. 111); die
  Spezialausrüstung gilt nicht für Lebensstile. Die Auswahlfelder bleiben frei, die Anzeige warnt live.
- **Hotels (RK S. 166):** Fünf Vorlagen (`LifestyleHotel`) setzen Sicherheit, Komfort, Grundversorgung und Wohngegend
  nach der Tabelle, Unterhaltung bleibt; gesperrt, wenn eine dieser Kategorien permanent gekauft ist. Die Summe zeigt
  den Tagespreis (Monatskosten ÷ 30, abgerundet).
- **Fahrzeuge und Arbeitsraum (RK S. 168):** nur Hinweise: ab 20 Kategorie-LP Leasing eines Bodenfahrzeugs, ab 25 zwei
  mit Chauffeur, mit permanentem Kauf auch die Fahrzeuge; die Lebensstilgabe Arbeitsraum nennt die nötige
  Grundversorgung für Laden und Werkstatt. Kostenlose Fahrzeuge im Fahrzeug-Tab gibt es nicht.

**Warum:** Letzter Teil des Runner-Kompendiums für Release 1.1. Entscheidungen 2026-12-08,
`docs/plaene/archiv/rk_lebensstil_rest_plan.md`.

## Architektur und Code

### ADR-010: Ein Top-Level-Typ pro Datei (2026-08-06)
Keine verschachtelten Klassen, Records, Enums oder Interfaces, auch nicht `private`.
**Warum:** Dauerhafte Nutzervorgabe für Übersicht.

### ADR-011: XML-Kataloge mit statischem Loader-Cache (2026-08)
Je Katalog eine XML-Datei und ein `XDataLoader` mit einmaligem Laden; Instanzklassen referenzieren ihr `XData`.
**Warum (r):** Nähe zu den C#-Daten-XMLs erleichtert den Abgleich; Katalogdaten sind unveränderlich.

### ADR-012: Kaufbereiche in `Equipment`, Zugriff über `character.getEquipment()` (2026-10-04)
Alle Kaufkategorien (inkl. Cyber-/Bioware) liegen in `model.character.equipment.Equipment` mit Rückreferenz auf
`Character`; keine dauerhaften Delegatoren. Essenz-Kombinationsregel und Immunabstoßung bleiben in `Character`.
**Warum:** `Character` war zu groß (Sonar S6539); Equipment braucht Modus, Attribute und Fertigkeiten.

### ADR-013: Abwärtskompatibilität der Speicherdateien ist (noch) nicht nötig (2026-08)
Unbekannte Namen beim Laden überspringen statt abzustürzen; Formatänderungen im Ergebnis nennen.
**Warum:** Das Tool ist noch nicht im Einsatz.

### ADR-014: `Skill.linkedAttribute` als Text statt Summentyp (2026-08-08)
**Warum:** Das Feld dient nur der Anzeige; ein Summentyp aus `AttributeType`/`SpecialAttributeType` wäre unnötig.

### ADR-015: Gemeinsame Basis für Auswahldialoge (2026-08-08)
`CatalogSelectDialogController<T>` als Basis aller Katalog-Auswahldialoge.
**Warum:** Jeder neue Katalog brauchte sonst einen fast gleichen Dialog.

### ADR-038: Java 25 LTS, Versionen wie im Fallout2d20-Projekt (2026-11-11)
Toolchain 25, JavaFX 25.0.4, Error Prone 2.50.0, NullAway 0.14.2, Jackson 2.22.4, ControlsFX 11.2.6, MigLayout
11.5.1; gewollte Identitätsvergleiche per `@SuppressWarnings("ReferenceEquality")` an der Methode statt globaler
Abschaltung.
**Warum:** IDE stand schon auf Java 25; Error Prone 2.26 lief unter JDK 25 nicht, die Fallout-Kombination ist
erprobt. Die Prüfung bleibt für künftige echte Verwechslungen von `==` und `equals` aktiv.

### ADR-039: Auslieferung wie Fallout2d20, aber ohne Modularisierung (2026-11-11)
Releases über GitHub (Installer und portables ZIP mit eingebautem Java je Betriebssystem); Chummer bekommt dafür
**kein** `module-info`, sondern nutzt das Plugin `org.beryx.runtime` für nicht-modulare Anwendungen. `distZip` mit den
nativen JavaFX-JARs aller Plattformen entfällt dann.
**Warum:** Nutzer müssen kein Java installieren; eine nachträgliche Modularisierung lohnt den Aufwand nicht.

### ADR-040: Moderne Java-Idiome als Regel (2026-11-11)
Neuer und bestehender Code nutzt die Formen bis Java 25 (Projektregeln Abschnitt 6); umgestellt wurden u.a. 101 ×
`get(0)` → `getFirst()`, ungenutzte Lambda-/Catch-Parameter → `_` und die DOM-Knotenprüfung der XML-Loader
auf `instanceof Element el`. Der Reviewer-Skill prüft auf das Sprachlevel Java 25 und wird bei einem
Versionswechsel mit angepasst.
**Warum:** Nutzervorgabe aus dem Fallout2d20-Projekt; kürzer und zeigt die Absicht (z.B. „Parameter bewusst
ungenutzt“).

### ADR-041: Ein Builder je Tab, zentrale Neuaufbau-Entscheidung (2026-11-11)
Der `CharacterViewController` (vorher 3067 Zeilen) hält nur noch FXML-Knoten, Kopfbereich und Tab-Sichtbarkeit; jeder
Tab ist ein Builder in `view.tab`. Tabs melden fachliche Änderungen über `CharacterTabHost`, der Controller entscheidet
an einer Stelle, was neu gebaut wird. Dienste (`TabServices`) und +/−-Verdrahtung (`IncrementWiring`) sind eigene
Klassen. Das FXML bleibt unverändert (kein `fx:include`).
**Warum:** Der Controller war unübersichtlich; Querabhängigkeiten zwischen Tabs stehen jetzt an einer Stelle statt
verstreut in den Tabs. Nutzerentscheidungen per Rückfrage (Package `view.tab`, fachliche Rückmeldungen, ein Host).

### ADR-042: Kein Regelwerkstext 1:1 in Katalogen und Anzeige (2026-11-11)
Kataloge enthalten nur Werte, Namen, Seitenangaben und eigene Kurzbeschreibungen. Seit 2026-11-11 gilt das für alle
versionierten Dateien, auch Javadoc, Kommentare, Tests und UI-Texte: Regelbelege dort als Seite plus eigene
Zusammenfassung statt Wortlaut. Wörtliche Kurzzitate nur noch in den lokalen Plänen und Analysen (`docs/`, gitignored).
Bestand geprüft und umformuliert am 2026-11-11 (Kataloge 22 Stellen, Java-Code rund 100 Zitate).
**Warum:** Das Projekt wird öffentlich (GPL-3.0), der GRW-Text ist urheberrechtlich geschützt.

### ADR-043: Release-Pakete mit JavaFX aus der JDK, Name und Icon (2026-11-11)
Auslieferung als „Chummer SR4 Reborn“ (Paketname `chummer-sr4-reborn`, Starter `ChummerSR4Reborn`) unter GPL-3.0,
Start mit Version 1.0.0 (statt wie zuerst geplant 0.x: der macOS-Installer lehnt eine führende 0 ab;
Nutzerentscheidung 2026-11-11), einzige Versionsquelle `gradle.properties`. Das Icon ist der
Font-Awesome-Drache in Neon-Cyan `#00E5FF` auf `#0D0F12`, gezeichnet von `GenerateIcons` (Test-Quellen, Task
`generateIcons`) und eingecheckt. Nachtrag 2026-11-15 (Nutzerwunsch): oben rechts eine „4“ in Chakra Petch für die vierte
Edition, der Drache dafür etwas kleiner und nach links unten gerückt. Das Laufzeit-Image (`org.beryx.runtime`) linkt JavaFX als **Module aus der JDK**:
lokal Liberica Full, im CI `setup-java` mit `liberica`/`jdk+fx`. Die feste Modulliste lässt jlink abbrechen, wenn die
JDK kein JavaFX hat; die JavaFX-JARs aus Maven fallen aus dem Image heraus.
**Warum:** `App` erbt direkt von `Application`; ohne JPMS startet JavaFX vom Classpath so nicht (ADR-039). JavaFX als
Module im Laufzeit-Image ist die unterstützte Konfiguration, braucht keine Startklasse als Umweg und entspricht der JDK,
mit der ohnehin entwickelt wird. Name, Version, Icon und Lizenz sind Nutzerentscheidungen per Rückfrage
(`docs/plaene/archiv/release_plan.md`).

### ADR-044: Gaben und Handicaps vollständig nach GRW (2026-11-12) — teilweise überholt durch ADR-047
Der Katalog folgt der Tabelle S. 106 und den Beschreibungen S. 114–122: GRW-Namen (Zauberer, Magieradept,
Technomancer, Glück, Unglück, Körperliche Schwäche, SIN-Mensch …), Stufen und Varianten als eigene Einträge mit
`<group>` (nur einer je Gruppe), Auswahl per `<select>`, Regeln per `<requires>`/`<excludes>`/`<metatypes>`. Nicht-GRW-
Gaben sind entfernt; Qualities der Metavarianten bleiben als nicht wählbare Metatyp-Qualities. Alte Namen in
Speicherdateien werden beim Laden übersetzt. Das 35-GP-Limit gilt ohne Ausnahmen (anders als C#). Der Magieradept
schaltet Zaubern frei (S. 116). Situative Würfelpool-, Zustandsmonitor- und Matrix-Wirkungen stehen nur als
Kurzwirkung im Dialog und Tooltip.
**Warum:** GRW als Wahrheitsquelle (ADR-002); Nutzerentscheidungen 2026-11-11 (übersetzen, entfernen, Metavarianten
unverändert). Die Prüfung mit Begründung an einer Stelle (`getQualityBlockReason`) dient Dialog und Modell zugleich.

### ADR-045: Würfelpools, Zustandsmonitor, Initiative (2026-11-12) — teilweise überholt durch ADR-046 und ADR-065
Pools aus Fertigkeitswert und wirksamem Attribut (S. 146), ohne Wert Attribut − 1 nur bei den nicht kursiven
Fertigkeiten der Tabelle S. 146 und nicht bei Ahnungslosigkeit durch Handicaps (S. 120/122). Der Verletzungsmodifikator
(S. 193) ist in allen angezeigten Pools und Initiativen schon eingerechnet. Schaden wird nur im Karrieremodus
eingetragen und gespeichert; geistiger Überlauf (S. 192) wird nicht automatisch in die körperliche Spalte gebucht.
Spaltengröße aus den natürlichen Werten von KON und WIL (überholt: seit ADR-046 verstärkte Werte). Astrale Initiative nur mit Astralzugang (Zauberer; S. 116
schließt Magieradepten ohne Adeptenkraft aus). Wissensfertigkeiten ohne Wert erlauben Attribut − 1, außer Sprachen
(S. 146 kursiv) und Akademisch/Beruf mit Ungebildet (S. 121). Stufen von
Qualities stehen als `<level>` im Katalog. Matrix-Initiative ist zurückgestellt.
**Warum:** Nutzerentscheidungen 2026-11-12 (Schaden nur Karriere, eigener Tab, Matrix zurückgestellt); Annahmen dort,
wo das GRW schweigt, damit der Bogen ohne Improvement-System schon richtige Grundwerte zeigt.

### ADR-046: Adeptenkräfte (2026-11-12)
Katalog `adept_powers.xml` mit den 19 Kräften S. 229–232; sieben rechnen (Gesteigerte Reflexe, Gesteigertes
körperliches Attribut, Verbesserte Fertigkeit, Verbesserte Wahrnehmung inkl. Askennen, Schmerzresistenz, Mystischer
Panzer, Astrale Wahrnehmung), die übrigen tragen ihre Wirkung als Hinweis. Kraftpunkte = wirksame Magie (nach
Essenzverlust); der Magieradept legt im Tab Adeptenkräfte fest, wie viel Magie in Kräfte geht (S. 229), der Rest gilt
für alle MAG-Fertigkeitspools, die Höchststufe richtet sich nach der vollen Magie. Essenzverlust nimmt zuerst der
Zauberei Punkte (Annahme). Kauf und Steigerung nur mit genug Kraftpunkten (harte Sperre); sinkt die Magie später,
bleiben die Kräfte und der Tab warnt. Gesteigertes körperliches Attribut: Stufen über dem natürlichen Maximum kosten
doppelt, Grenze ist das augmentierte Maximum, Karma-Steigerung nach Gesamtwert (S. 230). Zustandsmonitor und
Panzerungsbehinderung nutzen ab jetzt verstärkte KON/WIL (überholt ADR-045); Mystischer Panzer zählt nicht zur
Behinderung (Annahme). Askennen und Astralkampf nur mit astraler Wahrnehmung (S. 108, 149; auch für den
Magieradepten). Verbesserte Fertigkeit nur für Fertigkeiten, für die S. 232 Kosten nennt (keine Magie/Resonanz).
Schmerzresistenz und Hohe Schmerztoleranz schließen sich gegenseitig aus (S. 116). Gesteigerte Reflexe und
Gesteigerte Reaktion teilen sich den Raum bis zum augmentierten Maximum der Reaktion. Stufen über der Höchststufe (z.B.
nach gesenktem Fertigkeitswert) bleiben mit Warnung stehen. Die Magie-Aufteilung des Magieradepten lässt sich bei der
Erschaffung nicht unter die ausgegebenen Kraftpunkte senken und im Karrieremodus nur noch steigern (S. 116, 229:
Entscheidung je Magiepunkt, kein Umverteilen beschrieben). Kauf, Stufen, Kosten und Kraftpunkte liegen im Teilobjekt
`AdeptPowers` (`character.getAdeptPowers()`, wie `Equipment`); `Character` behält die Wirkungen und das Entfernen
einer Kraft, weil es Fertigkeiten sperren kann.
**Warum:** Nutzerentscheidungen 2026-11-12 (feste Wirkungen rechnen, Aufteilung im Kräfte-Tab, kein Umverteilen im
Karrieremodus); verstärkte Werte, weil
SR4 sie allgemein für abgeleitete Werte nutzt; GRW-Wortlaut „aufwenden“ für die harte Sperre.

## Fachregeln: Entscheidungen, wo das GRW schweigt oder unklar ist

### ADR-016: Weiche Warnungen statt harter Sperren (2026-08, 2026-09-27)
Regelverstöße als Notification; hart blockiert wird nur, wo das GRW eindeutig „muss“ sagt (Restgeld < 0 blockiert den
Abschluss, GRW S. 111). Essenz ≤ 0 bei Erschaffung bleibt bewusst eine weiche Warnung, obwohl GRW S. 111 sie ausschließt.
**Warum:** Nutzerentscheidung; Korrekturen sollen möglich bleiben.

### ADR-017: Magier-Erkennung über `QualityBonusType.GRANTS_SPELLCASTING` (2026-08-08)
Nicht über den Namen der Gabe.
**Warum:** Typsicher und erweiterbar (z.B. Mystischer Adept).

### ADR-018: Tradition als Enum mit Standardwert, kein Pflicht-Gate (2026-08-08)
Hermetisch/Schamanistisch, Default Hermetisch; Zauber sind ohne vorherige Wahl lernbar, jeder Zauber nur einmal.
**Warum:** Das GRW-Kern kennt genau diese zwei Traditionen; ein Zustand „keine Tradition“ bringt nur Sonderfälle.

### ADR-019: Adepten und Wandlung zurückgestellt (2026-08-08)
**Warum:** Eigene Folgefeatures ohne vorhandenes Initiations-/Kräfte-Fundament.

### ADR-020: Technomancer ohne Stream-Auswahl (2026-08-08)
Feste Schwund-Formel „Willenskraft + Resonanz“, keine Stream-Validierung.
**Warum:** Das GRW-Kern kennt den Begriff „Stream“ nicht.

### ADR-021: Komplexe Formen: Cap immer, kein Nachkappen, Start bei Stufe 1 (2026-08-08)
Das Resonanz-Cap gilt in Erschaffung und Karriere; sinkt RES nachträglich, bleiben höhere Stufen bestehen.
**Warum:** GRW formuliert das Cap als durchgehende Regel; Nachkappen würde Karma vernichten (r).

### ADR-022: Cyberware-Erstschnitt: 4 Grades, Essenz auf 2 Nachkommastellen (2026-09-27) — teilweise überholt durch ADR-048
Ohne Cybergliedmaßen, Essenzloch und Kapazität; Essenz mit `BigDecimal`, an einer Stelle gerundet. Immunabstoßung nach
GRW-Funktion (nur Cyberware verdoppelt).
**Warum:** Kleiner, geprüfter Schnitt; `double`-Summen erzeugen Rundungsartefakte.

### ADR-023: Nuyen, Rüstung und Lebensstil (2026-09-27)
Lebensstil nur die 6 GRW-Stufen; Startkapital würfelt die App, Wurf editierbar; Verfügbarkeit ≤ 12 bei Erschaffung,
darüber sichtbar-deaktiviert; Helme/Schilde zählen zur Behinderung (GRW S. 372); durch Behinderung reduzierte GES/REA
fällt vorläufig nicht unter 1 (GRW nennt keine Untergrenze).
**Warum:** Nutzerentscheidungen beim Plan; die Untergrenze wird entfernt, falls weitere Regelwerke sie nicht bestätigen.

### ADR-024: Waffen in drei Ausbaustufen, Bogen als Stufenmodell (2026-09-28)
A Grundkatalog, B berechnete Werte, C Zubehör; Bogen als ein Eintrag mit Mindeststärke 1–8; Unterlauf- und
Flechette-Varianten als Hinweistext; HK-XM30-Umbausätze zurückgestellt.
**Warum:** Kleine Schritte; Bogenvarianten unterscheiden sich nur in der Stufe.

### ADR-025: Kein Würfelpool vor dem Würfelpool-Feature (2026-09-28) — teilweise überholt durch ADR-045
Waffen und Fahrzeuge zeigen Fertigkeit und Wert, keinen Pool. (Fertigkeiten haben seit ADR-045 einen Pool; Waffen-
und Fahrzeugtabellen weiterhin nicht.)
**Warum:** Würfelpools kommen geschlossen mit Roadmap Stufe 3.

### ADR-026: Waffenzubehör nach den Zubehörtexten (2026-09-30, 2026-10-04)
Eingebautes Zubehör als `<included>`-Liste (kostenlos, belegt keine Halterung, RK schon im Tabellenwert); Zweibein/
Dreibein-RK in den Klammerwert (GRW S. 357); Taser nur aufmontiert; Einschränkungen laut S. 367/368 (Airburst,
Schnelllader, Ersatzladestreifen, Gasventil); Gyrostabilisator ohne Schrotflinten. Holster, Armhalterung und
Smart-Feuerplattform gehören zur Ausrüstung.
**Warum:** Wortlaut der Zubehörtexte; das C# übernimmt die Einschränkungen nicht vollständig.

### ADR-027: Ausrüstung: Stufengrenze 6, Preisspannen, Zusammenführen (2026-10-04)
Stufengrenze 6 bei Erschaffung allgemein (GRW S. 111); bei Preisspannen gibt der Spieler den Preis ein (Untergrenze =
GRW-Mindestpreis); gleiche Gegenstände werden zusammengeführt; Menge nachträglich änderbar (Verbrauch ohne
Erstattung), Stufe nur beim Kauf; Lagerorte zurückgestellt.
**Warum:** Nutzerentscheidungen beim Gear-Plan.

### ADR-028: Einbauten datengetrieben, Betriebssystem als Kind des Kommlinks (2026-10-04, 2026-10-08)
Kapazität und erlaubte Einbauten stehen in `gear.xml`; Kamera/Mikrofon sind Gerät und Sensor-Funktion zugleich;
Sensorpakete ohne GRW-Preis zu 0 ¥ mit Hinweis.
**Warum:** Das GRW listet beide Verwendungen; Sensorpakete haben in Tabelle S. 381 keinen Preis.

### ADR-029: Munition, Pfeile und Bolzen (2026-10-04, 2026-10-08)
Pfeile im Waffen-Tab am Bogen (Stufe 1–8, Schaden nach min(Pfeil, Bogen), fester Preis); Bolzen als normale Ausrüstung.
**Warum:** Pfeile hängen am Bogen; die Bolzentabelle S. 361 hat keine Stufe.

### ADR-030: Fahrzeuge (2026-10-09)
Eigener Haupttab; Waffenhalterung für Feuerwaffen bis LMG plus Granatwerfer; mitgelieferte Halterungen zählen gegen
Rumpf ÷ 3; alle Ausrüstung darf ins Fahrzeug; Fahrzeugwaffen zeigen nur Tabellenwerte und bekommen kein Zubehör;
Autosoft-Typ als Auswahl der fünf GRW-Typen; Matrix-Upgrades und Eigenname zurückgestellt; „Sensorpaket (Hand)“
heißt „Sensorpaket (Hand/Minidrohne)“ (GRW S. 381).
**Warum:** Nutzerentscheidungen beim Fahrzeug-Plan; GRW S. 395 „ein LMG oder eine kleinere Waffe“.

### ADR-031: Fertigkeitszugang über die Gaben (2026-10-09)
`Character.canRaiseSkill/canRaiseGroup` regeln den Zugang; Arkana auch für Mundane; beim Entfernen von Magier/
Technomant Ja/Nein-Abfrage, gesperrte Fertigkeiten fallen auf 0.
**Warum:** GRW S. 146–154; stilles Weiterführen gesperrter Werte würde BP verfälschen (r).

### ADR-032: Wissensfertigkeiten: Vorschlagsliste zurückholen (2026-08-06)
Die Namensvorschläge (Sprachen, Lingos) sollen wiederkommen, aus C#-Liste und GRW S. 156, ohne Zusatzband-Begriffe.
Umgesetzt mit ADR-059 (`knowledge_skills.xml`).
**Warum:** Nicht alle Spieler haben SR-spezifische Begriffe im Kopf.

## Benutzeroberfläche

### ADR-033: Deaktivieren statt Ausblenden (2026-08-08) — teilweise überholt durch ADR-092
Nicht nutzbare Listeneinträge bleiben sichtbar-deaktiviert; nur ganze Tabs dürfen bis zu ihrer Voraussetzung fehlen.
**Warum:** Ausgeblendete Einträge führten zu einem Refresh-Bug; der Nutzer soll sehen, was es gibt.

### ADR-034: Tabs gegen die alten Designer.cs aufbauen (2026-09-25) — teilweise überholt durch ADR-049
Controls, Gruppierung und Reihenfolge aus `frmCreate`/`frmCareer.Designer.cs`, keine Pixelpositionen; bewusst
verbesserte Muster bleiben.
**Warum:** Vertraute Bedienung für Chummer-Nutzer.

### ADR-035: Master-Detail mit Kategorienbaum für Waffen, Gear, Fahrzeuge (2026-09-30)
Links Baum nach Kategorie, rechts Detailbereich; überholt die frühere Entscheidung „Baum mit Spalten“ (2026-09-28).
Rüstung folgt später.
**Warum:** Der Nutzer fand die Detailansicht deutlich übersichtlicher.

### ADR-036: Kategorie-Filter alphabetisch (2026-10-08)
In `CatalogSelectDialogController` mit deutschem Collator, „Alle“ oben; überholt die GRW-Reihenfolge.
**Warum:** Schneller beim Suchen.

### ADR-037: Fertigkeits-Sortierung als nicht gespeicherter UI-Zustand (2026-08) — überholt durch ADR-069
ToggleButton-Paar statt ComboBox; der Modus wird nicht gespeichert.
**Warum (r):** Reine Ansichtssache, kein Charakterzustand.

### ADR-082: Komponentenbibliothek nach dem neuen Designsystem (2026-12-17) — alte Farbnamen `-cr-…` am selben Tag entfernt
- **Bausteine statt Stilklassen:** Knöpfe, Texte, Karten, Stepper, Tabellen, Dialoge usw. sind eigene Klassen in
  `view.component`. Aufrufer wählen die Bedeutung (`AppButton.danger(…)`, `Tone.WARNING`), nie Farbe oder Stilklasse.
  Beta › „Komponenten“ zeigt alle in jedem Zustand und ist die Vorlage für neue Oberflächen.
- **Farben:** Die Werte des Designsystems stehen als `-ds-…` in `.root`. Die alten Namen `-cr-…` zeigen darauf, damit
  alle Seiten sofort die neuen Farben haben; sie entfallen mit der letzten umgestellten Seite. Ein eigenes Präfix,
  weil `-cr-surface` die Karte meint, `surface` im neuen System aber den Hintergrund.
- **Schriften:** JetBrains Mono für Zahlen kommt dazu. JavaFX kennt jeden Schnitt nur unter dem Familiennamen der Datei
  und nimmt nur den ersten Namen einer Liste; „Chakra Petch“ zeigte deshalb bisher still die Systemschrift.
- **Dialoge bleiben eigene Fenster** (kein Overlay wie in den Vorlagen), daher ohne eigenes Schließen-Kreuz. Bei
  Löschen und Entfernen liegt Enter auf „Abbrechen“.
- **Abweichungen von den Vorlagen:** Icons bleiben Font Awesome; der Stepper hat kein Tippfeld, weil jede Stufe einzeln
  kosten kann; Leerwert „–“ und Tausenderpunkt folgen ADR-061. `DataGrid` nutzt `GridPane` statt `MigPane`, weil nur
  dort ein Zeilenhintergrund unter den Zellen liegen kann.

Überholt die Farb- und Schriftwerte aus ADR-049; Seitenleiste, Fußzeile und Status-Panel bleiben.
**Warum:** Nutzerentscheidungen 2026-12-17. Bisher musste jede Stelle das Designsystem kennen, und kleine Abweichungen
summierten sich.

### ADR-083: Attributproben auf der Seite „Attribute“ (2026-12-17)
Die vier Attributproben (GRW S. 166/167) stehen als Karte neben den Sonderattributen und nicht mehr im Status. Sie folgen
weiter Schaden, Schild, Implantaten und Gaben. Überholt ADR-065 in diesem Punkt; sie stehen weiterhin nur an einer Stelle.
**Warum:** Nutzerentscheidung 2026-12-17 beim Umbau der Seite: Beim Steigern sieht man sofort, wie sich die Proben ändern.

### ADR-084: Seite „Fertigkeiten“ mit zwei Subtabs, Suche und „Nur gelernte“ (2026-12-17)
- **Subtabs:** „Aktive Fertigkeiten & Gruppen“ und „Wissensfertigkeiten & Sprachen“ über die volle Breite statt zweier
  Spalten nebeneinander. Überholt ADR-072 in diesem Punkt; `ContentWidthColumns` entfällt.
- **Tabelle:** ein `DataGrid` mit Zwischenüberschriften, Attribut und Kategorie klein unter dem Namen, weil eigene Spalten
  bei kleinster Fensterbreite nicht passen. Gruppen bleiben klappbar und gemerkt; Zuklappen, Suche und Schalter blenden
  Zeilen über einen gemeinsamen Filter aus (`SkillRowFilter`). Solange gesucht wird, zählt das Zuklappen nicht.
- **„Nur gelernte“:** bei der Erschaffung zunächst aus, in der Karriere an; eine Umstellung merkt sich das Programm je
  Modus für alle Charaktere. Eine auf 0 gesenkte Zeile bleibt stehen, bis der Filter neu gilt.
- **Gesperrt mit Grund:** Mitglieder gekoppelter Gruppen zeigen Schloss und Wert, der Grund steht im Tooltip; auch der Knopf
  der Spezialisierung nennt seinen Grund (Ergänzung zu ADR-069).

**Warum:** Nutzerentscheidungen 2026-12-17: Nebeneinander war für beide Listen zu wenig Platz.

### ADR-085: Seite „Gaben & Handicaps“ mit Beschreibung je Eintrag (2026-12-19)
- **Karten statt Listen:** je eine Karte „Gaben“ und „Handicaps“ mit Tabelle (Name, Kosten, Entfernen). Seite und
  Kurzbeschreibung stehen klein unter dem Namen statt in eigener Spalte wie in der Vorlage, weil diese im schmalen Fenster
  zu hohe Zeilen ergäbe. Angeborene Gaben tragen das Etikett „Metatyp“, die abgeleitete Zeile Feind „Kontakte“.
- **Grenze im Kartenkopf:** nur bei der Erschaffung „n von 35 BP“ bzw. „n von 70 Karma“, darüber mit „Grenze
  überschritten“; keine Summen im Seitenkopf.
- **Nicht entfernbar heißt gesperrter Knopf mit Grund** (ADR-069) statt eines Schlosses ohne Knopf: angeboren, Feind,
  metagenetisch in der Karriere.
- **Seitenangaben nach Regelwerk:** `Sourced.pageReference` schreibt „GRW S. n“ bzw. „RK S. n“; vorher nannten Seite und
  Auswahldialog auch RK-Gaben „GRW S.“.

**Warum:** Nutzerentscheidungen 2026-12-18, `docs/plaene/archiv/gaben_handicaps_seite_plan.md`.

### ADR-086: Seite „Kontakte & Ruf“, Art und Modifikatoren im Dialog (2026-12-20) — teilweise überholt durch ADR-087
- **Seitenleiste:** „Kontakte & Ruf“ statt „Kontakte“, damit der Ruf zu finden ist, und in der Gruppe „Charakter“
  nach „Gaben & Handicaps“ (Nutzerwunsch). Die letzte Gruppe heißt nur noch „Verlauf“ (Protokoll).
- **Drei Karten:** Kontakte und Feinde als Tabellen mit Steppern, Ruf mit Herleitung und den Punkten der Spielleitung.
  Unter dem Namen steht „Kosten: n BP“, die Gesamtkosten des Kontakts statt der Kosten des nächsten Schritts; in der
  Karriere fehlt die Zeile, weil Connections dort nichts kosten. Feinde zeigen dort „Bonus: n BP“. Keine eigene
  Spalte, weil sonst lange Namen bei 800 px Fensterbreite mitten im Wort brachen (Nutzerentscheidung).
- **Art und Modifikatoren im Dialog „Kontakt bearbeiten“** (Ergänzung zu ADR-076): in der Zeile nur als Text unter dem
  Namen, samt modifizierter Stufe; der Stepper zeigt die Grundstufe. So bleibt dem Namen im schmalen Fenster Platz. Der
  eigene Modifikatoren-Dialog entfällt. Der Dialog passt seine Höhe beim Wechsel der Art an, damit die Knöpfe
  sichtbar bleiben. Herkunft aus einer Gabe steht ebenfalls als Text unter dem Namen.
- **Feinde in der Karriere ohne Spielleiter-Modus** (ersetzt die Sperre aus ADR-076): Die Spielenden tragen Feinde
  ehrlich selbst ein; die Grenze von 35 BP Handicaps gilt nur bei der Erschaffung, die von 14 für die Connection immer.
- **Opfern gesperrt mit Grund** statt ausgegraut (ADR-069), über `Character.getStreetCredBurnProblem`.
- **Tabellenzellen vertikal mittig:** Einzeilige Namen stehen auf Höhe der Stepper und Knöpfe (`DataGrid`).

**Warum:** Nutzerentscheidung 2026-12-20, `docs/plaene/archiv/kontakte_seite_plan.md`.

### ADR-087: Seitenleiste in der Reihenfolge der Vorlagen (2026-12-20) — teilweise überholt durch ADR-092
- **Charakter:** Status, Biografie, Attribute, Fertigkeiten, Gaben & Handicaps, Kontakte & Ruf, Lebensstil.
- **Magie & Resonanz** unverändert; **Ausrüstung:** Cyber- & Bioware, Waffen, Rüstung, Ausrüstung, Fahrzeuge & Drohnen.
- **Werkzeuge:** Cheat-Sheet, Protokoll („Utilities“ in den Vorlagen, hier deutsch). Ersetzt die Gruppe „Verlauf“ aus
  ADR-086.
- Die Seiten werden weiter in dieser Reihenfolge umgestellt.

**Warum:** Nutzerwunsch 2026-12-20; die Vorlagen in `docs/designsystem_neu/screens` zeigen alle dieselbe Leiste.

### ADR-088: Seite „Lebensstil“ aus Karten, eigener Builder (2026-12-20)
- **Karten:** Lebensstile (Chips je Lebensstil mit Anlegen, Umbenennen, Hauptlebensstil, Entfernen), drei Kennzahlen
  wie in der Vorlage (Stufe, bezahlte Monate, Gesamtkosten mit Rechenweg), Unterkunft & Zahlung, beim erweiterten
  Lebensstil die Tabellen „Kategorien“ und „Lebensstilgaben“, Besitz & Legalität, in der Karriere „Schulden“ (nur wenn
  offen), bei der Erschaffung „Startkapital“. Die Werte der Kennzahlen stehen in den Karten nicht noch einmal.
- **Eigener `LifestyleTabBuilder`** statt eines Teils von `StreetGearTabBuilder`; die Aktionen mit Buchungen liegen in
  `LifestyleActions`, der Entwurf der Karriere in `LifestyleDraft`.
- **Erste Dialog-Bausteine im Charakterbogen:** Namen und Tilgungsbetrag über `AppDialogs.input`, Lebensstilgaben über
  `SelectionDialog` mit Sperrgründen. Verkaufen und „Nicht voll bezahlt“ behalten bis zur Dialog-Umstellung ihre Dialoge.
- **Rechenwege als Text** unter dem Wert (Verfügbarkeit, Gaben-Einfluss) statt im Tooltip; Legalität als Umschalter.

**Warum:** Nutzerentscheidungen 2026-12-20, `docs/plaene/archiv/lebensstil_seite_plan.md`.

### ADR-089: Permanente Lebensstile ausbauen, Gratis-Erwerb, erweitert in der Karriere (2026-12-20)
- **Ausbau gegen Aufpreis (Hausregel):** Das Buch regelt das Ändern gekaufter Lebensstile nicht (GRW S. 312, RK S. 167
  geprüft). Stufe, Kategorien, Lebensstilgaben und Mitbewohner bleiben änderbar. Ganz permanent ändert sich der
  Kaufpreis um 100 × die Differenz der Monatskosten aller LP (`Lifestyle.getValueMonthlyCost()`); bezahlt wird nur ein
  Anstieg, Senken erstattet nichts. Eine einzeln gekaufte Kategorie bekommt beim Stufenwechsel ihren Preis nach RK
  S. 167 aus dem neuen Stand, bezahlt wird der Anstieg. Die Sperre „erst verkaufen“ aus ADR-078 entfällt. Wie ein Kauf
  ist ein Aufpreis bei offenen Schulden gesperrt. Vorschau und Buchung nutzen dieselbe `LifestyleUpgrade`.
- **Gratis-Erwerb:** In der Karriere hat der Kaufdialog den Haken „Gratis“ schon (ADR-071), jetzt auch für Aufpreise.
  Bei der Erschaffung fragen permanenter Kauf, Teilkauf und Ausbau mit `ConfirmDialog.withOption` und dem Haken
  „Gratis (z.B. besetzt oder erbeutet)“; der Betrag landet in `Lifestyle.freePurchaseNuyen` (gespeichert), zählt nicht
  ins Restgeld und ist auf die Kaufpreise begrenzt. Der Kaufpreis bleibt der volle Wert, auch für den Verkauf.
- **Erweitert in der Karriere:** Ein einfacher Lebensstil lässt sich mit dem RK ohne Kosten auf erweitert umstellen
  (Kategorien auf der bisherigen Stufe, RK S. 160), mit einem Protokolleintrag ohne Betrag; zurück geht in der
  Karriere nicht, weil dabei Lebensstilgaben verloren gingen.

**Warum:** Nutzerentscheidungen 2026-12-20 (besetzte Häuser und eroberte Gang-Basen als kostenloser Kauf, Ausbau
statt Verkauf mit Verlust), `docs/plaene/archiv/lebensstil_ausbau_plan.md`.

### ADR-090: Seite „Magie“ aus Karten, Master-Detail und aufklappbare Tabellen (2026-12-20)
- **Aufbau wie die Vorlage:** Kopfleiste ohne eigene Überschrift (Tradition, „Entzug: WIL + LOG (8)“, rechts Zauber,
  gebundene Geister gegen Charisma und gebundene Foki gegen Magie), darunter die Karten Zauber, Geister, Foki und
  Situative Würfelpools (Foki und Pools ab etwa 810 px Inhaltsbreite nebeneinander). Die Karten Geister und Foki
  wiederholen die Zahlen des Kopfs nicht; die Sprite-Karte der Technomancer-Seite zeigt sie, weil dort kein Kopf sie
  nennt.
- **Entzugswiderstand gerechnet:** verstärkte Willenskraft plus verstärktes Attribut der Tradition (GRW S. 210,
  `Character.getDrainResistancePool()`, Attribut in `Tradition.getDrainAttribute()`). Der Verletzungsmodifikator zählt
  nicht, weil die Probe Schaden abwehrt (GRW S. 193 nimmt Schadenswiderstandsproben aus).
- **Neuer Baustein `MasterDetail`** (setzt ADR-035 um): Liste nach Abschnitten mit Zuklappen links, Einzelheiten
  rechts, unter 640 px untereinander; Auswahl bleibt bei Neuaufbau, solange sie sichtbar ist. Die Zauber nutzen ihn
  mit Filter-Chips je Kategorie; das Detail zeigt Spruchzauberei + Magie (GRW S. 216) und die Zauberwerte als Kürzel,
  ausgeschrieben im Tooltip (GRW S. 238). Vorgesehen auch für Waffen, Ausrüstung und Cyberware.
- **`DataGrid.expandable`:** Pfeil vor jeder Zeile, aufgeklappt eine Zeile über alle Spalten; genutzt für Geister und
  Sprites.
- **Geteilte Karten gleich überall:** `SpiritCard` ersetzt den Geister- bzw. Sprite-Abschnitt auch auf der
  Technomancer-Seite, `SituationalPoolCard` den Pool-Abschnitt auch auf der Adepten-Seite; der Rest dieser Seiten
  folgt mit ihren eigenen Plänen.
- **Bedienung:** „Zauber hinzufügen“ ist beim erreichten Zauberlimit der Erschaffung mit Grund gesperrt; „Entfernen“
  fragt nach (in der Karriere mit dem Hinweis, dass kein Karma erstattet wird).

**Warum:** Nutzerentscheidungen 2026-12-20, `docs/plaene/archiv/magie_seite_plan.md`.

### ADR-091: Seite „Adeptenkräfte“ aus Kopfleiste und Karten (2026-12-20)
- **Aufbau wie die Vorlage:** Kopfleiste ohne eigene Überschrift, links nur beim Magieradepten „Magie für Kräfte“ als
  Stepper mit „Zauberei: n“ (GRW S. 229), rechts „Kraftpunkte: ausgegeben / gesamt · Übrig“ (negativ in Warnfarbe);
  darunter die Karten „Aktive Kräfte“ und „Situative Würfelpools“.
- **Neuer Baustein `PageHeaderBar`:** linker und rechter Teil mit Linie darunter, rechter Teil am Rand, solange beide
  in eine Zeile passen; die Kopfleiste der Magie-Seite nutzt ihn ebenfalls. Dazu `AppText.clearTone()`, damit ein
  Warnton wieder verschwindet.
- **Tabelle der Kräfte:** Name mit Kurzwirkung darunter, Stufe als Stepper (Kräfte ohne Stufen „–“), Kraftpunkte,
  „GRW S. n“, Entfernen. „+“ nennt den Sperrgrund (`AdeptPowers.getRaiseProblem`: keine Stufen, Höchststufe, zu wenige
  Kraftpunkte); überzogene Kraftpunkte und Stufen über der Höchststufe stehen als Hinweis über der Tabelle.
- **Bedienung:** „Kraft hinzufügen“ ist ohne übrige Kraftpunkte mit Grund gesperrt (`getPurchaseProblem`); bei einem
  kleinen Rest bleibt der Dialog offen und nennt die Gründe je Kraft. „Entfernen“ fragt immer nach und nennt Folgen
  wie gesperrte Fertigkeiten.

**Warum:** Nutzerentscheidungen 2026-12-20, `docs/plaene/archiv/adepten_seite_plan.md`.

### ADR-092: Seite „Technomancer“ aus Kopfleiste und Karten; Seitenleiste blendet aus (2026-12-20)
- **Aufbau wie die Vorlage:** Kopfleiste (`PageHeaderBar`) links „Schwund: WIL + RES (n)“ mit den Werten im Tooltip,
  rechts Komplexe Formen und registrierte Sprites gegen Charisma; darunter die Karten „Lebende Persona“, „Komplexe
  Formen“ und „Sprites“. Die Sprite-Karte zeigt die Zahl nicht mehr selbst (wie die Geister, ADR-090).
- **Schwund-Widerstand gerechnet:** verstärkte Willenskraft plus wirksame Resonanz (GRW S. 283, Beispiel 4 + 5 = 9,
  `Character.getFadingResistancePool()`), ohne Verletzungsmodifikator wie beim Entzug (GRW S. 193).
- **Lebende Persona** als sechs Kacheln mit Herkunft (WIL, INT, RES / 2, LOG, CHA, INT × 2 + 1), bei breitem Fenster
  alle in einer Reihe, sonst 2 × 3 (`AdaptiveGrid.setColumnStep`); der Tooltip nennt die Rechnung und eine Kappung durch die Resonanz (GRW S. 279).
- **Komplexe Formen:** Filter-Chips je Kategorie über der Tabelle (im Kopf wäre die Karte bei schmalem Fenster zu
  breit), Seite als Tooltip am Namen, Stufe mit BP- bzw. Karmakosten wie bisher. „Form hinzufügen“ ist ohne Resonanz
  oder an der Obergrenze der Erschaffung (2 × Logik, GRW S. 112) mit Grund gesperrt
  (`Character.getComplexFormAddProblem()`); fehlende BP warnen beim Klick. „Entfernen“ fragt nach, in der Karriere mit
  dem Hinweis, dass kein Karma erstattet wird.
- **Seitenleiste „Magie & Resonanz“:** Reihenfolge Magie, Adeptenkräfte, Initiation, Technomancer, Wandlung;
  Initiation und Wandlung sind zwei Einträge mit derselben Seite. Nicht zutreffende Einträge sind ausgeblendet statt
  ausgegraut, eine Gruppe ohne sichtbaren Eintrag verliert ihre Überschrift. Das überholt ADR-033 und ADR-049 für die
  Einträge der Seitenleiste (dort: sichtbar und deaktiviert) und ADR-087 für „Magie & Resonanz unverändert“. Der Grund
  der gesperrten Initiation eines Drakes steht weiter in den Status-Hinweisen.

**Warum:** Nutzerentscheidungen 2026-12-20, `docs/plaene/archiv/technomancer_seite_plan.md`.

### ADR-093: Seite „Initiation“ / „Wandlung“ aus Kopfleiste und Karten (2026-12-23)
- **Eine Seite für beide Arten:** Die Vorlagen sind bis auf die Begriffe gleich, alle Texte kommen aus
  `TechniqueKind`; die Seitenleiste zeigt die Seite unter „Initiation“ bzw. „Wandlung“ (ADR-092).
- **Aufbau:** Kopfleiste (`PageHeaderBar`) mit Grad, wirksamem Maximum und freien Techniken; Karte mit dem Grad im
  Kopf (Maximum und Kosten des nächsten Grades als Untertitel, „Grad steigern“ mit Grund gesperrt), darunter was der
  Grad öffnet und bringt (`TechniqueKind.getGradeRule()`, GRW S. 233 bzw. 284) und Banner für Erschaffung und Grad
  über dem Attribut; Karte „Metamagien“ bzw. „Echos“ mit „frei: n“, „Lernen“ (mit Grund gesperrt), Tabelle Technik /
  Wirkung / Quelle (eigene Spalte wie die Vorlage) und leerem Zustand mit Lernknopf. Fehlendes Karma meldet der Klick.
- **Entfernen nur im Spielleiter-Modus:** Gelerntes bleibt laut GRW (S. 232); als Korrektur entfernt die Spielleitung
  eine Technik mit Rückfrage, der Platz wird frei, Karma fließt keins (`Initiation.forget`). Außerhalb des
  Spielleiter-Modus fehlt die Spalte. Das überholt ADR-052 „kein Rückgängigmachen“ für diesen Fall.
- **Weiter draußen:** Prüfung / Gruppe (−20 %) der Vorlage (nicht im GRW, ADR-052).

**Warum:** Nutzerentscheidungen 2026-12-23, `docs/plaene/archiv/initiation_seite_plan.md`.

### ADR-094: Echos rechnen in der Lebenden Persona (2026-12-23)
- **Gerechnet:** Firewall-Upgrade, System-Upgrade und Neurofilter heben Firewall, System bzw. Biofeedback-Filter um 1
  je Wahl; Prozessbeschleunigung hebt den Prozessor (auch in VR) und damit die Matrixinitiative um 1 und bringt in VR
  einen Initiativedurchgang mehr (GRW S. 284). Welcher Wert steigt, steht als `<personabonus>` in `metamagic.xml`
  (`PersonaBonus`, `Initiation.getPersonaBonus`, `PersonaEchoes`). Status, PDF-Bogen und Fahrzeug-Pools ziehen über
  `getMatrixInitiative`/`getMatrixInitiativePasses` mit. Das überholt ADR-052 „gerechnet wird nichts (keine Lebende
  Persona)“ für diese vier Echos.
- **Über der Resonanzgrenze (Auslegung):** Die Grenze von S. 279 gilt für den Attributanteil, die Echos kommen danach
  dazu (WIL 6, RES 5, zwei Firewall-Upgrades → Firewall 7). Das Buch nennt für die Echos keine Grenze; mit Grenze wäre
  ein Echo bei Attribut ≥ Resonanz wirkungslos.
- **Anzeige:** Mit gelerntem Echo heißt die Herkunft der Kachel „… + Echo“, der Tooltip nennt z.B.
  „Firewall-Upgrade 2×: +2“, der Kartenkopf „Echos kommen dazu“; ohne Echo bleibt alles wie vorher.

**Warum:** Nutzerentscheidungen 2026-12-23, `docs/plaene/archiv/echo_persona_plan.md`.

### ADR-095: Seite „Cyber- & Bioware“ aus Kopfleiste und Karten (2026-12-23)
- **Aufbau:** Kopfleiste mit Essenz, getrennten Verlusten durch Cyber- und Bioware (GRW S. 111) und Kosten; Karten
  Cyberware, Bioware und Cybergliedmaßen mit Zahl der Einträge, „… hinzufügen“ und Tabelle Implantat (darunter
  Kategorie und Grad sowie die Wirkung, Seite als Tooltip) / Stufe / Essenz / Preis / Knöpfe. Zubehör, eingebautes
  Kommlink und dessen Einbauten stehen eingerückt mit „↳“ darunter. Die Wirkung steht anders als in der Vorlage unter
  dem Namen statt in einer eigenen Spalte, und der Kopf heißt nur „Essenz“: Mit sechs Spalten brachen die Namen bei
  580 px mitten im Wort um.
- **Anordnung:** Karten mit Einträgen in voller Breite untereinander; aufeinanderfolgende leere Karten teilen sich eine
  Zeile (`AdaptiveGrid`).
- **Hinweise als Banner statt Dialog:** Essenz bei der Erschaffung auf 0 oder darunter und Stellen mit mehreren
  angeschlossenen Gliedern stehen als Banner auf der Seite, solange der Zustand besteht; die Dialoge nach Kauf bzw.
  An-/Abnehmen entfallen.
- **Knöpfe:** in Tabellenzeilen nur Icons (ADR-071); Einbauen ist bei voller Kapazität mit Grund gesperrt
  (`Cyberware.getCapacityFullProblem()`, ADR-069). Entfernen eines Implantats oder Glieds fragt nach, weil Zubehör,
  Einbauten und Kommlink mit wegfallen; einzelnes Zubehör, Kommlink und Programme baut ein Klick aus.

**Warum:** Nutzerentscheidungen 2026-12-23, `docs/plaene/archiv/cyberware_seite_plan.md`.

### ADR-096: Seite „Waffen“ aus Kopfleiste, Karte und Master-Detail (2026-12-24)
- **Aufbau:** Kopfleiste mit Zahl und Kosten der gekauften Waffen; Karte „Waffen“ mit „Waffe hinzufügen“,
  „Verkaufen“ (nur Karriere) und „Entfernen“ im Kopf, darunter `MasterDetail` statt Baum: links die Waffen nach
  Kategorie mit dem Schaden rechts, Zubehör und Pfeile als graue „↳“-Zeilen darunter (`MasterDetail.withSubLines`,
  nicht einzeln wählbar); rechts Kategorie, Name, Würfelpool, Werte als Kacheln, Hinweise als Banner, Reichweiten
  (GRW S. 179), geladene Munition (S. 369), Zubehör als Tabelle mit „Einbauen“ und beim Bogen die Pfeile mit
  Mengen-Stepper und „Pfeile kaufen“ (S. 361).
- **Abweichung von der Vorlage:** keine Werkzeugleiste über Liste und Detail (Knöpfe im Kopf und in den Abschnitten),
  keine Tarnstufe (das Modell hat keinen Wert dafür).
- **Gesperrt mit Grund:** Entfernen und Verkaufen bei waffenlosem Angriff (S. 188) und eingebauten Waffen
  (`Weapon.getRemovalProblem()`), Einbauen bei Nahkampf-, Wurf- und eingebauten Waffen (`getAccessoryProblem()`),
  Ausbauen fest eingebauter Teile (`accessoryRemovalProblem`, S. 367) und mitgelieferter Teile ohne Regel-Option
  (ADR-071).
- **Rückfragen:** Entfernen von Waffe, Zubehör, mitgeliefertem Teil und Pfeilen fragt nach, in der Karriere mit dem
  Hinweis, dass bezahlte Nuyen nicht erstattet werden.
- **Auswahl bleibt:** Die Karte lebt so lange wie der Charakter; eingebaute Waffen, die bei jedem Aufbau neu entstehen,
  findet sie über Name und Herkunft wieder. Die Fahrzeugseite behält ihre alte Werteansicht bis zu ihrem eigenen Plan.

**Warum:** Nutzerentscheidungen 2026-12-24, `docs/plaene/archiv/waffen_seite_plan.md`.

### ADR-097: Kopfleiste ohne Listener, Listen wählen beim Drücken, Waffen-Seite scrollt (2026-12-24)
- **`PageHeaderBar` ordnet selbst an** (`HeaderRow`, Rechnung in `HeaderRowLayout`): rechter Teil am rechten Rand,
  solange beide Teile nebeneinander passen, sonst linksbündig darunter. Vorher setzte ein Listener auf die Breite die
  Mindestbreite eines Abstandshalters; nach dem Maximieren blieb sie groß, der Scroll-Bereich (`fitToWidth`) hielt
  die Seite dann breit, und Kacheln ordneten sich beim Verkleinern nicht mehr um; dazu zitterte das Layout, weil
  jedes Bild mit der Breite des vorigen rechnete. `relayout()` entfällt.
- **`MasterDetail` wählt beim Drücken der Maus** und verbraucht das Ereignis; ebenso die Abschnittsköpfe. Sonst
  holen sich `TabPane` (Register der Dokumente) und `ScrollPane` beim Drücken den Fokus, und die Fokusmarkierung der
  Liste verschwand bis zum Loslassen. Die Markierung bleibt bei Mausbedienung sichtbar (Nutzerentscheidung).
- **Waffen-Seite im `ScrollPane`** wie die übrigen umgestellten Seiten; Rüstung, Ausrüstung und Fahrzeuge folgen mit
  ihrer Umstellung.

**Warum:** Fehlerbericht und Nutzerentscheidungen 2026-12-24, `docs/plaene/archiv/layout_korrekturen_plan.md`.

### ADR-098: Seite „Rüstung“ aus Kopfleiste, Karte und Master-Detail (2026-12-25)
- **Aufbau:** Kopfleiste links mit „Alle anlegen“ und „Alle ablegen“, rechts Schutz, Behinderung (bei Malus als
  Etikett im Warnton) und Kosten; Karte „Rüstung“ mit „Rüstung hinzufügen“, „Verkaufen“ (nur Karriere) und
  „Entfernen“ im Kopf, darunter `MasterDetail` statt Baum: links die Teile nach Kategorie mit dem Schutz rechts,
  abgelegte mit „(abgelegt)“, Einbauten als graue „↳“-Zeilen; rechts Kategorie, Name, Quelle, Haken „angelegt“,
  Werte und Sonderschutz als Kacheln (GRW S. 372), Hinweise zu Schild und Waffe aus dem Teil als Banner, Einbauten als
  Tabelle mit „Einbauen“ und „Ausbauen“. Die Seite liegt im `ScrollPane` (ADR-097).
- **Abweichung von der Vorlage:** keine Werkzeugleiste über Liste und Detail; „Alle anlegen/ablegen“ (nicht in der
  Vorlage, aber im alten Chummer) stehen in der Kopfleiste; die Behinderung rechnet weiter nach GRW S. 190, nicht nach
  der Formel der Vorlage.
- **Gesperrt mit Grund:** „Einbauen“, wenn gar nichts an das Teil passt (`Armor.installProblem()`, z.B. Kleidung,
  einfacher Helm); Ausbauen, solange ein anderer Einbau den Einbau braucht (`Armor.uninstallProblem`).
- **Rückfragen:** Entfernen eines Teils und Ausbauen eines Einbaus fragen nach, in der Karriere mit dem Hinweis, dass
  bezahlte Nuyen nicht erstattet werden.
- **Auswahl bleibt:** Die Karte lebt so lange wie der Charakter; Rüstungsteile sind dauerhafte Instanzen.

**Warum:** Nutzerentscheidungen 2026-12-25, `docs/plaene/archiv/ruestung_seite_plan.md`.

### ADR-099: Seite „Allgemeine Ausrüstung“ aus Kopfleiste, Karte und Master-Detail (2026-12-25)
- **Aufbau:** Kopfleiste mit Zahl und Kosten der gekauften Gegenstände; Karte „Ausrüstung“ mit „Gegenstand
  hinzufügen“, „Verkaufen“ (nur Karriere) und „Entfernen“ im Kopf, darunter `MasterDetail` statt Baum: links die
  Gegenstände nach Bereich der GRW-Ausrüstungsliste mit der Stufe rechts, Einbauten als graue „↳“-Zeilen; rechts
  Tabelle, Name, Quelle und Packungspreis, Mengen-Stepper (weniger ist Verbrauch), Werte als Kacheln (Kapazität,
  Kampfwerte, Matrixwerte mit den Begrenzungen, GRW S. 260/261, 379/380), Eigenschaften, Abschnitte Fokus (Binden/Lösen,
  „aktiv“) und Talentsoft („geladen“), Einbauten als Tabelle mit „Einbauen“ und bei Programmen „läuft“ samt
  wirksamer Stufe. Die Seite liegt im `ScrollPane` (ADR-097).
- **Abweichung von der Vorlage:** keine Werkzeugleiste; Einbauten sind nicht einzeln wählbar, sondern werden im Detail
  des Geräts bedient wie bei Waffen und Rüstung; Stufe und Gerätestufe erscheinen nur, wo es sie gibt.
- **Gesperrt mit Grund:** „Einbauen“, wenn das Gerät nichts aufnimmt oder nichts mehr passt
  (`Gear.installProblem()`, mit Belegung der Kapazität); „−“ der Menge bei der letzten Packung (dafür nennt
  `StepperState` jetzt auch für „−“ einen Grund, statt den Knopf stumm zu sperren; gilt ebenso für die Pfeile der
  Waffen-Seite).
- **Rückfragen:** Entfernen eines Gegenstands und Ausbauen eines Einbaus fragen nach, in der Karriere mit dem Hinweis,
  dass bezahlte Nuyen nicht erstattet werden; beim Betriebssystem mit dem Hinweis auf die Softwarepakete. Lösen eines
  Fokus fragt über `AppDialogs.confirm`.
- **Fahrzeuge:** Die Ausrüstung im Fahrzeug behält ihre alte Werteansicht (jetzt privat im `VehicleTabBuilder`) bis
  zum Plan der Fahrzeugseite.

**Warum:** Nutzerentscheidungen 2026-12-25, `docs/plaene/archiv/ausruestung_seite_plan.md`.

### ADR-100: Seite „Fahrzeuge & Drohnen“ aus Kopfleiste, Karte und Master-Detail (2026-12-25)
- **Aufbau:** Kopfleiste mit Zahl und Kosten der Fahrzeuge; Karte „Fahrzeuge & Drohnen“ mit „Fahrzeug hinzufügen“,
  „Verkaufen“ (nur Karriere) und „Entfernen“ im Kopf, darunter `MasterDetail` statt Baum und Werkzeugleiste: links die
  Fahrzeuge nach den Kategorien der GRW-Fahrzeugtabelle mit dem Gesamtpreis rechts, eingesetzte Waffen als graue
  „↳“-Zeilen; rechts Kopf mit Fahrerprobe (GRW S. 198), Werte als Kacheln, Würfelpools (S. 287), Halterungen & Waffen
  als Tabelle mit aufklappbaren Zeilen (Werte und Reichweiten der Waffe), Riggeradapter, Ausrüstung als Tabelle mit
  Einbauten als „↳“-Zeilen (aufgeklappt Mengen-Stepper und Werte), Matrix mit Upgrades, Zustandsmonitor. Die Seite
  liegt im `ScrollPane` (ADR-097).
- **Abweichung von der Vorlage:** keine Werkzeugleiste, die Knöpfe stehen in den Abschnitten; Teile sind nicht einzeln
  wählbar, sondern werden in Tabellen im Detail bedient wie bei Waffen, Rüstung und Ausrüstung; der Fahrzeug- und
  Drohnenzustand im Status-Panel kommt später mit eigenem Plan.
- **Gesperrt mit Grund statt Warnung nach dem Klick:** mitgelieferte Halterungen, Ausrüstung und der Riggeradapter
  der Drohnen („Mitgeliefert, im Preis enthalten“, `Vehicle.mountRemovalProblem`/`gearRemovalProblem`; der
  mitgelieferte Riggeradapter hat gar keinen Knopf); „Halterung einbauen“ über Rumpf ÷ 3;
  „Einbauen“ bei voller Kapazität; Riggeradapter, wenn schon vorhanden.
- **Rückfragen:** Entfernen und Ausbauen fragen jetzt bei allen Teilen nach (`TabServices.confirmRemoval`), bisher nur
  beim Fahrzeug. „Waffe einsetzen“ steht an jeder Halterung statt „erste freie Halterung“.
- **Ausrüstung im Fahrzeug:** keine eigene Kachelansicht mehr; Menge steht in der Zeile, der Stepper in der
  aufgeklappten Zeile, weil die Tabelle bei 580 px sonst zu eng wird; der Preis steht ohne Einbauten
  (`Gear.getOwnNuyenCost`), die ihre eigenen Zeilen haben.
- **Aufgeklappte Zeilen bleiben:** Die Karte hält den Aufklapp-Zustand der Tabellen (`DataGrid.expandable(details,
  keepExpanded)`), weil jede Änderung das Detail neu baut.

**Warum:** Nutzerentscheidungen 2026-12-25, `docs/plaene/archiv/fahrzeuge_seite_plan.md`.

### ADR-101: Status-Panel nach den Vorlagen: Status-Knopf, Pin, Fahrzeug- und Drohnenzustand (2026-12-25)
- **Rahmen:** Ein türkiser Knopf „Status“ links in der Fußzeile öffnet und schließt das Panel; daneben steht „OK“ bzw. der
  Verletzungsmodifikator. Eine Pinnadel im Panelkopf dockt das Panel als 340 px breite Spalte neben die Seite
  (`StatusPanel`), ohne Pin schwebt es mit Abdeckung über der Seite. Angepinnt dockt es erst ab 1100 px Breite des
  Bogens an, darunter schwebt es trotzdem. Der Pin gilt für alle Charaktere und wird gemerkt
  (`character.statusPinned`); fehlt er, gilt die frühere Einstellung „statisch“ (`StatusPinSetting`). Beim Öffnen
  eines Charakters ist ein angepinntes Panel nur offen, wenn es andocken kann, damit bei schmalem Fenster keine
  Abdeckung die Seite verdeckt (Review-Befund).
- **Entfallen:** der runde, verschiebbare Knopf (`SlidePanel`, `FloatingButtonPosition`), der Bereich „Status“ in der
  Seitenleiste und die Einstellung „Status statisch anzeigen“ (überholt die Teile aus ADR-049).
- **Karten** aus den Bausteinen (`Card.flat`): Initiative knapp „Init / DG“ mit Zusammensetzung und Höchstwert im
  Tooltip, Matrixzugang in Klammern, VR-Hinweis als kleine Zeile; Zustandsmonitor wie bisher mit Trennern, Überzahl als
  eigene Zeile, sobald belegt; Fahrzeug- und Drohnenzustand; Panzerung und Essenz; Sonderattribute mit Edge-Knöpfen,
  die gesperrt mit Grund statt deaktiviert sind; Manisch-depressiv als `SegmentedControl`; situative Pools; Hinweise
  als `Banner.warning`. Alles, was das Panel vorher zeigte, bleibt.
- **Fahrzeug- und Drohnenzustand:** nur mit Fahrzeugen bzw. Drohnen, zuklappbar (neu: `Card.withCollapsible`, Zustand
  im `StatusPanelState` über Neuaufbauten), Zusammenfassung „n intakt“ / „n beschädigt · m zerstört“
  (`StatusLabels`). Kästchen nur in der Karriere klickbar (GRW S. 197); der Name springt zur Fahrzeugseite und wählt
  das Fahrzeug. Schaden auf der Fahrzeugseite läuft über `refreshRows`, damit Panel und Knopf nachziehen.

**Warum:** Nutzerentscheidungen 2026-12-25; die Vorlage `Fahrzeuge.html` zeigt das Panel vollständig.
`docs/plaene/archiv/status_panel_neu_plan.md`.
