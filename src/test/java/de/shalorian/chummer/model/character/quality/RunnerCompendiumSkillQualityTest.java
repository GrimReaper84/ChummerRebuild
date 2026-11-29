package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.skill.KnowledgeSkill;
import de.shalorian.chummer.model.character.skill.KnowledgeSkillCategory;
import de.shalorian.chummer.model.character.skill.Skill;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Gaben des Runner-Kompendiums, die Fertigkeitswerte, Pools und Maxima verändern (RK S. 102–109, GRW S. 91). */
class RunnerCompendiumSkillQualityTest {

  private Character c;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
  }

  private void add(String name, String choice) {
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName(name), name), false, choice);
  }

  private Skill skill(String name) {
    return Objects.requireNonNull(c.getSkill(name), name);
  }

  private KnowledgeSkill knowledge(String name, KnowledgeSkillCategory category, int rating) {
    c.addKnowledgeSkill(name, category);
    KnowledgeSkill k = c.getKnowledgeSkills().stream().filter(s -> s.getName().equals(name)).findFirst()
        .orElseThrow();
    k.setRating(rating);
    return k;
  }

  /** RK S. 106 und GRW S. 91: +1 nur bis zum 1,5-Fachen des natürlichen Werts, bei Stufe 1 also nichts. */
  @Test
  void catlikeRespectsModifiedMaximum() {
    add("Katzenhaft", "");
    Skill infiltration = skill("Infiltration");
    infiltration.setRating(1);
    assertEquals(1, c.getEffectiveSkillRating(infiltration));
    infiltration.setRating(2);
    assertEquals(3, c.getEffectiveSkillRating(infiltration));
    infiltration.setRating(6);
    assertEquals(7, c.getEffectiveSkillRating(infiltration));
    skill("Beschatten").setRating(4);
    assertEquals(5, c.getEffectiveSkillRating(skill("Beschatten")));
    skill("Verkleiden").setRating(4);
    assertEquals(4, c.getEffectiveSkillRating(skill("Verkleiden")));
  }

  @Test
  void ratingBonusShowsInPoolAndBreakdown() {
    add("Katzenhaft", "");
    skill("Infiltration").setRating(3);
    var pool = c.getSkillDicePool(skill("Infiltration")).orElseThrow();
    assertEquals(4 + c.getAugmentedAttributeValue(de.shalorian.chummer.model.character.attribute.AttributeType.AGI),
        pool.dice());
    assertTrue(pool.breakdown().contains("Katzenhaft +1"), pool.breakdown());
  }

  @Test
  void groupTargetHitsEveryGroupSkill() {
    add("Naturmensch", "");
    skill("Spurenlesen").setRating(2);
    skill("Navigation").setRating(4);
    assertEquals(3, c.getEffectiveSkillRating(skill("Spurenlesen")));
    assertEquals(5, c.getEffectiveSkillRating(skill("Navigation")));
  }

  /** RK S. 104: Glaubwürdigkeit für eine Fertigkeit nur aus der Gruppe Einfluss. */
  @Test
  void credibilityChoiceMustBeAnInfluenceSkill() {
    QualityData one = Objects.requireNonNull(QualityDataLoader.findByName("Glaubwürdigkeit (eine Fertigkeit)"));
    assertEquals("Fertigkeit der Gruppe Einfluss wählen", c.getQualityAddProblem(one, false, "Pistolen"));
    assertNull(c.getQualityAddProblem(one, false, "Verhandlung"));
    add("Glaubwürdigkeit (eine Fertigkeit)", "Verhandlung");
    skill("Verhandlung").setRating(4);
    skill("Führung").setRating(4);
    assertEquals(5, c.getEffectiveSkillRating(skill("Verhandlung")));
    assertEquals(4, c.getEffectiveSkillRating(skill("Führung")));
  }

  /** RK S. 103: College-Abschluss +1 auf akademisches Wissen mit Wert, höchstens 6; andere Kategorien bleiben. */
  @Test
  void collegeRaisesAcademicKnowledgeUpToSix() {
    add("College-Abschluss", "");
    KnowledgeSkill chemistry = knowledge("Chemie", KnowledgeSkillCategory.ACADEMIC, 3);
    KnowledgeSkill history = knowledge("Geschichte", KnowledgeSkillCategory.ACADEMIC, 6);
    KnowledgeSkill none = knowledge("Biologie", KnowledgeSkillCategory.ACADEMIC, 0);
    KnowledgeSkill gangs = knowledge("Gangs", KnowledgeSkillCategory.STREET, 3);
    assertEquals(4, c.getEffectiveKnowledgeSkillRating(chemistry));
    assertEquals(6, c.getEffectiveKnowledgeSkillRating(history));
    assertEquals(0, c.getEffectiveKnowledgeSkillRating(none));
    assertEquals(3, c.getEffectiveKnowledgeSkillRating(gangs));
    assertTrue(c.getKnowledgeSkillDicePool(chemistry).orElseThrow().breakdown().contains("College-Abschluss +1"));
  }

  /** RK S. 103: Aufmerksamkeit für 10 GP gibt +2 Würfel auf Wahrnehmung, die Aufschlüsselung nennt die Gabe. */
  @Test
  void alertnessAddsPerceptionDice() {
    Skill perception = skill("Wahrnehmung");
    perception.setRating(3);
    int before = c.getSkillDicePool(perception).orElseThrow().dice();
    add("Aufmerksamkeit 2", "");
    var pool = c.getSkillDicePool(perception).orElseThrow();
    assertEquals(before + 2, pool.dice());
    assertTrue(pool.breakdown().contains("+ Gaben 2 (Aufmerksamkeit 2)"), pool.breakdown());
    assertEquals(3, c.getEffectiveSkillRating(perception));
  }

  /** RK S. 109: Analphabet begrenzt Computer auf 1, −4 Würfel; mit Computer 2 nicht wählbar. */
  @Test
  void illiterateCapsComputer() {
    QualityData illiterate = Objects.requireNonNull(QualityDataLoader.findByName("Analphabet"));
    skill("Computer").setRating(2);
    assertEquals("Computer hat bereits Stufe 2, erlaubt ist höchstens 1.",
        c.getQualityBlockReason(illiterate, false));
    skill("Computer").setRating(1);
    int before = c.getSkillDicePool(skill("Computer")).orElseThrow().dice();
    add("Analphabet", "");
    assertEquals(1, skill("Computer").getMaxRating());
    assertEquals(Math.max(0, before - 4), c.getSkillDicePool(skill("Computer")).orElseThrow().dice());
    assertTrue(c.getSkillDicePool(skill("Computer")).orElseThrow().breakdown().contains("− Gaben 4 (Analphabet)"));
  }

  /** GRW S. 91: die Steigerung kostet nach dem neuen modifizierten Wert. */
  @Test
  void careerCostUsesModifiedRating() {
    Skill infiltration = skill("Infiltration");
    infiltration.setRating(3);
    assertEquals(8, c.getSkillKarmaCost(infiltration));
    add("Katzenhaft", "");
    assertEquals(10, c.getSkillKarmaCost(infiltration));
    infiltration.setRating(1);
    assertEquals(6, c.getSkillKarmaCost(infiltration), "Stufe 2 mit Bonus: modifiziert 3");
    infiltration.setRating(0);
    assertEquals(4, c.getSkillKarmaCost(infiltration), "neue Fertigkeit");
  }

  @Test
  void knowledgeCareerCostUsesModifiedRating() {
    KnowledgeSkill chemistry = knowledge("Chemie", KnowledgeSkillCategory.ACADEMIC, 3);
    assertEquals(4, c.getKnowledgeSkillKarmaCost(chemistry));
    add("College-Abschluss", "");
    assertEquals(5, c.getKnowledgeSkillKarmaCost(chemistry));
    chemistry.setRating(5);
    assertEquals(6, c.getKnowledgeSkillKarmaCost(chemistry), "modifiziert höchstens 6");
  }

  @Test
  void catalogEntriesCarryTheirModifiers() {
    QualityData catlike = Objects.requireNonNull(QualityDataLoader.findByName("Katzenhaft"));
    assertEquals(2, catlike.modifiers().size());
    assertEquals(new QualityModifier(QualityModifierKind.SKILL_RATING, "Infiltration", 1),
        catlike.modifiers().getFirst());
    assertNotNull(QualityDataLoader.findByName("Natürlicher Athlet"));
    assertEquals("Einfluss",
        Objects.requireNonNull(QualityDataLoader.findByName("Glaubwürdigkeit (eine Fertigkeit)")).selectGroup());
  }

  /** Analphabet begrenzt Computer auf 1: die Gruppe Elektronik kann nicht auf 2 steigen, Grund nennt die Gabe. */
  @Test
  void illiterateBlocksElectronicsGroupBeyondOne() {
    add("Analphabet", "");
    c.raiseGroup("Elektronik");
    assertEquals(1, skill("Computer").getRating());
    assertEquals("Computer: höchstens 1 (Analphabet)", c.getGroupRaiseProblem("Elektronik"));
    c.setGmMode(true);
    assertEquals("Computer: höchstens 1 (Analphabet)", c.getGroupRaiseProblem("Elektronik"));
  }
}
