package de.shalorian.chummer.view.converter;

import de.shalorian.chummer.model.character.metatype.MetatypeData;
import javafx.util.StringConverter;
import org.jspecify.annotations.Nullable;

/** Anzeigetext eines Metatyps bzw. einer Metavariante mit GP, ohne Einrückung. */
public class MetatypeStringConverter extends StringConverter<MetatypeData> {

  @Override
  public String toString(@Nullable MetatypeData m) {
    if (m == null) {
      return "";
    }
    // Metavarianten mit ihrem Grundmetatyp im Namen, z.B. „Gnom (Zwerg)  (25 BP)“; die Einrückung in der Liste setzt
    // MetatypeListCell, damit das Anzeigefeld der Auswahl ohne Leerzeichen bleibt
    String name = m.isVariant() ? "%s (%s)".formatted(m.name(), m.baseName()) : m.name();
    String bp = m.bpCost() > 0 ? "  (" + m.bpCost() + " BP)" : "";
    return name + bp;
  }

  @Override
  public @Nullable MetatypeData fromString(String s) {
    return null;
  }
}