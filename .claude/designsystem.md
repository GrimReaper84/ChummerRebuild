# Designsystem – Chummer-Rebuild

Teil der Projektregeln (`.claude/project-rules.md`, Abschnitt 8). Quelle ist
`src/main/resources/de/shalorian/chummer/style.css`; diese Zusammenfassung beschreibt die Regeln, die Werte stehen nur
dort. Ändert sich das Designsystem (ADR-049), beides nachziehen.

**Grundsatz:** dunkle Oberfläche in Grau-Blau, **ein** Akzent (Türkis), Orange nur für Hinweise, Rot nur für
Fehler/Überzug. Farbe trägt Bedeutung, nicht Dekoration.

**Farben:** ausschließlich die Variablen `-cr-…` aus `.root` am Dateianfang, nie Hex-Werte in Regeln, FXML
oder Java (`setStyle`).

| Rolle | Variablen | Einsatz |
|---|---|---|
| Flächen | `-cr-bg` < `-cr-surface-alt` < `-cr-surface` < `-cr-raised` < `-cr-hover` | Fenstergrund, Karten, erhöhte Controls, Hover; Tiefe durch Helligkeit, nicht durch Schatten |
| Linien | `-cr-border`, `-cr-border-strong` | Kartenrahmen, Trennlinien; „strong“ für Controls (Buttons, Eingaben) |
| Text | `-cr-text` > `-cr-text-soft` > `-cr-muted` > `-cr-faint` | Werte/Titel, normaler Text, Beschriftungen, Nebensächliches |
| Akzent | `-cr-accent`, `-cr-accent-bg`, `-cr-accent-bg-hover`, `-cr-accent-border` | verstärkte Werte, aktiver Eintrag, Gruppenüberschriften der Seitenleiste; Hintergrund für Primärbutton, Auswahl, gewählter Toggle |
| Hinweis | `-cr-warn`, `-cr-warn-bg`, `-cr-warn-border`, `-cr-warn-text` | weiche Warnungen, Hinweiskarten |
| Fehler | `-cr-danger` | BP/Karma überzogen, körperlicher Schaden |
| Geistig | `-cr-stun` | geistiger Schaden im Zustandsmonitor |

JavaFX-Standards sind daran gebunden (`-fx-accent`, `-fx-focus-color`); neue Control-Typen brauchen eigene
Regeln, sonst erscheint das helle Modena-Theme.

**Schriften** (liegen unter `resources/.../fonts/`, SIL OFL):
- **Inter** (Regular/Medium/SemiBold) für allen Fließtext, Grundgröße 13px.
- **Chakra Petch** (Medium/SemiBold) nur für Überschriften und große Zahlen: Seiten- und Dialogtitel,
  Charaktername, Gruppen der Seitenleiste, Abschnittstitel, Kennzahlen, Attribut- und Poolwerte.
- Größenstufen: 24 Seitentitel · 22 Kennzahl · 15–18 Abschnitt/Werte · 13–14 Text · 11–12 Beschriftungen und
  Kartentitel. Keine neuen Zwischengrößen ohne Grund.
- Zahlen in Anzeigetexten nur über `utils.Numbers` (`nuyen`, `integer`, `decimal`, `essence`), nie per Verkettung
  wie `+ " ¥"`; das Format ist eine Anzeige-Einstellung (Standard ohne Tausenderpunkt, Dezimalkomma, ADR-061).
- **Zeichen und Schreibweisen (Nutzervorgaben 2026-11-19):**
  - Minus immer „−“ (U+2212): negative Zahlen über `Numbers.integer`, Vorzeichen über `Numbers.signed` („+2“/„−2“),
    auch in Katalogtexten (PB, Entzug). Der Halbgeviertstrich „–“ ist nur Bis-Strich („20–100“) und Platzhalter für
    fehlende Werte (`Numbers.NO_VALUE`), nie Minus; „-“ (Bindestrich) nie als Minus in der Anzeige.
  - Seitenangaben in sichtbaren Texten als „GRW S. n“. Die Quellenspalte der Katalogdetails bleibt „SR4 S. n“.
  - Satzzeichen: Ist eine Textzeile als Satz formuliert (Hinweis, Warnung, Dialogtext, Problemtext), endet sie mit
    Punkt. Tooltips sind standardmäßig Stichpunkte ohne Punkt, ebenso kurze Zustandszeilen wie „Kein Einbau möglich“.
- **Dialoge:** Wurzel `dialog-pane` mit `spacing="14"` und Innenabstand 20/24/20/24; einen Titel im Inhalt
  (`dialog-title`) nur bei Dialogen mit mehreren Bereichen (Neu, Einstellungen).

**Bausteine (CSS-Klassen):**
- Flächen: `.card` (+ `.card-title`, klein, fett, `muted`), `.hint-card` (+ `.hint-card-title`, `.hint-text`)
  für Hinweise; Radius 8, Innenabstand 14/16.
- Texte: `.page-title`, `.section-title`, `.key-figure` (+ `.key-figure-accent`, `.key-caption`), `.warn-text`.
- Buttons: `.btn-primary` (eine Hauptaktion pro Bereich, Petrol mit Akzentrand) und `.btn-secondary`
  (alles andere); Radius 6, Innenabstand 6/14; deaktiviert mit Deckkraft 0,45. Toggle-Buttons im selben Stil,
  gewählt = Akzent-Hintergrund. Icon-Buttons über `GridSupport.iconTextButton()` bzw. in Tabellenzeilen `useIcon()`, das Icon übernimmt die
  Textfarbe.
- Grids: `MigPane` mit `GridSupport` (`addRowCells`, `preventShrink`, `withRightFiller`), Spalten nach Inhalt.

**Rahmen (ADR-049):** gruppierte Seitenleiste, schmale Kopfzeile, Fußzeile `BP | Nuyen | Essenz` bzw.
`Karma | Nuyen | Essenz`, Status als Slide-Panel oder statisch; Listen mit Kategorien als Master-Detail
(Baum links, Details rechts, ADR-035).

**Dialoge:** `Alert`/`TextInputDialog` über `applyDialogStyle()` (Font-Awesome-Icon in Akzentfarbe statt
Java-Symbol), Hinweise als ControlsFX-Notification.

