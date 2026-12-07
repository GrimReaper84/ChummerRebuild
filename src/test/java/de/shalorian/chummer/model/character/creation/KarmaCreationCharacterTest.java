package de.shalorian.chummer.model.character.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.magic.SpellDataLoader;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.QualityData;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import de.shalorian.chummer.model.character.skill.KnowledgeSkill;
import de.shalorian.chummer.model.character.skill.KnowledgeSkillCategory;
import de.shalorian.chummer.model.character.skill.Skill;
import de.shalorian.chummer.persistence.CharacterStore;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Karma-Erschaffung am Charakter (RK S. 44–47, Plan Karma-Erschaffung). */
class KarmaCreationCharacterTest {

  private static Character karma(int startKarma) {
    Character c = new Character("Test", MetatypeDataLoader.find("Mensch"), CreationMethod.KARMA, startKarma);
    c.getRuleOptions().setBookEnabled("RC", true);
    return c;
  }

  private static QualityData quality(String name) {
    return Objects.requireNonNull(QualityDataLoader.findByName(name), name);
  }

  private static KnowledgeSkill knowledge(Character c, String name, int rating) {
    c.addKnowledgeSkill(name, KnowledgeSkillCategory.ACADEMIC);
    KnowledgeSkill skill = c.getKnowledgeSkills().getLast();
    skill.setRating(rating);
    return skill;
  }

  @Test
  void newCharacterHasWholeBudget() {
    Character c = karma(750);
    assertTrue(c.isKarmaCreation());
    assertEquals(750, c.getCreationPointBudget());
    assertEquals(0, c.getSpentCreationPoints());
    assertEquals(750, c.getRemainingCreationPoints());
  }

  /** RK S. 45/46: jeder Bereich nach der Steigerungstabelle, zusammen von 750 abgezogen. */
  @Test
  void spentKarmaAddsUpAllAreas() {
    Character c = karma(750);
    c.getAttribute(AttributeType.STR).setValue(3); // 10 + 15
    c.getEdge().setValue(3); // Mensch ab 2: 15
    Skill dodge = Objects.requireNonNull(c.getSkill("Ausweichen"));
    dodge.setRating(4); // 4 + 2 × (2 + 3 + 4) = 22
    c.setSkillSpecialization(dodge, "Nahkampf"); // 2
    c.raiseGroup("Nahkampf");
    c.raiseGroup("Nahkampf");
    c.raiseGroup("Nahkampf"); // 35
    c.setNativeLanguage("Englisch"); // kostenlos
    knowledge(c, "Botanik", 3); // 2 + 2 + 3 = 7
    c.addQuality(quality("Zauberer"), false); // 15 GP → 30
    c.addQuality(quality("SIN-Mensch (normale SIN)"), false); // −5 GP → −10
    c.addContact("Barkeeper", null);
    Contact contact = c.getContacts().getLast();
    contact.setConnection(4);
    contact.setLoyalty(4); // (4 + 4) × 2 = 16
    c.addSpell(SpellDataLoader.getAllSpells().values().iterator().next()); // 5
    c.setNuyenBP(10); // 10 Karma = 25.000 ¥

    assertEquals(40, c.getAttributeKarmaAtCreation());
    assertEquals(22 + 2 + 35, c.getSkillKarmaAtCreation());
    assertEquals(7, c.getKnowledgeSkillKarmaAtCreation());
    assertEquals(40 + 59 + 7 + 20 + 16 + 5 + 10, c.getSpentCreationPoints());
    assertEquals(25_000, c.getResourceNuyen());
  }

  /** RK S. 45: Der Metatyp kostet Karma in Höhe seiner GP (Elf 30). */
  @Test
  void metatypeCostsItsGp() {
    Character elf = new Character("Elf", MetatypeDataLoader.find("Elf"), CreationMethod.KARMA, 750);
    assertEquals(30, elf.getSpentCreationPoints());
    assertEquals(375 + 60, elf.getAttributeKarmaCap());
  }

  /** RK S. 45: Attribute samt Edge höchstens halbes Startkarma (100 → 50). */
  @Test
  void attributeCapIncludesSpecialAttributes() {
    Character c = karma(100);
    c.getAttribute(AttributeType.STR).setValue(4); // 10 + 15 + 20 = 45
    // KON 1 → 2 kostet 10, zusammen 55 > 50
    assertEquals("Höchstens 50 Karma für Attribute (RK S. 45)", c.getAttributeRaiseProblem(AttributeType.BOD));
    assertNull(c.getAttributeKarmaCapProblem(5));
    c.getEdge().setValue(3); // Edge 2 → 3 zählt mit: + 15 = 60
    assertTrue(c.getFinalizeProblems().contains("Attribute: 60 von höchstens 50 Karma (RK S. 45)."));
  }

