package de.shalorian.chummer.view.component;

import java.util.function.Function;
import javafx.scene.Node;
import org.jspecify.annotations.NonNull;

/**
 * Spalte eines {@link DataGrid}.
 *
 * @param header     Überschrift, leer für keine
 * @param cell       baut die Zelle zu einer Zeile
 * @param alignRight rechtsbündig, für Zahlen
 * @param grow       nimmt den übrigen Platz der Tabelle
 * @param <T>        Typ der Zeilen
 */
public record GridColumn<T>(@NonNull String header, @NonNull Function<T, Node> cell, boolean alignRight,
    boolean grow) {

  /** Textspalte; die erste einer Tabelle ist meist der Name. */
  public static <T> @NonNull GridColumn<T> text(@NonNull String header, @NonNull Function<T, String> text) {
    return new GridColumn<>(header, row -> new AppText(TextKind.BODY, text.apply(row)), false, false);
  }

  /** Zahlenspalte, rechtsbündig; {@code number} liefert den Text aus {@code utils.Numbers}. */
  public static <T> @NonNull GridColumn<T> number(@NonNull String header, @NonNull Function<T, String> number) {
    return new GridColumn<>(header, row -> AppText.number(number.apply(row)), true, false);
  }

  /** Spalte mit eigenem Inhalt, z.B. {@link Stepper} oder {@link AppButton}. */
  public static <T> @NonNull GridColumn<T> node(@NonNull String header, @NonNull Function<T, Node> cell) {
    return new GridColumn<>(header, cell, false, false);
  }

  /** Diese Spalte nimmt den übrigen Platz. */
  public @NonNull GridColumn<T> growing() {
    return new GridColumn<>(header, cell, alignRight, true);
  }
}
