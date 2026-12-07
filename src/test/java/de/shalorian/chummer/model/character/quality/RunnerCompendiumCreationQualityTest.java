package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.equipment.Availability;
import de.shalorian.chummer.model.character.equipment.Equipment;
import de.shalorian.chummer.model.character.lifestyle.LifestyleLevel;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.weapon.Weapon;
import de.shalorian.chummer.model.character.weapon.WeaponDataLoader;
import de.shalorian.chummer.persistence.CharacterStore;
import java.time.LocalDate;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Gaben des Runner-Kompendiums, die Erschaffungswerte ändern: Reiche Eltern, Verschuldet, Treuhandfonds, Spezialausrüstung. */
class RunnerCompendiumCreationQualityTest {

  private Character c;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
  }

  private CharacterQuality add(String name) {
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName(name), name), false);
    return c.getQualities().getLast();
  }

  /** RK S. 107: Reiche Eltern heben die Ressourcen-Grenze von 50 auf 60 BP. */
  @Test
  void richParentsRaiseResourceLimit() {
    assertThrows(IllegalArgumentException.class, () -> c.setNuyenBP(51));
    CharacterQuality rich = add("Reiche Eltern");
    assertEquals(60, c.getMaxNuyenBp());
    assertDoesNotThrow(() -> c.setNuyenBP(60));
    assertThrows(IllegalArgumentException.class, () -> c.setNuyenBP(61));
    assertTrue(c.getQualityRemovalConsequences(rich).contains("Ressourcen 60 → 50 BP"));
    c.removeQuality(rich);
    assertEquals(50, c.getNuyenBP());
  }

  /** RK S. 116: 15 GP bringen 15.000 ¥ außerhalb der Grenze, Schulden 150 %, je bezahltem Monat 10 % Zins. */
  @Test
  void indebtedAddsMoneyAndDebtWithInterest() {
    c.setNuyenBP(10);
    add("Verschuldet (15 GP)");
    assertEquals(50, c.getMaxNuyenBp());
    assertEquals(10 * Character.NUYEN_PER_BP + 15_000, c.getResourceNuyen());
    assertEquals(22_500, c.getQualityDebt());
    c.getEquipment().getMainLifestyle().setLevel(LifestyleLevel.LOW);
    c.finalizeCreation(10, LocalDate.of(2070, 1, 1));
    assertEquals(22_500, c.getQualityDebt());
    c.payLifestyleMonth(c.getEquipment().getMainLifestyle());
    assertEquals(24_750, c.getQualityDebt());
    c.payQualityDebt(4_750);
    assertEquals(20_000, c.getQualityDebt());
    c.payLifestyleMonth(c.getEquipment().getMainLifestyle());
    assertEquals(22_000, c.getQualityDebt());
    assertThrows(IllegalArgumentException.class, () -> c.payQualityDebt(22_001));

    Character loaded = CharacterStore.restore(CharacterStore.snapshot(c));
    assertEquals(22_000, loaded.getQualityDebt());
  }

  /** RK S. 107–108: Treuhandfonds verlangt SIN-Mensch, legt den Lebensstil fest und bezahlt ihn. */
  @Test
  void trustFundRequiresSinAndPaysLifestyle() {
    QualityData fund = Objects.requireNonNull(QualityDataLoader.findByName("Treuhandfonds (Mittelschicht)"));
    assertEquals("Erfordert SIN-Mensch (normale SIN) oder SIN-Mensch (kriminelle SIN)",
        c.getQualityBlockReason(fund, false));
    add("SIN-Mensch (normale SIN)");
    CharacterQuality trust = add("Treuhandfonds (Mittelschicht)");
    assertEquals(LifestyleLevel.MIDDLE, c.getTrustFundLevel());
    assertEquals(500, c.getTrustFundAllowance());
    assertEquals(LifestyleLevel.MIDDLE, c.getEquipment().getMainLifestyle().getLevel());
    assertTrue(c.getEquipment().getMainLifestyle().isFunded());
    assertEquals(0, c.getEquipment().getMainLifestyle().getNuyenCost());
    c.removeQuality(trust);
    assertNull(c.getTrustFundLevel());
    assertFalse(c.getEquipment().getMainLifestyle().isFunded());
    assertEquals(LifestyleLevel.MIDDLE.getMonthlyCost(), c.getEquipment().getMainLifestyle().getNuyenCost());
  }

  /** RK S. 107: je Stufe Spezialausrüstung ein Gegenstand bis Verfügbarkeit 20; über 20 nie. */
  @Test
  void specialGearAllowsItemsUpToTwenty() {
    Equipment equipment = c.getEquipment();
    Availability sixteen = Availability.parse("16", "");
    Availability twentyOne = Availability.parse("21", "");
    assertFalse(equipment.isAvailableForPurchase(sixteen, 0));
    add("Spezialausrüstung 1");
    assertEquals(1, c.getRemainingAvailabilityExceptions());
    assertTrue(equipment.isAvailableForPurchase(sixteen, 0));
    assertFalse(equipment.isAvailableForPurchase(twentyOne, 0));
    assertEquals("12, mit Spezialausrüstung 20 (noch 1 frei)", c.getEquipment().getCreationAvailabilityLimit());

    equipment.addWeapon(new Weapon(Objects.requireNonNull(WeaponDataLoader.findByName("Ranger Arms SM-4"))));
    assertEquals(1, equipment.countAboveCreationAvailability());
    assertEquals(0, c.getRemainingAvailabilityExceptions());
    assertFalse(equipment.isAvailableForPurchase(sixteen, 0));
    assertTrue(equipment.isAvailableForPurchase(Availability.parse("12", ""), 0));
  }

  /** Einbauten belegen keine Ausnahme und bleiben deshalb bei Verfügbarkeit 12. */
  @Test
  void specialGearDoesNotApplyToInstalls() {
    add("Spezialausrüstung 3");
    assertTrue(c.getEquipment().isAvailableForPurchase(Availability.parse("16", ""), 0));
    assertFalse(c.getEquipment().isAvailableForInstall(Availability.parse("16", ""), 0));
    assertTrue(c.getEquipment().isAvailableForInstall(Availability.parse("12", ""), 0));
  }

  /** Zinsen kommen bei jedem Lebensstil-Ereignis dazu: bezahlen, aussetzen, Stufe wechseln. */
  @Test
  void interestOnEveryLifestyleEvent() {
    add("Verschuldet (10 GP)");
    c.getEquipment().getMainLifestyle().setLevel(LifestyleLevel.LOW);
    c.finalizeCreation(10, LocalDate.of(2070, 1, 1));
    assertEquals(15_000, c.getQualityDebt());
    c.skipLifestyleMonth(c.getEquipment().getMainLifestyle(), 6);
    assertEquals(16_500, c.getQualityDebt());
    c.changeLifestyleLevel(c.getEquipment().getMainLifestyle(), LifestyleLevel.STREET);
    assertEquals(18_150, c.getQualityDebt());
  }

  /** Laden mit 60 BP Ressourcen: die Gabe kommt vor den Ressourcen-BP, die Grenze greift also schon. */
  @Test
  void richParentsSurviveRoundTripWithSixtyBp() {
    add("Reiche Eltern");
    c.setNuyenBP(60);
    Character loaded = CharacterStore.restore(CharacterStore.snapshot(c));
    assertEquals(60, loaded.getNuyenBP());
  }
}