  @Test
  void shortfallNamesKarma() {
    Character c = karma(100);
    assertEquals("Nicht genug Karma (200 nötig, 100 übrig)", c.getCreationShortfallProblem(200));
    assertNull(c.getCreationShortfallProblem(100));
  }

  /** RK S. 45: höchstens 100 Karma in Nuyen, mit Reiche Eltern 120; 1 Karma = 2.500 ¥. */
  @Test
  void resourcesLimit() {
    Character c = karma(750);
    assertEquals(100, c.getMaxNuyenBp());
    c.setNuyenBP(100);
    assertEquals(250_000, c.getResourceNuyen());
    assertThrows(IllegalArgumentException.class, () -> c.setNuyenBP(101));
    c.addQuality(quality("Reiche Eltern"), false);
    assertEquals(120, c.getMaxNuyenBp());
  }

  /** RK S. 45: Gaben höchstens 70 Karma (intern 35 GP). */
  @Test
  void qualityLimitInKarma() {
    Character c = karma(750);
    assertEquals("70 Karma", c.qualityPointsText(Character.MAX_POSITIVE_QUALITY_BP));
  }

  /** RK S. 45: nur die Muttersprache ist kostenlos; freie Wissenspunkte nur mit Regel-Einstellung. */
  @Test
  void freeKnowledgePointsOnlyWithOption() {
    Character c = karma(750);
    c.getAttribute(AttributeType.INT).setValue(3);
    c.getAttribute(AttributeType.LOG).setValue(3); // Pool 18
    KnowledgeSkill botany = knowledge(c, "Botanik", 3);
    botany.setSpecialization("Sammeln");
    assertEquals(9, c.getKnowledgeSkillKarmaAtCreation());
    c.getRuleOptions().setFreeKnowledgeAtKarmaCreation(true);
    assertEquals(2, c.getKnowledgeSkillKarmaAtCreation(), "Stufen frei, Spezialisierung bezahlt");
  }

  /** Freie Punkte decken die billigsten Stufen zuerst (alle Stufen 1, dann 2 …), wie das alte Chummer. */
  @Test
  void freeKnowledgePointsCoverCheapestSteps() {
    Character c = karma(750);
    c.getRuleOptions().setFreeKnowledgeAtKarmaCreation(true);
    c.getAttribute(AttributeType.INT).setValue(1);
    c.getAttribute(AttributeType.LOG).setValue(1); // Pool 6
    knowledge(c, "Botanik", 4);
    knowledge(c, "Astronomie", 4);
    // Stufen 1–3 beider (6 Punkte) frei, bezahlt nur die beiden Stufen 4
    assertEquals(8, c.getKnowledgeSkillKarmaAtCreation());
  }

  /** RK S. 46: höchstens 5 Restkarma als Startkarma, Startkapital wie GRW S. 114. */
  @Test
  void finalizeCarriesAtMostFiveKarma() {
    Character c = karma(100);
    c.getAttribute(AttributeType.STR).setValue(4); // 45 → Rest 55
    assertEquals(5, c.getCarriedOverKarma());
    c.finalizeCreation(1);
    assertEquals(5, c.getKarmaTotal());
    assertEquals("Startkarma (Rest der Karma-Erschaffung)", c.getKarmaLog().getFirst().description());
    assertEquals(1, c.getNuyenLog().size());
  }

  /** RK S. 46: Restkarma unter 5 geht ganz ins Spiel. */
  @Test
  void finalizeCarriesSmallRestCompletely() {
    Character c = karma(100);
    c.setNuyenBP(97);
    assertEquals(3, c.getCarriedOverKarma());
    c.finalizeCreation(1);
    assertEquals(3, c.getKarmaTotal());
  }

  /** RK S. 47, Sacnoth: Astronomie 3 = 7, Druidisches Wissen 4 = 11, Zeichensprache 4 mit Spezialisierung = 13. */
  @Test
  void knowledgeLikeExample() {
    Character c = karma(750);
    knowledge(c, "Astronomie", 3);
    assertEquals(7, c.getKnowledgeSkillKarmaAtCreation());
    knowledge(c, "Druidisches Wissen", 4);
    assertEquals(7 + 11, c.getKnowledgeSkillKarmaAtCreation());
    knowledge(c, "Französische Zeichensprache", 4).setSpecialization("Slang");
    assertEquals(7 + 11 + 13, c.getKnowledgeSkillKarmaAtCreation());
  }

