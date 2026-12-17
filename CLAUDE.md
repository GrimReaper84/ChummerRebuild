# CLAUDE.md

Diese Datei gibt Claude Code (claude.ai/code) Hinweise für die Arbeit an diesem Repository.

## Build & Start

```bash
./gradlew run            # Anwendung starten
./gradlew build          # Kompilieren + Tests (die Verifikation)
./gradlew test           # Nur Tests
./gradlew jpackage       # Installer für das aktuelle Betriebssystem (build/jpackage)
./gradlew runtimeZip     # Portables ZIP mit eingebautem Java (build/portable)
./gradlew generateIcons  # Fenster- und Installer-Icons neu zeichnen (von Hand, Ergebnis wird eingecheckt)
./gradlew generateSamples  # Testfälle des Beta-Menüs neu erzeugen (von Hand, Ergebnis wird eingecheckt)
```

**Beta-Menü:** Nur `./gradlew run` setzt `chummer.beta`; dann öffnet das Menü „Beta“ Archetypen, Schergengruppen und
die Testfälle aus `src/test/resources/samples` als ungespeicherte Kopie (ADR-063, `docs/beta_checkliste.md`).

**Java 25** ist Pflicht (per Toolchain erzwungen; Gradle findet auch die JDKs aus `~/.jdks`). Hauptklasse: `de.shalorian.chummer.App`.
Für `jpackage`/`runtimeZip` muss die JDK JavaFX enthalten (Liberica Full, ADR-043).

**Version und Release:** Die Version steht nur in `gradle.properties` (`AppInfo.version()` liest sie zur Laufzeit). Ein
Tag `v<version>` startet `.github/workflows/release.yml` (Installer und ZIPs für Windows, Linux, macOS als
Release-Entwurf); `ci.yml` baut bei Push auf `master` und bei Pull Requests. Ablauf: `README.md`, „Release erstellen“.

## Architektur

**MVC mit FXML.** Views liegen als `.fxml` unter `src/main/resources/de/shalorian/chummer/`, die zugehörigen
Controller unter `src/main/java/de/shalorian/chummer/view/`.

**Package-Struktur:** `model.character` und `view` sind nach Fachbereichen in Unterpakete aufgeteilt, damit jedes
Package überschaubar bleibt:

- `model.character` (Wurzel): `Character` (Aggregatwurzel), `CharacterBiography`, `Contact`, `LogEntry`,
  `CatalogEntry`, `DataPaths`
- `model.character.attribute`, `.skill`, `.quality`, `.magic`, `.technomancer`, `.initiation`, `.spirit`, `.cyberware`, `.metatype`, `.armor`,
  `.weapon`, `.gear`, `.vehicle`, `.lifestyle`, `.equipment`, `.situation` (situative Würfelpools), `.contact` (Art,
  Gruppenmodifikatoren und Feinde der Connections; `Contact` selbst liegt in der Wurzel): Modellklassen des jeweiligen Bereichs (z.B.
  `Skill`/`SkillDataLoader` in `.skill`, `SpellData`/`Tradition` in `.magic`); alle Kaufkategorien liegen in
  `equipment.Equipment` (`character.getEquipment()`)
- `view` (Wurzel): `MainWindowController`, `CharacterViewController`, `ViewPreferences` (Einstellungen der
  Oberfläche in den Java-Preferences)
- `view.shell`: Rahmen des Charakterbogens: Seitenleiste (`CharacterSection`, `SectionGroup`, `SectionNavigator`),
  Status-Panel (`SlidePanel`, `FloatingButtonPosition`), Fußzeile (`FooterText`)
- `view.tab`: ein Builder je Bereich des Charakterbogens (Rüstung: `ArmorTabBuilder`), dazu
  `StatusOverviewBuilder`/`StatusHints` (`AttributeTabBuilder`, `SkillTabBuilder` mit
  `KnowledgeSkillSection`, `QualityTabBuilder`, `ContactTabBuilder`, `BiographyTabBuilder`, `MagicTabBuilder`,
  `TechnomancerTabBuilder`, `CyberwareTabBuilder`, `StreetGearTabBuilder`, `WeaponTabBuilder`, `GearTabBuilder`,
  `VehicleTabBuilder`, `LogTabBuilder`), ihre Anzeigewerte (`WeaponDetails`, `GearDetails`, `VehicleDetails`) und die
  gemeinsamen Bausteine `CharacterTabHost`, `TabServices`, `IncrementWiring`
