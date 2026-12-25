package de.shalorian.chummer.model.character.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Sperrgrund für „Einbauen“ auf der Ausrüstungsseite (GRW S. 379/380, ADR-099). */
class GearInstallProblemTest {

  private static Gear gear(String name, int rating) {
    return new Gear(Objects.requireNonNull(GearDataLoader.findByName(name), name), rating);
  }

  @Test
  void emptyDevicesTakeSomething() {
    assertNull(gear("Meta Link", 0).installProblem());
    assertNull(gear("Brille", 2).installProblem());
  }

  @Test
  void itemWithoutInstallsNamesTheReason() {
    assertEquals("Taschenlampe nimmt keine Einbauten auf", gear("Taschenlampe", 0).installProblem());
  }

  @Test
  void fullCapacityNamesTheOccupation() {
    Gear goggles = gear("Brille", 2);
    goggles.install(gear("Restlichtverstärkung", 0));
    goggles.install(gear("Infrarot", 0));
    assertEquals("Kein weiterer Einbau möglich (2 von 2 belegt)", goggles.installProblem());
  }
}
