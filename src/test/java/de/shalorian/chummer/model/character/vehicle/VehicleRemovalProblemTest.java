package de.shalorian.chummer.model.character.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearDataLoader;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Mitgelieferte Teile lassen sich nicht ausbauen, gekaufte und Einbauten in Mitgeliefertem schon. */
class VehicleRemovalProblemTest {

  private static Vehicle vehicle(String name) {
    return new Vehicle(Objects.requireNonNull(VehicleDataLoader.findByName(name), name));
  }

  private static Gear gear(String name, int rating) {
    return new Gear(Objects.requireNonNull(GearDataLoader.findByName(name), name), rating);
  }

  @Test
  void includedPartsOfADroneCannotBeRemoved() {
    Vehicle doberman = vehicle("GM-Nissan Doberman (Mittel)");

    assertEquals(Vehicle.INCLUDED, doberman.mountRemovalProblem(doberman.getMounts().getFirst()));
    for (Gear included : doberman.getIncludedGear()) {
      assertEquals(Vehicle.INCLUDED, doberman.gearRemovalProblem(included), included.getName());
    }
  }

  @Test
  void purchasedPartsAndInstallsInIncludedGearCanBeRemoved() {
    Vehicle bulldog = vehicle("GMC Bulldog Step-Van (Kleinlaster)");
    WeaponMount mount = bulldog.addMount();
    Gear medkit = bulldog.addGear(gear("Medkit", 3));
    Gear sensor = gear("Atmosphärensensor", 2);
    Objects.requireNonNull(bulldog.getSensorPackage()).install(sensor);

    assertNull(bulldog.mountRemovalProblem(mount));
    assertNull(bulldog.gearRemovalProblem(medkit));
    assertNull(bulldog.gearRemovalProblem(sensor));
  }
}
