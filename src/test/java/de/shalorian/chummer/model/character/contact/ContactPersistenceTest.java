package de.shalorian.chummer.model.character.contact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import de.shalorian.chummer.persistence.CharacterStore;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Speichern und Laden von Gruppen-, virtuellen und Gaben-Connections sowie Feinden. */
class ContactPersistenceTest {

  @Test
  void roundTrip() {
    Character c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Mafiasoldat")), false);
    c.getContacts().getFirst().setName("Casquilho");
    c.addContact("Spikes", "Gang");
    Contact gang = c.getContacts().getLast();
    gang.setKind(ContactKind.GROUP);
    gang.setConnection(2);
    gang.setLoyalty(2);
    gang.setModifier(GroupModifier.MEMBERS, 4);
    gang.setModifier(GroupModifier.INFLUENCE, 1);
    c.addContact("Forum", null);
    Contact forum = c.getContacts().getLast();
    forum.setKind(ContactKind.VIRTUAL);
    forum.setNetworkType(NetworkType.SPECIALIZED);
    forum.setModifier(GroupModifier.MATRIX, 2);
    Enemy enemy = c.addEnemy("Rivale", "alte Rechnung");
    enemy.getConnection().setConnection(3);
    enemy.setEnmity(5);

    Character loaded = CharacterStore.restore(CharacterStore.snapshot(c));

    List<Contact> contacts = loaded.getContacts();
    assertEquals(List.of("Casquilho", "Spikes", "Forum"), contacts.stream().map(Contact::getName).toList());
    assertEquals("Mafiasoldat", contacts.get(0).getGrantedBy());
    assertEquals(8, contacts.get(0).getModifiedConnection());
    assertEquals(7, contacts.get(1).getModifiedConnection());
    assertEquals(Map.of(GroupModifier.MEMBERS, 4, GroupModifier.INFLUENCE, 1), contacts.get(1).getModifiers());
    assertEquals(NetworkType.SPECIALIZED, contacts.get(2).getNetworkType());
    assertEquals(c.getContactCreationCost(), loaded.getContactCreationCost());
    Enemy loadedEnemy = loaded.getEnemies().getFirst();
    assertEquals("alte Rechnung", loadedEnemy.getConnection().getDescription());
    assertEquals(8, loadedEnemy.getBonus());
    assertEquals(c.getRemainingBP(), loaded.getRemainingBP());
  }

  /** Ältere Dateien ohne die neuen Felder laden als Person ohne Modifikatoren und ohne Feinde. */
  @Test
  void oldFilesLoadAsPerson(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("alt.json");
    Files.writeString(file, """
        {"name":"Alt","metatype":"Mensch","contacts":[{"name":"Schieber","connection":2,"loyalty":2}]}
        """, StandardCharsets.UTF_8);
    Character loaded = CharacterStore.load(file.toFile());
    Contact contact = loaded.getContacts().getFirst();
    assertEquals(ContactKind.PERSON, contact.getKind());
    assertNull(contact.getNetworkType());
    assertEquals(Map.of(), contact.getModifiers());
    assertEquals(4, loaded.getContactCreationCost());
    assertEquals(List.of(), loaded.getEnemies());
  }
}
