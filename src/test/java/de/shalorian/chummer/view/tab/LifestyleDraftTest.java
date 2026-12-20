package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.model.character.lifestyle.LifestyleCategory.COMFORT;
import static de.shalorian.chummer.model.character.lifestyle.LifestyleCategory.ENTERTAINMENT;
import static de.shalorian.chummer.model.character.lifestyle.LifestyleCategory.NECESSITIES;
import static de.shalorian.chummer.model.character.lifestyle.LifestyleCategory.NEIGHBORHOOD;
import static de.shalorian.chummer.model.character.lifestyle.LifestyleCategory.SECURITY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleGrade;
import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityData;
import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityDataLoader;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Entwurf des erweiterten Lebensstils in der Karriere: ändert den Lebensstil nicht und rechnet mit den Beispielen des
 * Runner-Kompendiums (S. 160, 169).
 */
class LifestyleDraftTest {

  private Lifestyle lifestyle;
  private LifestyleDraft draft;

  /** S. 160, Mitzy: 1 + 3 + 3 + 2 + 3 = 12 LP = 3.200 ¥. */
  @BeforeEach
  void setUp() {
    lifestyle = new Lifestyle();
    lifestyle.setAdvanced(true);
    lifestyle.setGrade(COMFORT, LifestyleGrade.SQUATTER);
    lifestyle.setGrade(ENTERTAINMENT, LifestyleGrade.MIDDLE);
    lifestyle.setGrade(NECESSITIES, LifestyleGrade.MIDDLE);
    lifestyle.setGrade(NEIGHBORHOOD, LifestyleGrade.LOW);
    lifestyle.setGrade(SECURITY, LifestyleGrade.MIDDLE);
    draft = new LifestyleDraft(lifestyle);
  }

  private static LifestyleQualityData quality(String name) {
    return Objects.requireNonNull(LifestyleQualityDataLoader.findByName(name), name);
  }

  @Test
  void unchangedAfterCreation() {
    assertTrue(draft.isUnchanged());
    assertEquals(12, draft.points());
    assertEquals(3_200, draft.monthlyCost());
  }

  /**
   * S. 169, Turbo Bunny: Unterhaltung Unterschicht ergibt 11 LP, Feng Shui +5 und Ungeziefer −1 → 15 LP = 5.000 ¥.
   * Der Lebensstil selbst bleibt bei Mitzy.
   */
  @Test
  void turboBunnyOnlyInTheDraft() {
    draft.setGrade(ENTERTAINMENT, LifestyleGrade.LOW);
    draft.addQuality(quality("Feng Shui"));
    draft.addQuality(quality("Ungeziefer 1"));
    assertFalse(draft.isUnchanged());
    assertEquals(15, draft.points());
    assertEquals(5_000, draft.monthlyCost());
    assertEquals(LifestyleGrade.LOW, draft.grade(ENTERTAINMENT));
    assertEquals(LifestyleGrade.MIDDLE, lifestyle.getGrade(ENTERTAINMENT));
    assertEquals(12, lifestyle.getPoints());
    assertTrue(lifestyle.getQualities().isEmpty());
  }

  /** Zweimal dieselbe Gabe geht nicht; Entfernen stellt den Ausgangsstand her. */
  @Test
  void qualitiesFollowTheRulesOfTheLifestyle() {
    draft.addQuality(quality("Feng Shui"));
    assertEquals("Bereits gewählt", draft.qualityProblem(quality("Feng Shui")));
    assertThrows(IllegalArgumentException.class, () -> draft.addQuality(quality("Feng Shui")));
    draft.removeQuality(quality("Feng Shui"));
    assertNull(draft.qualityProblem(quality("Feng Shui")));
    assertTrue(draft.isUnchanged());
  }
}
