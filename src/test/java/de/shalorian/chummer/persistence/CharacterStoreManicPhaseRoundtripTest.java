package de.shalorian.chummer.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.ManicPhase;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Die Phase von Manisch-depressiv (RK S. 112) übersteht Speichern und Laden; ohne Eintrag gilt stabil. */
class CharacterStoreManicPhaseRoundtripTest {

  @Test
  void manicPhaseRoundtrip() {
    Character c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Manisch-depressiv")), false);
    c.setManicPhase(ManicPhase.DEPRESSIVE);
    assertEquals(ManicPhase.DEPRESSIVE, CharacterStore.restore(CharacterStore.snapshot(c)).getManicPhase());
  }

  @Test
  void unknownPhaseFallsBackToStable() {
    Character c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    CharacterData data = CharacterStore.toData(c);
    data.manicPhase = "UNBEKANNT";
    assertEquals(ManicPhase.STABLE, CharacterStore.fromData(data).getManicPhase());
  }
}
