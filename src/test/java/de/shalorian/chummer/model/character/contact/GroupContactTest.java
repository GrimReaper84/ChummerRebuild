package de.shalorian.chummer.model.character.contact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Gruppen- und virtuelle Connections (RK S. 132, 134, 137). */
class GroupContactTest {

  private Character c;
  private Contact contact;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.addContact("Spikes", null);
    contact = c.getContacts().getFirst();
  }

  /** Beispiel RK S. 134: Connection 2, Mitglieder +4, Einfluss +1 → 7; mit Loyalität 2 kostet die Gang 9 BP. */
  @Test
  void exampleOfPage134() {
    contact.setKind(ContactKind.GROUP);
    contact.setConnection(2);
    contact.setLoyalty(2);
    contact.setModifier(GroupModifier.MEMBERS, 4);
    contact.setModifier(GroupModifier.INFLUENCE, 1);
    assertEquals(7, contact.getModifiedConnection());
    assertEquals(9, c.getContactCreationCost());
    assertEquals("Mitglieder +4, Einfluss +1", contact.getModifiersText());
  }

  /** RK S. 132: höchstens 14 mit Modifikatoren; der Spielleiter-Modus darf darüber. */
  @Test
  void limitOf14() {
    contact.setKind(ContactKind.GROUP);
    contact.setConnection(6);
    contact.setModifier(GroupModifier.MEMBERS, 6);
    contact.setModifier(GroupModifier.INFLUENCE, 2);
    assertEquals(14, contact.getModifiedConnection());
    assertEquals("Connection mit Modifikatoren höchstens 14 (RK S. 132)", c.getConnectionLimitProblem(contact, 1));
    assertNull(c.getConnectionLimitProblem(contact, 0));
    c.setGmMode(true);
    assertNull(c.getConnectionLimitProblem(contact, 1));
  }

  /** RK S. 137: virtuell nur Mitglieder und Matrix, mit Netzwerkart; Person ohne Modifikatoren. */
  @Test
  void virtualAllowsMembersAndMatrixOnly() {
    assertThrows(IllegalArgumentException.class, () -> contact.setModifier(GroupModifier.MEMBERS, 1));
    contact.setKind(ContactKind.GROUP);
    contact.setModifier(GroupModifier.MAGIC, 4);
    contact.setModifier(GroupModifier.MATRIX, 2);
    contact.setKind(ContactKind.VIRTUAL);
    assertEquals(Map.of(GroupModifier.MATRIX, 2), contact.getModifiers());
    assertEquals(NetworkType.GENERAL, contact.getNetworkType());
    assertThrows(IllegalArgumentException.class, () -> contact.setModifier(GroupModifier.INFLUENCE, 1));
    assertThrows(IllegalArgumentException.class, () -> contact.setModifier(GroupModifier.MEMBERS, 3));
    contact.setKind(ContactKind.PERSON);
    assertEquals(Map.of(), contact.getModifiers());
    assertNull(contact.getNetworkType());
  }

  /** ADR-070: Modifikatoren aus dem Spielleiter-Modus bleiben gratis, auch nach dem Ausschalten. */
  @Test
  void modifiersSetInGmModeStayFree() {
    contact.setKind(ContactKind.GROUP);
    int before = c.getSpentBP();
    c.setGmMode(true);
    contact.setModifier(GroupModifier.MEMBERS, 4);
    assertEquals(before, c.getSpentBP());
    c.setGmMode(false);
    assertEquals(before, c.getSpentBP());
  }

  /** Die Connection aus Mafiasoldat bekommt im Spielleiter-Modus keinen Gratis-Anteil, sie kostet ohnehin nichts. */
  @Test
  void grantedContactGetsNoGmCredit() {
    c.getRuleOptions().setBookEnabled("RC", true);
    c.setGmMode(true);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Mafiasoldat")), false);
    c.getSpentBP();
    c.setGmMode(false);
    Contact syndicate = c.getContacts().stream().filter(k -> k.getGrantedBy() != null).findFirst().orElseThrow();
    assertEquals(0, syndicate.getGmFreeBp());
    assertEquals("Aus der Gabe Mafiasoldat (RK S. 106)", c.getContactLockReason(syndicate));
  }

  /** Feinde: Grenze 14 und Handicap-Grenze zusammen. */
  @Test
  void enemyModifierProblem() {
    Enemy enemy = c.addEnemy("Gang", null);
    enemy.getConnection().setKind(ContactKind.GROUP);
    enemy.getConnection().setConnection(6);
    enemy.getConnection().setModifier(GroupModifier.MEMBERS, 6);
    assertEquals("Connection mit Modifikatoren höchstens 14 (RK S. 132)", c.getEnemyModifierProblem(enemy, 4));
    assertNull(c.getEnemyModifierProblem(enemy, 2));
    c.setCreated(true);
    // in der Karriere frei (ADR-086), die Grenze von 14 gilt weiter
    assertNull(c.getEnemyModifierProblem(enemy, 1));
    assertEquals("Connection mit Modifikatoren höchstens 14 (RK S. 132)", c.getEnemyModifierProblem(enemy, 4));
  }
}
