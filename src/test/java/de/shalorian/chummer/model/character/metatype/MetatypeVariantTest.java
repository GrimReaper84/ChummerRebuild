package de.shalorian.chummer.model.character.metatype;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.quality.QualitySource;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Metavarianten des Runner-Kompendiums (RK S. 75–77, am Seitenbild geprüft) und die Grundmetatypen (GRW S. 105). */
class MetatypeVariantTest {

  /** Variante → Grundmetatyp, GP, Seite, Anzahl angeborener Qualities. */
  private static final Map<String, Object[]> VARIANTS = Map.ofEntries(
      Map.entry("Nartaki", new Object[] {"Mensch", 25, 75, 2}),
      Map.entry("Gnom", new Object[] {"Zwerg", 25, 75, 3}),
      Map.entry("Haruman", new Object[] {"Zwerg", 50, 75, 5}),
      Map.entry("Koborokuru", new Object[] {"Zwerg", 35, 75, 3}),
      Map.entry("Menehune", new Object[] {"Zwerg", 25, 75, 2}),
      Map.entry("Dryade", new Object[] {"Elf", 45, 75, 3}),
      Map.entry("Nächtlicher", new Object[] {"Elf", 35, 76, 5}),
      Map.entry("Wakyambi", new Object[] {"Elf", 35, 76, 3}),
      Map.entry("Xapiri Thëpë", new Object[] {"Elf", 40, 76, 4}),
      Map.entry("Hobgoblin", new Object[] {"Ork", 20, 76, 3}),
      Map.entry("Oger", new Object[] {"Ork", 20, 76, 2}),
      Map.entry("Oni", new Object[] {"Ork", 25, 76, 2}),
      Map.entry("Satyr", new Object[] {"Ork", 25, 76, 2}),
      Map.entry("Fomori", new Object[] {"Troll", 45, 76, 3}),
      Map.entry("Minotaurus", new Object[] {"Troll", 45, 76, 3}),
      Map.entry("Riese", new Object[] {"Troll", 40, 77, 2}),
      Map.entry("Zyklop", new Object[] {"Troll", 45, 77, 2}));

  @Test
  void baseMetatypesComeFromTheCoreBook() {
    List<MetatypeData> bases = MetatypeDataLoader.getAllMetatypes().stream().filter(m -> !m.isVariant()).toList();
    assertEquals(List.of("Mensch", "Elf", "Zwerg", "Ork", "Troll"), bases.stream().map(MetatypeData::name).toList());
    bases.forEach(m -> {
      assertEquals("SR4", m.source(), m.name());
      assertEquals(105, m.page(), m.name());
    });
  }

  /** Eine Variante teilt Spannen, Edge und Bewegung mit dem Grundmetatyp (RK S. 74) und hat eigene GP. */
  @Test
  void variantsMatchTheBookAndInheritFromTheirBase() {
    List<MetatypeData> variants = MetatypeDataLoader.getAllMetatypes().stream().filter(MetatypeData::isVariant).toList();
    assertEquals(VARIANTS.keySet(), variants.stream().map(MetatypeData::name).collect(
        java.util.stream.Collectors.toSet()));
    for (MetatypeData v : variants) {
      Object[] expected = VARIANTS.get(v.name());
      MetatypeData base = MetatypeDataLoader.find((String) expected[0]);
      assertEquals(base.name(), v.baseName(), v.name());
      assertEquals(expected[1], v.bpCost(), v.name());
      assertEquals("RC", v.source(), v.name());
      assertEquals(expected[2], v.page(), v.name());
      assertEquals(expected[3], v.qualities().size(), v.name());
      assertEquals(base.ranges(), v.ranges(), v.name());
      assertEquals(base.edgeRange(), v.edgeRange(), v.name());
      assertEquals(base.movement(), v.movement(), v.name());
    }
  }

  /** Jede angeborene Quality steht im Katalog und kommt als Metatyp-Quality mit ihrer Auswahl zum Charakter. */
  @Test
  void everyMetatypeQualityExistsAndKeepsItsChoice() {
    for (MetatypeData m : MetatypeDataLoader.getAllMetatypes()) {
      Character c = new Character("Test", m);
      long granted = c.getQualities().stream().filter(q -> q.source() == QualitySource.METATYPE).count();
      assertEquals(m.qualities().size(), granted, m.name());
    }
    Character haruman = new Character("Test", MetatypeDataLoader.find("Haruman"));
    assertTrue(haruman.getQualities().stream()
        .anyMatch(q -> q.data().name().equals("Metagenetische Verbesserung") && q.choice().equals("AGI")));
    assertFalse(haruman.getQualities().stream().anyMatch(q -> q.source() == QualitySource.SELECTED));
  }

