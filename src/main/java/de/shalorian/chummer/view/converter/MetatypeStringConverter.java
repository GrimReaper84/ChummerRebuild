package de.shalorian.chummer.view.converter;

import de.shalorian.chummer.model.character.metatype.MetatypeData;
import java.util.function.Supplier;
import javafx.util.StringConverter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Anzeigetext eines Metatyps bzw. einer Metavariante mit seinen Kosten, ohne Einrückung. Die Kosten sind bei BP und
 * Karma dieselbe Zahl (RK S. 45: Karma = GP), nur die Einheit folgt der Erschaffungsart (ADR-079).
 */
public class MetatypeStringConverter extends StringConverter<MetatypeData> {

  private final @NonNull Supplier<@NonNull String> unit;

  /** @param unit Einheit der Erschaffungsart, z.B. „BP“ oder „Karma“; wird bei jeder Anzeige gelesen */
  public MetatypeStringConverter(@NonNull Supplier<@NonNull String> unit) {
    this.unit = unit;
  }

  @Override
  public String toString(@Nullable MetatypeData m) {
    if (m == null) {
      return "";
    }
    // Metavarianten mit ihrem Grundmetatyp im Namen, z.B. „Gnom (Zwerg)  (25 BP)“; die Einrückung in der Liste setzt
    // MetatypeListCell, damit das Anzeigefeld der Auswahl ohne Leerzeichen bleibt
    String name = m.isVariant() ? "%s (%s)".formatted(m.name(), m.baseName()) : m.name();
    String bp = m.bpCost() > 0 ? "  (" + m.bpCost() + " " + unit.get() + ")" : "";
    return name + bp;
  }

  @Override
  public @Nullable MetatypeData fromString(String s) {
    return null;
  }
}