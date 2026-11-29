package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Abgleich mit der Übersicht „Neue Gaben“/„Neue Handicaps“ des Runner-Kompendiums (S. 129, am Seitenbild geprüft):
 * je Grundeintrag die Seiten und die möglichen GP. Bewusst nicht im Katalog: Mafiasoldat und Feind (Connections,
 * späteres Paket), Vendetta (verlangt Feind), Gelöscht und Pazifist (GRW-Eintrag bleibt).
 */
class QualityDataLoaderRkTableTest {

  private static final Map<String, Object[]> RK = Map.ofEntries(
      Map.entry("Abschluss einer Berufsfachschule", new Object[] {Set.of(102), Set.of(5)}),
      Map.entry("Adlerauge", new Object[] {Set.of(102), Set.of(5)}),
      // Übersicht nennt 5 GP, die Beschreibung S. 102 15 GP; die Beschreibung gilt (wie die englische Ausgabe).
      Map.entry("Adrenalinschub", new Object[] {Set.of(102), Set.of(15)}),
      Map.entry("Analytischer Geist", new Object[] {Set.of(102), Set.of(5)}),
      Map.entry("Angesehener Familienname", new Object[] {Set.of(102), Set.of(5)}),
      Map.entry("Aufmerksamkeit", new Object[] {Set.of(103), Set.of(5, 10)}),
      Map.entry("Berühmt", new Object[] {Set.of(103), Set.of(5, 10, 15)}),
      Map.entry("Blitzreflexe", new Object[] {Set.of(103), Set.of(15)}),
      Map.entry("College-Abschluss", new Object[] {Set.of(103), Set.of(5)}),
      Map.entry("Die Harte Schule des Lebens", new Object[] {Set.of(103), Set.of(5)}),
      Map.entry("Digitaler Doppelgänger", new Object[] {Set.of(103), Set.of(10)}),
      Map.entry("Entflohener Klon", new Object[] {Set.of(103), Set.of(5)}),
      Map.entry("Fahrtalent", new Object[] {Set.of(104), Set.of(5, 10)}),
      Map.entry("Geheime Identität", new Object[] {Set.of(104), Set.of(5, 10)}),
      Map.entry("Gesunder Menschenverstand", new Object[] {Set.of(104), Set.of(5)}),
      Map.entry("Glaubwürdigkeit", new Object[] {Set.of(104), Set.of(5, 20)}),
      Map.entry("Innere Uhr", new Object[] {Set.of(104), Set.of(5)}),
      Map.entry("Inspiriert", new Object[] {Set.of(104), Set.of(5)}),
      Map.entry("Katzenhaft", new Object[] {Set.of(106), Set.of(10)}),
      Map.entry("Knallhart", new Object[] {Set.of(106), Set.of(10, 20, 30)}),
      Map.entry("Nachtsicht", new Object[] {Set.of(106), Set.of(5)}),
      Map.entry("Natürlicher Athlet", new Object[] {Set.of(106), Set.of(10)}),
      Map.entry("Naturmensch", new Object[] {Set.of(107), Set.of(10)}),
      Map.entry("Orientierungssinn", new Object[] {Set.of(107), Set.of(5)}),
      Map.entry("Reiche Eltern", new Object[] {Set.of(107), Set.of(10)}),
      Map.entry("Schnelllesen", new Object[] {Set.of(107), Set.of(5)}),
      Map.entry("Schwarzmarktkanal", new Object[] {Set.of(107), Set.of(10)}),
      Map.entry("Sensei", new Object[] {Set.of(107), Set.of(5)}),
      Map.entry("Spezialausrüstung", new Object[] {Set.of(107), Set.of(5, 10, 15)}),
      Map.entry("Sprachtalent", new Object[] {Set.of(107), Set.of(5)}),
      Map.entry("Technisches Improvisationstalent", new Object[] {Set.of(107), Set.of(10)}),
      Map.entry("Treuhandfonds", new Object[] {Set.of(107), Set.of(10, 20)}),
      Map.entry("Verwechslung", new Object[] {Set.of(108), Set.of(10)}),
      Map.entry("Wasserratte", new Object[] {Set.of(108), Set.of(5)}),
      Map.entry("Zweisprachig", new Object[] {Set.of(108), Set.of(5)}),
      Map.entry("Albinismus", new Object[] {Set.of(108), Set.of(-10)}),
      Map.entry("Amnesie", new Object[] {Set.of(108, 109), Set.of(-10, -25)}),
      Map.entry("Analphabet", new Object[] {Set.of(109), Set.of(-10)}),
      Map.entry("Asthma", new Object[] {Set.of(109), Set.of(-15)}),
      Map.entry("Auffälliger Stil", new Object[] {Set.of(109), Set.of(-5, -10, -15, -20, -25, -30, -35)}),
      Map.entry("Böser Zwilling", new Object[] {Set.of(110), Set.of(-10)}),
      Map.entry("Computer-Analphabet", new Object[] {Set.of(110), Set.of(-5)}),
      Map.entry("Cortexbombe", new Object[] {Set.of(110), Set.of(-10)}),
      Map.entry("Dossier", new Object[] {Set.of(110), Set.of(-10)}),
      Map.entry("Dunkles Geheimnis", new Object[] {Set.of(110), Set.of(-5)}),
      Map.entry("Fester Job", new Object[] {Set.of(110), Set.of(-5, -10, -15)}),
      Map.entry("Flashbacks", new Object[] {Set.of(111), Set.of(-5, -10)}),
      Map.entry("Geborgte Zeit", new Object[] {Set.of(111), Set.of(-20)}),
      Map.entry("Geistige Behinderung", new Object[] {Set.of(111), Set.of(-10, -20, -30)}),
      Map.entry("Gesucht", new Object[] {Set.of(111), Set.of(-10)}),
      Map.entry("Judas", new Object[] {Set.of(111), Set.of(-10)}),
      Map.entry("Kalte Schulter", new Object[] {Set.of(111), Set.of(-10)}),
      Map.entry("Lügner", new Object[] {Set.of(111), Set.of(-5)}),
      Map.entry("Manisch-depressiv", new Object[] {Set.of(112), Set.of(-10)}),
      Map.entry("Markenzeichen", new Object[] {Set.of(112), Set.of(-10)}),
      Map.entry("Mysteriöses Implantat", new Object[] {Set.of(112), Set.of(-5, -10, -15, -20, -25)}),
      Map.entry("Nachtblindheit", new Object[] {Set.of(113), Set.of(-5)}),
      Map.entry("Paranoia", new Object[] {Set.of(113), Set.of(-10)}),
      Map.entry("Querschnittslähmung", new Object[] {Set.of(113), Set.of(-10, -15)}),
      Map.entry("Reduzierter Sinn", new Object[] {Set.of(114), Set.of(-5, -10, -15)}),
      Map.entry("Reizüberflutungs-Syndrom", new Object[] {Set.of(114), Set.of(-10)}),
      Map.entry("Schlechte Selbstbeherrschung", new Object[] {Set.of(114, 115), Set.of(-5, -10, -15)}),
      Map.entry("Schlechter Leumund", new Object[] {Set.of(115), Set.of(-5)}),
      Map.entry("Schwere Querschnittslähmung", new Object[] {Set.of(115), Set.of(-20)}),
      Map.entry("Spam-Opfer", new Object[] {Set.of(115), Set.of(-5)}),
      Map.entry("Unaufmerksamkeit", new Object[] {Set.of(115), Set.of(-5)}),
      Map.entry("Verpflichtung", new Object[] {Set.of(116), Set.of(-5, -10, -15)}),
      Map.entry("Verschuldet", new Object[] {Set.of(116), Set.of(-5, -10, -15, -20, -25, -30)}),
      Map.entry("Verschwundener Angehöriger", new Object[] {Set.of(116), Set.of(-5)}),
      Map.entry("Vorurteil", new Object[] {Set.of(116), Set.of(-5, -10, -15, -20, -25)}));

