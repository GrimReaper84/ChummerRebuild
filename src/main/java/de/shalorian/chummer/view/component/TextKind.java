package de.shalorian.chummer.view.component;

import org.jspecify.annotations.NonNull;

/** Rolle eines {@link AppText}; Schrift und Größe dazu stehen in {@code style.css}. */
public enum TextKind {

  /** Titel einer Seite, einmal je Seite. */
  PAGE_TITLE("app-text-page-title"),
  /** Große Überschrift innerhalb einer Seite, z.B. der Name des gewählten Gegenstands. */
  HEADLINE("app-text-headline"),
  /** Überschrift eines Abschnitts oder Dialogs. */
  SECTION("app-text-section"),
  /** Titel einer Karte oder Zeile. */
  TITLE("app-text-title"),
  /** Normaler Text, bricht um. */
  BODY("app-text-body"),
  /** Nebensächliches: Untertitel, Hinweise unter Feldern; bricht um. */
  SMALL("app-text-small"),
  /** Kleine Beschriftung in Großbuchstaben über einem Feld, einer Karte oder Spalte. */
  OVERLINE("app-text-overline"),
  /** Zahl mit gleich breiten Ziffern; den Text liefert {@code utils.Numbers}. */
  NUMBER("app-text-number"),
  /** Wie {@link #NUMBER}, kleiner, z.B. für Kosten und Seitenangaben. */
  NUMBER_SMALL("app-text-number-small");

  private final @NonNull String styleClass;

  TextKind(@NonNull String styleClass) {
    this.styleClass = styleClass;
  }

  @NonNull String getStyleClass() {
    return styleClass;
  }

  boolean wraps() {
    return this == BODY || this == SMALL;
  }
}
