package de.shalorian.chummer.view.component;

import org.jspecify.annotations.NonNull;

/** Form einer {@link Card}. */
public enum CardKind {

  /** Übersicht; kleiner Titel in Großbuchstaben. */
  FLAT("app-card-flat"),
  /** Abschnitt einer Seite; größerer Titel, z.B. über Eingabefeldern. */
  SECTION("app-card-section"),
  /** Einzelheiten eines Gegenstands; Titel mit Untertitel, abgesetzt durch Trennlinien. */
  DETAIL("app-card-detail");

  private final @NonNull String styleClass;

  CardKind(@NonNull String styleClass) {
    this.styleClass = styleClass;
  }

  @NonNull String getStyleClass() {
    return styleClass;
  }

  @NonNull AppText title(@NonNull String text) {
    return switch (this) {
      case FLAT -> AppText.overline(text);
      case SECTION -> AppText.section(text);
      case DETAIL -> AppText.title(text);
    };
  }
}
