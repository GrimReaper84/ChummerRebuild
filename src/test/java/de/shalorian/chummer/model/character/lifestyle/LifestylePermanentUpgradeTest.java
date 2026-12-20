package de.shalorian.chummer.model.character.lifestyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/**
 * Ausbau permanent gekaufter Lebensstile (Hausregel ADR-089): Ein Anstieg kostet 100 × die Differenz der Monatskosten
 * (Preise nach GRW S. 312 und RK S. 167), Senken erstattet nichts; Gratis-Anteil der Erschaffung.
 */
class LifestylePermanentUpgradeTest {

  private static Lifestyle permanent(LifestyleLevel level) {
    Lifestyle lifestyle = new Lifestyle(level, 1);
    lifestyle.buyPermanent();
    return lifestyle;
  }

  /** Unterschicht 200.000 ¥ → Mittelschicht: Aufpreis 100 × (5.000 − 2.000) = 300.000 ¥, keine Monate. */
  @Test
  void raisingCostsTheDifference() {
    Lifestyle lifestyle = permanent(LifestyleLevel.LOW);
    assertEquals(300_000, lifestyle.upgradeOfLevel(LifestyleLevel.MIDDLE).surcharge());
    lifestyle.changeLevel(LifestyleLevel.MIDDLE);
    assertEquals(500_000, lifestyle.getPurchasePrice());
    assertEquals(LifestyleLevel.MIDDLE, lifestyle.getLevel());
    assertEquals(0, lifestyle.getMonthlyCost());
    assertEquals(500_000, lifestyle.getNuyenCost());
  }

  /** Mittelschicht 500.000 ¥ → Unterschicht: kein Aufpreis, keine Erstattung, Kaufpreis 200.000 ¥. */
  @Test
  void loweringRefundsNothing() {
    Lifestyle lifestyle = permanent(LifestyleLevel.MIDDLE);
    LifestyleUpgrade upgrade = lifestyle.upgradeOfLevel(LifestyleLevel.LOW);
    assertEquals(0, upgrade.surcharge());
    assertEquals(200_000, upgrade.purchasePrice());
    lifestyle.changeLevel(LifestyleLevel.LOW);
    assertEquals(200_000, lifestyle.getPurchasePrice());
  }

  /** Ein Mitbewohner auf Unterschicht: +10 % von 2.000 ¥ = 200 ¥ im Monat → Aufpreis 20.000 ¥. */
  @Test
  void roommateCostsTenPercent() {
    Lifestyle lifestyle = permanent(LifestyleLevel.LOW);
    assertEquals(20_000, lifestyle.upgradeOfRoommates(1).surcharge());
    lifestyle.changeRoommates(1);
    assertEquals(1, lifestyle.getRoommates());
    assertEquals(220_000, lifestyle.getPurchasePrice());
  }

