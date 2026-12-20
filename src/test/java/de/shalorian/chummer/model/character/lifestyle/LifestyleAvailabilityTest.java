package de.shalorian.chummer.model.character.lifestyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.equipment.AvailabilityInterval;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Verfügbarkeit, Hotels und Fahrzeuge des Lebensstils (RK S. 166–168, GRW S. 358, ADR-081). */
class LifestyleAvailabilityTest {

  private static Lifestyle advanced(LifestyleGrade grade) {
    Lifestyle lifestyle = new Lifestyle();
    lifestyle.setAdvanced(true);
    for (LifestyleCategory category : LifestyleCategory.values()) {
      lifestyle.setGrade(category, grade);
    }
    return lifestyle;
  }

  private static void add(Lifestyle lifestyle, String name) {
    lifestyle.addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName(name), name));
  }

  /**
   * Pistons (RK S. 167): Unterschicht 10 LP ohne SIN, Fluchttunnel +3, Unauffällig +2, Gut zu verteidigen +2 →
   * Verfügbarkeit 5 + 7 = 12; 17 LP = 7.000 ¥ → 2 Tage, 233 ¥ am Tag.
   */
  @Test
  void pistonsHideout() {
    Lifestyle hideout = advanced(LifestyleGrade.LOW);
    hideout.setIllegal(true);
    for (String name : List.of("Fluchttunnel", "Unauffällig (Physisch)", "Gut zu verteidigen")) {
      add(hideout, name);
    }
    assertEquals(10, hideout.getCategoryPoints());
    assertEquals(17, hideout.getPoints());
    assertEquals(7_000, hideout.getMonthlyCost());
    assertEquals(12, hideout.getAvailability());
    assertEquals(AvailabilityInterval.TWO_DAYS, hideout.getAvailabilityInterval());
    assertEquals(233, Lifestyle.dailyCostOf(hideout.getMonthlyCost()));
  }

  /** Legal: ohne Gaben jederzeit, mit Fluchtweg (+2) Verfügbarkeit 2; Handicaps senken nicht unter 0. */
  @Test
  void legalLifestyleCountsOnlyQualities() {
    Lifestyle flat = advanced(LifestyleGrade.MIDDLE);
    assertEquals(0, flat.getAvailability());
    add(flat, "Fluchtweg");
    assertEquals(2, flat.getAvailability());
    flat.setIllegal(true);
    assertEquals(8 + 2, flat.getAvailability()); // 15 LP ÷ 2 aufgerundet = 8
  }

  /**
   * Handicaps senken die Verfügbarkeit (RK S. 167): ohne SIN 10 LP ÷ 2 = 5, Lasche Sicherheit −2 → 3; legal mit nur
   * einem Handicap bleibt es bei 0 (jederzeit).
   */
  @Test
  void handicapsLowerAvailability() {
    Lifestyle hideout = advanced(LifestyleGrade.LOW);
    hideout.setIllegal(true);
    add(hideout, "Lasche Sicherheit");
    assertEquals(5, hideout.getAvailabilityBase());
    assertEquals(-2, hideout.getQualityPoints());
    assertEquals(3, hideout.getAvailability());
    hideout.setIllegal(false);
    assertEquals(0, hideout.getAvailability());
  }

  /** Einfacher Lebensstil ohne SIN: Stufen-LP × 5 (Mittelschicht 15) ÷ 2 aufgerundet = 8. */
  @Test
  void simpleIllegalLifestyle() {
    Lifestyle simple = new Lifestyle(LifestyleLevel.MIDDLE, 1);
    simple.setIllegal(true);
    assertEquals(15, simple.getCategoryPoints());
    assertEquals(8, simple.getAvailability());
  }

  /** Tabelle Verfügbarkeitsintervalle (GRW S. 358). */
  @Test
  void intervalBoundaries() {
    assertEquals(AvailabilityInterval.HALF_DAY, AvailabilityInterval.of(100));
    assertEquals(AvailabilityInterval.DAY, AvailabilityInterval.of(101));
    assertEquals(AvailabilityInterval.DAY, AvailabilityInterval.of(1_000));
    assertEquals(AvailabilityInterval.TWO_DAYS, AvailabilityInterval.of(1_001));
    assertEquals(AvailabilityInterval.TWO_DAYS, AvailabilityInterval.of(10_000));
    assertEquals(AvailabilityInterval.WEEK, AvailabilityInterval.of(10_001));
  }

  /** Hotel-Tabelle (RK S. 166): 5/5/11/16/24 LP; Motel setzt vier Kategorien, Unterhaltung bleibt. */
  @Test
  void hotelTemplates() {
    assertEquals(List.of(5, 5, 11, 16, 24),
        Arrays.stream(LifestyleHotel.values()).map(LifestyleHotel::getPoints).toList());
    Lifestyle motel = advanced(LifestyleGrade.STREET);
    motel.setGrade(LifestyleCategory.ENTERTAINMENT, LifestyleGrade.LOW);
    assertNull(motel.getHotelProblem());
    motel.applyHotel(LifestyleHotel.MOTEL);
    assertEquals(11 + 2, motel.getPoints());
    assertEquals(LifestyleGrade.LOW, motel.getGrade(LifestyleCategory.ENTERTAINMENT));
  }

  /**
   * Vorlagen gibt es nur erweitert; eine gekaufte Kategorie sperrt sie nicht mehr, ihr Preis folgt beim Ausbau
   * (ADR-089, Preise in {@code LifestylePermanentUpgradeTest}).
   */
  @Test
  void hotelOnlyForAdvanced() {
    Lifestyle lifestyle = advanced(LifestyleGrade.LOW);
    lifestyle.buyPermanentCategory(LifestyleCategory.COMFORT);
    assertNull(lifestyle.getHotelProblem());
    assertNotNull(new Lifestyle().getHotelProblem());
    assertThrows(IllegalStateException.class, () -> new Lifestyle().applyHotel(LifestyleHotel.HOTEL));
  }

  /** Fahrzeuge (RK S. 168): unter 20 Kategorie-LP keine, ab 20 eins, ab 25 zwei mit Chauffeur. */
  @Test
  void vehicleNote() {
    Lifestyle lifestyle = advanced(LifestyleGrade.HIGH); // 20 LP
    assertTrue(lifestyle.getVehicleNote().contains("eines normalen Bodenfahrzeugs"), lifestyle.getVehicleNote());
    lifestyle.setGrade(LifestyleCategory.COMFORT, LifestyleGrade.MIDDLE); // 19 LP
    assertEquals("", lifestyle.getVehicleNote());
    add(lifestyle, "Fluchttunnel"); // Gaben zählen nicht zum Niveau
    assertEquals("", lifestyle.getVehicleNote());
    Lifestyle luxury = advanced(LifestyleGrade.LUXURY); // 30 LP
    assertTrue(luxury.getVehicleNote().contains("zwei"), luxury.getVehicleNote());
  }

  /** Permanent gekauft gehören auch die Fahrzeuge selbst dazu (RK S. 168). */
  @Test
  void vehicleNoteWhenPermanent() {
    Lifestyle lifestyle = advanced(LifestyleGrade.HIGH);
    assertFalse(lifestyle.getVehicleNote().contains("permanent"), lifestyle.getVehicleNote());
    lifestyle.buyPermanent();
    assertTrue(lifestyle.getVehicleNote().contains("die Fahrzeuge selbst"), lifestyle.getVehicleNote());
  }
}