- `view.dialog`: alle modalen Dialog-Controller und ihre Ergebnis-/Handle-Typen
- `view.document`: offene Dokumente als Tabs im Hauptfenster (`DocumentTabs`, `OpenDocument` mit `CharacterDocument`/
  `NpcGroupDocument`, `DocumentState` für ungespeicherte Änderungen, ADR-066)
- `view.converter`: JavaFX-`StringConverter`
- `view.grid`: gemeinsame Zeilen-Bausteine (`RowModel`, `RowControls`, `AttributeRowLabel`, `SkillSortMode`)
- `view.component`: Bausteine des Designsystems (`AppButton`, `AppText`, `Card`, `Stepper`, `DataGrid` …, ADR-082),
  `view.component.dialog` die Basisdialoge (`AppDialogs`, `ConfirmDialog`, `SelectionDialog`, `DialogFrame` …)
- `view.gallery`: Musterseite aller Bausteine (Beta › „Komponenten“)

`export.sheet` erzeugt den PDF-Charakterbogen (PDFBox, ADR-067). `model.npc` enthält die Schergengruppen, `model.critter` die Critter (Kataloge, Merkmale), `model.template` die Vorlagen für den Dialog „Neu“ (Archetypen,
gemeinsame Bauanleitung `CharacterSpec`). `persistence` und `utils` bleiben flach. Neue Klassen kommen in das Unterpaket ihres Fachbereichs, nicht in die
Package-Wurzel.

**Controller-Hierarchie:**

- `MainWindowController`: Wurzel; Menüs Datei und Einstellungen, öffnet den NewCharacterDialog, lädt/speichert über
  `CharacterStore`/`NpcGroupStore`; die offenen Dokumente liegen als Tabs in `DocumentTabs` (je Tab ein
  `CharacterDocument` bzw. `NpcGroupDocument`), Speichern und Spielleiter-Modus wirken auf den aktiven Tab
- `CharacterViewController`: vom Hauptfenster eingebunden; hält die FXML-Knoten (Seiten der Bereiche in
  `fx:define`), Kopf- und Fußzeile, Seitenleiste und Status-Panel, erzeugt die Tab-Builder und implementiert
  `CharacterTabHost`: Die Bereiche melden fachliche Änderungen (z.B. `onQualitiesChanged`), der Controller entscheidet
  zentral, was neu gebaut wird
- `NewCharacterDialogController`, `LogEntryDialogController` und die Auswahldialoge in `view.dialog`: modale Dialoge

**Optik:** Neue Oberflächen entstehen aus den Bausteinen in `view.component`, ohne eigene Stilklassen (ADR-082). Alle
Farben stehen als Variablen am Anfang von `style.css` (`-ds-…`, alte Namen `-cr-…` verweisen darauf); Schriften Inter,
Chakra Petch und JetBrains Mono liegen unter `resources/.../fonts/`. Regeln des Designsystems: Projektregeln Abschnitt 8, „Designsystem“.

**UI-Refresh:** Die Tab-Builder führen `List<Runnable>`-Refresh-Listen für ihre +/−-Zeilen (`refresh()`). Ändert sich
ein Wert, der andere Zeilen beeinflusst, meldet der Tab `refreshRows()`, und der Controller ruft `refresh()` aller Tabs.

**Daten laden:** Die `XDataLoader` (z.B. `MetatypeDataLoader`, `SkillDataLoader`) lesen ihr XML beim ersten Zugriff
und cachen es; für jeden neuen Charakter gibt es frische Kopien. Die XML-Dateien liegen unter
`src/main/resources/de/shalorian/chummer/data/`.

**Persistenz:** `CharacterStore` wandelt `Character` ↔ `CharacterData` (DTO) und schreibt eingerücktes JSON über
Jackson. Dateiendung `.json`.

## Spielregeln (Shadowrun 4. Edition)

Das Modell setzt die SR4-Regeln durch:

- **Charaktererschaffung:** 400 BP gesamt; 10 BP je Attributpunkt über dem Rassenminimum
- **Fertigkeiten:** 4 BP je Stufe (einzeln) bzw. 10 BP je Stufe (Gruppe); Maximalstufe 6
- **Ressourcen:** Den Ressourcen zugewiesene BP (max. 50) kaufen Ausrüstung zu 5.000 ¥ je BP, also max. 250.000 ¥
  (SR4-Grundregelwerk S. 110, `Character.NUYEN_PER_BP`)
- **Karrieremodus:** Nach dem Abschluss werden die Ressourcen-BP zu Start-Nuyen; Attribute kosten (neue Stufe × 5)
  Karma, Fertigkeiten (neue Stufe × 2) Karma
