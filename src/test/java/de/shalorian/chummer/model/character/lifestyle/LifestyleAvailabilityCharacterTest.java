package de.shalorian.chummer.model.character.lifestyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.persistence.CharacterStore;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Verfügbarkeit des Lebensstils bei der Erschaffung und im Speicherstand (RK S. 167, ADR-081). */
class LifestyleAvailabilityCharacterTest {

  private static Character withHideout(int extraQualities) {
    Character c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
    Lifestyle hideout = c.getEquipment().getMainLifestyle();
    hideout.setAdvanced(true);
    for (LifestyleCategory category : LifestyleCategory.values()) {
      hideout.setGrade(category, LifestyleGrade.LOW);
    }
    hideout.setIllegal(true);
    hideout.addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Fluchttunnel")));
    hideout.addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Gut zu verteidigen")));
    if (extraQualities > 0) {
      hideout.addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Fluchtweg")));
    }
    return c;
  }

  /** 5 + 3 + 2 = 10 erlaubt; mit Fluchtweg 12 ebenso; über 12 blockiert der Abschluss. */
  @Test
  void creationLimitTwelve() {
    assertTrue(withHideout(0).getLifestyleAvailabilityProblems().isEmpty());
    Character twelve = withHideout(1);
    assertEquals(12, twelve.getEquipment().getMainLifestyle().getAvailability());
    assertTrue(twelve.getLifestyleAvailabilityProblems().isEmpty());
    twelve.getEquipment().getMainLifestyle()
        .addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Arbeitsraum")));
    assertEquals(1, twelve.getLifestyleAvailabilityProblems().size());
    assertTrue(twelve.getFinalizeProblems().stream().anyMatch(p -> p.contains("Verfügbarkeit 13")),
        twelve.getFinalizeProblems().toString());
  }

  /** Die Grenze 12 gilt nur bei der Erschaffung; in der Karriere meldet sie nichts. */
  @Test
  void noLimitInCareer() {
    Character c = withHideout(1);
    c.getEquipment().getMainLifestyle()
        .addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName("Arbeitsraum")));
    assertEquals(1, c.getLifestyleAvailabilityProblems().size());
    c.setCreated(true);
    assertTrue(c.getLifestyleAvailabilityProblems().isEmpty());
  }

  /** Der Schalter „nicht legal / ohne SIN“ übersteht Speichern und Laden. */
  @Test
  void illegalFlagRoundtrip() {
    Character c = withHideout(0);
    Character loaded = CharacterStore.restore(CharacterStore.snapshot(c));
    assertTrue(loaded.getEquipment().getMainLifestyle().isIllegal());
    assertEquals(10, loaded.getEquipment().getMainLifestyle().getAvailability());
  }
}
