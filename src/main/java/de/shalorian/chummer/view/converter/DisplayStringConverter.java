package de.shalorian.chummer.view.converter;

import java.util.function.Function;
import javafx.util.StringConverter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Zeigt einen Wert in einer Auswahlliste über eine Textfunktion, z.B. nur den Namen einer Lebensstilstufe. Nur zur
 * Anzeige: Rückwärts gibt es nichts, weil die Listen nicht editierbar sind.
 *
 * @param <T> Typ der Einträge
 */
public final class DisplayStringConverter<T> extends StringConverter<T> {

  private final @NonNull Function<T, String> text;

  public DisplayStringConverter(@NonNull Function<T, String> text) {
    this.text = text;
  }

  @Override
  public String toString(@Nullable T value) {
    return value == null ? "" : text.apply(value);
  }

  @Override
  public @Nullable T fromString(String string) {
    return null;
  }
}