- **Metatypen:** die 5 Metatypen des GRW (S. 105) mit eigenen Attributbereichen; Metavarianten, Wechselbälger und
  Drakes kommen aus dem Runner-Kompendium (ADR-074, ADR-075), wenn es in den Einstellungen aktiv ist

## Sprache

**Alles ist Deutsch:** UI-Texte, XML-Daten, Kommentare, Javadoc, Skills, Projektregeln, `DECISIONS.md`, Pläne,
Analysen, Berichte und Rückfragen an den Nutzer sowie Commit-Vorschläge. Bezeichner (Klassen, Methoden, Felder)
folgen dem bestehenden Code mit überwiegend **englischen** Namen (z.B. `Character.getEssence()`, `Cyberware`);
deutsche Fachbegriffe stehen in Texten und Daten, nicht in Bezeichnern. Spielbegriffe wie im deutschen GRW.

## Regelwerk und Dokumentation

| Was | Pfad |
|---|---|
| Designentscheidungen mit Begründung | `DECISIONS.md` |
| Feature-Stand und Roadmap | `docs/feature_checklist.md` |
| Pläne (fertige in `archiv/`) | `docs/plaene/` |
| Analysen (fertige in `archiv/`) | `docs/analysen/` |
| SR4-Grundregelwerk | `docs/rulebooks/grundregelwerk.pdf` (Scan), `grundregelwerk.txt` (Fließtext), `grundregelwerk_layout.txt` (Tabellen) |
| Runner-Kompendium | `docs/rulebooks/runners_kompendium.pdf`, `.txt`, `_layout.txt` |
| Wiedereinstieg (lokal) | `docs/stand.md`: wo die Arbeit steht, was als Nächstes kommt |

Befehle und Seitenberechnung: `.claude/project-rules.md`, Abschnitt 4. `docs/` ist gitignored und liegt nur lokal
(Regelwerke, Pläne mit GRW-Zitaten); auf einem anderen Rechner siehe README, „Auf einem anderen Rechner weiterarbeiten“.

## Workflows

Die Workflow-Skills kommen aus den Plugins der Skill-Bibliothek (Marketplace `skill-library`, GitHub
`GrimReaper84/SkillLibrary`, aktiviert in `.claude/settings.json`). Projektspezifische Regeln für alle Skills:
**`.claude/project-rules.md`** (Abschnitte 1–11), Designsystem: `.claude/designsystem.md`.

Ein Feature läuft im **verschlankten Modus** (Standard seit 2026-11-11): ein gemeinsamer Plan
`docs/plaene/<feature>_plan.md` mit C#-Verhalten, Java-Ist, GRW-Prüfung, Entscheidungen und Schritten; eine Freigabe;
alle Schritte am Stück mit Build nach jedem Schritt; ein Abschluss-Review am Ende.

Beteiligte Skills:

- **csharp-legacy-analyzer** (lokal, `.claude/skills/`): Verhalten des alten C#-Codes (Abschnitt 4 des Plans)
- **java-workflow:java-analyzer**: Ist-Stand des Java-Codes (Abschnitt 5 des Plans)
- **java-workflow:javafx-planner**: Plan mit Zielarchitektur, JavaFX-UI, Tests und Schritten
- **java-workflow:java-developer**: Umsetzung des freigegebenen Plans
- **java-workflow:java-code-quality-reviewer** (Diff-Modus) als letzter Schritt: ein frischer Agent prüft erst die
  Plantreue, dann unnötige Komplexität; er berichtet nur, der Nutzer entscheidet. Auch einzeln für bestehenden Code.
- **rulebook-catalog:catalog-extractor**: Katalogdaten aus GRW/RK in die XML-Kataloge übertragen bzw. prüfen
  (Nebenzweig, eigener Schritt oder Schritt im Plan)
- **project-setup:project-onboarder**: Projektregeln überarbeiten; **project-setup:library-feedback**: Erkenntnisse,
  die für alle Projekte gelten, als Vorschlag für die Skill-Bibliothek in `LIBRARY_FEEDBACK.md` festhalten

## REGELN FÜR CLAUDE

Die folgenden Regeln gelten zwingend für jede Instanz und jede Aktion des Agenten.

1. Nie Code implementieren, ohne ausdrücklich dazu aufgefordert worden zu sein.
2. Git ist schreibgeschützt: keine schreibenden Git-Aktionen, stattdessen Commit-Vorschläge machen.
