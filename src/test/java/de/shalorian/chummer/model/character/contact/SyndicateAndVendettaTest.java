package de.shalorian.chummer.model.character.contact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.CharacterQuality;
import de.shalorian.chummer.model.character.quality.QualityData;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Mafiasoldat (RK S. 106) und Vendetta (RK S. 115). */
class SyndicateAndVendettaTest {

  private static final String VENDETTA_REASON = "Erfordert einen Feind mit Feindschaftsstufe 4 oder mehr (RK S. 115)";

  private Character c;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
  }

  private static QualityData quality(String name) {
    return Objects.requireNonNull(QualityDataLoader.findByName(name), name);
  }

  @Test
  void soldierGetsFreeSyndicateContact() {
    int before = c.getContactCreationCost();
    c.addQuality(quality("Mafiasoldat"), false);
    Contact syndicate = c.getContacts().getFirst();
    assertEquals("Verbrechersyndikat", syndicate.getName());
    assertEquals(ContactKind.GROUP, syndicate.getKind());
    assertEquals(8, syndicate.getModifiedConnection());
    assertEquals(4, syndicate.getLoyalty());
    assertEquals(before, c.getContactCreationCost());
    assertEquals(0, c.getContactCreationCost(syndicate));
    assertEquals("Aus der Gabe Mafiasoldat (RK S. 106)", c.getContactLockReason(syndicate));

    CharacterQuality soldier = c.getSelectedQualities().getFirst();
    assertTrue(c.getQualityRemovalConsequences(soldier).contains("Connection Verbrechersyndikat wird mit entfernt"));
    c.removeQuality(soldier);
    assertTrue(c.getContacts().isEmpty());
  }

  @Test
  void vendettaNeedsEnemyOfEnmityFour() {
    assertEquals(VENDETTA_REASON, c.getQualityBlockReason(quality("Vendetta"), false));
    Enemy enemy = c.addEnemy("Rivale", null);
    enemy.setEnmity(3);
    assertEquals(VENDETTA_REASON, c.getQualityBlockReason(quality("Vendetta"), false));
    enemy.setEnmity(4);
    assertNull(c.getQualityBlockReason(quality("Vendetta"), false));
    c.addQuality(quality("Vendetta"), false);
    assertTrue(c.getQualityProblems().isEmpty());
    c.removeEnemy(enemy);
    assertEquals("Vendetta: " + VENDETTA_REASON + ".", c.getQualityProblems().getFirst());
  }
}
