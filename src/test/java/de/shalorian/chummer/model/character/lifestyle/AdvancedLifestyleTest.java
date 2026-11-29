package de.shalorian.chummer.model.character.lifestyle;

import static de.shalorian.chummer.model.character.lifestyle.LifestyleCategory.COMFORT;
import static de.shalorian.chummer.model.character.lifestyle.LifestyleCategory.ENTERTAINMENT;
import static de.shalorian.chummer.model.character.lifestyle.LifestyleCategory.NECESSITIES;
import static de.shalorian.chummer.model.character.lifestyle.LifestyleCategory.NEIGHBORHOOD;
import static de.shalorian.chummer.model.character.lifestyle.LifestyleCategory.SECURITY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Erweiterter Lebensstil mit den Beispielen des Runner-Kompendiums (S. 160, 168, 169, 173). */
class AdvancedLifestyleTest {

  private Lifestyle lifestyle;

  @BeforeEach
  void setUp() {
    lifestyle = new Lifestyle();
    lifestyle.setAdvanced(true);
  }

  private void grades(LifestyleGrade comfort, LifestyleGrade entertainment, LifestyleGrade necessities,
      LifestyleGrade neighborhood, LifestyleGrade security) {
    lifestyle.setGrade(COMFORT, comfort);
    lifestyle.setGrade(ENTERTAINMENT, entertainment);
    lifestyle.setGrade(NECESSITIES, necessities);
    lifestyle.setGrade(NEIGHBORHOOD, neighborhood);
    lifestyle.setGrade(SECURITY, security);
  }

