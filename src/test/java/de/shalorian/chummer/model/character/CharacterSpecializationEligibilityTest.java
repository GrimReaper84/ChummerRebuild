package de.shalorian.chummer.model.character;

import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.creation.CreationMethod;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.skill.KnowledgeSkill;
import de.shalorian.chummer.model.character.skill.KnowledgeSkillCategory;
import de.shalorian.chummer.model.character.skill.Skill;
import org.junit.jupiter.api.Test;
import static de.shalorian.chummer.model.character.attribute.AttributeType.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Mindestrating-1-Voraussetzung für Spezialisierungen bei aktiven Fertigkeiten UND
 * Wissensfertigkeiten (User-Entscheidung 2026-08-06: GRW-konform für beide Fertigkeitsarten
 * durchgesetzt, auch wenn das C#-Original das nur bei aktiven Fertigkeiten tut). Zusätzlich:
 * keine Spezialisierung für noch gekoppelte aktive Fertigkeiten während der Erstellung
 * (SR4-Grundregelwerk: Fertigkeitsgruppen selbst sind nicht spezialisierbar).
 */
class CharacterSpecializationEligibilityTest {

    private static Character mensch(String name) {
        return new Character(name, MetatypeDataLoader.find("Mensch"));
    }

    private static Skill skill(Character c, String name) {
        Skill s = c.getSkill(name);
        assertNotNull(s, "Skill \"" + name + "\" nicht gefunden");
        return s;
    }

    @Test
    void activeSkillWithRatingZeroCannotBeSpecialized() {
        Character c = mensch("Test");
        Skill bogen = skill(c, "Projektilwaffen");

        assertFalse(c.canSpecializeSkill(bogen));
    }

    @Test
    void activeSkillWithRatingOneCanBeSpecialized() {
        Character c = mensch("Test");
        Skill bogen = skill(c, "Projektilwaffen");
        bogen.setRating(1);

        assertTrue(c.canSpecializeSkill(bogen));
    }

    @Test
    void coupledGroupSkillCannotBeSpecializedDuringCreation() {
        Character c = mensch("Test");
        Skill klingen = skill(c, "Klingenwaffen"); // Mitglied der Gruppe "Nahkampf"
        c.raiseGroup("Nahkampf");

        assertFalse(c.canSpecializeSkill(klingen));
    }

    @Test
    void coupledGroupSkillCanBeSpecializedInCareerMode() {
        Character c = mensch("Test");
        Skill klingen = skill(c, "Klingenwaffen");
        c.raiseGroup("Nahkampf");
        c.setCreated(true);

        assertTrue(c.canSpecializeSkill(klingen));
    }

    @Test
    void decoupledGroupSkillCanBeSpecializedDuringCreation() {
        Character c = mensch("Test");
        Skill klingen = skill(c, "Klingenwaffen");
        c.raiseGroup("Nahkampf");
        c.decoupleGroup("Nahkampf");

        assertTrue(c.canSpecializeSkill(klingen));
    }

    @Test
    void knowledgeSkillWithRatingZeroCannotBeSpecialized() {
        Character c = mensch("Test");
        c.addKnowledgeSkill("Straßenkultur", KnowledgeSkillCategory.STREET);

        assertFalse(c.canSpecializeKnowledgeSkill(c.getKnowledgeSkills().getFirst()));
    }

    @Test
    void knowledgeSkillWithRatingOneCanBeSpecialized() {
        Character c = mensch("Test");
        c.getAttribute(INT).setValue(3);
        c.getAttribute(LOG).setValue(3);
        c.addKnowledgeSkill("Straßenkultur", KnowledgeSkillCategory.STREET);
        c.getKnowledgeSkills().getFirst().setRating(1);

        assertTrue(c.canSpecializeKnowledgeSkill(c.getKnowledgeSkills().getFirst()));
    }

    @Test
    void nativeLanguageCannotBeSpecialized() {
        Character c = mensch("Test");
        c.setNativeLanguage("Deutsch");

        assertFalse(c.canSpecializeKnowledgeSkill(c.getNativeLanguage()));
    }

    @Test
    void knowledgeSkillSpecializationBlockedWhenPoolCapExceeded() {
        Character c = mensch("Test");
        c.getAttribute(INT).setValue(1);
        c.getAttribute(LOG).setValue(1); // Pool = 6, Obergrenze = 12
        c.addKnowledgeSkill("A", KnowledgeSkillCategory.STREET);
        c.addKnowledgeSkill("B", KnowledgeSkillCategory.STREET);
        c.addKnowledgeSkill("C", KnowledgeSkillCategory.STREET);
        c.getKnowledgeSkills().getFirst().setRating(4);
        c.getKnowledgeSkills().get(1).setRating(4);
        KnowledgeSkill dritte = c.getKnowledgeSkills().get(2);
        dritte.setRating(4); // Summe bereits 12 (Maximum)

        assertFalse(c.canSpecializeKnowledgeSkill(dritte)); // 12 + 1 = 13 > 12
    }

    @Test
    void eligibilityCapsDoNotApplyInCareerMode() {
        Character c = mensch("Test");
        c.addKnowledgeSkill("Straßenkultur", KnowledgeSkillCategory.STREET);
        KnowledgeSkill skill = c.getKnowledgeSkills().getFirst();
        skill.setRating(1);
        c.setCreated(true);

        assertTrue(c.canSpecializeKnowledgeSkill(skill));
    }

    /** Grund genau dann, wenn Regel oder Kosten die Spezialisierung verhindern (ADR-069, ADR-084). */
    private static void assertProblemMatchesChecks(Character c, Skill s) {
        boolean allowed = c.canSpecializeSkill(s) && c.canAffordSkillSpecialization(s.getSpecialization());
        assertEquals(allowed, c.getSkillSpecializationProblem(s) == null, s.getName());
    }

    @Test
    void problemIsGivenExactlyWhenActiveSkillIsBlocked() {
        Character c = mensch("Test");
        c.raiseGroup("Nahkampf");
        skill(c, "Projektilwaffen").setRating(1);
        c.getSkills().forEach(s -> assertProblemMatchesChecks(c, s));
        c.finalizeCreation(4);
        c.getSkills().forEach(s -> assertProblemMatchesChecks(c, s));
        c.setGmMode(true);
        c.getSkills().forEach(s -> assertProblemMatchesChecks(c, s));
    }

    @Test
    void problemNamesTheReasonForActiveSkills() {
        Character c = mensch("Test");
        c.raiseGroup("Nahkampf");
        Skill bogen = skill(c, "Projektilwaffen");
        assertEquals("Erst ab Wert 1 möglich", c.getSkillSpecializationProblem(bogen));
        assertTrue(String.valueOf(c.getSkillSpecializationProblem(skill(c, "Klingenwaffen"))).contains("Nahkampf"));
        assertTrue(String.valueOf(c.getSkillSpecializationProblem(skill(c, "Exotisches Fahrzeug"))).contains("S. 148"));
        bogen.setRating(1);
        assertNull(c.getSkillSpecializationProblem(bogen));
    }

    @Test
    void problemNamesMissingKarmaInCareerMode() {
        Character c = mensch("Test");
        Skill bogen = skill(c, "Projektilwaffen");
        bogen.setRating(1);
        c.finalizeCreation(4);
        assertEquals(0, c.getKarmaTotal());
        assertEquals("Nicht genug Karma (2 nötig, 0 vorhanden)", c.getSkillSpecializationProblem(bogen));
    }

    @Test
    void problemNamesTheReasonForKnowledgeSkills() {
        Character c = mensch("Test");
        c.setNativeLanguage("Deutsch");
        c.addKnowledgeSkill("Magietheorie", KnowledgeSkillCategory.ACADEMIC);
        KnowledgeSkill theorie = c.getKnowledgeSkills().stream()
                .filter(k -> k.getName().equals("Magietheorie")).findFirst().orElseThrow();
        assertEquals("Erst ab Wert 1 möglich", c.getKnowledgeSkillSpecializationProblem(theorie));
        theorie.setRating(1);
        assertNull(c.getKnowledgeSkillSpecializationProblem(theorie));
        KnowledgeSkill native1 = c.getNativeLanguage();
        assertNotNull(native1);
        assertNotNull(c.getKnowledgeSkillSpecializationProblem(native1));
    }

    private static KnowledgeSkill knowledge(Character c, String name, int rating) {
        c.addKnowledgeSkill(name, KnowledgeSkillCategory.ACADEMIC);
        KnowledgeSkill added = c.getKnowledgeSkills().stream()
                .filter(k -> k.getName().equals(name)).findFirst().orElseThrow();
        added.setRating(rating);
        return added;
    }

    private static void spendAllCreationPoints(Character c) {
        for (AttributeType type : AttributeType.values()) {
            c.getAttribute(type).setValue(6);
        }
        assertTrue(c.getRemainingCreationPoints() <= 0);
    }

    @Test
    void problemNamesMissingCreationPoints() {
        for (CreationMethod method : CreationMethod.values()) {
            Character c = new Character("Test", MetatypeDataLoader.find("Mensch"), method, 750);
            Skill bogen = skill(c, "Projektilwaffen");
            bogen.setRating(1);
            spendAllCreationPoints(c);
            assertTrue(String.valueOf(c.getSkillSpecializationProblem(bogen)).contains(method.getUnit()), method.name());
            bogen.setSpecialization("Bögen");
            assertNull(c.getSkillSpecializationProblem(bogen)); // Umbenennen kostet bei der Erschaffung nichts
        }
    }

    @Test
    void problemNamesKnowledgePoolLimit() {
        Character c = mensch("Test"); // INT 1, LOG 1: 6 freie Punkte, höchstens 12
        KnowledgeSkill erste = knowledge(c, "Geschichte", 6);
        assertNull(c.getKnowledgeSkillSpecializationProblem(erste));
        knowledge(c, "Biologie", 6);
        assertTrue(String.valueOf(c.getKnowledgeSkillSpecializationProblem(erste)).contains("S. 109"));
    }

    @Test
    void problemIsGivenExactlyWhenKnowledgeSkillIsBlocked() {
        for (int second = 0; second <= 6; second++) {
            Character c = mensch("Test");
            c.setNativeLanguage("Deutsch");
            knowledge(c, "Geschichte", 6);
            knowledge(c, "Biologie", second);
            assertKnowledgeProblemMatchesChecks(c);
            c.finalizeCreation(4);
            assertKnowledgeProblemMatchesChecks(c);
            c.setGmMode(true);
            assertKnowledgeProblemMatchesChecks(c);
        }
    }

    private static void assertKnowledgeProblemMatchesChecks(Character c) {
        for (KnowledgeSkill k : c.getKnowledgeSkills()) {
            boolean allowed = c.canSpecializeKnowledgeSkill(k)
                    && c.canAffordKnowledgeSkillSpecialization(k.getSpecialization());
            assertEquals(allowed, c.getKnowledgeSkillSpecializationProblem(k) == null, k.getName());
        }
    }
}
