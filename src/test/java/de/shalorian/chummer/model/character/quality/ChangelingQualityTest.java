package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Wechselbalg-Rahmen und Ruhende Metagene (RK S. 77–78, 117). */
class ChangelingQualityTest {

  private Character c;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
  }

  private static QualityData quality(String name) {
    return Objects.requireNonNull(QualityDataLoader.findByName(name), name);
  }

  private void add(String... names) {
    for (String name : names) {
      c.addQuality(quality(name), false);
    }
  }

  /** RK S. 117: Mensch ohne Wechselbalg darf keine metagenetischen Gaben und Handicaps wählen, mit schon. */
  @Test
  void changelingOpensMetageneticQualities() {
    assertEquals("Nur mit Metavariante oder Wechselbalg (RK S. 117)",
        c.getQualityBlockReason(quality("Hellhörig"), false));
    assertNotNull(c.getQualityBlockReason(quality("Stinkdrüsen"), false));
    add("Wechselbalg (Klasse I)");
    assertTrue(c.isChangeling());
    assertNull(c.getQualityBlockReason(quality("Hellhörig"), false));
    assertNull(c.getQualityBlockReason(quality("Stinkdrüsen"), false));
  }

  /** RK S. 77: Klasse II, 20 GP metagenetische Gaben im Rahmen, dazu 25 GP andere Gaben: 10 + 25 = 35 erlaubt. */
  @Test
  void budgetDoesNotCountAgainstTheLimit() {
    add("Wechselbalg (Klasse II)", "Glamour", "Hellhörig", "Zauberer", "Analytischer Geist", "Adlerauge");
    assertEquals(35, c.getPositiveQualityBP());
    assertEquals("Höchstens 35 BP für Gaben bei der Erschaffung",
        c.getQualityBlockReason(quality("Innere Uhr"), false));
    assertTrue(c.getQualityProblems().stream().noneMatch(p -> p.contains("Gaben")));
  }

  /** Überschuss: 25 GP metagenetische Gaben bei einem Rahmen von 20 GP, davon zählen 5. */
  @Test
  void excessOverTheBudgetCounts() {
    add("Wechselbalg (Klasse II)", "Glamour", "Hellhörig", "Schnelligkeit");
    assertEquals(10 + 5, c.getPositiveQualityBP());
  }

  /** Handicaps: Rahmen 10 GP, 15 GP metagenetische Handicaps, davon zählen 5 gegen die 35 GP. */
  @Test
  void handicapBudget() {
    add("Wechselbalg (Klasse II)", "Stinkdrüsen", "Federn");
    assertEquals(5, c.getNegativeQualityBP());
  }

  /** RK S. 117: Zähigkeit zählt bei einem Wechselbalg in den Rahmen, ohne ihn ganz normal. */
  @Test
  void metageneticOptionCountsIntoTheBudget() {
    add("Zähigkeit");
    assertEquals(10, c.getPositiveQualityBP());
    add("Wechselbalg (Klasse I)");
    assertEquals(5, c.getPositiveQualityBP());
  }

  /** RK S. 78: Die GP des Rahmens müssen verwendet werden, sonst ist der Abschluss gesperrt. */
  @Test
  void unusedBudgetBlocksFinalizing() {
    add("Wechselbalg (Klasse II)", "Glamour");
    assertEquals(List.of("Wechselbalg (Klasse II): metagenetische Gaben 15 von 20 GP gewählt.",
        "Wechselbalg (Klasse II): metagenetische Handicaps 0 von 10 GP gewählt."), c.getQualityProblems());
    assertTrue(c.getFinalizeProblems().containsAll(c.getQualityProblems()));
    add("Hellhörig", "Stinkdrüsen");
    assertTrue(c.getQualityProblems().isEmpty());
  }

  /** RK S. 78: Ruhende Metagene je nach Metatyp, nicht zusammen mit Wechselbalg. */
  @Test
  void dormantMetagenetics() {
    assertNotNull(c.getQualityBlockReason(quality("Ruhende Metagene (andere)"), false));
    assertNull(c.getQualityBlockReason(quality("Ruhende Metagene (Mensch)"), false));
    add("Ruhende Metagene (Mensch)");
    assertEquals("Nicht zusammen mit Ruhende Metagene (Mensch)",
        c.getQualityBlockReason(quality("Wechselbalg (Klasse I)"), false));
    assertFalse(c.isChangeling());
    Character elf = new Character("Elf", MetatypeDataLoader.find("Elf"));
    elf.getRuleOptions().setBookEnabled("RC", true);
    assertNull(elf.getQualityBlockReason(quality("Ruhende Metagene (andere)"), false));
  }

  /** RK S. 78: 5 GP nur für die menschliche Grundform, Metavarianten zahlen 10 GP (Nartaki ist eine Menschenvariante). */
  @Test
  void dormantMetageneticsForHumanVariant() {
    Character nartaki = new Character("Nartaki", MetatypeDataLoader.find("Nartaki"));
    nartaki.getRuleOptions().setBookEnabled("RC", true);
    assertEquals("Nur ohne Metavariante", nartaki.getQualityBlockReason(quality("Ruhende Metagene (Mensch)"), false));
    assertNull(nartaki.getQualityBlockReason(quality("Ruhende Metagene (andere)"), false));
  }

  /** Ohne Wechselbalg zählen die metagenetischen Gaben voll; Vorschau und Abschluss nennen das. */
  @Test
  void removingTheChangelingLeavesGiftsOverTheLimit() {
    add("Wechselbalg (Klasse III)", "Glamour", "Hautveränderung (Granithaut)", "Zauberer", "Analytischer Geist");
    assertTrue(c.getQualityProblems().stream().noneMatch(p -> p.startsWith("Gaben:")));
    CharacterQuality changeling = c.getSelectedQualities().getFirst();
    assertTrue(c.getQualityRemovalConsequences(changeling)
        .contains("Metagenetische Gaben und Handicaps bleiben und zählen gegen die 35 GP"));
    c.removeQuality(changeling);
    assertEquals(List.of("Gaben: 50 von höchstens 35 GP."), c.getQualityProblems());
    assertTrue(c.getFinalizeProblems().contains("Gaben: 50 von höchstens 35 GP."));
  }
}
