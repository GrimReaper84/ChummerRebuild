package de.shalorian.chummer.model.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import de.shalorian.chummer.model.character.attribute.AttributeType;
import org.junit.jupiter.api.Test;

/** Blitzreflexe (RK S. 103) wirken nicht neben Gesteigertes körperliches Attribut auf Reaktion. */
class CharacterLightningReflexesAdeptTest {

  @Test
  void improvedReactionCancelsLightningReflexes() {
    Character c = AdeptTestSupport.withGift("Adept", 3);
    c.getRuleOptions().setBookEnabled("RC", true);
    c.addQuality(AdeptTestSupport.quality("Blitzreflexe"), false);
    int reaction = c.getAttribute(AttributeType.REA).getValue();
    assertEquals(reaction + 2, c.getAugmentedAttributeValue(AttributeType.REA));
    AdeptTestSupport.buy(c, "Gesteigertes körperliches Attribut", "REA", 1);
    assertEquals(0, c.getUnaugmentedReactionBonus());
    assertEquals(reaction + 1, c.getAugmentedAttributeValue(AttributeType.REA));
    assertNotNull(c.getUnaugmentedReactionNote());
  }
}
