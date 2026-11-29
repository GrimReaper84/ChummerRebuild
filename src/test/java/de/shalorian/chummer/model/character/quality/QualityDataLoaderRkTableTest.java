package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * Abgleich mit der Übersicht „Neue Gaben“/„Neue Handicaps“ des Runner-Kompendiums (S. 129, am Seitenbild geprüft):
 * je Grundeintrag die Seiten und die möglichen GP. Bewusst nicht im Katalog: Feind (ergibt sich aus der Liste der
 * Feinde, ADR-076), Gelöscht und Pazifist (GRW-Eintrag bleibt).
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
      Map.entry("Mafiasoldat", new Object[] {Set.of(106), Set.of(10)}),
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
      Map.entry("Vendetta", new Object[] {Set.of(115), Set.of(-5)}),
      Map.entry("Verschuldet", new Object[] {Set.of(116), Set.of(-5, -10, -15, -20, -25, -30)}),
      Map.entry("Verschwundener Angehöriger", new Object[] {Set.of(116), Set.of(-5)}),
      Map.entry("Vorurteil", new Object[] {Set.of(116), Set.of(-5, -10, -15, -20, -25)}));

  private static final Map<String, Object[]> METAGENETIC = Map.ofEntries(
      Map.entry("Abwehrsekret", new Object[] {Set.of(118), Set.of(5)}),
      Map.entry("Affenfüße", new Object[] {Set.of(118), Set.of(5)}),
      Map.entry("Arkaner Blitzableiter", new Object[] {Set.of(118), Set.of(25)}),
      Map.entry("Ätzender Speichel", new Object[] {Set.of(118), Set.of(10)}),
      Map.entry("Beuteltiertasche", new Object[] {Set.of(118), Set.of(5)}),
      Map.entry("Biosonar", new Object[] {Set.of(118), Set.of(25)}),
      Map.entry("Böse Ausstrahlung", new Object[] {Set.of(118), Set.of(5)}),
      Map.entry("Dermalablagerungen", new Object[] {Set.of(118), Set.of(10)}),
      Map.entry("Elektrosinn", new Object[] {Set.of(118), Set.of(10)}),
      Map.entry("Erweitertes Gehörspektrum", new Object[] {Set.of(118), Set.of(5)}),
      Map.entry("Fangzähne", new Object[] {Set.of(119), Set.of(5)}),
      Map.entry("Froschzunge", new Object[] {Set.of(119), Set.of(10)}),
      Map.entry("Funktionaler Schwanz", new Object[] {Set.of(119), Set.of(5, 10)}),
      Map.entry("Geckohände", new Object[] {Set.of(119), Set.of(10)}),
      Map.entry("Glamour", new Object[] {Set.of(119), Set.of(15)}),
      Map.entry("Gleichgewichtsrezeptor", new Object[] {Set.of(119), Set.of(5)}),
      Map.entry("Hautveränderung", new Object[] {Set.of(119), Set.of(5, 10, 15)}),
      Map.entry("Hellhörig", new Object[] {Set.of(120), Set.of(5)}),
      Map.entry("Infrarotsicht", new Object[] {Set.of(120), Set.of(5)}),
      Map.entry("Jacobson-Organ", new Object[] {Set.of(120), Set.of(10)}),
      Map.entry("Kiemen", new Object[] {Set.of(120), Set.of(5)}),
      Map.entry("Klauen", new Object[] {Set.of(120), Set.of(5, 10)}),
      Map.entry("Klimaanpassung", new Object[] {Set.of(120), Set.of(10)}),
      Map.entry("Knochenlanzen", new Object[] {Set.of(120), Set.of(5)}),
      Map.entry("Magnetsinn", new Object[] {Set.of(121), Set.of(5)}),
      Map.entry("Metagenetische Verbesserung", new Object[] {Set.of(121), Set.of(20)}),
      Map.entry("Metamenschliche Merkmale", new Object[] {Set.of(121), Set.of(5)}),
      Map.entry("Natürliches Gift", new Object[] {Set.of(121), Set.of(10)}),
      Map.entry("Ogermagen", new Object[] {Set.of(121), Set.of(5)}),
      Map.entry("Ölige Haut", new Object[] {Set.of(121), Set.of(5)}),
      Map.entry("Photometabolismus", new Object[] {Set.of(121), Set.of(5)}),
      Map.entry("Restlichtverstärkung", new Object[] {Set.of(121), Set.of(5)}),
      Map.entry("Rundumsicht", new Object[] {Set.of(122), Set.of(10)}),
      Map.entry("Rüssel", new Object[] {Set.of(122), Set.of(10)}),
      Map.entry("Satyrbeine", new Object[] {Set.of(122), Set.of(10)}),
      Map.entry("Schnabel", new Object[] {Set.of(122), Set.of(5, 10)}),
      Map.entry("Schnelligkeit", new Object[] {Set.of(122), Set.of(5)}),
      Map.entry("Schwimmhäute", new Object[] {Set.of(122), Set.of(5)}),
      Map.entry("Shiva-Arme", new Object[] {Set.of(122), Set.of(15, 25)}),
      Map.entry("Spitze Hörner", new Object[] {Set.of(123), Set.of(5)}),
      Map.entry("Tarnung", new Object[] {Set.of(123), Set.of(5, 10)}),
      Map.entry("Temperatursinn", new Object[] {Set.of(123), Set.of(5)}),
      Map.entry("Tierbehaarung", new Object[] {Set.of(123), Set.of(5, 10)}),
      Map.entry("Unterwassersicht", new Object[] {Set.of(123), Set.of(5)}),
      Map.entry("Verlängerte Gliedmaßen", new Object[] {Set.of(123), Set.of(5)}),
      Map.entry("Verlängerte Hauer", new Object[] {Set.of(123), Set.of(10)}),
      Map.entry("Zweites Herz", new Object[] {Set.of(123), Set.of(10)}),
      Map.entry("Astrale Verunreinigung", new Object[] {Set.of(124), Set.of(-10, -15)}),
      Map.entry("Auffällige Hautpigmentierung", new Object[] {Set.of(124), Set.of(-5)}),
      Map.entry("Außergewöhnliche Augen", new Object[] {Set.of(124), Set.of(-5)}),
      Map.entry("Behindertes Attribut", new Object[] {Set.of(124), Set.of(-5)}),
      Map.entry("Berserker", new Object[] {Set.of(124), Set.of(-10)}),
      Map.entry("Biolumineszenz", new Object[] {Set.of(124), Set.of(-5)}),
      Map.entry("Dornen", new Object[] {Set.of(124), Set.of(-10)}),
      Map.entry("Drittes Auge", new Object[] {Set.of(125), Set.of(-5)}),
      Map.entry("Federn", new Object[] {Set.of(125), Set.of(-5)}),
      Map.entry("Fettsucht", new Object[] {Set.of(125), Set.of(-15)}),
      Map.entry("Insektoide Merkmale", new Object[] {Set.of(125), Set.of(-5)}),
      Map.entry("Kopffüßer", new Object[] {Set.of(126), Set.of(-10)}),
      Map.entry("Kurze Arme", new Object[] {Set.of(126), Set.of(-5)}),
      Map.entry("Missbildungen", new Object[] {Set.of(126), Set.of(-5, -25)}),
      Map.entry("Nachtaktiv", new Object[] {Set.of(126), Set.of(-10)}),
      Map.entry("Neotenie", new Object[] {Set.of(126), Set.of(-10)}),
      Map.entry("Progerie", new Object[] {Set.of(126), Set.of(-30)}),
      Map.entry("Schlechtes Heilfleisch", new Object[] {Set.of(126), Set.of(-10)}),
      Map.entry("Schuppen", new Object[] {Set.of(126), Set.of(-5)}),
      Map.entry("Stimmungshaar", new Object[] {Set.of(127), Set.of(-5)}),
      Map.entry("Stinkdrüsen", new Object[] {Set.of(127), Set.of(-10)}),
      Map.entry("Stummelschwanz", new Object[] {Set.of(127), Set.of(-5)}),
      Map.entry("Symbiose", new Object[] {Set.of(127), Set.of(-10)}),
      Map.entry("Tierschreck", new Object[] {Set.of(127), Set.of(-5)}),
      Map.entry("Ungewöhnliches Haar", new Object[] {Set.of(127), Set.of(-5)}),
      Map.entry("Zyklopenauge", new Object[] {Set.of(127), Set.of(-10)}));

  @Test
  void runnerCompendiumQualitiesMatchTheOverview() {
    Map<String, Set<Integer>> bps = new TreeMap<>();
    Map<String, Set<Integer>> pages = new TreeMap<>();
    for (QualityData q : QualityDataLoader.getAllQualities().values()) {
      if (!"RC".equals(q.source()) || q.rules().metagenetic() || CHANGELINGS_AND_DRAKES.containsKey(q.name())) {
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
    assertEquals(123, QualityDataLoader.getAllQualities().values().stream()
        .filter(q -> "RC".equals(q.source()) && !q.rules().metagenetic()
            && !CHANGELINGS_AND_DRAKES.containsKey(q.name())).count());
  }

  /** Wechselbälger, Ruhende Metagene (RK S. 78), Drakes (S. 80) und Latente Dracomorphose (S. 81): GP. */
  private static final Map<String, Integer> CHANGELINGS_AND_DRAKES = Map.of(
      "Wechselbalg (Klasse I)", 5,
      "Wechselbalg (Klasse II)", 10,
      "Wechselbalg (Klasse III)", 15,
      "Ruhende Metagene (Mensch)", 5,
      "Ruhende Metagene (andere)", 10,
      "Drake (Gemeiner Drake)", 65,
      "Drake (Gefiederter Drake)", 65,
      "Drake (Orientalischer Drake)", 65,
      "Drake (Seedrake)", 65,
      "Latente Dracomorphose", 5);

  @Test
  void changelingsAndDrakesHavePageAndCost() {
    CHANGELINGS_AND_DRAKES.forEach((name, bp) -> {
      QualityData q = QualityDataLoader.findByName(name);
      assertNotNull(q, name);
      assertEquals("RC", q.source(), name);
      int page = name.startsWith("Drake") ? 80 : name.startsWith("Latente") ? 81 : 78;
      assertEquals(page, q.page(), name + " Seite");
      assertEquals(bp, q.bp(), name + " GP");
      assertFalse(q.note().isEmpty(), "Kurzwirkung fehlt: " + name);
    });
    assertEquals(List.of("Mensch"), QualityDataLoader.findByName("Ruhende Metagene (Mensch)").rules().metatypes());
    assertTrue(QualityDataLoader.findByName("Drake (Seedrake)").bonuses().contains(QualityBonusType.OUTSIDE_QUALITY_LIMIT));
  }

  /** Als metagenetisch zulässig (RK S. 117): genau diese 15 Grundeinträge aus GRW und RK, mit allen Stufen. */
  @Test
  void metageneticOptionMarksTheListOfPage117() {
    Set<String> flagged = new TreeSet<>();
    for (QualityData q : QualityDataLoader.getAllQualities().values()) {
      if (q.rules().metageneticOption()) {
        assertFalse(q.rules().metagenetic(), q.name());
        flagged.add(baseName(q.name()));
      }
    }
    assertEquals(new TreeSet<>(Set.of("Gummi-Gelenke", "Hohe Schmerztoleranz", "Magieresistenz",
        "Natürliche Immunität", "Pathogen- und Toxinresistenz", "Resistenz gegen Signalspitzen", "Schnellheilung",
        "Zähigkeit", "Allergie", "Immunabstoßung", "Niedrige Schmerztoleranz", "Schwaches Immunsystem", "Albinismus",
        "Asthma", "Reduzierter Sinn")), flagged);
  }

  /**
   * Metagenetische Gaben und Handicaps (Übersicht „Surge-Gaben“/„Surge-Handicaps“ S. 129–130, am Seitenbild geprüft):
   * je Grundeintrag Seiten und mögliche GP. Restlichtverstärkung und Infrarotsicht heißen „… (metagenetisch)“, weil die
   * gleichnamigen GRW-Fähigkeiten der Metatypen schon im Katalog stehen.
   */
  @Test
  void metageneticQualitiesMatchTheOverview() {
    Map<String, Set<Integer>> bps = new TreeMap<>();
    Map<String, Set<Integer>> pages = new TreeMap<>();
    for (QualityData q : QualityDataLoader.getAllQualities().values()) {
      if (!q.rules().metagenetic()) {
        continue;
      }
      assertEquals("RC", q.source(), q.name());
      String base = baseName(q.name());
      assertTrue(METAGENETIC.containsKey(base), "nicht in der Übersicht: " + q.name());
      assertFalse(q.note().isEmpty(), "Kurzwirkung fehlt: " + q.name());
      bps.computeIfAbsent(base, _ -> new TreeSet<>()).add(q.bp());
      pages.computeIfAbsent(base, _ -> new TreeSet<>()).add(q.page());
    }
    assertEquals(METAGENETIC.keySet(), bps.keySet());
    METAGENETIC.forEach((name, expected) -> {
      assertEquals(new TreeSet<>((Set<?>) expected[0]), pages.get(name), name + " Seite");
      assertEquals(new TreeSet<>((Set<?>) expected[1]), bps.get(name), name + " GP");
    });
    assertEquals(47, bps.keySet().stream().filter(n -> bps.get(n).iterator().next() > 0).count());
    assertEquals(26, bps.keySet().stream().filter(n -> bps.get(n).iterator().next() < 0).count());
  }

  /** Grundname ohne Stufe („Knallhart 2“) und ohne Variante in Klammern („Vorurteil (allgemein, offen)“). */
  private static String baseName(String name) {
    return name.replaceAll(" \\(.*\\)$", "").replaceAll(" \\d$", "");
  }
}