  /** Angeborene Fähigkeiten laut RK S. 75–77 (Name und Auswahl), nicht nur ihre Anzahl. */
  @Test
  void variantAbilitiesMatchTheBook() {
    Map<String, List<String>> expected = Map.ofEntries(
        Map.entry("Nartaki", List.of("Auffällige Hautpigmentierung", "Shiva-Arme 1")),
        Map.entry("Gnom", List.of("Arkaner Blitzableiter", "Infrarotsicht", "Neotenie")),
        Map.entry("Haruman", List.of("Affenfüße", "Funktionaler Schwanz (Greifschwanz)",
            "Metagenetische Verbesserung [AGI]", "Restlichtverstärkung", "Ungewöhnliches Haar [Körperbehaarung]")),
        Map.entry("Koborokuru", List.of("Infrarotsicht", "Schnelligkeit", "Ungewöhnliches Haar [Körperbehaarung]")),
        Map.entry("Menehune", List.of("Infrarotsicht", "Unterwassersicht")),
        Map.entry("Dryade", List.of("Glamour", "Restlichtverstärkung", "Symbiose")),
        Map.entry("Nächtlicher", List.of("Allergie (Gewöhnlich, Leicht) [Sonnenlicht]", "Hellhörig", "Nachtaktiv",
            "Restlichtverstärkung", "Ungewöhnliches Haar [Farbiges Fell]")),
        Map.entry("Wakyambi", List.of("Restlichtverstärkung", "Schnelligkeit", "Verlängerte Gliedmaßen")),
        Map.entry("Xapiri Thëpë", List.of("Allergie (Gewöhnlich, Leicht) [Schadstoff nach Wahl]",
            "Allergie (Gewöhnlich, Leicht) [Zweiter Schadstoff nach Wahl]", "Photometabolismus",
            "Restlichtverstärkung")),
        Map.entry("Hobgoblin", List.of("Fangzähne", "Restlichtverstärkung", "Schlechte Selbstbeherrschung (Rachsucht)")),
        Map.entry("Oger", List.of("Ogermagen", "Restlichtverstärkung")),
        Map.entry("Oni", List.of("Auffällige Hautpigmentierung", "Restlichtverstärkung")),
        Map.entry("Satyr", List.of("Restlichtverstärkung", "Satyrbeine")),
        Map.entry("Fomori", List.of("Arkaner Blitzableiter", "Infrarotsicht", "Metagenetische Verbesserung [BOD]")),
        Map.entry("Minotaurus", List.of("Infrarotsicht", "Metagenetische Verbesserung [BOD]", "Spitze Hörner")),
        Map.entry("Riese", List.of("Hautveränderung (Borkenhaut)", "Infrarotsicht")),
        Map.entry("Zyklop", List.of("Metagenetische Verbesserung [STR]", "Zyklopenauge")));
    expected.forEach((name, abilities) -> assertEquals(abilities, MetatypeDataLoader.find(name).qualities().stream()
        .map(q -> q.choice().isEmpty() ? q.name() : q.name() + " [" + q.choice() + "]").toList(), name));
  }

  /** Die Auswahl einer angeborenen Quality passt zu ihrer Auswahlart (Attribut-Kürzel, Text, sonst leer). */
  @Test
  void metatypeQualityChoicesFitTheirSelection() {
    for (MetatypeData m : MetatypeDataLoader.getAllMetatypes()) {
      for (MetatypeQuality q : m.qualities()) {
        var data = java.util.Objects.requireNonNull(
            de.shalorian.chummer.model.character.quality.QualityDataLoader.findByName(q.name()));
        switch (data.selection()) {
          case NONE -> assertEquals("", q.choice(), m.name() + ": " + q.name());
          case ATTRIBUTE -> AttributeType.valueOf(q.choice());
          case TEXT -> assertFalse(q.choice().isBlank(), m.name() + ": " + q.name());
          default -> throw new AssertionError("unerwartete Auswahlart bei " + q.name());
        }
      }
    }
  }
}
