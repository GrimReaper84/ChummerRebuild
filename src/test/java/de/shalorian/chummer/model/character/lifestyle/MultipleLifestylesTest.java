package de.shalorian.chummer.model.character.lifestyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.equipment.Equipment;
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

/** Mehrere Lebensstile mit Hauptlebensstil (RK S. 167), Regelwerk und Speichern (Plan 5b). */
class MultipleLifestylesTest {

  private Character c;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.setNuyenBP(50);
  }

  private Equipment equipment() {
    return c.getEquipment();
  }

  private static void setGrades(Lifestyle lifestyle, Map<LifestyleCategory, LifestyleGrade> grades) {
    lifestyle.setAdvanced(true);
    grades.forEach(lifestyle::setGrade);
  }

  /** RK S. 167, Beispiel: 11 LP und 24 LP kosten 2.600 ¥ und 40.000 ¥, zusammen 42.600 ¥. */
  @Test
  void costsAddUpInNuyen() {
    c.getRuleOptions().setBookEnabled("RC", true);
    setGrades(equipment().getMainLifestyle(), Map.of(LifestyleCategory.COMFORT, LifestyleGrade.LOW,
        LifestyleCategory.ENTERTAINMENT, LifestyleGrade.LOW, LifestyleCategory.NECESSITIES, LifestyleGrade.LOW,
        LifestyleCategory.NEIGHBORHOOD, LifestyleGrade.MIDDLE, LifestyleCategory.SECURITY, LifestyleGrade.LOW));
    Lifestyle second = c.addLifestyle("Unterschlupf");
    setGrades(second, Map.of(LifestyleCategory.COMFORT, LifestyleGrade.LUXURY,
        LifestyleCategory.ENTERTAINMENT, LifestyleGrade.LUXURY, LifestyleCategory.NECESSITIES, LifestyleGrade.LUXURY,
        LifestyleCategory.NEIGHBORHOOD, LifestyleGrade.STREET_ZONE, LifestyleCategory.SECURITY, LifestyleGrade.LUXURY));
    assertEquals(11, equipment().getMainLifestyle().getPoints());
    assertEquals(24, second.getPoints());
    assertEquals(2_600, equipment().getMainLifestyle().getMonthlyCost());
    assertEquals(40_000, second.getMonthlyCost());
    assertEquals(42_600, equipment().getSpentNuyen());
  }

  @Test
  void addingNeedsRunnerCompendium() {
    assertEquals("Mehrere Lebensstile nur mit dem Runner-Kompendium (RK S. 167)", c.getAddLifestyleProblem());
    assertThrows(IllegalStateException.class, () -> c.addLifestyle("Unterschlupf"));
    assertEquals(1, equipment().getLifestyles().size());
  }

  /** Bleibt ein Zusatzlebensstil ohne RK zurück, meldet der Status das abgeschaltete Regelwerk (ADR-061). */
  @Test
  void extraLifestyleWithoutBookIsReported() {
    c.getRuleOptions().setBookEnabled("RC", true);
    c.addLifestyle("Unterschlupf");
    assertTrue(c.getSourcesFromDisabledBooks().isEmpty());
    c.getRuleOptions().setBookEnabled("RC", false);
    assertEquals(List.of("RC"), List.copyOf(c.getSourcesFromDisabledBooks()));
  }

  /** Hauptlebensstil: bestimmt das Startkapital, lässt sich nicht entfernen, die Markierung lässt sich verschieben. */
  @Test
  void mainLifestyleRules() {
    c.getRuleOptions().setBookEnabled("RC", true);
    Lifestyle home = equipment().getMainLifestyle();
    home.setLevel(LifestyleLevel.LOW);
    Lifestyle hideout = c.addLifestyle("Unterschlupf");
    hideout.setLevel(LifestyleLevel.HIGH);
    assertEquals("Ist schon der Hauptlebensstil", c.getMainLifestyleProblem(home));
    assertNull(c.getMainLifestyleProblem(hideout));
    assertThrows(IllegalStateException.class, () -> c.removeLifestyle(home));

    c.setMainLifestyle(hideout);
    assertEquals(List.of(hideout, home), equipment().getLifestyles());
    assertEquals(LifestyleLevel.HIGH, equipment().getMainLifestyle().getLevel(), "Startkapital nach Oberschicht");
    c.removeLifestyle(home);
    assertEquals(List.of(hideout), equipment().getLifestyles());
  }

  /** RK S. 107: Der Treuhandfonds bezahlt nur den Hauptlebensstil, und solange er zahlt, bleibt dieser Hauptlebensstil. */
  @Test
  void trustFundPaysOnlyMainLifestyle() {
    c.getRuleOptions().setBookEnabled("RC", true);
    Lifestyle hideout = c.addLifestyle("Unterschlupf");
    hideout.setLevel(LifestyleLevel.LOW);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("SIN-Mensch (normale SIN)")), false);
    c.addQuality(QualityDataLoader.getAllQualities().values().stream()
        .filter(q -> q.name().startsWith("Treuhandfonds")).findFirst().orElseThrow(), false);
    assertTrue(equipment().getMainLifestyle().isFunded());
    assertEquals(false, hideout.isFunded());
    assertEquals(2_000, hideout.getNuyenCost());
    assertEquals("Der Treuhandfonds bezahlt den Hauptlebensstil (RK S. 107)", c.getMainLifestyleProblem(hideout));
  }

  /** Ogermagen (RK S. 121, −20 %) gilt für jeden Lebensstil, auch einen später angelegten und nach dem Laden. */
  @Test
  void costPercentAppliesToNewLifestyle() {
    Character ogre = new Character("Oger", MetatypeDataLoader.find("Oger"));
    ogre.getRuleOptions().setBookEnabled("RC", true);
    Lifestyle hideout = ogre.addLifestyle("Unterschlupf");
    hideout.setLevel(LifestyleLevel.LOW);
    assertEquals(1_600, hideout.getMonthlyCost());
    Lifestyle loaded = CharacterStore.restore(CharacterStore.snapshot(ogre)).getEquipment().getLifestyles().get(1);
    assertEquals(1_600, loaded.getMonthlyCost());
  }

  /** GRW S. 114: Das Startkapital beim Abschluss richtet sich nur nach dem Hauptlebensstil, nicht nach der Summe. */
  @Test
  void startingCapitalFromMainLifestyleOnly() {
    c.getRuleOptions().setBookEnabled("RC", true);
    c.setNuyenBP(10);
    equipment().getMainLifestyle().setLevel(LifestyleLevel.LOW);
    c.addLifestyle("Unterschlupf").setLevel(LifestyleLevel.HIGH);
    // Rest: 50.000 − 2.000 − 10.000 = 38.000 ¥ → Bonus höchstens 3 × 3 = 9; (9 + 9) × 50
    int capital = c.finalizeCreation(9);
    assertEquals(900, capital);
    assertEquals("Startkapital (Lebensstil Unterschicht)", c.getNuyenLog().getFirst().description());
  }

  /** Ein Zusatzlebensstil mit offenen Schulden lässt sich nicht entfernen, die Schuld bliebe sonst ungetilgt. */
  @Test
  void lifestyleWithDebtCannotBeRemoved() {
    c.getRuleOptions().setBookEnabled("RC", true);
    Lifestyle hideout = c.addLifestyle("Unterschlupf");
    hideout.restoreArrears(0, 500);
    assertEquals("Erst die Schulden dieses Lebensstils tilgen", c.getRemoveLifestyleProblem(hideout));
    assertThrows(IllegalStateException.class, () -> c.removeLifestyle(hideout));
    assertEquals("Der Hauptlebensstil lässt sich nicht entfernen",
        c.getRemoveLifestyleProblem(equipment().getMainLifestyle()));
    hideout.payDebt();
    c.removeLifestyle(hideout);
    assertEquals(1, equipment().getLifestyles().size());
  }

  /** GRW S. 312: 2W6 beim Verkauf, ohne Handicap SIN-Mensch oder in Eile nur 1W6. */
  @Test
  void saleDiceDependOnSinAndHurry() {
    assertEquals(1, c.getLifestyleSaleDice(false));
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("SIN-Mensch (normale SIN)")), false);
    assertEquals(2, c.getLifestyleSaleDice(false));
    assertEquals(1, c.getLifestyleSaleDice(true));
  }

  /** Spielleiter-Modus (ADR-070): Ein darin angelegter Lebensstil kostet danach nichts. */
  @Test
  void gmAllowancePerLifestyle() {
    c.getRuleOptions().setBookEnabled("RC", true);
    int before = c.getRemainingNuyen();
    c.setGmMode(true);
    c.addLifestyle("Unterschlupf").setLevel(LifestyleLevel.MIDDLE);
    c.setGmMode(false);
    assertEquals(before, c.getRemainingNuyen());
    equipment().getMainLifestyle().setLevel(LifestyleLevel.LOW);
    assertEquals(before - 2_000, c.getRemainingNuyen(), "der Hauptlebensstil kostet weiter");
  }

  @Test
  void roundTripTwoLifestylesWithPurchases() {
    c.getRuleOptions().setBookEnabled("RC", true);
    Lifestyle home = equipment().getMainLifestyle();
    home.setLevel(LifestyleLevel.MIDDLE);
    home.buyPermanent();
    Lifestyle hideout = c.addLifestyle("Unterschlupf");
    hideout.setLevel(LifestyleLevel.HIGH);
    hideout.setAdvanced(true);
    hideout.buyPermanentCategory(LifestyleCategory.ENTERTAINMENT);
    hideout.setMonths(3);
    c.setMainLifestyle(hideout);

    List<Lifestyle> loaded = CharacterStore.restore(CharacterStore.snapshot(c)).getEquipment().getLifestyles();
    assertEquals(List.of("Unterschlupf", "Wohnung"), loaded.stream().map(Lifestyle::getName).toList());
    Lifestyle loadedHideout = loaded.getFirst();
    assertEquals(Map.of(LifestyleCategory.ENTERTAINMENT, 200_000), loadedHideout.getPermanentCategories());
    assertEquals(6_000, loadedHideout.getMonthlyCost());
    assertEquals(3, loadedHideout.getMonths());
    Lifestyle loadedHome = loaded.get(1);
    assertTrue(loadedHome.isPermanent());
    assertEquals(500_000, loadedHome.getPurchasePrice());
    assertEquals(0, loadedHome.getMonthlyCost());
  }

  /**
   * Erschaffung: ein gratis übernommener Kauf (besetzt, erbeutet, ADR-089) zählt nicht gegen das Ressourcengeld,
   * bleibt beim Speichern erhalten und behält seinen vollen Kaufpreis.
   */
  @Test
  void freePurchaseIsNotChargedAndSurvivesSaving() {
    c.getRuleOptions().setBookEnabled("RC", true);
    Lifestyle hideout = c.addLifestyle("Unterschlupf");
    hideout.setLevel(LifestyleLevel.MIDDLE);
    int before = c.getRemainingNuyen();
    hideout.buyPermanent();
    hideout.addFreePurchase(hideout.getPurchasePrice());
    assertEquals(before + 5_000, c.getRemainingNuyen(), "auch der eine Monat entfällt, gratis zählt nichts");

    Lifestyle loaded = CharacterStore.restore(CharacterStore.snapshot(c)).getEquipment().getLifestyles().get(1);
    assertEquals(500_000, loaded.getPurchasePrice());
    assertEquals(500_000, loaded.getFreePurchaseNuyen());
  }

  /** Datei vor ADR-078 mit nur einem Feld {@code lifestyle}: wird der einzige Hauptlebensstil. */
  @Test
  void oldFileLoadsAsMainLifestyle(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("alt.json");
    Files.writeString(file, """
        {"name":"Alt","metatype":"Mensch","lifestyle":{"level":"HIGH","months":2,"roommates":1}}
        """, StandardCharsets.UTF_8);
    List<Lifestyle> loaded = CharacterStore.load(file.toFile()).getEquipment().getLifestyles();
    assertEquals(1, loaded.size());
    assertEquals("Wohnung", loaded.getFirst().getName());
    assertEquals(LifestyleLevel.HIGH, loaded.getFirst().getLevel());
    assertEquals(1, loaded.getFirst().getRoommates());
  }

  @Test
  void savedFileHasNoOldField(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("neu.json");
    CharacterStore.save(c, file.toFile());
    String json = Files.readString(file, StandardCharsets.UTF_8);
    assertTrue(json.contains("\"lifestyles\""));
    assertEquals(false, json.contains("\"lifestyle\""));
  }
}
