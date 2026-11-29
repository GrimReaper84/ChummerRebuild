package de.shalorian.chummer.model.character.lifestyle;

import org.jspecify.annotations.NonNull;

/**
 * Tabelle Lebensstilpunkte und Kosten des erweiterten Lebensstils (RK S. 160, am Seitenbild geprüft): Monatskosten je
 * LP-Summe 0–30, darüber 25.000 ¥ je weiterem Punkt. Alle Kategorien auf derselben Stufe ergeben die GRW-Kosten
 * (5/10/15/20/30 LP für Squatter bis Luxus).
 */
public final class LifestylePoints {

  private static final int[] COSTS = {0, 100, 200, 300, 400, 500, 800, 1_100, 1_400, 1_700, 2_000, 2_600, 3_200,
      3_800, 4_400, 5_000, 6_000, 7_000, 8_000, 9_000, 10_000, 15_000, 20_000, 30_000, 40_000, 50_000, 60_000, 70_000,
      80_000, 90_000, 100_000};
  private static final int COST_PER_POINT_ABOVE_TABLE = 25_000;
  private static final int CATEGORY_COUNT = LifestyleCategory.values().length;

  private LifestylePoints() {
  }

  /** Monatskosten einer LP-Summe (negativ zählt wie 0). */
  public static int costOf(int points) {
    int top = COSTS.length - 1;
    if (points <= top) {
      return COSTS[Math.max(0, points)];
    }
    return COSTS[top] + (points - top) * COST_PER_POINT_ABOVE_TABLE;
  }

  /** Höchste LP-Summe, deren Kosten {@code nuyen} deckt (bezahlte LP beim Zahlungsverzug, RK S. 168). */
  public static int paidPoints(int nuyen) {
    int points = 0;
    while (costOf(points + 1) <= nuyen) {
      points++;
    }
    return points;
  }

  /**
   * Höchste GRW-Stufe, deren LP-Summe (fünf gleiche Kategorien) {@code points} nicht übersteigt, z.B. 12 LP →
   * Unterschicht; für Startkapital und den Wechsel zurück zum einfachen Lebensstil.
   */
  public static @NonNull LifestyleLevel levelFor(int points) {
    LifestyleLevel result = LifestyleLevel.STREET;
    for (LifestyleLevel level : LifestyleLevel.values()) {
      if (LifestyleGrade.of(level).getPoints() * CATEGORY_COUNT <= points) {
        result = level;
      }
    }
    return result;
  }
}