  /** Oberschicht erweitert (20 LP, 1.000.000 ¥) mit Feng Shui (+5 → 25 LP = 50.000 ¥): Aufpreis 4.000.000 ¥. */
  @Test
  void qualityRaisesTheValue() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.HIGH, 1);
    lifestyle.setAdvanced(true);
    lifestyle.buyPermanent();
    assertEquals(1_000_000, lifestyle.getPurchasePrice());
    LifestyleQualityData fengShui = Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Feng Shui"));
    LifestyleUpgrade upgrade = lifestyle.upgradeOfAdvanced(lifestyle.getGrades(), List.of(fengShui));
    assertEquals(4_000_000, upgrade.surcharge());
    lifestyle.changeAdvanced(lifestyle.getGrades(), List.of(fengShui));
    assertEquals(5_000_000, lifestyle.getPurchasePrice());
    assertEquals(1, lifestyle.getMonths());
  }

  /**
   * RK-Beispiel: Unterhaltung Oberschicht für 200.000 ¥ gekauft. Auf Luxus (6 LP, zusammen 22 LP = 20.000 ¥) kostet sie
   * 20.000 × 100 × 6 ÷ 22 = 545.454 ¥, also 345.454 ¥ Aufpreis; der laufende Teil bucht seinen ersten Monat.
   */
  @Test
  void boughtCategoryIsRepriced() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.HIGH, 3);
    lifestyle.setAdvanced(true);
    lifestyle.buyPermanentCategory(LifestyleCategory.ENTERTAINMENT);
    Map<LifestyleCategory, LifestyleGrade> grades = lifestyle.getGrades();
    grades.put(LifestyleCategory.ENTERTAINMENT, LifestyleGrade.LUXURY);
    LifestyleUpgrade upgrade = lifestyle.upgradeOfAdvanced(grades, List.of());
    assertEquals(345_454, upgrade.surcharge());
    lifestyle.changeAdvanced(grades, List.of());
    assertEquals(Map.of(LifestyleCategory.ENTERTAINMENT, 545_454), lifestyle.getPermanentCategories());
    assertEquals(1, lifestyle.getMonths());
    assertEquals(6_000, lifestyle.getMonthlyCost(), "die übrigen 16 LP laufen weiter");
  }

  /**
   * Zurück zum einfachen Lebensstil: Oberschicht mit Feng Shui (25 LP, 5.000.000 ¥) wird einfach Oberschicht
   * (10.000 ¥ im Monat), der Kaufpreis sinkt auf 1.000.000 ¥ ohne Erstattung.
   */
  @Test
  void backToSimpleFollowsTheValue() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.HIGH, 1);
    lifestyle.setAdvanced(true);
    lifestyle.addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Feng Shui")));
    lifestyle.buyPermanent();
    assertEquals(5_000_000, lifestyle.getPurchasePrice());
    LifestyleUpgrade upgrade = lifestyle.upgradeOfSimple();
    assertEquals(0, upgrade.surcharge());
    lifestyle.setAdvanced(false);
    lifestyle.applyUpgrade(upgrade);
    assertEquals(LifestyleLevel.HIGH, lifestyle.getLevel());
    assertEquals(1_000_000, lifestyle.getPurchasePrice());
  }

  /**
   * Unterschicht bezahlt (200.000 ¥), gratis auf Luxus ausgebaut (9.800.000 ¥ Aufpreis), wieder gesenkt: Der
   * Gratis-Anteil sinkt anteilig (9,8 von 10 Mio. → 196.000 von 200.000 ¥), der bezahlte Teil bleibt bezahlt.
   */
  @Test
  void loweringShrinksFreeShareProportionally() {
    Lifestyle lifestyle = permanent(LifestyleLevel.LOW);
    LifestyleUpgrade raise = lifestyle.upgradeOfLevel(LifestyleLevel.LUXURY);
    assertEquals(9_800_000, raise.surcharge());
    lifestyle.setLevel(LifestyleLevel.LUXURY);
    lifestyle.applyUpgrade(raise);
    lifestyle.addFreePurchase(raise.surcharge());
    LifestyleUpgrade lower = lifestyle.upgradeOfLevel(LifestyleLevel.LOW);
    lifestyle.setLevel(LifestyleLevel.LOW);
    lifestyle.applyUpgrade(lower);
    assertEquals(200_000, lifestyle.getPurchasePrice());
    assertEquals(196_000, lifestyle.getFreePurchaseNuyen());
  }

  /** Wie ein Kauf ist ein Aufpreis bei offenen Schulden gesperrt; Senken bleibt möglich. */
  @Test
  void debtBlocksRaisingOnly() {
    Lifestyle lifestyle = permanent(LifestyleLevel.MIDDLE);
    lifestyle.restoreArrears(0, 1_000);
    LifestyleUpgrade raise = lifestyle.upgradeOfLevel(LifestyleLevel.HIGH);
    assertEquals("Erst Schulden tilgen (GRW S. 312, RK S. 168)", lifestyle.getUpgradeProblem(raise));
    assertThrows(IllegalStateException.class, () -> lifestyle.changeLevel(LifestyleLevel.HIGH));
    assertNull(lifestyle.getUpgradeProblem(lifestyle.upgradeOfLevel(LifestyleLevel.LOW)));
  }

  /**
   * Erschaffung: gratis übernommen zählt der Kauf nicht, sein Wert bleibt voll (Verkauf); Zurücknehmen nimmt den
   * Gratis-Anteil mit, Senken begrenzt ihn auf die Kaufpreise.
   */
  @Test
  void freePurchaseFollowsThePrices() {
    Lifestyle lifestyle = permanent(LifestyleLevel.MIDDLE);
    lifestyle.addFreePurchase(lifestyle.getPurchasePrice());
    assertEquals(500_000, lifestyle.getFreePurchaseNuyen());
    assertEquals(500_000, lifestyle.getPurchasePrice());
    lifestyle.applyUpgrade(lifestyle.upgradeOfLevel(LifestyleLevel.LOW));
    assertEquals(200_000, lifestyle.getFreePurchaseNuyen());
    lifestyle.cancelPermanent();
    assertEquals(0, lifestyle.getFreePurchaseNuyen());
  }
}
