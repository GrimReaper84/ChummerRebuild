# Projektregeln – Chummer-Rebuild

Regeln für jeden Workflow-Skill in diesem Projekt; jeder Skill liest diese Datei, bevor er beginnt. Sie ergänzen die
Baselines der Plugins (`java-workflow`-Baseline); wo sie abweichen, gilt diese Datei. Die Abschnittsnummern 1–11 und
die Schlüssel in Abschnitt 3 sind ein Vertrag mit den Skills der Skill-Bibliothek und werden nie umnummeriert.

## Inhalt

1. Projekt in einem Absatz
2. Workflow und Freigaben
3. Artefakte: wo was liegt
4. Wahrheitsquellen
5. Scope-Politik
6. Code-Konventionen
7. Bewährte Bausteine
8. UI-Konventionen
9. Verifikation
10. Nacharbeiten nach einer Umsetzung
11. Projektzusätze zu den Skills

---

## 1. Projekt in einem Absatz

Neuaufbau des C#-WinForms-Tools **Chummer** (Charaktergenerator für **Shadowrun 4. Edition**, nicht SR5) als
plattformunabhängige **JavaFX**-Anwendung: Java 25 (Toolchain), Gradle, Error Prone + NullAway, JUnit 5, Jackson,
ControlsFX, MigLayout, Ikonli/FontAwesome 6, PDFBox. Öffentlich auf GitHub unter GPL-3.0; Release 1.0.0 ist
erschienen, 1.1 bringt das Runner-Kompendium. Architektur, Package-Struktur und Build-Befehle stehen in `CLAUDE.md`.

## 2. Workflow und Freigaben

| Einstellung | Wert |
|---|---|
| Workflow-Modus | verschlankt (Baseline-Standard; Nutzerentscheidung 2026-11-11) |
| Schritte | `csharp-legacy-analyzer` (lokal) → `java-analyzer` → `javafx-planner` → `java-developer` → `java-code-quality-reviewer`; Nebenzweig `catalog-extractor` |
| Sprache der Dateien (Kommentare, Javadoc, Daten, UI, Doku, Pläne, Berichte) | Deutsch |
| Sprache der Bezeichner | Englisch, wie im bestehenden Code (`Character.getEssence()`, `Cyberware`) |
| Sprache von Rückfragen und Berichten | Deutsch |
| Commit-Vorschläge | Deutsch (Nutzerentscheidung 2026-12-16), Betreffzeile plus höchstens 2–3 Stichpunkte |

- **`csharp-legacy-analyzer` ist ein lokaler Skill** (`.claude/skills/`): Er erhebt das Verhalten des alten C#-Chummer
  und liefert im verschlankten Modus Abschnitt 4 des Plans, weil nur dieses Projekt ein Altsystem hat.
- **Bestätigte Abkürzung:** Ein reiner UI-Struktur-Abgleich (Layout eines Tabs gegen die alten `*.Designer.cs`)
  braucht nicht den vollen Workflow: Designer.cs extrahieren → mit Java-Ist abgleichen → Kurzplan.
- **Tempo vor Lernmodus:** keine `TODO(human)`-Übergaben an den Nutzer, weil das Ziel ist, schnell von
  Windows/Chummer4 wegzukommen.
- Entscheidungen und Belege landen in `DECISIONS.md` als ADR mit Datum und Begründung (Regeln am Dateianfang).

## 3. Artefakte: wo was liegt

