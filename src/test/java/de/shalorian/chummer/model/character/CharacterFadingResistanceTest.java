package de.shalorian.chummer.model.character;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import de.shalorian.chummer.model.character.skill.DicePool;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Würfel gegen Schwund: Willenskraft plus Resonanz (GRW S. 283). */
class CharacterFadingResistanceTest {

  private static Character technomancer(int willpower, int resonance) {
    Character c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Technomancer")), false);
    c.getAttribute(AttributeType.WIL).setValue(willpower);
    Objects.requireNonNull(c.getMagicOrResonance()).setValue(resonance);
    return c;
  }

  @Test
  void rulebookExampleNetcat() {
    // GRW S. 283: Willenskraft 4 + Resonanz 5 = 9 Würfel
    DicePool pool = technomancer(4, 5).getFadingResistancePool();
    assertEquals(9, pool.dice());
    assertEquals("WIL 4 + RES 5", pool.breakdown());
  }

  @Test
  void withoutResonanceOnlyWillpower() {
    Character c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getAttribute(AttributeType.WIL).setValue(3);
    DicePool pool = c.getFadingResistancePool();
    assertEquals(3, pool.dice());
    assertEquals("WIL 3 + RES 0", pool.breakdown());
  }

  @Test
  void essenceLossLowersResonance() {
    Character c = technomancer(4, 5);
    c.getEquipment().addCyberware(AdeptTestSupport.cyberware("1"));
    assertEquals(4, c.getEffectiveMagicOrResonanceValue());
    assertEquals(8, c.getFadingResistancePool().dice());
  }

  @Test
  void woundModifierDoesNotCount() {
    // Schadenswiderstandsproben ohne Verletzungsmodifikator (GRW S. 193)
    Character c = technomancer(4, 5);
    c.setStunDamage(6);
    assertEquals(9, c.getFadingResistancePool().dice());
  }
}
