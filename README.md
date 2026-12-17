# Chummer SR4 Reborn

Eine Charakterverwaltung für **Shadowrun, 4. Edition** auf Basis des deutschen Grundregelwerks. Sie führt durch die
Charaktererschaffung mit Baupunkten, rechnet Kosten und Grenzen nach und begleitet den Charakter danach im
Karrieremodus mit Karma, Nuyen und Protokoll.

Chummer SR4 Reborn ist ein Neuaufbau des Open-Source-Programms Chummer (C#, Windows) in Java/JavaFX und läuft unter
Windows, Linux und macOS.

> Inoffizielles Fanprojekt, siehe [Rechtliches](#rechtliches). Umfang ist das Grundregelwerk, Zusatzbände fehlen.

## Funktionen

- **Charaktererschaffung** mit 400 Baupunkten: Metatyp, Attribute und Sonderattribute (Edge, Magie,
  Resonanz), aktive Fertigkeiten, Fertigkeitsgruppen und Spezialisierungen, Wissensfertigkeiten, Gaben und Handicaps,
  Kontakte. Kosten und Grenzen des Grundregelwerks werden nachgerechnet.
- **Ausrüstung** aus den Ressourcen-BP: Cyberware und Bioware (mit Essenz, Kapazität und Wirkungen), Rüstung,
  Lebensstil, Waffen, Ausrüstung, Fahrzeuge und Drohnen.
- **Magier, Adepten und Technomancer**: Tradition und Zauber, Adeptenkräfte, Komplexe Formen.
- **Würfelpools, Initiative und Zustandsmonitor** werden aus den aktuellen Werten berechnet.
- **Karrieremodus**: Steigerungen mit Karma, Käufe mit Nuyen, Protokoll aller Änderungen.
- **Biografie** mit Beschreibung, Hintergrund und Notizen.
- **Charakterbogen als PDF** zum Ausdrucken, angelehnt an den Bogen des Grundregelwerks, mit Würfelpools.
- **Übersichtliche Oberfläche**: Seitenleiste mit allen Bereichen, Status-Übersicht als ausklappbares Panel oder fester
  Bereich, Fußzeile mit BP bzw. Karma, Nuyen und Essenz.

Charaktere werden als JSON-Dateien gespeichert, wo du möchtest. Den genauen Stand je Bereich zeigt
[`docs/feature_checklist.md`](docs/feature_checklist.md).

## Roadmap

Mit Version 1.0.0 sind die Inhalte des Grundregelwerks umgesetzt; was sich je Version geändert hat, steht auf der
Seite [Releases](https://github.com/GrimReaper84/ChummerRebuild/releases). Als Nächstes kommen die Zusatzbände, jeweils
als eigenes Regelwerk, das sich je Charakter in den Einstellungen zuschalten lässt:

1. **Runner-Kompendium**, **Vernetzt** und **Straßenmagie**
2. **Arsenal**, **Parazoologie** und **Parabotanik**

Die ausführliche Planung steht in [`docs/feature_checklist.md`](docs/feature_checklist.md).

## Download und Installation

Die aktuelle Version gibt es auf der Seite [Releases](https://github.com/GrimReaper84/ChummerRebuild/releases). Jedes
Paket bringt sein eigenes Java mit, sonst muss nichts installiert werden.

| System                          | Installer | Portabel            |
|---------------------------------|-----------|---------------------|
| Windows                         | `.msi`    | `…-win.zip`         |
| Linux (Debian, Ubuntu, Mint, …) | `.deb`    | `…-linux.zip`       |
| macOS (Apple Silicon)           | `.dmg`    | `…-mac-aarch64.zip` |

Die Pakete sind nicht signiert, daher warnt dein System beim ersten Start:

- **Windows:** SmartScreen meldet „Der Computer wurde durch Windows geschützt“ → *Weitere Informationen* → *Trotzdem ausführen*. Der Installer braucht
  keine Administratorrechte.
- **macOS:** Die App wird beim ersten Start blockiert → Rechtsklick auf die App → *Öffnen*, oder unter *Systemeinstellungen → Datenschutz &
  Sicherheit* erlauben.
- **Linux:** Installation mit `sudo apt install ./chummer-sr4-reborn_<version>_amd64.deb`; die App erscheint im Menü
  unter *Spiele*.

Portables ZIP: an beliebiger Stelle entpacken und `bin/ChummerSR4Reborn` starten (unter Windows die `.bat`).

## Selbst bauen

Voraussetzung ist eine **JDK 25 mit JavaFX** (z.B. Liberica „Full JDK“). Für Kompilieren, Tests und `run` genügt jede
JDK 25; Installer und portables ZIP übernehmen JavaFX aus der JDK in ihr Laufzeit-Image.

```bash
./gradlew build        # kompilieren und testen
./gradlew run          # Anwendung starten (mit Beta-Menü: Archetypen, Schergen, Testfälle)
./gradlew jpackage     # Installer für das aktuelle Betriebssystem (build/jpackage)
./gradlew runtimeZip   # portables ZIP für das aktuelle Betriebssystem (build/portable)
./gradlew generateIcons  # Icons neu zeichnen (nur nach Änderungen an GenerateIcons)
./gradlew generateSamples  # Testfälle des Beta-Menüs neu erzeugen (src/test/resources/samples)
```

## Mitmachen

Das Projekt entsteht mit [Claude Code](https://claude.com/claude-code). Alle arbeiten nach denselben Regeln, die im
Repository liegen:

- [`CLAUDE.md`](CLAUDE.md): Projektüberblick, wird automatisch geladen
- [`.claude/project-rules.md`](.claude/project-rules.md): Projektregeln (Arbeitsablauf, Pfade, Regelwerksprüfung,
  Code- und UI-Konventionen), dazu [`.claude/designsystem.md`](.claude/designsystem.md)
- Workflow-Skills (Analyse, Plan, Umsetzung, Review, Kataloge) aus der
  [Skill-Bibliothek](https://github.com/GrimReaper84/SkillLibrary), eingebunden über
  [`.claude/settings.json`](.claude/settings.json); nur der Skill für das alte C#-Chummer liegt in
  [`.claude/skills/`](.claude/skills)
- [`DECISIONS.md`](DECISIONS.md): Designentscheidungen mit Begründung

Lokale Einrichtung:

1. JDK 25 installieren und prüfen, dass `./gradlew build` durchläuft.
2. Claude Code beim ersten Start im Projekt dem Marketplace `skill-library` vertrauen und die Plugins installieren
   lassen (oder `/plugin marketplace add GrimReaper84/SkillLibrary`).
3. Die Regelwerke sind die Wahrheitsquelle und bleiben aus urheberrechtlichen Gründen außerhalb des Repositorys.
   Lege deine eigenen PDFs als `docs/rulebooks/grundregelwerk.pdf` und `docs/rulebooks/runners_kompendium.pdf` ab und
   erzeuge die Textdateien (Fließtext und Tabellen) wie in den Projektregeln, Abschnitt 4, beschrieben.

Niemals Regelwerkstext in versionierte Dateien kopieren: nur Werte, Seitenangaben und kurze Beschreibungen in eigenen
Worten.

## Auf einem anderen Rechner weiterarbeiten

Das Repository enthält Code, Daten, Tests und die Regeln für Claude. Was nicht darin liegt, muss von Hand mit:

| Was | Wo | Warum nicht im Repo |
|---|---|---|
| Arbeitsdoku | `docs/` (Pläne, Analysen, Beta-Checkliste, Release Notes, `docs/stand.md` als Wiedereinstieg) | Pläne enthalten Regelwerkszitate |
| Regelwerke | `docs/rulebooks/` (PDFs und Textdateien, ca. 190 MB) | urheberrechtlich geschützt |
| Altes C#-Chummer | z.B. `~/Chummer4_OriginalCode/chummer/Chummer/` (Pfad in den Projektregeln, Abschnitt 11) | fremder Code, nur Referenz |
| IntelliJ-Startkonfiguration | `.run/Chummer (Beta).run.xml` (erwartet eine JDK namens `liberica-full-25`) | lokal |

Ablauf:

1. Klonen, JDK 25 mit JavaFX installieren, `./gradlew build`.
2. `docs/` vom alten Rechner kopieren (z.B. `rsync -a alter-rechner:IdeaProjects/ChummerRebuild/docs/ docs/`).
3. Claude Code im Projekt starten und die Plugins der Skill-Bibliothek installieren lassen (`.claude/settings.json`).
   Das Gedächtnis von Claude liegt nur auf dem alten Rechner; der Stand steht deshalb in `docs/stand.md`.
4. Ohne C#-Original funktioniert alles außer der Legacy-Analyse; Claude fragt dann nach dem Pfad.

## Release erstellen

1. Version in `gradle.properties` setzen (z.B. `version=1.1.0`) und committen. Nur Ziffern (`MAJOR.MINOR.PATCH`, ohne
   `-SNAPSHOT`): MSI- und macOS-Installer verlangen eine numerische Version, der macOS-Installer zusätzlich eine
   erste Stelle größer 0; ein Test prüft das Format.
2. Tag `v1.1.0` anlegen und pushen (`git tag v1.1.0`, dann `git push origin v1.1.0`).
3. GitHub Actions baut die Pakete unter Windows, Linux und macOS und legt einen **Entwurf** an. Prüfen und
   veröffentlichen.

Der Release-Workflow lässt sich auch von Hand starten (*Actions → Release → Run workflow*); dann entstehen die Pakete
nur als Workflow-Artefakte.

## Wie das Projekt entsteht

Die Anwendung wird mit umfangreicher KI-Unterstützung geschrieben (Claude Opus 5.5 über Claude Code), angeleitet,
geprüft und getestet vom Autor.

## Rechtliches

Dies ist ein inoffizielles Fanprojekt. Es steht in keiner Verbindung zu den Rechteinhabern oder Verlagen von
Shadowrun und wird von ihnen weder unterstützt noch genehmigt. Shadowrun ist eine Marke von The Topps Company, Inc.

Das Programm enthält keinen Regelwerkstext, nur Spielwerte, Seitenangaben und kurze Zusammenfassungen in eigenen
Worten. Zum Spielen brauchst du das Grundregelwerk.

## Danksagung

Vorbild ist das Open-Source-Programm Chummer, dessen Verhalten für diesen Neuaufbau analysiert wurde.

Das Anwendungs-Icon ist das Symbol „dragon“ aus [Font Awesome Free](https://fontawesome.com) von Fonticons, Inc.,
lizenziert unter [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/); es wurde umgefärbt und auf einen
petrolfarbenen Hintergrund gesetzt, dazu eine „4“ in der Schrift Chakra Petch (SIL OFL 1.1). Die Schaltflächen des Programms nutzen die Icon-Schrift
von Font Awesome Free (Schriftdateien
unter [SIL OFL 1.1](https://openfontlicense.org/), Icons unter CC BY 4.0) über [Ikonli](https://kordamp.org/ikonli/).

Die Oberfläche nutzt die Schriften [Inter](https://rsms.me/inter/) (The Inter Project Authors),
[Chakra Petch](https://fonts.google.com/specimen/Chakra+Petch) (The Chakra Petch Project Authors) und
[JetBrains Mono](https://www.jetbrains.com/lp/mono/) (The JetBrains Mono Project Authors), alle unter
[SIL OFL 1.1](https://openfontlicense.org/); die Lizenztexte liegen neben den Schriftdateien unter
`src/main/resources/de/shalorian/chummer/fonts/`.

## Lizenz

[GNU General Public License v3.0](LICENSE) © 2026 GrimReaper84
