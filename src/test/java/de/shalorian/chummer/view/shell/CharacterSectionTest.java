package de.shalorian.chummer.view.shell;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Bereiche und Gruppen der Seitenleiste wie in den Vorlagen des Designsystems. */
class CharacterSectionTest {

  private static List<String> titles(SectionGroup group) {
    return CharacterSection.of(group).stream().map(CharacterSection::getTitle).toList();
  }

  @Test
  void characterGroupStartsWithStatus() {
    assertEquals(List.of("Status", "Biografie", "Attribute", "Fertigkeiten", "Gaben & Handicaps", "Kontakte & Ruf",
        "Lebensstil"),
        titles(SectionGroup.CHARACTER));
  }

  @Test
  void otherGroupsInOrder() {
    assertEquals(List.of("Magie", "Adeptenkräfte", "Initiation", "Technomancer", "Wandlung"),
        titles(SectionGroup.MAGIC_RESONANCE));
    assertEquals(List.of("Cyber- & Bioware", "Waffen", "Rüstung", "Ausrüstung", "Fahrzeuge & Drohnen"),
        titles(SectionGroup.EQUIPMENT));
    assertEquals(List.of("Cheat-Sheet", "Protokoll"), titles(SectionGroup.TOOLS));
  }

  @Test
  void everySectionBelongsToExactlyOneGroup() {
    long grouped = Arrays.stream(SectionGroup.values()).mapToLong(g -> CharacterSection.of(g).size()).sum();
    assertEquals(CharacterSection.values().length, grouped);
  }

  @Test
  void defaultIsAttributes() {
    assertEquals(CharacterSection.ATTRIBUTES, CharacterSection.DEFAULT);
  }
}
