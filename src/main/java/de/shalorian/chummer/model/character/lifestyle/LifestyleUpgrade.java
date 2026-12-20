package de.shalorian.chummer.model.character.lifestyle;

import java.util.Map;
import org.jspecify.annotations.NonNull;

/**
 * Was eine Änderung an einem ganz oder teilweise permanent gekauften Lebensstil kostet (Hausregel, ADR-089): der zu
 * zahlende Aufpreis und die danach gemerkten Kaufpreise. Ohne Kauf ist beides leer bzw. 0.
 *
 * @param surcharge          Aufpreis in ¥ (nie negativ; Senken erstattet nichts)
 * @param purchasePrice      Kaufpreis des ganzen Lebensstils danach, 0 wenn er nicht ganz gekauft ist
 * @param categoryPrices     Kaufpreise der einzeln gekauften Kategorien danach (RK S. 167)
 */
public record LifestyleUpgrade(int surcharge, int purchasePrice,
                               @NonNull Map<LifestyleCategory, Integer> categoryPrices) {

  public LifestyleUpgrade {
    categoryPrices = Map.copyOf(categoryPrices);
  }

  /** Summe aller Kaufpreise danach, wie {@link Lifestyle#getPurchasedTotal()}. */
  public int purchasedTotal() {
    return purchasePrice + categoryPrices.values().stream().mapToInt(Integer::intValue).sum();
  }
}
