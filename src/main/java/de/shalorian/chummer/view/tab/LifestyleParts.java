package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.FormField;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** Kleine Bausteine der Lebensstil-Karten: Felder, Knopfzeilen und Sperren. */
final class LifestyleParts {

  private static final double GAP = 8;

  private LifestyleParts() {
  }

  /** Sperrt {@code button} mit {@code problem}, wenn es einen gibt (ADR-069); gibt den Knopf zurück. */
  static @NonNull AppButton blocked(@NonNull AppButton button, @Nullable String problem) {
    if (problem != null) {
      button.block(problem);
    }
    return button;
  }

  /** Feld mit Beschriftung und, wenn nicht leer, einem Hinweis darunter. */
  static @NonNull FormField field(@NonNull String label, @NonNull Region control, @NonNull String hint) {
    FormField field = new FormField(label, control);
    if (!hint.isEmpty()) {
      field.setHint(hint);
    }
    return field;
  }

  /** Elemente nebeneinander; reicht der Platz nicht, brechen sie um, statt die Seite zu verbreitern. */
  static @NonNull FlowPane row(@NonNull Node... nodes) {
    FlowPane row = new FlowPane(GAP, GAP, nodes);
    row.setAlignment(Pos.CENTER_LEFT);
    return row;
  }
}