| Key | Pfad |
|---|---|
| Decisions log | `DECISIONS.md` (versioniert) |
| Plans | `docs/plaene/<feature>_plan.md`, fertige in `docs/plaene/archiv/` |
| Analyses | `docs/analysen/` (`<feature>_analyse.md` C#, `<feature>_java_analyse.md` Java; nur auf Wunsch), fertige in `docs/analysen/archiv/` |
| Catalog reports | `docs/analysen/<katalog>_katalog.md` |
| Feature status | `docs/feature_checklist.md` (versioniert, trotz `docs/` im `.gitignore`) |
| Roadmap | `docs/feature_checklist.md`, Abschnitt „Prioritisierte Reihenfolge“ |
| Main sources | `src/main/java/de/shalorian/chummer/` |
| Tests | `src/test/java/de/shalorian/chummer/`; Beta-Testfälle in `src/test/resources/samples/` |
| Catalog data | `src/main/resources/de/shalorian/chummer/data/` (XML) |
| Reference sources | `docs/rulebooks/` (Abschnitt 4), C#-Original außerhalb des Repos (Abschnitt 11, `csharp-legacy-analyzer`) |

`<feature>` ist ein kurzer deutscher Slug in snake_case (`cyberware`, `wissensfertigkeiten`).

**Was versioniert ist:** `docs/` ist gitignored und liegt nur lokal, weil dort die urheberrechtlich geschützten
Regelwerke und Pläne mit GRW-Kurzzitaten liegen. Ausnahmen (versioniert): `docs/feature_checklist.md`,
`docs/ui_testanleitungen.md`, `docs/analysen/chummer4_analyse.md`. Lokal und unversioniert außerdem:
`docs/beta_checkliste.md`, `docs/release_notes/`, `docs/session_logs/`, `docs/stand.md` (Wiedereinstieg). Auf einem
neuen Rechner kopiert der Nutzer `docs/` von Hand mit (README, „Auf einem anderen Rechner weiterarbeiten“); fehlt ein
Ordner, ihn anlegen, fehlt ein Buch, den Nutzer fragen.

## 4. Wahrheitsquellen

Das deutsche SR4-**Grundregelwerk** (GRW) entscheidet, für Inhalte des Runner-Kompendiums das **Runner-Kompendium**
(RK) – nicht der C#-Code. Das C#-Original enthält Bugs, Hausregeln und viel Zusatzband-Inhalt.

| Buch | Kürzel in `books.xml` | Dateien in `docs/rulebooks/` | Seitenversatz |
|---|---|---|---|
| Grundregelwerk (411 S.) | `SR4` | `grundregelwerk.pdf`, `.txt`, `_layout.txt` | gedruckte Seite meist = PDF-Seite − 1 (PDF 121 = S. 120) |
| Runner-Kompendium (193 S.) | `RC` | `runners_kompendium.pdf`, `.txt`, `_layout.txt` | 0 (PDF-Seite = gedruckte Seite) |

- **Dateien:** Beide PDFs sind Scans mit schwacher OCR-Schicht. Die Textdateien stammen aus eigener OCR:
  `ocrmypdf --force-ocr -l deu [--oversample 300] <buch>.pdf <tmp>.pdf`, dann `pdftotext -enc UTF-8 <tmp>.pdf
  <buch>.txt` bzw. mit `-layout` nach `<buch>_layout.txt`; die OCR-PDF wird nicht aufbewahrt. Neu erzeugen nur
  bei Bedarf (neuer Scan, neuer Rechner ohne Textdateien).
- **Suchen:** `grep -n "<Begriff>" docs/rulebooks/<buch>.txt`. Englische C#-Begriffe haben oft eigene deutsche
  Übersetzungen (*Submersion* → **Wandlung**, *Sensitive System* → **Immunabstoßung**); bei 0 Treffern den
  deutschen Begriff suchen, bevor „kein Beleg“ gilt, weil genau das schon ein Kern-Feature fälschlich als Zusatzband
  eingestuft hat.
- **Seite bestimmen:** PDF-Seite = Anzahl `\f` bis zur Zeile + 1
  (`echo $(( $(head -n <ZEILE> docs/rulebooks/<buch>.txt | tr -cd '\f' | wc -c) + 1 ))`), dann Versatz aus der
  Tabelle; im Zweifel die Seitenzahl im Fuß des Seitenbilds ablesen.
- **Tabellen** zuerst in `<buch>_layout.txt` lesen, weil der Fließtext Spalten zerreißt.
- **Bildprüfung ist bei Zahlentabellen und Eigennamen Pflicht**, weil auch die Layout-Datei OCR ist (Ziffern verlesen,
  Umlaute zerstört). Seiten ausschneiden und mit dem Read-Tool öffnen (max. ~20 Seiten je Aufruf; die volle PDF ist zu
  groß):
  `gs -dQUIET -dSAFER -dBATCH -dNOPAUSE -sDEVICE=pdfwrite -dFirstPage=<N> -dLastPage=<M> -sOutputFile=<scratchpad>/seiten.pdf docs/rulebooks/<buch>.pdf`.
  Eindeutiger Fließtext braucht kein Bild.
- **Belegformat:** gedruckte Seite plus eigene Worte, z.B. `SR4-Grundregelwerk S. 359: bei der Erschaffung nur
  Standard- und Alphaware.` Wörtliche Kurzzitate nur in `docs/plaene` und `docs/analysen` (lokal); versionierte
  Dateien nie mit GRW-/RK-Wortlaut (Nutzervorgabe 2026-11-11, ADR-042), weil das Repo öffentlich ist.

## 5. Scope-Politik

- **GRW-Kern zuerst** (ADR-002). Was nur im C#-Code oder in anderen Zusatzbänden steht (erkennbar an `<source>` ≠
  `SR4` in den C#-XMLs), wird nicht still übernommen, sondern als „zurückgestellt, kein Beleg“ dem Nutzer vorgelegt.
- **Runner-Kompendium ist der einzige Zusatzband** (ADR-073), Ziel von Release 1.1. Optionalregeln des RK
  (Prioritätensystem, Frisieren, Connection-Optionen, Verhaltenskodex) und Inhalte weiterer Bücher kommen erst nach
  1.1 (Nutzerentscheidung 2026-12-07).
- **Quelle ist Pflicht (ADR-061):** Jeder Katalogeintrag hat `<source>` mit einem Kürzel aus `books.xml`, sonst
  blendet der Regelwerk-Filter ihn aus (ein Test prüft das). Ein Zusatzband kommt erst mit seinem Eintrag in
  `books.xml`; neue Katalog-Records mit Quelle implementieren `Sourced`.
- **Kataloge klein und verifiziert starten** (ADR-004); Vervollständigung ist ein eigener Auftrag.
- **Keine Halbfunktionen** (ADR-005): lieber eine Kategorie weglassen als ohne Kernmechanik anbieten (Beispiel:
  Cybergliedmaßen ohne Attributersatz).
- **Speicherdateien (ADR-013, bestätigt 2026-12-16):** Abwärtskompatibilität ist nicht zugesagt, aber unbekannte
  Namen beim Laden überspringen statt abzustürzen und Formatänderungen im Ergebnis nennen. Wo es billig ist, alte
  Dateien weiter laden (Beispiel: einzelner Lebensstil → Hauptlebensstil „Wohnung“).
- **Karrieremodus: nur steigern**, nie umverteilen oder senken (außer Handicaps gegen Karma), weil das den Regeln der
  Charakterentwicklung entspricht.
- Offenes und Zurückgestelltes landet in `docs/feature_checklist.md`.

## 6. Code-Konventionen

Nur Ergänzungen zur Baseline (Abschnitt D):

- **Java 25** ist das Sprachlevel für die Regel „Modernes Java“ (ADR-040); auch DOM-Knoten per Pattern Matching
  (`node instanceof Element el` statt `getNodeType()` + Cast). Bei einem Versionswechsel diese Zeile anpassen.
- **Nullness:** jspecify `@NonNull`/`@Nullable`; NullAway ist als Fehler aktiv (`build.gradle.kts`,
  `AnnotatedPackages` = `de.shalorian.chummer`, `@FXML`-Felder ausgenommen).
- **Error Prone:** bekannte Warnung `AvoidCommonTypeNames` bei `Character` (bleibt). `@FXML`-Handler sind von
  `UnusedMethod` ausgenommen. Gewollte Identitätsvergleiche mit `@SuppressWarnings("ReferenceEquality") // Identität
  gewollt: …` an der Methode.
- **Packages nach Fachbereich** wie in `CLAUDE.md` beschrieben (`model.character.<bereich>`, `view.tab`,
  `view.dialog` …); `persistence` und `utils` bleiben flach.
- **Fachlogik in `Character` bzw. den Modellklassen**, eine zentrale Methode je Regel, weil das C#-Original dieselbe
  Summe teils viermal rechnet.
- **Dezimalregeln** (Essenz) mit `BigDecimal`, gerundet an einer fachlichen Stelle.
- **Javadoc** nennt bewusste Abweichungen vom C#-Original.
- Keine Modularisierung (`module-info.java` gibt es nicht, ADR-039).

## 7. Bewährte Bausteine

| Aufgabe | Vorbild |
|---|---|
| Katalogeintrag | `record XData(...) implements CatalogEntry` (z.B. `ComplexFormData`, `CyberwareData`), mit Quelle `Sourced` |
| XML-Loader | `XDataLoader`: statischer `synchronized` Cache, `disallow-doctype-decl`, `childText()`, Pfad als Konstante in `DataPaths` |
| Charakter-Instanz | Klasse mit Referenz auf `XData` + veränderlichem Zustand (Stufe, Grad …), z.B. `ComplexForm`, `Cyberware` |
| Gaben-Effekt | neuer Wert in `QualityBonusType` + Tag in `QualityDataLoader.BONUS_TAGS` + Auswertung in `Character`; Zahlenwirkungen über `QualityModifier` (ADR-073/080) |
| Persistenz | DTO `XEntry` in `persistence` (public Felder, Default-Konstruktor), Feld in `CharacterData`, Mapping in `CharacterStore` (`toData`/`applyX`) |
| Auswahl-Dialog | Subklasse von `CatalogSelectDialogController<T>` + eigene FXML (Vorbild `ComplexFormSelectDialog`) |
| Tab-Inhalt | eigener `XTabBuilder` in `view.tab` (Vorbild `ContactTabBuilder`): Konstruktor mit FXML-Containern, `CharacterTabHost`, ggf. `IncrementWiring`; `setCharacter`, `build()` baut komplett neu, `refresh()` für Zeilen. Wirkt eine Änderung auf andere Tabs, eine fachliche Rückmeldung in `CharacterTabHost` ergänzen (z.B. `onImplantsChanged`); Tabs rufen sich nie gegenseitig auf (ADR-041) |
| Dialoge, Hinweise, Abbuchung | `host.services()` (`TabServices`): `openDialog`, `warn`, `confirmYesNo`, `karmaChargeFailed`/`nuyenChargeFailed`, `bookKarma`/`bookNuyen` |
| +/−-Zeile | `IncrementWiring.wire(...)` bzw. `wireFree(...)` mit `RowModel`; Knöpfe und Anzeigen nur über `RowControls` |
| Zahlen-Spinner (Schergen-, Critter-Bogen) | `IntegerSpinner.create(min, max, wert)` |
| Zustandsmonitor-Kästchen | `view.grid.MonitorBoxRow.build(...)` |
| NSC-Werteblock | `model.npc.NpcStatblock` (ADR-062), Anzeige über `view.npc.StatblockBuilder` |
| Critter | `model.critter.CritterTemplate.statblock(...)`, Metatyp `CritterMetatype`, Merkmale `CritterTraits` (ADR-064) |
| Vorlage im Dialog „Neu“ | `model.template.DocumentTemplate` + Eintrag in `Templates.available(...)` (ADR-063) |
| Beta-Testfall | Fall in `GenerateSamples` ergänzen, dann `./gradlew generateSamples` (ADR-063) |
| Knopf, Text, Karte, Etikett, Hinweis, Eingabe, Reiter, Tabelle | Bausteine in `view.component`, Übersicht in `.claude/designsystem.md` (ADR-082) |
| Stepper in einer +/−-Zeile | `new Stepper().controls(kostenLabel)` an `IncrementWiring.wire(...)` geben |
| Meldung, Rückfrage, Eingabe, Auswahl | `AppDialogs`, `ConfirmDialog`, `SelectionDialog` (`view.component.dialog`) |
| Eigener Dialog | `DialogFrame` als Wurzel (Kataloge: `CatalogDialogLayout`), Fenster über `DialogStage` |
| Zahlen in Anzeigetexten | `utils.Numbers` (`nuyen`, `integer`, `decimal`, `essence`, `signed`, `NO_VALUE`), nie `+ " ¥"` |

## 8. UI-Konventionen

Ergänzungen zur Baseline (Abschnitt E). Designsystem (Farben, Schriften, CSS-Klassen, Dialoge):
**`.claude/designsystem.md`** – vor neuer oder geänderter UI lesen.

- **Neue und umgestellte Oberflächen nur aus Bausteinen** (`view.component`, ADR-082): keine eigenen Stilklassen oder
  Farben beim Aufrufer. Fehlt ein Baustein oder eine Variante, dort ergänzen und auf der Musterseite
  (`view.gallery`) zeigen. Noch nicht umgestellte Seiten behalten bis zu ihrem eigenen Plan die alten Klassen.

- **Neue Tabs gegen das alte `*.Designer.cs`** (`frmCreate`/`frmCareer`) abgleichen (ADR-034): Controls, Gruppierung,
  Reihenfolge übernehmen, Pixelpositionen nicht; bewusst verbesserte Muster (getrennte Zeilentypen, +/−-Stepper mit
  `incrementProblem()`, BP/Karma inline) nicht zurückbauen.
- **Grids:** `MigPane` mit inhaltsbasierten Spalten über `GridSupport` (`addRowCells`, `preventShrink`,
  `withRightFiller`), in neuen Oberflächen `DataGrid`. Knöpfe nach Ort (ADR-071): in Leisten und Detailbereichen Icon
  mit Text (`AppButton…withIcon`, alt `iconTextButton()`), in Tabellenzeilen nur Icon (`AppButton.icon`, alt
  `useIcon()`).
- **Gesperrt immer mit Grund (ADR-069):** gesperrter +-Knopf über `RowModel.incrementProblem()`; `IncrementWiring`
  setzt `:blocked` statt `setDisable`. Nicht wählbare Katalogeinträge bleiben anklickbar, nennen den Grund im Detail,
  „OK“ ist gesperrt. Ganze Tabs dürfen verschwinden, bis ihre Voraussetzung erfüllt ist (Magie, Technomancer).
- **Hinweise** als ControlsFX-Notification nur über `Notices` bzw. `TabServices.warn` (ADR-016); dauerhafte Hinweise im
  Inhalt als `Banner`. Neue Rückfragen über `AppDialogs`; bestehende `Alert`/`TextInputDialog` über
  `applyDialogStyle()`.
- **Dropdowns mit Kategorien alphabetisch** (ADR-036), zentral in `CatalogSelectDialogController`.
- **Modi immer mitdenken:** Erschaffung rechnet in BP (oder Karma bei Karma-Erschaffung, ADR-079), Karriere kostet
  Karma/Nuyen mit Bestätigung (`karmaChargeFailed()`); im Spielleiter-Modus kostenlos (ADR-060, ADR-070).
- **Design-Durchgang später** (Nutzerentscheidung 2026-11-18): Ein Durchgang z.B. mit dem Plugin Impeccable kommt erst,
  wenn die Funktionalität nicht mehr im Vordergrund steht.

## 9. Verifikation

| Was | Befehl / Regel |
|---|---|
| Volle Verifikation | `./gradlew build` |
| Schneller Compile-Check | `./gradlew compileJava -q` |
| Testergebnisse | `build/test-results` |
| Manuelle UI-Prüfung | der Nutzer, vor jedem Release über das Beta-Menü (`./gradlew run` oder Startkonfiguration „Chummer (Beta)“) nach `docs/beta_checkliste.md` |

- **Claude startet die App nie** (`./gradlew run`), weil das Display der echte Desktop des Nutzers ist.
- Neue Bereiche bekommen in `docs/beta_checkliste.md` einen Prüfpunkt mit passendem Archetyp oder Testfall; fehlt ein
  passender Zustand, einen Fall in `GenerateSamples` ergänzen.
- GRW-Rechenbeispiele als Unit-Tests nachrechnen (z.B. „1,5 Cyberware + 2,5 Bioware → 2,75“).
- Loader-Tests gegen die echten XML-Dateien; Tabellen, die am Bild geprüft wurden, dürfen als Prüfwerte in
  Loader-Tests stehen (z.B. `VehicleDataLoaderTest`).

## 10. Nacharbeiten nach einer Umsetzung

- `docs/feature_checklist.md`: Status und Anmerkungen des Bereichs, Zurückgestelltes, Roadmap.
- `DECISIONS.md`: dauerhafte Entscheidungen des Features als neue ADR mit Begründung; überholte ADR im Titel markieren
  („— teilweise überholt durch ADR-0xx“).
- Fertigen Plan nach `docs/plaene/archiv/`, zugehörige Analysen nach `docs/analysen/archiv/`.
- `docs/beta_checkliste.md` um Prüfpunkte für den neuen Bereich ergänzen (Abschnitt 9).
- `docs/stand.md` (Wiedereinstieg) nachziehen, wenn sich der nächste Schritt ändert.

## 11. Projektzusätze zu den Skills

### java-analyzer

- Einstiege: `App`, `MainWindowController`, `CharacterViewController`, `Character`, `persistence.CharacterStore`.
- Bottom-up auch nach deutschen *und* englischen Fachbegriffen, XML-Tags und `QualityBonusType`-Werten suchen.
- Vergleichsbasis ist der C#-Teil (Plan-Abschnitt 4 bzw. `<feature>_analyse.md`) aus `csharp-legacy-analyzer`.
- Status „Nicht relevant“ umfasst C#-Altlasten und Inhalte anderer Zusatzbände als RK.

### javafx-planner

- Eingabe **Alte UI:** passender TabPage-Abschnitt in `frmCreate.Designer.cs`/`frmCareer.Designer.cs` (Pfad unter
  `csharp-legacy-analyzer`), nur bei UI-Anteil; im Plan festhalten, was übernommen, verbessert oder weggelassen wird.
- Plan-Abschnitt 4 kommt aus `csharp-legacy-analyzer` (Einstufungen dort); C#-Altlasten, die nicht übernommen
  werden, ausdrücklich nennen.
- Plan-Abschnitt 7: Erschaffung (BP und Karma), Karriere und Spielleiter-Modus getrennt planen; Prüfpunkt für die
  Beta-Checkliste nennen.
- Typische Schrittfolge: Enums/Hilfstypen → Katalog-Record + Loader → Katalogdaten → Instanzklasse → Fachlogik in
  `Character` → Persistenz → UI → Sonderfälle (z.B. Gaben-Effekte).

### java-developer

- Vor dem Schreiben lesen: `Character` (betroffene Abschnitte), `CharacterViewController` (Nachbar-Tab),
  `CharacterStore`/`CharacterData`, bestehende Tests des Bereichs.
- Bestehende Datenwerte in den Katalogen nur mit GRW-/RK-Beleg ändern; Umbenennungen verlieren den Eintrag in alten
  Speicherdateien (Abgleich per Name), Folgen im Bericht nennen.

### java-code-quality-reviewer

- **Anzeige-Zahlen per Verkettung** statt `utils.Numbers`; Bindestrich „-“ als Minus statt „−“ (Designsystem).
- **Hex-Farben** in CSS-Regeln, FXML oder `setStyle` statt Variablen; in neuen Regeln `-ds-…`, nicht `-cr-…`.
- **Eigene Stilklasse oder `new Button`** in neuer Oberfläche, obwohl es einen Baustein gibt (ADR-082).
- **Gesperrter Knopf ohne Grund** (`setDisable` statt `incrementProblem()`/`:blocked`, ADR-069).
- **Tab ruft anderen Tab direkt auf** statt über `CharacterTabHost` (ADR-041).
- **Katalog-Record ohne `Sourced`** oder Katalogeintrag ohne `<source>`.
- Bewährte Lösung für hohe kognitive Komplexität in Dialog-Handlern: Aufteilung in
  `…InCreationMode()`/`…InCareerMode()`.

### catalog-extractor

- **Format:** XML-Dateien in Catalog data (Abschnitt 3), je Katalog eine Datei; Struktur der bestehenden Datei genau
  übernehmen und nur Tags verwenden, die der Loader liest (`model.character.<bereich>.<X>DataLoader`, Record `<X>Data`).
- **`<name>` exakt wie im deutschen Buch**, nicht wie die C#-Übersetzung; Speicherdateien referenzieren per Name
  (`findByName`, ADR-013).
- **`<source>`** mit Kürzel aus `books.xml` (`SR4`, `RC`) und **`<page>`** mit der gedruckten Startseite. Kataloge ohne
  `<page>` (derzeit `archetypes.xml`, `critters.xml`, `knowledge_skills.xml`, `npcs.xml`, `skills.xml`): Seite im
  Bericht festhalten und Schema-Erweiterung vorschlagen.
- **Effekte:** nur bestehende Bonus-Tags (`QualityDataLoader.BONUS_TAGS`); fehlt einer, leeres `<bonus/>` und im
  Bericht „Effekt fehlt“.
- **Kommentare** in der XML auf Deutsch mit Kategorie und Seite, wie in den bestehenden Dateien.
- **Altdaten-Abgleich:** C#-Daten unter `<C#-Original>/bin/Release/data/<katalog>.xml` (Pfad unter
  `csharp-legacy-analyzer`); Einträge mit `<source>SR4</source>` zählen und gegen das Buch abgleichen, nur Struktur und
  Vollständigkeit, keine Werte.
- **Validierung:** `python3 -I -c "import sys, xml.dom.minidom as m; m.parse(sys.argv[1])" <datei>`, eindeutige
  Namen, jeder neue Eintrag mit Quelle und Seite; dann `./gradlew build`.
- **Bericht:** in Deutsch nach `docs/analysen/<katalog>_katalog.md`.

### csharp-legacy-analyzer (lokaler Skill)

- **C#-Original** liegt außerhalb des Repos, auf diesem Rechner unter `~/Chummer4_OriginalCode/chummer/Chummer/`
  (`cls*.cs`, `frm*.cs`, `*.Designer.cs`, Daten in `bin/Release/data/*.xml`). Auf einem anderen Rechner stellt der
  Nutzer es selbst bereit; fehlt es, nach dem Pfad fragen statt raten.
