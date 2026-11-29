package de.shalorian.chummer.model.character.lifestyle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Lebensstilgaben und -handicaps (RK S. 169–173, am Seitenbild geprüft; Anzahl wie im C#-Original). */
class LifestyleQualityDataLoaderTest {

  @Test
  void catalogMatchesThePages() {
    Collection<LifestyleQualityData> all = LifestyleQualityDataLoader.getAll().values();
    assertEquals(31, all.stream().filter(q -> q.points() > 0).count());
    assertEquals(37, all.stream().filter(q -> q.points() < 0).count());
    for (LifestyleQualityData q : all) {
      assertEquals("RC", q.source(), q.name());
      assertTrue(q.page() >= 169 && q.page() <= 173, q.name());
      assertFalse(q.note().isEmpty(), q.name());
    }
  }

  @Test
  void selectedValues() {
    assertEquals(5, find("Feng Shui").points());
    assertEquals(-4, find("Spukhaus").points());
    assertEquals(-3, find("Haushaltsgremlins 2").points());
    assertEquals(-2, find("Kulanter Vermieter").arrearsDice());
    assertEquals(2, find("Schießwütiger Vermieter").arrearsDice());
    assertEquals("Privatsphäre (Astral)", find("Privatsphäre (Astral) 3").group());
    assertTrue(find("Keine Nachbarn").excludes().contains("Neugierige Nachbarn"));
    find("Keine Nachbarn").excludes().forEach(n -> assertNotNull(LifestyleQualityDataLoader.findByName(n), n));
  }

  private static LifestyleQualityData find(String name) {
    return Objects.requireNonNull(LifestyleQualityDataLoader.findByName(name), name);
  }
}