  /**
   * RK S. 45: rassische Gaben zählen nicht gegen die 70 Karma; der Wechselbalg-Rahmen (RK S. 77) bleibt außerhalb, wie bei
   * BP (ADR-075). Klasse II mit 20 GP metagenetischen Gaben und 25 GP anderen Gaben: 35 GP = 70 Karma erlaubt.
   */
  @Test
  void racialQualitiesOutsideLimit() {
    Character c = karma(750);
    for (String name : List.of("Wechselbalg (Klasse II)", "Glamour", "Hellhörig", "Zauberer", "Analytischer Geist",
        "Adlerauge")) {
      c.addQuality(quality(name), false);
    }
    assertEquals(35, c.getPositiveQualityBP());
    assertEquals("Höchstens 70 Karma für Gaben bei der Erschaffung",
        c.getQualityBlockReason(quality("Innere Uhr"), false));
    assertTrue(c.getQualityProblems().stream().noneMatch(p -> p.contains("Gaben")));
  }

  /** Nach dem Abschluss zeigt auch ein Karma-Charakter GP wie bisher als BP. */
  @Test
  void qualityPointsAfterCreation() {
    Character c = karma(750);
    assertEquals("10 Karma", c.qualityPointsText(5));
    c.finalizeCreation(1);
    assertEquals("5 BP", c.qualityPointsText(5));
  }

  /** Entfernen von Reiche Eltern nennt die Ressourcen in Karma. */
  @Test
  void richParentsRemovalInKarma() {
    Character c = karma(750);
    c.addQuality(quality("Reiche Eltern"), false);
    c.setNuyenBP(120);
    assertTrue(c.getQualityRemovalConsequences(c.getSelectedQualities().getLast())
        .contains("Ressourcen 120 → 100 Karma"));
  }

  @Test
  void bpCharacterCarriesNoKarma() {
    Character c = new Character("BP", MetatypeDataLoader.find("Mensch"));
    assertFalse(c.isKarmaCreation());
    assertEquals(0, c.getCarriedOverKarma());
    c.finalizeCreation(1);
    assertEquals(0, c.getKarmaTotal());
  }

  /** ADR-070: Was im Spielleiter-Modus dazukommt, kostet danach kein Karma. */
  @Test
  void gmAllowanceInKarma() {
    Character c = karma(750);
    c.setGmMode(true);
    c.addContact("Freund", null);
    c.getContacts().getLast().setConnection(3);
    c.setGmMode(false);
    assertEquals(750, c.getRemainingCreationPoints());
  }

  /** ADR-061: Ohne Runner-Kompendium meldet ein Karma-Charakter das abgeschaltete Regelwerk. */
  @Test
  void disabledBookIsReported() {
    Character c = karma(750);
    c.getRuleOptions().setBookEnabled("RC", false);
    assertEquals(List.of("RC"), List.copyOf(c.getSourcesFromDisabledBooks()));
  }

  @Test
  void startKarmaRange() {
    Character c = karma(750);
    c.setStartKarma(1_000);
    assertEquals(1_000, c.getCreationPointBudget());
    assertThrows(IllegalArgumentException.class, () -> c.setStartKarma(StartKarma.MAX + 1));
    assertThrows(IllegalStateException.class,
        () -> new Character("BP", MetatypeDataLoader.find("Mensch")).setStartKarma(500));
  }

  @Test
  void roundTrip() {
    Character c = karma(600);
    c.getRuleOptions().setFreeKnowledgeAtKarmaCreation(true);
    c.setNuyenBP(80);
    Character loaded = CharacterStore.restore(CharacterStore.snapshot(c));
    assertEquals(CreationMethod.KARMA, loaded.getCreationMethod());
    assertEquals(600, loaded.getStartKarma());
    assertEquals(80, loaded.getNuyenBP());
    assertTrue(loaded.getRuleOptions().isFreeKnowledgeAtKarmaCreation());
  }

  @Test
  void oldFileIsBp() {
    Character loaded = CharacterStore.restore(CharacterStore.snapshot(
        new Character("Alt", MetatypeDataLoader.find("Mensch"))));
    assertEquals(CreationMethod.BP, loaded.getCreationMethod());
    assertEquals(0, loaded.getStartKarma());
  }
}
