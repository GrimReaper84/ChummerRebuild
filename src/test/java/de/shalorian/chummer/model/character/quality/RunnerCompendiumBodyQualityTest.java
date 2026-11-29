package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.cyberware.ImplantTestSupport;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.skill.KnowledgeSkill;
import de.shalorian.chummer.persistence.CharacterStore;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Blitzreflexe, Knallhart und Zweisprachig (RK S. 103, 106, 108). */
class RunnerCompendiumBodyQualityTest {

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

  /** Blitzreflexe: Reaktion +2, aber nicht neben einer anderen Reaktions- oder Initiativesteigerung. */
  @Test
  void lightningReflexesOnlyWithoutOtherBoost() {
    int reaction = c.getAttribute(AttributeType.REA).getValue();
    add("Blitzreflexe");
    assertEquals(reaction + 2, c.getAugmentedAttributeValue(AttributeType.REA));
    assertNull(c.getUnaugmentedReactionNote());
    ImplantTestSupport.add(c, "Reflexbooster", 1);
    assertEquals(0, c.getUnaugmentedReactionBonus());
    assertEquals(reaction + 1, c.getAugmentedAttributeValue(AttributeType.REA));
    assertNotNull(c.getUnaugmentedReactionNote());
    assertTrue(Objects.requireNonNull(c.getUnaugmentedReactionNote()).startsWith("Blitzreflexe wirkungslos"));
  }

  @Test
  void toughAddsPhysicalBoxesPerLevel() {
    int boxes = c.getPhysicalBoxes();
    add("Knallhart 3");
    assertEquals(boxes + 3, c.getPhysicalBoxes());
  }

  /** Zweisprachig erlaubt eine zweite Muttersprache; ohne die Gabe nur eine, beim Entfernen fällt sie weg. */
  @Test
  void bilingualAllowsSecondNativeLanguage() {
    c.setNativeLanguage("Deutsch");
    assertEquals(1, c.getMaxNativeLanguages());
    assertThrows(IllegalStateException.class, () -> c.setSecondNativeLanguage("Englisch"));
    CharacterQuality bilingual = add("Zweisprachig");
    assertEquals(2, c.getMaxNativeLanguages());
    c.setSecondNativeLanguage("Englisch");
    c.setNativeLanguage("Japanisch");
    assertEquals("Japanisch", Objects.requireNonNull(c.getNativeLanguage()).getName());
    KnowledgeSkill second = Objects.requireNonNull(c.getSecondNativeLanguage());
    assertEquals("Englisch", second.getName());
    assertTrue(second.isNativeLanguage());
    assertEquals(0, c.getKnowledgeSkillPointsUsed());
    assertTrue(c.getQualityRemovalConsequences(bilingual).contains("Zweite Muttersprache Englisch wird mit entfernt"));
    c.removeQuality(bilingual);
    assertNull(c.getSecondNativeLanguage());
    assertEquals("Japanisch", Objects.requireNonNull(c.getNativeLanguage()).getName());
  }

  /** Speichern und Laden erhält RK-Gaben samt Auswahl, ihre Wirkungen und die zweite Muttersprache. */
  @Test
  void runnerCompendiumQualitiesSurviveRoundTrip() {
    c.setNativeLanguage("Deutsch");
    add("Zweisprachig");
    c.setSecondNativeLanguage("Englisch");
    add("Knallhart 2");
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Glaubwürdigkeit (eine Fertigkeit)")), false,
        "Verhandlung");
    Objects.requireNonNull(c.getSkill("Verhandlung")).setRating(4);

    Character loaded = CharacterStore.restore(CharacterStore.snapshot(c));
    assertTrue(loaded.getRuleOptions().isBookEnabled("RC"));
    assertEquals(c.getPhysicalBoxes(), loaded.getPhysicalBoxes());
    assertEquals("Englisch", Objects.requireNonNull(loaded.getSecondNativeLanguage()).getName());
    assertEquals(5, loaded.getEffectiveSkillRating(Objects.requireNonNull(loaded.getSkill("Verhandlung"))));
  }
}
