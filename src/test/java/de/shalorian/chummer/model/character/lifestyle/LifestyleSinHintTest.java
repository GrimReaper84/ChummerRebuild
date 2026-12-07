package de.shalorian.chummer.model.character.lifestyle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearDataLoader;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** SIN-Grenzen des Lebensstils (RK S. 168), nur als Hinweis. */
class LifestyleSinHintTest {

  private Character c;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
  }

  @Test
  void withoutSinAtMostSevenPoints() {
    c.getEquipment().getMainLifestyle().setLevel(LifestyleLevel.SQUATTER);
    assertEquals(List.of(), c.getLifestyleSinHints());
    c.getEquipment().getMainLifestyle().setLevel(LifestyleLevel.LOW);
    assertEquals(List.of("Ohne SIN höchstens 7 LP Lebensstil, gewählt 10 LP (RK S. 168)"), c.getLifestyleSinHints());
  }

  @Test
  void fakeSinLimitsCategories() {
    c.getEquipment().addGear(new Gear(Objects.requireNonNull(GearDataLoader.findByName("Gefälschte SIN")), 2, 1, "John Doe",
        null));
    Lifestyle lifestyle = c.getEquipment().getMainLifestyle();
    lifestyle.setLevel(LifestyleLevel.MIDDLE);
    lifestyle.setAdvanced(true);
    assertEquals(List.of(), c.getLifestyleSinHints());
    lifestyle.setGrade(LifestyleCategory.NEIGHBORHOOD, LifestyleGrade.HIGH);
    assertEquals(List.of("Mit gefälschter SIN (Stufe 2) Kategorien höchstens 3 LP: Wohngegend (RK S. 168)"),
        c.getLifestyleSinHints());
  }

  @Test
  void legalSinOrNoRunnerCompendiumHasNoHint() {
    c.getEquipment().getMainLifestyle().setLevel(LifestyleLevel.LUXURY);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("SIN-Mensch (normale SIN)")), false);
    assertEquals(List.of(), c.getLifestyleSinHints());
    Character core = new Character("GRW", MetatypeDataLoader.find("Mensch"));
    core.getEquipment().getMainLifestyle().setLevel(LifestyleLevel.LUXURY);
    assertEquals(List.of(), core.getLifestyleSinHints());
  }
}
