package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.persistence.CharacterStore;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Wählbarkeit metagenetischer Gaben und Handicaps (RK S. 117, 124) und Metavarianten im Regelwerk-Filter. */
class MetageneticQualityRuleTest {

  private static QualityData quality(String name) {
    return Objects.requireNonNull(QualityDataLoader.findByName(name), name);
  }

  private static Character rk(String metatype) {
    Character c = new Character("Test", MetatypeDataLoader.find(metatype));
    c.getRuleOptions().setBookEnabled("RC", true);
    return c;
  }

  @Test
  void giftsOnlyForMetavariants() {
    assertEquals("Nur mit Metavariante oder Wechselbalg (RK S. 117)", rk("Zwerg").getQualityBlockReason(quality("Hellhörig"), false));
    assertNull(rk("Haruman").getQualityBlockReason(quality("Hellhörig"), false));
    Character gm = rk("Zwerg");
    gm.setGmMode(true);
    assertNull(gm.getQualityBlockReason(quality("Hellhörig"), false));
  }

  @Test
  void handicapsOnlyForTheGameMaster() {
    Character c = rk("Haruman");
    assertEquals("Nur mit Wechselbalg oder durch die Spielleitung (RK S. 124)",
        c.getQualityBlockReason(quality("Stinkdrüsen"), false));
    c.setGmMode(true);
    assertNull(c.getQualityBlockReason(quality("Stinkdrüsen"), false));
  }

  /** Angeborene Fähigkeiten kosten keine eigenen GP und zählen nicht gegen die 35 GP. */
  @Test
  void innateQualitiesDoNotCountAgainstTheLimit() {
    Character c = rk("Haruman");
    assertEquals(50, c.getMetatype().bpCost());
    assertEquals(0, c.getPositiveQualityBP());
    assertEquals(0, c.getNegativeQualityBP());
    c.addQuality(quality("Arkaner Blitzableiter"), false);
    c.addQuality(quality("Hellhörig"), false);
    c.addQuality(quality("Schnelligkeit"), false);
    assertEquals(35, c.getPositiveQualityBP());
  }

  @Test
  void careerRemovalBlocked() {
    Character c = rk("Haruman");
    c.addQuality(quality("Hellhörig"), false);
    CharacterQuality bought = c.getSelectedQualities().getFirst();
    assertNull(c.getQualityRemovalBlockReason(bought));
    c.setCreated(true);
    assertEquals("Metagenetisch, nicht mit Karma abbaubar (RK S. 117)", c.getQualityRemovalBlockReason(bought));
  }

  @Test
  void switchingToBaseMetatypeDropsBoughtMetageneticGifts() {
    Character c = rk("Haruman");
    c.addQuality(quality("Hellhörig"), false);
    List<CharacterQuality> removed = c.setMetatype(MetatypeDataLoader.find("Zwerg"));
    assertEquals(List.of("Hellhörig"), removed.stream().map(q -> q.data().name()).toList());
  }

  @Test
  void variantNeedsTheRunnerCompendium() {
    Character ork = new Character("Test", MetatypeDataLoader.find("Ork"));
    assertEquals(List.of("Mensch", "Elf", "Zwerg", "Ork", "Troll"),
        ork.getSelectableMetatypes().stream().map(m -> m.name()).toList());
    Character c = new Character("Test", MetatypeDataLoader.find("Oni"));
    assertTrue(c.getSelectableMetatypes().contains(MetatypeDataLoader.find("Oni")), "aktuelle Wahl bleibt");
    assertFalse(c.getSelectableMetatypes().contains(MetatypeDataLoader.find("Satyr")));
    assertTrue(c.getSourcesFromDisabledBooks().contains("RC"));
    c.getRuleOptions().setBookEnabled("RC", true);
    assertEquals(22, c.getSelectableMetatypes().size());
    assertTrue(c.getSourcesFromDisabledBooks().isEmpty());
  }

  @Test
  void variantWithBoughtGiftSurvivesRoundTrip() {
    Character c = rk("Satyr");
    c.addQuality(quality("Hellhörig"), false);
    Character loaded = CharacterStore.restore(CharacterStore.snapshot(c));
    assertEquals("Satyr", loaded.getMetatype().name());
    assertEquals(List.of("Hellhörig"), loaded.getSelectedQualities().stream().map(q -> q.data().name()).toList());
    assertEquals(c.getQualities().size(), loaded.getQualities().size());
  }
}
