package de.shalorian.chummer.view.component;

import java.util.List;
import org.jspecify.annotations.NonNull;

/**
 * Abschnitt eines {@link DataGrid} mit Zwischenüberschrift.
 *
 * @param title Überschrift, leer für keine
 * @param rows  Zeilen des Abschnitts
 * @param <T>   Typ der Zeilen
 */
public record GridSection<T>(@NonNull String title, @NonNull List<T> rows) {

  public GridSection {
    rows = List.copyOf(rows);
  }
}
