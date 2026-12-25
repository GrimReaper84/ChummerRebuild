package de.shalorian.chummer.view.component;

import java.util.function.Function;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;

/**
 * Spalte eines {@link DataGrid}.
 *
 * @param header     Überschrift, leer für keine
 * @param cell       baut die Zelle zu einer Zeile
 * @param alignment  Ausrichtung von Überschrift und Zellen; Zahlen rechtsbündig
 * @param grow       nimmt den übrigen Platz der Tabelle, mehrere solche Spalten teilen ihn gleichmäßig
 * @param <T>        Typ der Zeilen
 */
public record GridColumn<T>(@NonNull String header, @NonNull Function<T, Node> cell, @NonNull HPos alignment,
    boolean grow) {

  /** Textspalte; die erste einer Tabelle ist meist der Name. */
  public static <T> @NonNull GridColumn<T> text(@NonNull String header, @NonNull Function<T, String> text) {
    return new GridColumn<>(header, row -> new AppText(TextKind.BODY, text.apply(row)), HPos.LEFT, false);
  }

  /** Zahlenspalte, rechtsbündig; {@code number} liefert den Text aus {@code utils.Numbers}. */
  public static <T> @NonNull GridColumn<T> number(@NonNull String header, @NonNull Function<T, String> number) {
    return new GridColumn<>(header, row -> AppText.number(number.apply(row)), HPos.RIGHT, false);
  }

  /** Spalte mit eigenem Inhalt, z.B. {@link Stepper} oder {@link AppButton}. */
  public static <T> @NonNull GridColumn<T> node(@NonNull String header, @NonNull Function<T, Node> cell) {
    return new GridColumn<>(header, cell, HPos.LEFT, false);
  }

  /**
   * Aktionsspalte ohne Überschrift am Zeilenende, z.B. ein {@link AppButton#icon}: rechtsbündig, und die Tabelle drückt
   * den Inhalt nie zusammen.
   */
  public static <T> @NonNull GridColumn<T> action(@NonNull Function<T, Node> action) {
    return new GridColumn<>("", row -> {
      HBox box = new HBox(action.apply(row));
      box.setAlignment(Pos.CENTER_RIGHT);
      box.setMinWidth(Region.USE_PREF_SIZE);
      return box;
    }, HPos.RIGHT, false);
  }

  /** Diese Spalte nimmt den übrigen Platz; mehrere solche Spalten teilen ihn gleichmäßig. */
  public @NonNull GridColumn<T> growing() {
    return new GridColumn<>(header, cell, alignment, true);
  }
}
