package de.shalorian.chummer.model.character.metatype;

import de.shalorian.chummer.model.character.attribute.AttributeRange;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.rulebook.Sourced;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NonNull;

/**
 * Metatyp oder Metavariante aus {@code metatypes.xml}.
 *
 * @param baseName  Grundmetatyp (bei Varianten der übergeordnete Metatyp, sonst der eigene Name)
 * @param qualities angeborene Qualities (Gaben und Handicaps), beim Charakter als Metatyp-Qualities
 * @param movement  Bewegungsweiten Gehen/Laufen (GRW S. 177)
 * @param source    Kürzel des Regelwerks aus {@code books.xml}: {@code SR4} für die Grundmetatypen, {@code RC} für die
 *                  Metavarianten des Runner-Kompendiums
 * @param page      gedruckte Seite im Regelwerk, {@code 0} ohne Angabe
 */
public record MetatypeData(
    @NonNull String name,
    int bpCost,
    boolean isVariant,
    @NonNull String baseName,
    @NonNull Map<AttributeType, AttributeRange> ranges,
    @NonNull AttributeRange edgeRange,
    @NonNull List<MetatypeQuality> qualities,
    @NonNull Movement movement,
    @NonNull String source,
    int page
) implements Sourced {

  public @NonNull AttributeRange getRangeFor(@NonNull AttributeType type) {
    AttributeRange range = ranges.get(type);
    if (range == null) {
      throw new IllegalStateException(
          "Kein Attributbereich für " + type + " in Metatyp \"" + name + "\"");
    }
    return range;
  }
}