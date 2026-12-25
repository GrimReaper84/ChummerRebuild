package de.shalorian.chummer.view.shell;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.model.character.vehicle.VehicleDataLoader;
import de.shalorian.chummer.view.component.Tone;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Verletzungsanzeige im Status-Knopf und Zusammenfassung der Fahrzeugkarten. */
class StatusLabelsTest {

  private static Vehicle vehicle(String name) {
    return new Vehicle(Objects.requireNonNull(VehicleDataLoader.findByName(name), name));
  }

  @Test
  void woundTextIsOkWithoutModifier() {
    assertEquals("OK", StatusLabels.woundText(0));
  }

  @Test
  void woundTextUsesTrueMinusSign() {
    assertEquals("−1", StatusLabels.woundText(-1));
    assertEquals("−3", StatusLabels.woundText(-3));
  }

  @Test
  void allVehiclesIntact() {
    assertEquals("2 intakt", StatusLabels.vehicleSummary(
        List.of(vehicle("GMC Bulldog Step-Van (Kleinlaster)"), vehicle("GM-Nissan Doberman (Mittel)"))));
  }

  @Test
  void damagedVehicleIsCounted() {
    Vehicle bulldog = vehicle("GMC Bulldog Step-Van (Kleinlaster)");
    bulldog.setDamage(3);
    assertEquals("1 beschädigt",
        StatusLabels.vehicleSummary(List.of(bulldog, vehicle("GM-Nissan Doberman (Mittel)"))));
  }

  @Test
  void toneFollowsTheWorstVehicle() {
    Vehicle bulldog = vehicle("GMC Bulldog Step-Van (Kleinlaster)");
    Vehicle doberman = vehicle("GM-Nissan Doberman (Mittel)");
    assertEquals(Tone.ACCENT, StatusLabels.vehicleTone(List.of(bulldog, doberman)));
    bulldog.setDamage(1);
    assertEquals(Tone.WARNING, StatusLabels.vehicleTone(List.of(bulldog, doberman)));
    doberman.setDamage(doberman.getConditionMonitor());
    assertEquals(Tone.ERROR, StatusLabels.vehicleTone(List.of(bulldog, doberman)));
  }

  @Test
  void destroyedVehiclesAreListedSeparately() {
    Vehicle bulldog = vehicle("GMC Bulldog Step-Van (Kleinlaster)");
    bulldog.setDamage(2);
    Vehicle doberman = vehicle("GM-Nissan Doberman (Mittel)");
    doberman.setDamage(doberman.getConditionMonitor());
    assertEquals("1 beschädigt · 1 zerstört", StatusLabels.vehicleSummary(List.of(bulldog, doberman)));
    assertEquals("1 zerstört", StatusLabels.vehicleSummary(List.of(doberman)));
  }
}
