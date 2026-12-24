package de.shalorian.chummer.view.tab;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.shalorian.chummer.model.character.skill.DicePool;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Text und Tooltip eines Würfelpools, wie Fertigkeitszeilen und Waffendetail sie zeigen. */
class DicePoolLabelTest {

  private static final Optional<DicePool> POOL = Optional.of(new DicePool(8, "Pistolen 4 + Geschicklichkeit 4"));

  @Test
  void plainPool() {
    assertEquals("8", DicePoolLabel.text(POOL, null));
    assertEquals("Pistolen 4 + Geschicklichkeit 4", DicePoolLabel.tooltip(POOL, null));
  }

  @Test
  void specializationAddsTwoDice() {
    assertEquals("8 (10)", DicePoolLabel.text(POOL, "Revolver"));
    assertEquals("Pistolen 4 + Geschicklichkeit 4\n10 im Spezialgebiet Revolver",
        DicePoolLabel.tooltip(POOL, "Revolver"));
  }

  @Test
  void noTestPossible() {
    assertEquals("–", DicePoolLabel.text(Optional.empty(), null));
    assertEquals("Keine Probe möglich", DicePoolLabel.tooltip(Optional.empty(), null));
  }
}
