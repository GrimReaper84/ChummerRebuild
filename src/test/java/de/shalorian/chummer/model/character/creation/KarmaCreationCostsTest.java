package de.shalorian.chummer.model.character.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.shalorian.chummer.model.character.skill.Skill;
import org.junit.jupiter.api.Test;

/** Formeln der Karma-Erschaffung, nachgerechnet am Beispiel Sacnoth (RK S. 47). */
class KarmaCreationCostsTest {

  private static int activeSkill(int rating) {
    int sum = 0;
    for (int r = 1; r <= rating; r++) {
      sum += Skill.karmaStepCost(r, false, 0);
    }
    return sum;
  }

  /** RK S. 47: Askennen 5 = 32, Binden 4 mit Spezialisierung = 24, Erste Hilfe 2 = 8, Wahrnehmung 3 = 14. */
  @Test
  void activeSkillsLikeExample() {
    assertEquals(32, activeSkill(5));
    assertEquals(24, activeSkill(4) + KarmaCreationCosts.SPECIALIZATION);
    assertEquals(8, activeSkill(2));
    assertEquals(14, activeSkill(3));
  }

  /** RK S. 47: Hexereigruppe 3 = 35. */
  @Test
  void skillGroupLikeExample() {
    assertEquals(35, KarmaCreationCosts.skillGroup(3));
    assertEquals(10, KarmaCreationCosts.skillGroup(1));
    assertEquals(0, KarmaCreationCosts.skillGroup(0));
  }

  /** RK S. 47: Magie 1 → 4 = 45, Edge 1 → 3 = 25 (zusammen 70). */
  @Test
  void attributesLikeExample() {
    assertEquals(45, KarmaCreationCosts.attribute(1, 4));
    assertEquals(25, KarmaCreationCosts.attribute(1, 3));
    assertEquals(0, KarmaCreationCosts.attribute(3, 3));
  }

  @Test
  void complexForms() {
    assertEquals(2, KarmaCreationCosts.complexForm(1));
    assertEquals(7, KarmaCreationCosts.complexForm(3));
  }

  /** RK S. 45: Hälfte des Startkarmas aufgerundet + 2 × Metatyp-GP. */
  @Test
  void attributeCapRoundsUp() {
    assertEquals(375, KarmaCreationCosts.attributeCap(750, 0));
    assertEquals(376, KarmaCreationCosts.attributeCap(751, 0));
    assertEquals(530, KarmaCreationCosts.attributeCap(900, 40));
  }

  /** RK S. 46: höchstens 5 Restkarma ins Spiel. */
  @Test
  void carryOverAtMostFive() {
    assertEquals(0, KarmaCreationCosts.carryOver(0));
    assertEquals(3, KarmaCreationCosts.carryOver(3));
    assertEquals(5, KarmaCreationCosts.carryOver(5));
    assertEquals(5, KarmaCreationCosts.carryOver(12));
    assertEquals(0, KarmaCreationCosts.carryOver(-4));
  }
}
