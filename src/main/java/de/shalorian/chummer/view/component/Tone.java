package de.shalorian.chummer.view.component;

import javafx.scene.Node;
import org.jspecify.annotations.NonNull;

/** Bedeutung eines Textes, Etiketts oder Hinweises; die Farben dazu stehen in {@code style.css}. */
public enum Tone {

  /** Ohne besondere Bedeutung. */
  NEUTRAL("app-tone-neutral"),
  /** Hervorgehoben: verstärkter oder neuer Wert, allgemeiner Hinweis. */
  ACCENT("app-tone-accent"),
  /** Erlaubt, aber zu beachten. */
  WARNING("app-tone-warning"),
  /** Fehler, überzogenes Budget oder unwiderrufliche Aktion. */
  ERROR("app-tone-error");

  private final @NonNull String styleClass;

  Tone(@NonNull String styleClass) {
    this.styleClass = styleClass;
  }

  @NonNull String styleClass() {
    return styleClass;
  }

  /** Gibt {@code node} diesen Ton und nimmt einen früheren zurück. */
  void applyTo(@NonNull Node node) {
    clear(node);
    node.getStyleClass().add(styleClass);
  }

  /** Nimmt jeden Ton vom Knoten; danach gilt wieder die Farbe seiner Rolle. */
  static void clear(@NonNull Node node) {
    for (Tone tone : values()) {
      node.getStyleClass().remove(tone.styleClass);
    }
  }
}
