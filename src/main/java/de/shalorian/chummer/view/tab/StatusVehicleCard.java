package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.grid.MonitorBoxRow;
import de.shalorian.chummer.view.shell.StatusLabels;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Karten „Fahrzeugzustand“ und „Drohnenzustand“ des Status-Panels (ADR-101): zuklappbar, im Kopf die Zusammenfassung
 * ({@link StatusLabels#vehicleSummary}), je Fahrzeug der Name (Sprung zur Fahrzeugseite) und die Kästchen des
 * Zustandsmonitors (GRW S. 197, nur körperlich, ohne Verletzungsmodifikator). Kästchen nur im Karrieremodus klickbar.
 */
final class StatusVehicleCard {

  private StatusVehicleCard() {
  }

  /**
   * @param drones      Drohnen statt der übrigen Fahrzeuge
   * @param showVehicle Sprung zur Fahrzeugseite mit dem Fahrzeug gewählt
   */
  static @NonNull Card of(@NonNull Character c, @NonNull List<Vehicle> vehicles, boolean drones,
      @NonNull StatusPanelState state, @NonNull Runnable onChanged, @NonNull Consumer<Vehicle> showVehicle) {
    Card card = Card.flat(drones ? "Drohnenzustand" : "Fahrzeugzustand")
        .withTrailing(AppText.small(StatusLabels.vehicleSummary(vehicles))
            .withTone(StatusLabels.vehicleTone(vehicles)))
        .withCollapsible(state.isExpanded(drones));
    card.expandedProperty().subscribe(expanded -> state.setExpanded(drones, expanded));
    for (Vehicle vehicle : vehicles) {
      card.getContent().add(vehicleRow(c, vehicle, onChanged, showVehicle));
    }
    return card;
  }

  private static @NonNull Node vehicleRow(@NonNull Character c, @NonNull Vehicle vehicle,
      @NonNull Runnable onChanged, @NonNull Consumer<Vehicle> showVehicle) {
    AppButton name = AppButton.tertiary(vehicle.getName(), () -> showVehicle.accept(vehicle))
        .withHint(vehicle.getName() + " auf der Seite „Fahrzeuge & Drohnen“ zeigen").compact();
    name.setMinWidth(0);
    name.setAlignment(Pos.CENTER_LEFT);
    int damage = vehicle.getDamage();
    FlowPane boxes = MonitorBoxRow.build(vehicle.getConditionMonitor(), damage, "cm-mini-physical", c.isCreated(),
        _ -> false, value -> {
          vehicle.setDamage(value);
          onChanged.run();
        });
    StatusMonitorCard.lockedHint(boxes, c.isCreated());
    return new VBox(4, StatusRows.row(name, StatusMonitorCard.ratio(damage, vehicle.getConditionMonitor()),
        damage > 0 ? Tone.ERROR : null, vehicle.isDestroyed() ? "Zustandsmonitor voll: zerstört (GRW S. 197)" : null),
        boxes);
  }
}
