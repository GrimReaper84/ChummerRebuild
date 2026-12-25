# Designsystem – Chummer-Rebuild

Teil der Projektregeln (`.claude/project-rules.md`, Abschnitt 8), Entscheidung: ADR-082. Die Werte stehen nur in
`src/main/resources/de/shalorian/chummer/style.css`, das Verhalten in `view.component`; diese Datei sagt, was wofür da
ist. Die Vorlagen liegen lokal unter `docs/designsystem_neu/`. Alles zum Ansehen: `./gradlew run`, Beta › „Komponenten“.

**Grundsatz:** Wer eine Oberfläche baut, wählt einen Baustein nach seiner Bedeutung und gibt weder Farbe noch Stilklasse
an. Dunkle Oberfläche in Grau-Blau, **ein** Akzent (Türkis), Orange nur für Hinweise, Rot nur für Fehler, Überzug und
Löschen. Farbe trägt Bedeutung, nicht Dekoration.

## Welcher Baustein wofür

| Aufgabe | Baustein |
|---|---|
| Hauptaktion, höchstens eine je Bereich oder Dialog | `AppButton.primary` |
| Etwas auf einer Seite hinzufügen | `AppButton.add` |
| Jede andere Aktion; nebensächliche ohne Fläche | `AppButton.secondary`, `.tertiary` |
| Entfernen, Löschen | `AppButton.danger` |
| Enge Stellen, Tabellenzeilen: nur Icon mit Hinweistext | `AppButton.icon(…)`, dazu `.compact()` |
| Knopf gerade nicht nutzbar | `button.block("Grund")`, nie `setDisable` (ADR-069); der Klick nennt den Grund als Hinweis, in Dialogen unten links |
| Überschriften, Text, Beschriftung, Zahl | `AppText.pageTitle`, `.headline`, `.section`, `.title`, `.body`, `.small`, `.overline`, `.number`, `.numberSmall` |
| Kurzer Wert als Etikett (Verfügbarkeit, Seite) | `Badge` mit `Tone` |
| Übersichtskarte; Abschnitt einer Seite; Gegenstand mit Knöpfen | `Card.flat`, `Card.section`, `Card.detail`; zuklappbar mit `withCollapsible(offen)`, Zustand über Neuaufbauten mit `expandedProperty` |
| Kopfleiste einer Seite: Einstellungen links, Zusammenfassung rechts, Linie darunter | `PageHeaderBar` |
| Abschnitt in Karte oder Detail: Überschrift links, Aktion rechts | `SectionHeader` |
| Felder oder Karten nebeneinander, Spaltenzahl nach Breite | `AdaptiveGrid`, mit `setColumnStep` nur Vielfache (z.B. 6 oder 3) |
| Berechneter Wert mit Herkunft als kleiner Container | `StatTile`, ohne Herkunft `StatTile.of(…)` |
| Bild mit Platzhalter | `ImageFrame` |
| Hinweis, solange sein Anlass besteht | `Banner.info`, `.warning`, `.error` |
| Kurze Meldung nach einer Aktion | `Notices.inform`, `.warn`, `.error` bzw. `TabServices.warn` |
| Leerer Bereich | `EmptyState` |
| „Vorher → nachher“ | `ChangeRow` |
| Stufe mit „−“ und „+“ | `Stepper` mit `StepperState` (Sperrgrund für „+“, auf Wunsch eigener Grund für „−“ am Mindestwert), bei Kosten über `IncrementWiring` |
| Feld mit Beschriftung, Hinweis, Fehler | `FormField` um jedes Eingabe-Control, auch `Stepper` und `SegmentedControl` |
| Wert, der an dieser Stelle nicht änderbar ist, mit Grund | `LockedValue` |
| Suche | `SearchField`, Filterregel `SearchText.matches` |
| Eine von wenigen Möglichkeiten | `SegmentedControl`, als Filter `.asChips()` |
| Reiter innerhalb einer Seite | `SubTabs` |
| Tabelle | `DataGrid` mit `GridColumn`, Zwischenüberschriften mit `showSections`, Knöpfe am Zeilenende mit `GridColumn.action`, Filter von außen mit `setFilter`, Einzelheiten je Zeile mit `expandable` (Aufklapp-Zustand über Neuaufbauten hinweg mit `expandable(details, keepExpanded)`); sehr lange oder sortierbare Listen weiter `TableView` |
| Liste nach Kategorien, Einzelheiten des gewählten Eintrags daneben (ADR-035) | `MasterDetail` mit `showSections`, `setFilter`, `selectedProperty`, Unterzeilen je Eintrag mit `withSubLines` |
| Meldung, Ja/Nein, Löschfrage, Texteingabe, zwei bis drei Aktionen | `AppDialogs` |
| Rückfrage mit Auswirkungen oder Häkchen | `ConfirmDialog` |
| Auswahl aus einer Liste, einzeln oder mehrfach | `SelectionDialog` |
| Katalog mit Filter, Liste, Einzelheiten | `CatalogDialogLayout`, Filterlogik in `CatalogSelectDialogController` |
| Jeder andere Dialog | `DialogFrame` in einer `DialogStage`, Breite über `DialogSize` |

