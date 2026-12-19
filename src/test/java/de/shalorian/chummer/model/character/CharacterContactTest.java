package de.shalorian.chummer.model.character;

import de.shalorian.chummer.model.character.creation.CreationMethod;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CharacterContactTest {

    private static Character mensch(String name) {
        return new Character(name, MetatypeDataLoader.find("Mensch"));
    }

    @Test
    void addContactStartsAtMinimumRatings() {
        Character c = mensch("Test");
        c.addContact("Sam", "Fixer im Barrens");

        assertEquals(1, c.getContacts().size());
        Contact contact = c.getContacts().getFirst();
        assertEquals("Sam", contact.getName());
        assertEquals("Fixer im Barrens", contact.getDescription());
        assertEquals(Contact.MIN_RATING, contact.getConnection());
        assertEquals(Contact.MIN_RATING, contact.getLoyalty());
    }

    @Test
    void duplicateNamesAreAllowed() {
        Character c = mensch("Test");
        c.addContact("Sam", null);
        c.addContact("Sam", "Anderer Sam");

        assertEquals(2, c.getContacts().size());
    }

    @Test
    void removeContactWorksByReferenceNotByName() {
        Character c = mensch("Test");
        c.addContact("Sam", null);
        c.addContact("Sam", "Anderer Sam");
        Contact first = c.getContacts().getFirst();

        c.removeContact(first);

        assertEquals(1, c.getContacts().size());
        assertEquals("Anderer Sam", c.getContacts().getFirst().getDescription());
    }

    @Test
    void contactBpIsZeroWithoutContacts() {
        Character c = mensch("Test");

        assertEquals(0, c.getContactCreationCost());
    }

    @Test
    void contactBpIsSumOfConnectionAndLoyalty() {
        Character c = mensch("Test");
        c.addContact("Sam", null);
        Contact contact = c.getContacts().getFirst();
        contact.setConnection(4);
        contact.setLoyalty(3);

        assertEquals(7, c.getContactCreationCost()); // (4 + 3) * 1
    }

    @Test
    void contactBpSumsAcrossMultipleContacts() {
        Character c = mensch("Test");
        c.addContact("Sam", null);
        c.addContact("Johnson", null);
        c.getContacts().getFirst().setConnection(2); // + Loyalty 1 = 3
        c.getContacts().get(1).setConnection(5);
        c.getContacts().get(1).setLoyalty(5); // = 10

        assertEquals(13, c.getContactCreationCost());
    }

    @Test
    void contactBpIsIncludedInSpentBP() {
        Character c = mensch("Test");
        int baseline = c.getSpentBP();
        c.addContact("Sam", null);
        c.getContacts().getFirst().setConnection(3);

        assertEquals(baseline + c.getContactCreationCost(), c.getSpentBP());
    }

    @Test
    void removingContactReducesSpentBP() {
        Character c = mensch("Test");
        c.addContact("Sam", null);
        Contact contact = c.getContacts().getFirst();
        contact.setConnection(5);
        contact.setLoyalty(5);
        int spentWithContact = c.getSpentBP();

        c.removeContact(contact);

        assertTrue(c.getSpentBP() < spentWithContact);
        assertEquals(0, c.getContactCreationCost());
    }

    @Test
    void ratingChangesDoNotAffectKarmaInCareerMode() {
        Character c = mensch("Test");
        c.setCreated(true);
        c.addContact("Sam", null);
        Contact contact = c.getContacts().getFirst();
        int karmaBefore = c.getKarmaTotal();

        contact.setConnection(6);
        contact.setLoyalty(6);

        assertEquals(karmaBefore, c.getKarmaTotal());
    }

    @Test
    void costOfOneContactInBothCreationMethods() {
        Character bp = mensch("Test");
        bp.addContact("Sam", null);
        Contact sam = bp.getContacts().getFirst();
        sam.setConnection(3);
        sam.setLoyalty(2);
        assertEquals(5, bp.getContactCreationCost(sam)); // GRW S. 112: 1 BP je Punkt

        Character karma = new Character("Test", MetatypeDataLoader.find("Mensch"), CreationMethod.KARMA, 750);
        karma.addContact("Sam", null);
        Contact other = karma.getContacts().getFirst();
        other.setConnection(3);
        other.setLoyalty(2);
        assertEquals(10, karma.getContactCreationCost(other)); // RK S. 46: 2 Karma je Punkt
    }

    @Test
    void costOfOneContactRespectsGmShareAndSumMatches() {
        Character c = mensch("Test");
        c.addContact("Sam", null);
        c.addContact("Johnson", null);
        Contact sam = c.getContacts().getFirst();
        sam.setConnection(4);
        sam.setGmFreeBp(3);
        Contact johnson = c.getContacts().get(1);
        johnson.setGmFreeBp(9);
        assertEquals(2, c.getContactCreationCost(sam));
        assertEquals(0, c.getContactCreationCost(johnson)); // nie negativ
        assertEquals(c.getContactCreationCost(sam) + c.getContactCreationCost(johnson), c.getContactCreationCost());
    }
}
