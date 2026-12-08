package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.condition.AttributeTest;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.skill.KnowledgeSkill;
import de.shalorian.chummer.model.character.skill.KnowledgeSkillCategory;
import de.shalorian.chummer.model.character.skill.Skill;
import de.shalorian.chummer.model.character.skill.SkillCategory;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Dauerhafte Würfelmali aus Handicaps und die Phasen von Manisch-depressiv (RK S. 110–127, ADR-080). */
class GiftDicePenaltyTest {

  private Character c;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
    c.setGmMode(true);
    for (AttributeType type : AttributeType.values()) {
      c.getAttribute(type).setValue(4);
    }
    for (String name : new String[] {"Pistolen", "Klettern", "Computer", "Datensuche", "Hacking", "Wahrnehmung"}) {
      skill(name).setRating(3);
    }
  }

  private Skill skill(String name) {
    return Objects.requireNonNull(c.getSkill(name), name);
  }

  private void add(String quality) {
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName(quality), quality), false);
  }

  private int dice(String skill) {
    return c.getSkillDicePool(skill(skill)).orElseThrow().dice();
  }

  private int dice(AttributeTest test) {
    return c.getAttributeTestPool(test).dice();
  }

  /** Geistige Behinderung 2: −2 auf Proben mit Logik oder Willenskraft, auch bei beiden nur einmal (RK S. 111). */
  @Test
  void mentalImpairmentOnLogicAndWillpower() {
    c.addKnowledgeSkill("Botanik", KnowledgeSkillCategory.ACADEMIC);
    KnowledgeSkill botany = c.getKnowledgeSkills().getLast();
    botany.setRating(3);
    int computer = dice("Computer");
    int pistols = dice("Pistolen");
    int memory = dice(AttributeTest.MEMORY);
    int knowledge = c.getKnowledgeSkillDicePool(botany).orElseThrow().dice();
    add("Geistige Behinderung 2");
    assertEquals(computer - 2, dice("Computer"));
    assertEquals(memory - 2, dice(AttributeTest.MEMORY));
    assertEquals(knowledge - 2, c.getKnowledgeSkillDicePool(botany).orElseThrow().dice());
    assertEquals(pistols, dice("Pistolen"));
    assertTrue(c.getSkillDicePool(skill("Computer")).orElseThrow().breakdown()
        .contains("− Gaben 2 (Geistige Behinderung 2)"));
  }

  /** Progerie: −3 auf körperliche Proben, Heben und Tragen (STR + KON) nur einmal (RK S. 126). */
  @Test
  void progeriaOnPhysicalTests() {
    int pistols = dice("Pistolen");
    int lift = dice(AttributeTest.LIFT_CARRY);
    int data = dice("Datensuche");
    add("Progerie");
    assertEquals(pistols - 3, dice("Pistolen"));
    assertEquals(lift - 3, dice(AttributeTest.LIFT_CARRY));
    assertEquals(data, dice("Datensuche"));
  }

  /** Computer-Analphabet −2 auf die Gruppen Elektronik und Cracken (RK S. 110), mit Analphabet zusammen −6. */
  @Test
  void computerIlliterate() {
    int hacking = dice("Hacking");
    int data = dice("Datensuche");
    int perception = dice("Wahrnehmung");
    add("Computer-Analphabet");
    assertEquals(hacking - 2, dice("Hacking"));
    assertEquals(data - 2, dice("Datensuche"));
    assertEquals(perception, dice("Wahrnehmung"));
    skill("Computer").setRating(1); // Analphabet erlaubt höchstens 1
    c.getAttribute(AttributeType.LOG).setValue(6);
    int computer = dice("Computer");
    add("Analphabet");
    assertEquals(computer - 4, dice("Computer"));
    assertTrue(c.getSkillDicePool(skill("Computer")).orElseThrow().breakdown()
        .contains("− Gaben 6 (Computer-Analphabet, Analphabet)"));
  }

  /** Zyklopenauge −1 auf Kampfproben (RK S. 127), Missbildungen (Körper) −1 auf Körperliche Fertigkeiten (S. 126). */
  @Test
  void skillCategoryPenalties() {
    int pistols = dice("Pistolen");
    int climbing = dice("Klettern");
    add("Zyklopenauge");
    assertEquals(pistols - 1, dice("Pistolen"));
    assertEquals(climbing, dice("Klettern"));
    add("Missbildungen (Körper)");
    assertEquals(climbing - 1, dice("Klettern"));
    assertEquals(pistols - 1, dice("Pistolen"));
  }

  /** Fettsucht −3 und Dornen −1 auf körperliche Proben (RK S. 124/125), zusammen −4. */
  @Test
  void obesityAndThornsOnPhysicalTests() {
    int climbing = dice("Klettern");
    int lift = dice(AttributeTest.LIFT_CARRY);
    int data = dice("Datensuche");
    add("Fettsucht");
    add("Dornen");
    assertEquals(climbing - 4, dice("Klettern"));
    assertEquals(lift - 4, dice(AttributeTest.LIFT_CARRY));
    assertEquals(data, dice("Datensuche"));
  }

  /** Missbildungen (Gesicht): −2 auf Wahrnehmung (RK S. 126). */
  @Test
  void faceDeformityOnPerception() {
    int perception = dice("Wahrnehmung");
    int pistols = dice("Pistolen");
    add("Missbildungen (Gesicht)");
    assertEquals(perception - 2, dice("Wahrnehmung"));
    assertEquals(pistols, dice("Pistolen"));
  }

  /**
   * Ziele der Würfel-Wirkungen im Katalog: test_dice nennt ein Attribut, category: eine Fertigkeitskategorie, group:
   * eine vorhandene Fertigkeitsgruppe. Ein Tippfehler würde sonst still nichts bewirken.
   */
  @Test
  void diceTargetsInCatalogExist() {
    Set<String> attributes = Arrays.stream(AttributeType.values()).map(AttributeType::name).collect(Collectors.toSet());
    Set<String> categories = Arrays.stream(SkillCategory.values()).map(SkillCategory::name).collect(Collectors.toSet());
    Set<String> groups = c.getSkills().stream().map(Skill::getGroupName).filter(Objects::nonNull)
        .collect(Collectors.toSet());
    for (QualityData quality : QualityDataLoader.getAllQualities().values()) {
      for (QualityModifier modifier : quality.modifiers()) {
        String target = modifier.target();
        if (modifier.kind() == QualityModifierKind.TEST_DICE) {
          assertTrue(attributes.contains(target), quality.name() + ": " + target);
        } else if (target.startsWith(QualityModifier.CATEGORY_PREFIX)) {
          assertTrue(categories.contains(target.substring(QualityModifier.CATEGORY_PREFIX.length())),
              quality.name() + ": " + target);
        } else if (target.startsWith(QualityModifier.GROUP_PREFIX)) {
          assertTrue(groups.contains(target.substring(QualityModifier.GROUP_PREFIX.length())),
              quality.name() + ": " + target);
        }
      }
    }
  }

  /** Manisch-depressiv (RK S. 112): manisch +1 GES/REA, −2 LOG/INT; depressiv −2 auf alle vier; stabil nichts. */
  @Test
  void manicDepressivePhases() {
    int pistols = dice("Pistolen");
    int data = dice("Datensuche");
    int climbing = dice("Klettern");
    c.setManicPhase(ManicPhase.MANIC);
    assertEquals(pistols, dice("Pistolen"), "ohne Handicap keine Wirkung");
    add("Manisch-depressiv");
    assertTrue(c.hasQualityBonus(QualityBonusType.MANIC_DEPRESSIVE));
    assertEquals(pistols + 1, dice("Pistolen"));
    assertEquals(data - 2, dice("Datensuche"));
    assertEquals(climbing, dice("Klettern"));
    assertTrue(c.getSkillDicePool(skill("Pistolen")).orElseThrow().breakdown()
        .contains("+ Gaben 1 (Manisch-depressiv: manisch)"));
    c.setManicPhase(ManicPhase.DEPRESSIVE);
    assertEquals(pistols - 2, dice("Pistolen"));
    assertEquals(data - 2, dice("Datensuche"));
    c.setManicPhase(ManicPhase.STABLE);
    assertEquals(pistols, dice("Pistolen"));
    assertFalse(c.getSkillDicePool(skill("Pistolen")).orElseThrow().breakdown().contains("Gaben"));
  }
}
