package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestylePoints;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.StatTile;
import java.util.List;
import org.jspecify.annotations.NonNull;

/**
 * Drei Kennzahlen des gewählten Lebensstils: Stufe mit Monatskosten (GRW S. 111; erweitert LP und Tageskosten, RK
 * S. 160), bezahlte Monate und Gesamtkosten mit Rechenweg. Die Karten darunter zeigen diese Werte nicht noch einmal.
 */
final class LifestyleSummary extends Card {

  private static final double TILE_WIDTH = 190;
  private static final int COLUMNS = 3;

  LifestyleSummary(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    setKind(CardKind.SECTION);
    getContent().add(new AdaptiveGrid(TILE_WIDTH, COLUMNS, level(character, lifestyle), months(character, lifestyle),
        total(character, lifestyle)));
  }

  private static @NonNull StatTile level(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    int monthly = lifestyle.getMonthlyCost();
    String perMonth = Numbers.nuyen(monthly) + " im Monat";
    String note = character.getLifestyleCostNote();
    String details = note.isEmpty() ? perMonth : perMonth + "; Gaben: " + note;
    if (lifestyle.isAdvanced()) {
      StatTile tile = new StatTile("Stufe", LifestylePoints.levelFor(lifestyle.getPoints()).getDisplayName() + " · "
          + perMonth);
      tile.show(Numbers.integer(lifestyle.getPoints()) + " LP",
          details + ", " + Numbers.nuyen(Lifestyle.dailyCostOf(monthly)) + " am Tag (RK S. 160)");
      return tile;
    }
    StatTile tile = new StatTile("Stufe", perMonth);
    tile.show(lifestyle.getLevel().getDisplayName(), details + " (GRW S. 111)");
    return tile;
  }

  private static @NonNull StatTile months(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    if (lifestyle.isPermanent()) {
      StatTile tile = new StatTile("Bezahlte Monate", "permanent gekauft");
      tile.show(Numbers.NO_VALUE, "Keine Monatskosten mehr (GRW S. 312)");
      return tile;
    }
    StatTile tile = new StatTile("Bezahlte Monate", character.isCreated() ? "bezahlt" : "im Voraus");
    tile.show(Numbers.integer(lifestyle.getMonths()), character.isCreated()
        ? "Monat bezahlen zählt einen dazu (GRW S. 310)" : "Mindestens ein Monat bei der Erschaffung (GRW S. 111)");
    return tile;
  }

  private static @NonNull StatTile total(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    StatTile tile = new StatTile("Gesamtkosten", formula(lifestyle));
    List<Lifestyle> all = character.getEquipment().getLifestyles();
    // mehrere Lebensstile: Kosten je Lebensstil, Summe in ¥ (RK S. 167)
    tile.show(Numbers.nuyen(lifestyle.getNuyenCost()), all.size() > 1
        ? "Alle Lebensstile zusammen: " + Numbers.nuyen(all.stream().mapToInt(Lifestyle::getNuyenCost).sum())
        : "Permanente Käufe plus Monatskosten × Monate");
    return tile;
  }

  /** „2.000 ¥ × 2 Monate“, mit permanenten Käufen „+ 5.000 ¥ permanent“; mit Treuhandfonds dessen Hinweis. */
  private static @NonNull String formula(@NonNull Lifestyle lifestyle) {
    if (lifestyle.isFunded()) {
      return "bezahlt der Treuhandfonds";
    }
    int purchased = lifestyle.getPurchasePrice() + lifestyle.getPermanentCategories().values().stream()
        .mapToInt(Integer::intValue).sum();
    if (lifestyle.isPermanent()) {
      return "gekauft für " + Numbers.nuyen(purchased);
    }
    String running = "%s × %s %s".formatted(Numbers.nuyen(lifestyle.getMonthlyCost()),
        Numbers.integer(lifestyle.getMonths()), lifestyle.getMonths() == 1 ? "Monat" : "Monate");
    return purchased == 0 ? running : running + " + " + Numbers.nuyen(purchased) + " permanent";
  }
}
