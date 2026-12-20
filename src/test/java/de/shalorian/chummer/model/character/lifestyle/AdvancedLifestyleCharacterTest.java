package de.shalorian.chummer.model.character.lifestyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import de.shalorian.chummer.persistence.CharacterStore;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Erweiterter Lebensstil am Charakter: Regelwerk, Treuhandfonds, Startkapital, Speichern (Plan 5a). */
class AdvancedLifestyleCharacterTest {

  private Character c;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
  }

  private Lifestyle lifestyle() {
    return c.getEquipment().getMainLifestyle();
  }

  /** RK S. 107: Der Treuhandfonds legt den Lebensstil fest, auch erweitert (alle Kategorien auf seiner Stufe). */
  @Test
  void trustFundFixesCategories() {
    c.getRuleOptions().setBookEnabled("RC", true);
    lifestyle().setAdvanced(true);
    lifestyle().setGrade(LifestyleCategory.COMFORT, LifestyleGrade.LUXURY);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("SIN-Mensch (normale SIN)")), false);
    c.addQuality(QualityDataLoader.getAllQualities().values().stream()
        .filter(q -> q.name().startsWith("Treuhandfonds")).findFirst().orElseThrow(), false);
    assertTrue(lifestyle().isFunded());
    assertEquals(0, lifestyle().getNuyenCost());
    LifestyleGrade fixed = lifestyle().getGrade(LifestyleCategory.SECURITY);
    assertEquals(fixed, lifestyle().getGrade(LifestyleCategory.COMFORT));
    assertEquals("Ein Treuhandfonds legt den Lebensstil fest (RK S. 107)", c.getLifestyleLockReason(lifestyle()));
  }

  /**
   * Karriere: Umstellen auf erweitert nur mit dem RK und ohne Treuhandfonds; die Kategorien übernehmen die Stufe, die
   * Kosten bleiben gleich (RK S. 160), ein permanenter Kauf bleibt (Hausregel ADR-089).
   */
  @Test
  void switchToAdvancedKeepsCostsAndPurchase() {
    lifestyle().setLevel(LifestyleLevel.MIDDLE);
    assertEquals("Erweiterter Lebensstil nur mit dem Runner-Kompendium (RK S. 160)",
        c.getLifestyleAdvancedSwitchProblem(lifestyle()));
    c.getRuleOptions().setBookEnabled("RC", true);
    lifestyle().buyPermanent();
    assertNull(c.getLifestyleAdvancedSwitchProblem(lifestyle()));
    c.switchLifestyleToAdvanced(lifestyle());
    assertTrue(lifestyle().isAdvanced());
    assertEquals(LifestyleGrade.MIDDLE, lifestyle().getGrade(LifestyleCategory.COMFORT));
    assertEquals(5_000, lifestyle().getValueMonthlyCost());
    assertTrue(lifestyle().isPermanent());
    assertEquals(500_000, lifestyle().getPurchasePrice());
    assertEquals("Bereits erweitert", c.getLifestyleAdvancedSwitchProblem(lifestyle()));
  }

  /** GRW S. 114: Startkapital nach der entsprechenden GRW-Stufe; 12 LP würfeln wie Unterschicht. */
  @Test
  void startingCapitalUsesDerivedLevel() {
    c.getRuleOptions().setBookEnabled("RC", true);
    lifestyle().setAdvanced(true);
    lifestyle().setGrade(LifestyleCategory.COMFORT, LifestyleGrade.LOW);
    lifestyle().setGrade(LifestyleCategory.ENTERTAINMENT, LifestyleGrade.MIDDLE);
    lifestyle().setGrade(LifestyleCategory.NECESSITIES, LifestyleGrade.LOW);
    lifestyle().setGrade(LifestyleCategory.NEIGHBORHOOD, LifestyleGrade.MIDDLE);
    lifestyle().setGrade(LifestyleCategory.SECURITY, LifestyleGrade.LOW);
    assertEquals(LifestyleLevel.LOW, lifestyle().getLevel());
  }

  @Test
  void arrearsLoweringNeedsEnoughPoints() {
    c.getRuleOptions().setBookEnabled("RC", true);
    lifestyle().setLevel(LifestyleLevel.LUXURY);
    lifestyle().setAdvanced(true);
    assertEquals("Noch 1 von 3 LP zu senken",
        c.getArrearsLoweringProblem(lifestyle(), 3, Map.of(LifestyleCategory.COMFORT, LifestyleGrade.HIGH)));
    assertNull(c.getArrearsLoweringProblem(lifestyle(), 3, Map.of(LifestyleCategory.COMFORT, LifestyleGrade.MIDDLE)));
    Map<LifestyleCategory, LifestyleGrade> allStreet = new java.util.EnumMap<>(LifestyleCategory.class);
    for (LifestyleCategory category : LifestyleCategory.values()) {
      allStreet.put(category, category == LifestyleCategory.NEIGHBORHOOD ? LifestyleGrade.STREET_ZONE
          : LifestyleGrade.STREET);
    }
    assertNull(c.getArrearsLoweringProblem(lifestyle(), 99, allStreet), "tiefer geht es nicht");
  }

  @Test
  void roundTrip() {
    c.getRuleOptions().setBookEnabled("RC", true);
    lifestyle().setLevel(LifestyleLevel.MIDDLE);
    lifestyle().setAdvanced(true);
    lifestyle().setGrade(LifestyleCategory.NEIGHBORHOOD, LifestyleGrade.LUXURY_AAA);
    lifestyle().addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Fluchttunnel")));
    lifestyle().setRoommates(2);
    LifestyleArrears arrears = lifestyle().arrearsOutcome(0);
    lifestyle().applyArrears(arrears, Map.of(LifestyleCategory.COMFORT, LifestyleGrade.LOW));

    Lifestyle loaded = CharacterStore.restore(CharacterStore.snapshot(c)).getEquipment().getMainLifestyle();
    assertTrue(loaded.isAdvanced());
    assertEquals(LifestyleGrade.LUXURY_AAA, loaded.getGrade(LifestyleCategory.NEIGHBORHOOD));
    assertEquals(List.of("Fluchttunnel"), loaded.getQualities().stream().map(LifestyleQualityData::name).toList());
    assertEquals(2, loaded.getRoommates());
    assertEquals(lifestyle().getMonthlyCost(), loaded.getMonthlyCost());
    assertEquals(lifestyle().getDebt(), loaded.getDebt());
    assertEquals(lifestyle().getGradesBeforeArrears(), loaded.getGradesBeforeArrears());
  }

  @Test
  void oldFileLoadsSimple(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("alt.json");
    Files.writeString(file, """
        {"name":"Alt","metatype":"Mensch","lifestyle":{"level":"MIDDLE","months":2}}
        """, StandardCharsets.UTF_8);
    Lifestyle loaded = CharacterStore.load(file.toFile()).getEquipment().getMainLifestyle();
    assertEquals(false, loaded.isAdvanced());
    assertEquals(0, loaded.getRoommates());
    assertEquals(10_000, loaded.getNuyenCost());
  }
}
