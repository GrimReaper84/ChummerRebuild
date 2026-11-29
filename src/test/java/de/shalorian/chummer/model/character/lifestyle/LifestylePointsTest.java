package de.shalorian.chummer.model.character.lifestyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Tabelle Lebensstilpunkte und Kosten (RK S. 160) und Stufen der Kategorien (S. 161–166). */
class LifestylePointsTest {

  @Test
  void tableOfPage160() {
    int[] expected = {0, 100, 200, 300, 400, 500, 800, 1_100, 1_400, 1_700, 2_000, 2_600, 3_200, 3_800, 4_400, 5_000,
        6_000, 7_000, 8_000, 9_000, 10_000, 15_000, 20_000, 30_000, 40_000, 50_000, 60_000, 70_000, 80_000, 90_000,
        100_000};
    for (int lp = 0; lp < expected.length; lp++) {
      assertEquals(expected[lp], LifestylePoints.costOf(lp), lp + " LP");
    }
    assertEquals(125_000, LifestylePoints.costOf(31));
    assertEquals(150_000, LifestylePoints.costOf(32));
  }

  /** Jede GRW-Stufe in allen fünf Kategorien kostet genau die GRW-Monatskosten (S. 160). */
  @Test
  void equalCategoriesMatchCoreBook() {
    for (LifestyleLevel level : LifestyleLevel.values()) {
      assertEquals(level.getMonthlyCost(), LifestylePoints.costOf(LifestyleGrade.of(level).getPoints() * 5),
          level.name());
    }
  }

  /** Beispiel Zach (S. 168): 2.200 ¥ reichen für 10 LP. */
  @Test
  void paidPoints() {
    assertEquals(10, LifestylePoints.paidPoints(2_200));
    assertEquals(0, LifestylePoints.paidPoints(99));
    assertEquals(12, LifestylePoints.paidPoints(3_200));
  }

  @Test
  void levelFor() {
    assertEquals(LifestyleLevel.STREET, LifestylePoints.levelFor(4));
    assertEquals(LifestyleLevel.SQUATTER, LifestylePoints.levelFor(5));
    assertEquals(LifestyleLevel.LOW, LifestylePoints.levelFor(12));
    assertEquals(LifestyleLevel.MIDDLE, LifestylePoints.levelFor(15));
    assertEquals(LifestyleLevel.HIGH, LifestylePoints.levelFor(29));
    assertEquals(LifestyleLevel.LUXURY, LifestylePoints.levelFor(30));
  }

  @Test
  void neighborhoodHasSpecialGrades() {
    assertTrue(LifestyleGrade.LUXURY_AAA.isAllowedFor(LifestyleCategory.NEIGHBORHOOD));
    assertFalse(LifestyleGrade.LUXURY_AAA.isAllowedFor(LifestyleCategory.COMFORT));
    assertEquals(8, LifestyleGrade.forCategory(LifestyleCategory.NEIGHBORHOOD).size());
    assertEquals(List.of(LifestyleGrade.STREET, LifestyleGrade.SQUATTER, LifestyleGrade.LOW, LifestyleGrade.MIDDLE,
        LifestyleGrade.HIGH, LifestyleGrade.LUXURY), LifestyleGrade.forCategory(LifestyleCategory.SECURITY));
    assertEquals(LifestyleGrade.HIGH, LifestyleGrade.LUXURY.lower(LifestyleCategory.COMFORT));
    assertNull(LifestyleGrade.STREET.lower(LifestyleCategory.COMFORT));
    assertNull(LifestyleGrade.STREET.lower(LifestyleCategory.NEIGHBORHOOD));
  }
}