  private void add(String name) {
    lifestyle.addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName(name), name));
  }

  /** S. 160, Mitzy: 1 + 3 + 3 + 2 + 3 = 12 LP = 3.200 ¥; entspricht Unterschicht. */
  @Test
  void mitzy() {
    grades(LifestyleGrade.SQUATTER, LifestyleGrade.MIDDLE, LifestyleGrade.MIDDLE, LifestyleGrade.LOW,
        LifestyleGrade.MIDDLE);
    assertEquals(12, lifestyle.getPoints());
    assertEquals(3_200, lifestyle.getMonthlyCost());
    assertEquals(LifestyleLevel.LOW, lifestyle.getLevel());
  }

  /** S. 169, Turbo Bunny: 11 LP, Feng Shui +5, Ungeziefer −1 → 15 LP = 5.000 ¥. */
  @Test
  void turboBunny() {
    grades(LifestyleGrade.SQUATTER, LifestyleGrade.LOW, LifestyleGrade.MIDDLE, LifestyleGrade.LOW,
        LifestyleGrade.MIDDLE);
    add("Feng Shui");
    add("Ungeziefer 1");
    assertEquals(15, lifestyle.getPoints());
    assertEquals(5_000, lifestyle.getMonthlyCost());
  }

  /** S. 173, Ökokommune: 13 LP, Gaben/Handicaps −2 → 2.600 ¥; mit 9 Mitbewohnern 4.940 ¥. */
  @Test
  void ecoCommuneWithNineRoommates() {
    grades(LifestyleGrade.MIDDLE, LifestyleGrade.LOW, LifestyleGrade.MIDDLE, LifestyleGrade.MIDDLE,
        LifestyleGrade.LOW);
    for (String name : List.of("Perfekter Mitbewohner", "Selbstversorger", "Arbeitsraum", "Reglementierung",
        "Keine Nachsendeadresse", "Schwarzes Loch 1", "Offene Tür")) {
      add(name);
    }
    assertEquals(11, lifestyle.getPoints());
    assertEquals(2_600, lifestyle.getMonthlyCost());
    lifestyle.setRoommates(9);
    assertEquals(4_940, lifestyle.getMonthlyCost());
  }

  /** S. 173, Simstar-Ranch 26 + 4 = 30 LP = 100.000 ¥; Unterschlupf 10 + 6 = 16 LP = 6.000 ¥. */
  @Test
  void ranchAndSafehouse() {
    grades(LifestyleGrade.LUXURY, LifestyleGrade.LUXURY, LifestyleGrade.LUXURY, LifestyleGrade.HIGH,
        LifestyleGrade.HIGH);
    for (String name : List.of("Feng Shui", "Sonderausstattung", "Keine Nachbarn", "Keine Privatsphäre (Astral) 1",
        "Lasche Sicherheit")) {
      add(name);
    }
    assertEquals(100_000, lifestyle.getMonthlyCost());

    Lifestyle safehouse = new Lifestyle();
    safehouse.setAdvanced(true);
    safehouse.setGrade(COMFORT, LifestyleGrade.SQUATTER);
    safehouse.setGrade(ENTERTAINMENT, LifestyleGrade.STREET);
    safehouse.setGrade(NECESSITIES, LifestyleGrade.MIDDLE);
    safehouse.setGrade(NEIGHBORHOOD, LifestyleGrade.LOW);
    safehouse.setGrade(SECURITY, LifestyleGrade.HIGH);
    for (String name : List.of("Fluchttunnel", "Unauffällig (Physisch)", "Gut zu verteidigen",
        "Privatsphäre (Physisch) 3", "Haushaltsgremlins 2", "Schlechter Zustand")) {
      safehouse.addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName(name), name));
    }
    assertEquals(16, safehouse.getPoints());
    assertEquals(6_000, safehouse.getMonthlyCost());
  }

  /** S. 168, Clockwork: 0 + 0 + 4 + 2 + 3 = 9 LP = 1.700 ¥. */
  @Test
  void clockworkWorkshop() {
    grades(LifestyleGrade.STREET, LifestyleGrade.STREET, LifestyleGrade.HIGH, LifestyleGrade.LOW,
        LifestyleGrade.MIDDLE);
    assertEquals(1_700, lifestyle.getMonthlyCost());
  }

  @Test
  void switchingModesKeepsCost() {
    Lifestyle simple = new Lifestyle(LifestyleLevel.MIDDLE, 1);
    simple.setAdvanced(true);
    assertEquals(15, simple.getPoints());
    assertEquals(5_000, simple.getMonthlyCost());
    simple.setGrade(COMFORT, LifestyleGrade.STREET);
    simple.addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Arbeitsraum")));
    simple.setAdvanced(false);
    assertEquals(LifestyleLevel.LOW, simple.getLevel());
    assertTrue(simple.getQualities().isEmpty());
  }

  @Test
  void qualityRules() {
    add("Privatsphäre (Matrix) 1");
    assertEquals("Nur eine Stufe bzw. Variante von „Privatsphäre (Matrix)“",
        lifestyle.getQualityProblem(Objects.requireNonNull(LifestyleQualityDataLoader.findByName(
            "Privatsphäre (Matrix) 2"))));
    add("Neugierige Nachbarn");
    assertEquals("Nicht zusammen mit Neugierige Nachbarn",
        lifestyle.getQualityProblem(Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Keine Nachbarn"))));
    assertThrows(IllegalArgumentException.class, () -> lifestyle.setGrade(COMFORT, LifestyleGrade.LUXURY_AAA));
    assertEquals(0, new Lifestyle().getPoints());
  }

  /** Handicaps drücken die Summe nie unter 0 (RK S. 169). */
  @Test
  void pointsNeverBelowZero() {
    grades(LifestyleGrade.STREET, LifestyleGrade.STREET, LifestyleGrade.STREET, LifestyleGrade.SQUATTER,
        LifestyleGrade.STREET);
    add("Spukhaus");
    assertEquals(0, lifestyle.getPoints());
    assertEquals(0, lifestyle.getMonthlyCost());
  }

  /** RK S. 168: jeder Erfolg kostet 1 LP, auch über mehrere Stufen einer Kategorie. */
  @Test
  void arrearsCanDropSeveralGrades() {
    lifestyle.setLevel(LifestyleLevel.LUXURY);
    assertEquals(6, lifestyle.pointsLostBy(Map.of(COMFORT, LifestyleGrade.STREET)));
    lifestyle.applyArrears(lifestyle.arrearsOutcome(0), Map.of(COMFORT, LifestyleGrade.STREET));
    assertEquals(24, lifestyle.getPoints());
    assertThrows(IllegalArgumentException.class,
        () -> lifestyle.applyArrears(lifestyle.arrearsOutcome(0), Map.of(COMFORT, LifestyleGrade.LOW)));
  }

  /** GRW S. 312 / RK S. 167: +10 % je Person, addiert mit Gabenprozenten; auch im einfachen Modus. */
  @Test
  void roommatesInSimpleMode() {
    Lifestyle simple = new Lifestyle(LifestyleLevel.MIDDLE, 1);
    simple.setRoommates(2);
    assertEquals(6_000, simple.getMonthlyCost());
    simple.setCostPercent(-20);
    assertEquals(5_000, simple.getMonthlyCost());
  }

  /** S. 168, Zach: 12 LP, gezahlt 2.200 ¥ → 10 LP bezahlt, 4 Würfel, Schuld 1.000; Tilgen stellt 12 LP wieder her. */
  @Test
  void arrearsExampleZach() {
    grades(LifestyleGrade.LOW, LifestyleGrade.MIDDLE, LifestyleGrade.LOW, LifestyleGrade.MIDDLE,
        LifestyleGrade.LOW);
    assertEquals(12, lifestyle.getPoints());
    LifestyleArrears arrears = lifestyle.arrearsOutcome(2_200);
    assertEquals(new LifestyleArrears(2_200, 10, 2, 4, 1_000), arrears);
    assertEquals(1, lifestyle.pointsLostBy(Map.of(NECESSITIES, LifestyleGrade.SQUATTER)));
    int months = lifestyle.getMonths();
    lifestyle.applyArrears(arrears, Map.of(NECESSITIES, LifestyleGrade.SQUATTER));
    assertEquals(months, lifestyle.getMonths(), "ein nicht voll bezahlter Monat zählt nicht als bezahlt");
    assertEquals(LifestyleGrade.SQUATTER, lifestyle.getGrade(NECESSITIES));
    assertEquals(11, lifestyle.getPoints());
    assertEquals(1_000, lifestyle.getDebt());
    lifestyle.payDebt();
    assertEquals(12, lifestyle.getPoints());
    assertNull(lifestyle.getGradesBeforeArrears());
  }

  /** S. 168: Kulanter Vermieter −2, Schießwütiger +2 Würfel; voll bezahlt keine Würfel. */
  @Test
  void landlordDice() {
    grades(LifestyleGrade.LOW, LifestyleGrade.MIDDLE, LifestyleGrade.LOW, LifestyleGrade.MIDDLE,
        LifestyleGrade.LOW);
    add("Kulanter Vermieter");
    // 13 LP = 3.800 ¥; 2.800 ¥ decken 11 LP, also 2 unbezahlte LP = 4 Würfel, −2
    assertEquals(2, lifestyle.arrearsOutcome(2_800).dice());
    assertEquals(0, lifestyle.arrearsOutcome(lifestyle.getMonthlyCost()).dice());
    lifestyle.removeQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Kulanter Vermieter")));
    add("Schießwütiger Vermieter");
    // 11 LP = 2.600 ¥; 1.800 ¥ decken 9 LP, also 2 unbezahlte LP = 4 Würfel, +2
    assertEquals(6, lifestyle.arrearsOutcome(1_800).dice());
  }
}
