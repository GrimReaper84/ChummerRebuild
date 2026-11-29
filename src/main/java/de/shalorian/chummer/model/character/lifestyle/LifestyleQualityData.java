package de.shalorian.chummer.model.character.lifestyle;

import de.shalorian.chummer.model.character.rulebook.Sourced;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Lebensstilgabe bzw. -handicap des erweiterten Lebensstils (RK S. 169–173): ändert die Lebensstilpunkte und damit die
 * Kosten, nicht die Stufen der Kategorien.
 *
 * @param name        Name wie im RK, Stufen und Varianten als eigene Einträge
 * @param points      LP, Handicaps negativ
 * @param source      Buchkürzel ({@code RC})
 * @param page        Seite im RK
 * @param note        Kurzwirkung in eigenen Worten
 * @param group       nur ein Eintrag je Gruppe (Stufen, Varianten), sonst {@code null}
 * @param excludes    Einträge, mit denen er nicht zusammen geht
 * @param arrearsDice Würfel mehr (positiv) oder weniger beim Zahlungsverzug (Vermieter, S. 168)
 */
public record LifestyleQualityData(
    @NonNull String name,
    int points,
    @NonNull String source,
    int page,
    @NonNull String note,
    @Nullable String group,
    @NonNull List<String> excludes,
    int arrearsDice
) implements Sourced {

  public LifestyleQualityData {
    excludes = List.copyOf(excludes);
  }
}
