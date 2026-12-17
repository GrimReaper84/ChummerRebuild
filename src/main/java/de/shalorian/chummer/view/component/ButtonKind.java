package de.shalorian.chummer.view.component;

import org.jspecify.annotations.NonNull;

/** Bedeutung eines {@link AppButton}; das Aussehen dazu steht in {@code style.css}. */
public enum ButtonKind {

  /** Die Hauptaktion, höchstens eine je Bereich oder Dialog (z.B. „Speichern“). */
  PRIMARY("app-button-primary"),
  /** Etwas auf einer Seite hinzufügen. */
  ADD("app-button-add"),
  /** Jede andere normale Aktion (z.B. „Abbrechen“, „Einbauen“). */
  SECONDARY("app-button-secondary"),
  /** Nebensächliche Aktion ohne Fläche, z.B. im Fließtext einer Zeile. */
  TERTIARY("app-button-tertiary"),
  /** Entfernt oder löscht etwas. */
  DANGER("app-button-danger"),
  /** Nur ein Icon, für enge Stellen; braucht immer einen Hinweistext. */
  ICON("app-button-icon");

  private final @NonNull String styleClass;

  ButtonKind(@NonNull String styleClass) {
    this.styleClass = styleClass;
  }

  public @NonNull String getStyleClass() {
    return styleClass;
  }
}
