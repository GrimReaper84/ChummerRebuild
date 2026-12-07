package de.shalorian.chummer.model.character.lifestyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Permanenter Kauf ganz (GRW S. 312) und teilweise (RK S. 167), Verkauf mit Würfeln (Plan 5b). */
class PermanentLifestyleTest {

  /** GRW S. 312: Luxus für das Hundertfache der Monatskosten, also 10 Mio. ¥; danach keine Monatskosten. */
  @Test
  void luxuryCostsTenMillion() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.LUXURY, 3);
    assertEquals(10_000_000, lifestyle.getPermanentPrice());
    lifestyle.buyPermanent();
    assertTrue(lifestyle.isPermanent());
    assertEquals(10_000_000, lifestyle.getPurchasePrice());
    assertEquals(0, lifestyle.getMonthlyCost());
    assertEquals(10_000_000, lifestyle.getNuyenCost(), "nur der Kaufpreis, keine Monate mehr");
    assertThrows(IllegalStateException.class, lifestyle::payMonth);
    assertThrows(IllegalStateException.class, () -> lifestyle.skipOutcome(1));
    assertEquals("Bereits permanent gekauft", lifestyle.getPermanentProblem());
  }

  @Test
  void freeLifestyleCannotBeBought() {
    Lifestyle street = new Lifestyle();
    assertEquals("Kostet nichts im Monat", street.getPermanentProblem());
    assertThrows(IllegalStateException.class, street::buyPermanent);
  }

  @Test
  void trustFundBlocksPurchase() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.MIDDLE, 1);
    lifestyle.setFunded(true);
    assertEquals("Bezahlt der Treuhandfonds (RK S. 107)", lifestyle.getPermanentProblem());
  }

  /** RK S. 167: Ein permanenter Lebensstil lässt sich nicht steigern; nach dem Verkauf wieder frei. */
  @Test
  void permanentIsLockedUntilSold() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.MIDDLE, 1);
    assertNull(lifestyle.getChangeProblem());
    lifestyle.buyPermanent();
    assertEquals("Permanent gekauft, erst verkaufen (RK S. 167)", lifestyle.getChangeProblem());
    assertEquals("Permanent gekauft, erst verkaufen (RK S. 167)",
        lifestyle.getCategoryChangeProblem(LifestyleCategory.COMFORT));
    lifestyle.sell();
    assertNull(lifestyle.getChangeProblem());
    assertFalse(lifestyle.isPermanent());
    assertEquals(1, lifestyle.getMonths(), "Annahme Plan 5b: ein bezahlter Monat");
    assertEquals(5_000, lifestyle.getMonthlyCost());
  }

  /** GRW S. 312: Mittelschicht permanent (500.000 ¥), 2W6 mit Wurf 7 bringen 70 %. */
  @Test
  void saleProceedsAreRollTimesTenPercent() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.MIDDLE, 1);
    lifestyle.buyPermanent();
    assertEquals(500_000, lifestyle.getPurchasePrice());
    assertNull(lifestyle.getSaleProblem());
    LifestyleSale sale = Lifestyle.saleOutcome(lifestyle.getPurchasePrice(), 2, 7);
    assertEquals(new LifestyleSale(2, 7, 350_000), sale);
    assertEquals(60_000, Lifestyle.saleOutcome(100_000, 1, 6).proceeds());
    assertThrows(IllegalArgumentException.class, () -> Lifestyle.saleOutcome(100_000, 1, 7));
    assertThrows(IllegalArgumentException.class, () -> Lifestyle.saleOutcome(100_000, 2, 1));
  }

  /** GRW S. 312: Verkauf erst ab Mittelschicht. */
  @Test
  void squatterCannotBeSold() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.SQUATTER, 1);
    assertEquals("Nicht permanent gekauft", lifestyle.getSaleProblem());
    lifestyle.buyPermanent();
    assertEquals(50_000, lifestyle.getPurchasePrice());
    assertEquals("Erst ab Mittelschicht verkäuflich (GRW S. 312)", lifestyle.getSaleProblem());
    assertThrows(IllegalStateException.class, lifestyle::sell);
  }

  /** Annahme Plan 5b: Der Kaufpreis bleibt, auch wenn sich später die Prozente ändern (Ogermagen). */
  @Test
  void purchasePriceIsKept() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.LOW, 1);
    lifestyle.buyPermanent();
    lifestyle.setCostPercent(-20);
    assertEquals(200_000, lifestyle.getPurchasePrice());
  }

  @Test
  void cancelAtCreationRestoresMonthlyPayment() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.LOW, 4);
    lifestyle.buyPermanent();
    lifestyle.cancelPermanent();
    assertFalse(lifestyle.isPermanent());
    assertEquals(0, lifestyle.getPurchasePrice());
    assertEquals(2_000, lifestyle.getNuyenCost());
  }

  /** Oberschicht erweitert: alle Kategorien auf Oberschicht, 20 LP für 10.000 ¥. */
  private static Lifestyle highAdvanced() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.HIGH, 1);
    lifestyle.setAdvanced(true);
    return lifestyle;
  }

  /** RK S. 167, Beispiel: Unterhaltung Oberschicht (4 von 20 LP) kostet 200.000 ¥, danach 16 LP = 6.000 ¥ im Monat. */
  @Test
  void partialPurchaseExample() {
    Lifestyle lifestyle = highAdvanced();
    assertEquals(20, lifestyle.getPoints());
    assertEquals(200_000, lifestyle.getCategoryPrice(LifestyleCategory.ENTERTAINMENT));
    lifestyle.buyPermanentCategory(LifestyleCategory.ENTERTAINMENT);
    assertEquals(Map.of(LifestyleCategory.ENTERTAINMENT, 200_000), lifestyle.getPermanentCategories());
    assertEquals(16, lifestyle.getRunningPoints());
    assertEquals(6_000, lifestyle.getMonthlyCost());
    assertEquals(206_000, lifestyle.getNuyenCost());
    assertEquals(20, lifestyle.getPoints(), "die gekaufte Kategorie zählt weiter zur Stufe");
  }

  @Test
  void boughtCategoryIsLockedAndSellable() {
    Lifestyle lifestyle = highAdvanced();
    lifestyle.buyPermanentCategory(LifestyleCategory.ENTERTAINMENT);
    assertEquals("Permanent gekauft, erst verkaufen (RK S. 167)",
        lifestyle.getCategoryChangeProblem(LifestyleCategory.ENTERTAINMENT));
    assertNull(lifestyle.getCategoryChangeProblem(LifestyleCategory.COMFORT));
    assertNull(lifestyle.getChangeProblem(), "der Rest bleibt änderbar");
    assertEquals("Bereits permanent gekauft",
        lifestyle.getCategoryPermanentProblem(LifestyleCategory.ENTERTAINMENT));
    assertNull(lifestyle.getCategorySaleProblem(LifestyleCategory.ENTERTAINMENT));
    lifestyle.sellCategory(LifestyleCategory.ENTERTAINMENT);
    assertEquals(10_000, lifestyle.getMonthlyCost());
    assertTrue(lifestyle.getPermanentCategories().isEmpty());
  }

  @Test
  void lowCategoryCannotBeSold() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.LOW, 1);
    lifestyle.setAdvanced(true);
    lifestyle.buyPermanentCategory(LifestyleCategory.COMFORT);
    assertEquals("Erst ab Mittelschicht verkäuflich (GRW S. 312)",
        lifestyle.getCategorySaleProblem(LifestyleCategory.COMFORT));
  }

  @Test
  void partialPurchaseOnlyAdvanced() {
    Lifestyle simple = new Lifestyle(LifestyleLevel.HIGH, 1);
    assertEquals("Nur im erweiterten Lebensstil (RK S. 167)",
        simple.getCategoryPermanentProblem(LifestyleCategory.COMFORT));
    Lifestyle zone = highAdvanced();
    zone.setGrade(LifestyleCategory.NEIGHBORHOOD, LifestyleGrade.STREET_ZONE);
    assertEquals("Kostet nichts", zone.getCategoryPermanentProblem(LifestyleCategory.NEIGHBORHOOD));
  }

  /** Annahme Plan 5b: Lebensstilgaben bleiben bei den monatlich bezahlten LP. */
  @Test
  void qualitiesStayInRunningPoints() {
    Lifestyle lifestyle = highAdvanced();
    LifestyleQualityData tunnel = LifestyleQualityDataLoader.findByName("Fluchttunnel");
    assertNotNull(tunnel);
    lifestyle.addQuality(tunnel);
    lifestyle.buyPermanentCategory(LifestyleCategory.ENTERTAINMENT);
    assertEquals(16 + tunnel.points(), lifestyle.getRunningPoints());
  }

  /** Ganzer Kauf nach einem Teilkauf: nur der Rest kostet, der Kaufpreis umfasst danach alles. */
  @Test
  void wholePurchaseAfterPartialIncludesCategories() {
    Lifestyle lifestyle = highAdvanced();
    lifestyle.buyPermanentCategory(LifestyleCategory.ENTERTAINMENT);
    assertEquals(600_000, lifestyle.getPermanentPrice());
    lifestyle.buyPermanent();
    assertEquals(800_000, lifestyle.getPurchasePrice());
    assertTrue(lifestyle.getPermanentCategories().isEmpty());
    assertEquals(800_000, lifestyle.getNuyenCost());
  }

  /** Eine gekaufte Kategorie gehört dem Charakter und sinkt beim Zahlungsverzug nicht (RK S. 168). */
  @Test
  void arrearsIgnoreBoughtCategories() {
    Lifestyle lifestyle = highAdvanced();
    lifestyle.buyPermanentCategory(LifestyleCategory.ENTERTAINMENT);
    LifestyleArrears arrears = lifestyle.arrearsOutcome(0);
    assertEquals(16, arrears.unpaidPoints());
    assertEquals(6_000, arrears.debtAdded());
    assertThrows(IllegalArgumentException.class, () -> lifestyle.applyArrears(arrears,
        Map.of(LifestyleCategory.ENTERTAINMENT, LifestyleGrade.MIDDLE)));
  }

  /**
   * Während eines Verzugs (RK S. 168) ist kein Kauf möglich: Er würde die gesenkten Stufen bezahlen, und „Schulden
   * tilgen“ brächte die alten kostenlos zurück.
   */
  @Test
  void noPurchaseWhileInArrears() {
    Lifestyle lifestyle = highAdvanced();
    lifestyle.applyArrears(lifestyle.arrearsOutcome(0), Map.of(LifestyleCategory.COMFORT, LifestyleGrade.LOW));
    assertEquals("Erst Schulden tilgen (GRW S. 312, RK S. 168)", lifestyle.getPermanentProblem());
    assertEquals("Erst Schulden tilgen (GRW S. 312, RK S. 168)",
        lifestyle.getCategoryPermanentProblem(LifestyleCategory.ENTERTAINMENT));
    assertThrows(IllegalStateException.class, lifestyle::buyPermanent);
    lifestyle.payDebt();
    assertNull(lifestyle.getPermanentProblem());
  }

  @Test
  void simpleDebtAlsoBlocksPurchase() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.MIDDLE, 1);
    lifestyle.restoreArrears(0, 2_000);
    assertEquals("Erst Schulden tilgen (GRW S. 312, RK S. 168)", lifestyle.getPermanentProblem());
  }

  /** RK S. 167: Das Modell selbst verweigert Stufenwechsel und Änderungen gekaufter Kategorien. */
  @Test
  void modelRejectsChangesOfPermanentParts() {
    Lifestyle whole = new Lifestyle(LifestyleLevel.MIDDLE, 1);
    whole.buyPermanent();
    assertThrows(IllegalStateException.class, () -> whole.changeLevel(LifestyleLevel.HIGH));

    Lifestyle partial = highAdvanced();
    partial.buyPermanentCategory(LifestyleCategory.ENTERTAINMENT);
    Map<LifestyleCategory, LifestyleGrade> grades = partial.getGrades();
    grades.put(LifestyleCategory.ENTERTAINMENT, LifestyleGrade.LUXURY);
    assertThrows(IllegalStateException.class, () -> partial.changeAdvanced(grades, List.of()));
    grades.put(LifestyleCategory.ENTERTAINMENT, LifestyleGrade.HIGH);
    grades.put(LifestyleCategory.COMFORT, LifestyleGrade.LUXURY);
    partial.changeAdvanced(grades, List.of());
    assertEquals(LifestyleGrade.LUXURY, partial.getGrade(LifestyleCategory.COMFORT));
  }

  @Test
  void monthsProblemNamesReason() {
    Lifestyle lifestyle = new Lifestyle(LifestyleLevel.LOW, 1);
    assertNull(lifestyle.getMonthsProblem());
    lifestyle.buyPermanent();
    assertEquals("Permanent gekauft, keine Monatskosten (GRW S. 312)", lifestyle.getMonthsProblem());
    lifestyle.setFunded(true);
    assertEquals("Bezahlt der Treuhandfonds (RK S. 107)", lifestyle.getMonthsProblem());
  }

  @Test
  void backToSimpleDropsPartialPurchases() {
    Lifestyle lifestyle = highAdvanced();
    lifestyle.buyPermanentCategory(LifestyleCategory.ENTERTAINMENT);
    lifestyle.setAdvanced(false);
    assertTrue(lifestyle.getPermanentCategories().isEmpty());
    assertEquals(10_000, lifestyle.getNuyenCost());
  }
}
