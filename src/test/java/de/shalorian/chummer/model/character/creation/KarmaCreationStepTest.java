package de.shalorian.chummer.model.character.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.attribute.CharacterAttribute;
import de.shalorian.chummer.model.character.attribute.SpecialAttribute;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearDataLoader;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import de.shalorian.chummer.model.character.skill.KnowledgeSkill;
import de.shalorian.chummer.model.character.skill.KnowledgeSkillCategory;
import de.shalorian.chummer.model.character.skill.Skill;
import de.shalorian.chummer.model.character.spirit.Spirit;
import de.shalorian.chummer.model.character.spirit.SpiritDataLoader;
import de.shalorian.chummer.model.character.technomancer.ComplexForm;
import de.shalorian.chummer.model.character.technomancer.ComplexFormDataLoader;
import java.util.Objects;
import java.util.function.IntSupplier;
import org.junit.jupiter.api.Test;

/**
 * Absicherung der Karma-Erschaffung (ADR-079): Jeder Schritt, den eine +/−-Zeile anzeigt, erhöht die Summe aus dem
 * Stand ({@link Character#getSpentCreationPoints()}) um genau diese Kosten. Sonst würden Anzeige und Budget
 * auseinanderlaufen.
 */
class KarmaCreationStepTest {

  private static Character karma() {
    Character c = new Character("Test", MetatypeDataLoader.find("Mensch"), CreationMethod.KARMA, 5_000);
    c.getRuleOptions().setBookEnabled("RC", true);
    return c;
  }

  private static Character withGift(String gift, int value) {
    Character c = karma();
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName(gift), gift), false);
    Objects.requireNonNull(c.getMagicOrResonance()).setValue(value);
    return c;
  }

  /** Prüft {@code steps} Schritte: angezeigte Kosten vor dem Schritt == Zuwachs der Summe. */
  private static void assertSteps(Character c, int steps, IntSupplier shownCost, Runnable step) {
    for (int i = 0; i < steps; i++) {
      int before = c.getSpentCreationPoints();
      int shown = shownCost.getAsInt();
      step.run();
      assertEquals(shown, c.getSpentCreationPoints() - before, "Schritt " + (i + 1));
    }
  }

  @Test
  void attributes() {
    Character c = karma();
    CharacterAttribute strength = c.getAttribute(AttributeType.STR);
    assertSteps(c, 5, strength::getKarmaCost, () -> strength.setValue(strength.getValue() + 1));
    SpecialAttribute edge = c.getEdge();
    assertSteps(c, 4, edge::getKarmaCost, () -> edge.setValue(edge.getValue() + 1));
  }

  @Test
  void activeSkillAndGroup() {
    Character c = karma();
    Skill dodge = Objects.requireNonNull(c.getSkill("Ausweichen"));
    assertSteps(c, 6, () -> c.getSkillKarmaCost(dodge), () -> dodge.setRating(dodge.getRating() + 1));
    assertSteps(c, 4, () -> c.getGroupKarmaCost("Nahkampf"), () -> c.raiseGroup("Nahkampf"));
  }

  /** Ungebildet verdoppelt Fertigkeiten bestimmter Kategorien (GRW S. 120), in Schritt und Summe. */
  @Test
  void doubledSkillCosts() {
    Character c = karma();
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Ungebildet")), false);
    Skill hacking = Objects.requireNonNull(c.getSkill("Hacking"));
    assertTrue(c.isSkillCostDoubled(hacking.getCategory()));
    c.decoupleGroup(Objects.requireNonNull(hacking.getGroupName()));
    assertSteps(c, 3, () -> c.getSkillKarmaCost(hacking), () -> hacking.setRating(hacking.getRating() + 1));
  }

  @Test
  void knowledgeWithAndWithoutFreePoints() {
    for (boolean free : new boolean[] {false, true}) {
      Character c = karma();
      c.getRuleOptions().setFreeKnowledgeAtKarmaCreation(free);
      c.addKnowledgeSkill("Botanik", KnowledgeSkillCategory.ACADEMIC);
      c.addKnowledgeSkill("Astronomie", KnowledgeSkillCategory.ACADEMIC);
      KnowledgeSkill botany = c.getKnowledgeSkills().get(0);
      KnowledgeSkill astronomy = c.getKnowledgeSkills().get(1);
      assertSteps(c, 6, () -> c.getKnowledgeSkillKarmaCreationStep(botany),
          () -> botany.setRating(botany.getRating() + 1));
      assertSteps(c, 6, () -> c.getKnowledgeSkillKarmaCreationStep(astronomy),
          () -> astronomy.setRating(astronomy.getRating() + 1));
    }
  }

  /** Connections einschließlich Gruppen-Modifikator: 2 Karma je Punkt (RK S. 46). */
  @Test
  void contacts() {
    Character c = karma();
    c.addContact("Schieber", null);
    Contact contact = c.getContacts().getLast();
    assertSteps(c, 3, c::getContactPointCreationCost, () -> contact.setConnection(contact.getConnection() + 1));
    assertSteps(c, 3, c::getContactPointCreationCost, () -> contact.setLoyalty(contact.getLoyalty() + 1));
  }

  @Test
  void complexForms() {
    Character c = withGift("Technomancer", 6);
    c.addComplexForm(Objects.requireNonNull(ComplexFormDataLoader.findByName("Analyse")));
    ComplexForm form = c.getComplexForms().getFirst();
    assertEquals(KarmaCreationCosts.NEW_COMPLEX_FORM, c.getComplexFormsCreationCost());
    assertSteps(c, 4, () -> form.getKarmaCost(form.getRating()), () -> form.setRating(form.getRating() + 1));
  }

  /** Gebundene Geister: 2 Karma je Dienst (RK S. 46). */
  @Test
  void spirits() {
    Character c = withGift("Zauberer", 4);
    Objects.requireNonNull(c.getSkill("Herbeirufen")).setRating(4);
    c.getAttribute(AttributeType.CHA).setValue(3);
    Spirit fire = new Spirit(Objects.requireNonNull(SpiritDataLoader.findByName("Feuergeist")), 4, 1, true);
    int before = c.getSpentCreationPoints();
    c.getSpirits().add(fire);
    assertEquals(2, c.getSpentCreationPoints() - before);
    assertSteps(c, 3, c::getServiceCreationCost, () -> c.getSpirits().setServices(fire, fire.getServices() + 1));
  }

  /** Foki: Bindung nach der Tabelle Fokusbindung (RK S. 46, Kraftfokus Kraft × 8). */
  @Test
  void foci() {
    Character c = withGift("Zauberer", 4);
    Gear power = c.getEquipment().addGear(new Gear(Objects.requireNonNull(GearDataLoader.findByName("Kraftfokus")), 2,
        1, "", null));
    int shown = c.getFocusCreationCost(power) == 0 ? c.getFoci().getBindingKarma(power) : -1;
    int before = c.getSpentCreationPoints();
    c.getFoci().bind(power);
    assertEquals(16, shown);
    assertEquals(shown, c.getSpentCreationPoints() - before);
  }
}
