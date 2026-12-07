package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.attribute.CharacterAttribute;
import de.shalorian.chummer.model.character.lifestyle.LifestyleLevel;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.metatype.Movement;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Rechnende Wirkungen metagenetischer Gaben und Handicaps (RK S. 121–126). */
class MetageneticEffectTest {

  private static QualityData quality(String name) {
    return Objects.requireNonNull(QualityDataLoader.findByName(name), name);
  }

  private static Character rk(String metatype) {
    Character c = new Character("Test", MetatypeDataLoader.find(metatype));
    c.getRuleOptions().setBookEnabled("RC", true);
    return c;
  }

  /** Haruman: Metagenetische Verbesserung (Geschicklichkeit) hebt Zwerg-GES 1–6 auf 2–7, der Startwert 2 kostet nichts. */
  @Test
  void harumanAgilityRange() {
    Character c = rk("Haruman");
    CharacterAttribute agility = c.getAttribute(AttributeType.AGI);
    assertEquals(2, agility.getMin());
    assertEquals(7, agility.getMax());
    assertEquals(2, agility.getValue());
    assertEquals(0, agility.getBpCost());
    assertEquals(10, c.getAugmentedMaximum(AttributeType.AGI));
  }

  /** Gekaufte Verbesserung zusammen mit Außergewöhnliches Attribut (RK S. 121: kombinierbar). */
  @Test
  void boughtImprovementCombinesWithExceptionalAttribute() {
    Character c = rk("Nartaki");
    c.addQuality(quality("Metagenetische Verbesserung"), false, "LOG");
    assertEquals(2, c.getAttribute(AttributeType.LOG).getMin());
    assertEquals(7, c.getAttribute(AttributeType.LOG).getMax());
    c.addQuality(quality("Außergewöhnliches Attribut"), true, "LOG");
    assertEquals(8, c.getAttribute(AttributeType.LOG).getMax());
  }

  /** Behindertes Attribut: Maximum −1, das verstärkte Maximum ebenso um 1 (RK S. 124), Wert darüber sinkt. */
  @Test
  void impairedAttributeLowersMaximum() {
    Character c = rk("Oni");
    c.getAttribute(AttributeType.STR).setValue(8);
    c.setGmMode(true);
    c.addQuality(quality("Behindertes Attribut"), false, "STR");
    assertEquals(7, c.getAttribute(AttributeType.STR).getMax());
    assertEquals(7, c.getAttribute(AttributeType.STR).getValue());
    assertEquals(11, c.getAugmentedMaximum(AttributeType.STR));
  }

  /** Gnom (Neotenie): körperlicher Monitor 6 statt 8 plus halbe Konstitution. */
  @Test
  void neotenyShrinksPhysicalMonitor() {
    Character dwarf = rk("Zwerg");
    Character gnome = rk("Gnom");
    assertEquals(dwarf.getPhysicalBoxes() - 2, gnome.getPhysicalBoxes());
  }

  /** Satyr: Gehen und Laufen +50 % (Ork 10/25 → 15/37), +2 Würfel auf Akrobatik. */
  @Test
  void satyrMovesFasterAndJumps() {
    Character c = rk("Satyr");
    assertEquals(new Movement(15, 37), c.getMovement());
    c.getSkill("Akrobatik").setRating(2);
    assertTrue(c.getSkillDicePool(Objects.requireNonNull(c.getSkill("Akrobatik"))).orElseThrow().breakdown()
        .contains("+ Gaben 2 (Satyrbeine)"));
  }

  /** Oger (Ogermagen): Lebensstilkosten −20 %, Mittelschicht 5.000 → 4.000 ¥. */
  @Test
  void ogreStomachLowersLifestyleCost() {
    Character c = rk("Oger");
    c.getEquipment().getMainLifestyle().setLevel(LifestyleLevel.MIDDLE);
    assertEquals(4_000, c.getEquipment().getMainLifestyle().getMonthlyCost());
    assertEquals(4_000, c.getEquipment().getMainLifestyle().getNuyenCost());
  }

  /**
   * Entfernen einer gekauften Metagenetischen Verbesserung: Die Rückfrage nennt den sinkenden Wert, Minimum und Wert
   * fallen gemeinsam zurück, die BP bleiben gleich.
   */
  @Test
  void removingImprovementShiftsValueBackAndIsAnnounced() {
    Character c = rk("Nartaki");
    c.getAttribute(AttributeType.LOG).setValue(4);
    int bp = c.getAttribute(AttributeType.LOG).getBpCost();
    c.addQuality(quality("Metagenetische Verbesserung"), false, "LOG");
    assertEquals(5, c.getAttribute(AttributeType.LOG).getValue());
    assertEquals(bp, c.getAttribute(AttributeType.LOG).getBpCost());
    CharacterQuality improvement = c.getSelectedQualities().getFirst();
    assertTrue(c.getQualityRemovalConsequences(improvement).contains("Logik 5 → 4"));
    c.removeQuality(improvement);
    assertEquals(4, c.getAttribute(AttributeType.LOG).getValue());
    assertEquals(bp, c.getAttribute(AttributeType.LOG).getBpCost());
  }

  /** Tooltips nennen die Gaben hinter Bewegung, Lebensstilkosten und Attributgrenzen. */
  @Test
  void notesNameTheCausingGifts() {
    assertEquals("Satyrbeine +50 %", rk("Satyr").getMovementNote());
    assertEquals("Ogermagen −20 %", rk("Oger").getLifestyleCostNote());
    assertEquals("Minimum: Metagenetische Verbesserung (Geschicklichkeit) +1; "
        + "Maximum: Metagenetische Verbesserung (Geschicklichkeit) +1", rk("Haruman").getAttributeLimitNote(AttributeType.AGI));
    assertEquals("", rk("Zwerg").getMovementNote());
  }
}
