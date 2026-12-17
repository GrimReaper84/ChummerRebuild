package de.shalorian.chummer.view.component.dialog;

import java.util.List;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Ergebnis eines {@link SelectionDialog}, nie leer.
 *
 * @param options gewählte Einträge in der Reihenfolge der Auswahl
 * @param custom  selbst eingegebener Text oder {@code null}
 * @param <T>     Typ der Einträge
 */
public record Selection<T>(@NonNull List<T> options, @Nullable String custom) {

  public Selection {
    options = List.copyOf(options);
  }
}