  @Test
  void runnerCompendiumQualitiesMatchTheOverview() {
    Map<String, Set<Integer>> bps = new TreeMap<>();
    Map<String, Set<Integer>> pages = new TreeMap<>();
    for (QualityData q : QualityDataLoader.getAllQualities().values()) {
      if (!"RC".equals(q.source())) {
        continue;
      }
      String base = baseName(q.name());
      assertTrue(RK.containsKey(base), "nicht in der RK-Übersicht: " + q.name());
      assertFalse(q.note().isEmpty(), "Kurzwirkung fehlt: " + q.name());
      assertFalse(q.rules().metatypeOnly(), q.name());
      bps.computeIfAbsent(base, _ -> new TreeSet<>()).add(q.bp());
      pages.computeIfAbsent(base, _ -> new TreeSet<>()).add(q.page());
    }
    assertEquals(RK.keySet(), bps.keySet());
    RK.forEach((name, expected) -> {
      assertEquals(new TreeSet<>((Set<?>) expected[0]), pages.get(name), name + " Seite");
      assertEquals(new TreeSet<>((Set<?>) expected[1]), bps.get(name), name + " GP");
    });
  }

  @Test
  void runnerCompendiumHasNoNameClashWithTheCoreBook() {
    assertEquals(121, QualityDataLoader.getAllQualities().values().stream()
        .filter(q -> "RC".equals(q.source())).count());
  }

  /** Grundname ohne Stufe („Knallhart 2“) und ohne Variante in Klammern („Vorurteil (allgemein, offen)“). */
  private static String baseName(String name) {
    return name.replaceAll(" \\(.*\\)$", "").replaceAll(" \\d$", "");
  }
}
