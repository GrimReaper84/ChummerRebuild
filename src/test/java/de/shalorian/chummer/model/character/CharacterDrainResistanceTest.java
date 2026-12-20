package de.shalorian.chummer.model.character;

import static de.shalorian.chummer.model.character.AdeptTestSupport.withGift;
import static de.shalorian.chummer.model.character.cyberware.ImplantTestSupport.add;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.magic.Tradition;
import de.shalorian.chummer.model.character.skill.DicePool;
import org.junit.jupiter.api.Test;

/** Würfel gegen Entzug: Willenskraft plus Attribut der Tradition (GRW S. 210). */
class CharacterDrainResistanceTest {

  private static Character mage(Tradition tradition) {
    Character c = withGift("Zauberer", 4);
    c.setTradition(tradition);
    c.getAttribute(AttributeType.WIL).setValue(4);
    c.getAttribute(AttributeType.LOG).setValue(3);
    c.getAttribute(AttributeType.CHA).setValue(5);
    return c;
  }

  @Test
  void hermeticResistsWithWillpowerAndLogic() {
    DicePool pool = mage(Tradition.HERMETIC).getDrainResistancePool();
    assertEquals(7, pool.dice());
    assertEquals("WIL 4 + LOG 3", pool.breakdown());
  }

  @Test
  void shamanicResistsWithWillpowerAndCharisma() {
    DicePool pool = mage(Tradition.SHAMANIC).getDrainResistancePool();
    assertEquals(9, pool.dice());
    assertEquals("WIL 4 + CHA 5", pool.breakdown());
  }

  @Test
  void augmentedLogicCounts() {
    Character c = mage(Tradition.HERMETIC);
    add(c, "Zerebralbooster", 1);
    assertEquals(4, c.getAugmentedAttributeValue(AttributeType.LOG));
    assertEquals(8, c.getDrainResistancePool().dice());
  }

  @Test
  void woundModifierDoesNotCount() {
    // Schadenswiderstandsproben ohne Verletzungsmodifikator (GRW S. 193)
    Character c = mage(Tradition.HERMETIC);
    c.setStunDamage(6);
    assertEquals(7, c.getDrainResistancePool().dice());
  }

  @Test
  void traditionNamesItsDrainAttribute() {
    assertEquals(AttributeType.LOG, Tradition.HERMETIC.getDrainAttribute());
    assertEquals(AttributeType.CHA, Tradition.SHAMANIC.getDrainAttribute());
  }
}