Textfelder, Auswahllisten, Checkboxen, Radioknöpfe und Spinner bleiben Standard-Controls; `style.css` passt sie an.
Alle Bausteine außer `SegmentedControl`, `DataGrid`, `MasterDetail`, `LockedValue` und `StatTile` lassen sich in FXML vollständig einstellen.

**Einen Baustein ergänzen:** Klasse in `view.component` mit parameterlosem Konstruktor und zu jedem Setter einem Getter
(sonst kennt FXML die Eigenschaft nicht), Stilklasse `app-…` mit Regeln in `style.css` (ein Test prüft, dass es sie
gibt), Muster in `view.gallery`, Zeile in der Tabelle oben. Logik ohne Controls in eine eigene Klasse mit Test.

## Farben

Nur Variablen `-ds-…` aus `.root`, nie Hex-Werte in Regeln, FXML oder Java. `on-…` ist die Schrift auf der Fläche
gleichen Namens; ein Test prüft die Kontraste (4,5:1).

| Rolle | Variablen |
|---|---|
| Flächen, dunkel nach hell | `surface-container-lowest` (Eingaben), `surface` (Grund), `surface-container-low`, `surface-container` (Karten, Dialoge), `surface-container-high` (Knöpfe), `surface-container-highest` (Hover) |
| Text | `on-surface`, `on-surface-variant` (gedämpft), `outline` (nebensächlich, gesperrt) |
| Linien | `outline-variant` |
| Akzent | `primary` (Text, Rand, Icon), `primary-container` (Hauptknopf), `secondary-container` (Auswahl, Hinzufügen) |
| Hinweis, Fehler, geistiger Schaden | `warning`, `error`, `stun`, je mit `…-container` als Fläche |

Neue Control-Typen brauchen eigene Regeln, sonst erscheint das helle Modena-Theme.

## Schriften und Maße

- **Inter** für Text, **Chakra Petch** für Überschriften, **JetBrains Mono** für Zahlen (SIL OFL, `resources/.../fonts/`).
- JavaFX findet einen Schnitt nur unter dem Familiennamen der Datei und wertet nur den ersten Namen aus: halbfett ist
  `"Inter SemiBold"` bzw. `"Chakra Petch SemiBold"`, nicht `-fx-font-weight`. Ein Test prüft die Namen.
- Größen 28, 22, 16, 14, 13, 12 px; Abstände 4, 8, 12, 16, 24, 32; Radien 4, 6, 8, 12. Keine Zwischengrößen ohne Grund.

## Zahlen, Zeichen, Schreibweisen

- Zahlen in Anzeigetexten nur über `utils.Numbers` (`nuyen`, `integer`, `decimal`, `essence`), nie per Verkettung wie
  `+ " ¥"`; das Format ist eine Anzeige-Einstellung (Standard ohne Tausenderpunkt, Dezimalkomma, ADR-061).
- Minus immer „−“ (U+2212): negative Zahlen über `Numbers.integer`, Vorzeichen über `Numbers.signed` („+2“/„−2“), auch
  in Katalogtexten (PB, Entzug). Der Halbgeviertstrich „–“ ist nur Bis-Strich („20–100“) und Platzhalter für fehlende
  Werte (`Numbers.NO_VALUE`), nie Minus; „-“ (Bindestrich) nie als Minus in der Anzeige.
- Seitenangaben in sichtbaren Texten als „GRW S. n“. Die Quellenspalte der Katalogdetails bleibt „SR4 S. n“.
- Satzzeichen: Ist eine Textzeile als Satz formuliert (Hinweis, Warnung, Dialogtext, Problemtext), endet sie mit
  Punkt. Tooltips und Sperrgründe sind Stichpunkte ohne Punkt, ebenso kurze Zustandszeilen wie „Kein Einbau möglich“.
- Knöpfe nennen die Aktion („Gruppe auflösen“ statt „OK“).

## Noch nicht umgestellte Seiten

Bis zu ihrem eigenen Plan nutzen sie die alten Klassen weiter: `.card`, `.hint-card`, `.page-title`, `.section-title`,
`.key-figure`, `.btn-primary`, `.btn-secondary`, dazu `GridSupport.iconTextButton()`/`useIcon()` und `MigPane` über
`GridSupport`. `Alert` und `TextInputDialog` laufen über `applyDialogStyle()`. Alte Klassen nicht in neue Oberflächen
übernehmen.

**Rahmen (ADR-049):** gruppierte Seitenleiste, schmale Kopfzeile, Fußzeile `BP | Nuyen | Essenz` bzw.
`Karma | Nuyen | Essenz`, Status-Panel angepinnt oder schwebend, geöffnet über den Status-Knopf der Fußzeile (ADR-101); Listen mit Kategorien als Master-Detail
(Liste links, Einzelheiten rechts, ADR-035) über `MasterDetail`.
