package de.shalorian.chummer.model.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearDataLoader;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.QualityData;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import de.shalorian.chummer.persistence.CharacterStore;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Gabe Drake und Latente Dracomorphose (RK S. 79–81). */
class DrakeQualityTest {

  private static final String DRAKE_REASON = "Drakes nur mit Adept, Magieradept oder Zauberer (RK S. 79)";

  private Character c;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
  }

  private static QualityData quality(String name) {
    return Objects.requireNonNull(QualityDataLoader.findByName(name), name);
  }

  private void add(String name) {
    c.addQuality(quality(name), false);
  }

  /** RK S. 79: Drake kostet 65 GP, zählt aber nicht gegen die 35-GP-Grenze. */
  @Test
  void drakeIsOutsideTheQualityLimit() {
    int before = c.getRemainingBP();
    add("Drake (Gemeiner Drake)");
    add("Zähigkeit");
    assertEquals(10, c.getPositiveQualityBP());
    assertEquals(75, before - c.getRemainingBP(), "Drake kostet weiter seine GP");
  }

  /** RK S. 79: Magie 1, Askennen und Astralkampf, aber keine anderen magischen Fertigkeiten. */
  @Test
  void drakeIsAwakenedWithAstralSkillsOnly() {
    add("Drake (Seedrake)");
    assertTrue(c.hasMagic());
    assertEquals(1, Objects.requireNonNull(c.getMagicOrResonance()).getValue());
    assertTrue(c.canRaiseSkill(Objects.requireNonNull(c.getSkill("Askennen"))));
    assertTrue(c.canRaiseSkill(Objects.requireNonNull(c.getSkill("Astralkampf"))));
    assertFalse(c.canRaiseSkill(Objects.requireNonNull(c.getSkill("Spruchzauberei"))));
    assertFalse(c.isMagician());
  }

  /** RK S. 79: ohne Adept, Magieradept oder Zauberer keine Initiation und keine Foki. */
  @Test
  void drakeWithoutTraditionCannotInitiateOrBindFoci() {
    add("Drake (Gemeiner Drake)");
    c.setCreated(true);
    assertEquals(DRAKE_REASON, c.getDrakeMagicProblem());
    assertEquals(DRAKE_REASON, c.getInitiation().getModeProblem());
    Gear focus = c.getEquipment().addGear(
        new Gear(Objects.requireNonNull(GearDataLoader.findByName("Kraftfokus")), 1, 1, "", null));
    assertEquals(DRAKE_REASON, c.getFoci().getBindProblem(focus));
  }

  @Test
  void drakeMagicianCanInitiate() {
    add("Drake (Gemeiner Drake)");
    add("Zauberer");
    c.setCreated(true);
    assertNull(c.getDrakeMagicProblem());
    assertNull(c.getInitiation().getModeProblem());
  }

  /** RK S. 80–81: Drake nicht mit Latenter Dracomorphose oder Technomancer; nur bei der Erschaffung. */
  @Test
  void exclusions() {
    add("Drake (Orientalischer Drake)");
    assertEquals("Nicht zusammen mit Drake (Orientalischer Drake)",
        c.getQualityBlockReason(quality("Latente Dracomorphose"), false));
    assertEquals("Nicht zusammen mit Drake (Orientalischer Drake)",
        c.getQualityBlockReason(quality("Technomancer"), false));
    assertEquals("Nur eine Stufe bzw. Variante von „Drake“",
        c.getQualityBlockReason(quality("Drake (Seedrake)"), false));
    Character other = new Character("Latent", MetatypeDataLoader.find("Mensch"));
    other.getRuleOptions().setBookEnabled("RC", true);
    other.addQuality(quality("Technomancer"), false);
    assertEquals("Nicht zusammen mit Technomancer", other.getQualityBlockReason(quality("Latente Dracomorphose"), false));
    Character career = new Character("Karriere", MetatypeDataLoader.find("Mensch"));
    career.setCreated(true);
    assertEquals("Nur bei der Erschaffung wählbar (GRW S. 313)",
        career.getQualityBlockReason(quality("Drake (Seedrake)"), false));
  }

  /** RK S. 80: Gemeiner Drake KON +4, STR +5; gefiederter GES, KON, REA je +2; nur Anzeige. */
  @Test
  void dracoformAttributes() {
    c.getAttribute(AttributeType.BOD).setValue(3);
    c.getAttribute(AttributeType.STR).setValue(3);
    add("Drake (Gemeiner Drake)");
    assertEquals(Map.of(AttributeType.BOD, 7, AttributeType.STR, 8), c.getDracoformAttributes());
    assertEquals(3, c.getAugmentedAttributeValue(AttributeType.BOD));

    Character feathered = new Character("Gefiedert", MetatypeDataLoader.find("Mensch"));
    feathered.addQuality(quality("Drake (Gefiederter Drake)"), false);
    assertEquals(Map.of(AttributeType.AGI, 3, AttributeType.BOD, 3, AttributeType.REA, 3),
        feathered.getDracoformAttributes());
  }

  /** RK S. 79: Adeptenkräfte wirken in beiden Gestalten. */
  @Test
  void adeptPowersCountInDracoform() {
    add("Drake (Gemeiner Drake)");
    add("Adept");
    Objects.requireNonNull(c.getMagicOrResonance()).setValue(2);
    AdeptTestSupport.buy(c, "Gesteigertes körperliches Attribut", "STR", 1);
    assertEquals(1 + 1 + 5, c.getDracoformAttributes().get(AttributeType.STR));
  }

  /** Verliert ein initiierter Drake den Zauberer (Spielleiter-Modus), sperrt das Initiation und Foki mit Hinweis. */
  @Test
  void drakeLosingTheMagicianGiftIsReported() {
    add("Drake (Gemeiner Drake)");
    add("Zauberer");
    Objects.requireNonNull(c.getMagicOrResonance()).setValue(3);
    c.setCreated(true);
    c.setGmMode(true);
    c.getInitiation().raiseGrade();
    assertNull(c.getDrakeMagicHint());
    var magician = c.getSelectedQualities().getLast();
    assertTrue(c.getQualityRemovalConsequences(magician)
        .contains("Initiation und gebundene Foki werden gesperrt (RK S. 79)"));
    c.removeQuality(magician);
    assertEquals("Initiation und gebundene Foki gesperrt: " + DRAKE_REASON, c.getDrakeMagicHint());
  }

  @Test
  void roundTrip() {
    add("Wechselbalg (Klasse I)");
    add("Hellhörig");
    add("Drake (Gemeiner Drake)");
    Character loaded = CharacterStore.restore(CharacterStore.snapshot(c));
    assertEquals(List.of("Wechselbalg (Klasse I)", "Hellhörig", "Drake (Gemeiner Drake)"),
        loaded.getSelectedQualities().stream().map(q -> q.data().name()).toList());
    assertTrue(loaded.isChangeling());
    assertEquals(c.getPositiveQualityBP(), loaded.getPositiveQualityBP());
    assertTrue(loaded.hasMagic());
    assertFalse(loaded.getDracoformAttributes().isEmpty());
  }
}
