package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearCombatStats;
import de.shalorian.chummer.model.character.gear.GearData;
import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.SectionHeader;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.component.StepperState;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Abschnitt „Ausrüstung“ im Detail eines Fahrzeugs (ADR-100): erst die mitgelieferte (Sensorpaket, Autosofts, Medkit),
 * dann die gekaufte, jeweils gefolgt von ihren Einbauten als „↳“-Zeilen. Je Zeile Tabelle, Kapazität und Menge,
 * der Preis ohne Einbauten bzw. „mitgeliefert“ und die Knöpfe „Einbauen“ (Kapazität, GRW S. 379/380) und
 * „Entfernen“; Mitgeliefertes ist mit Grund gesperrt. Aufgeklappt stehen der Mengen-Stepper (Packungsschritte,
 * weniger ist Verbrauch), Stufe, Verfügbarkeit, Gerätestufe, Kampf- und Matrixwerte, Hinweis und Quelle.
 */
final class VehicleGearSection {

  private VehicleGearSection() {
  }

  /** @param open aufgeklappte Zeilen; gehört der Karte, damit sie nach einer Änderung aufgeklappt bleiben */
  static @NonNull Node of(@NonNull Vehicle vehicle, @NonNull VehicleActions actions, @NonNull Set<Gear> open) {
    VBox box = new VBox(8, new SectionHeader("Ausrüstung",
        AppButton.secondary("Ausrüstung hinzufügen", () -> actions.addGear(vehicle)).withIcon(FontAwesomeSolid.PLUS)));
    List<Gear> lines = new ArrayList<>();
    // Gerät je Einbau; Einbauten stehen direkt unter ihrem Gerät
    IdentityHashMap<Gear, Gear> deviceOf = new IdentityHashMap<>();
    Stream.concat(vehicle.getIncludedGear().stream(), vehicle.getGear().stream()).forEach(gear -> {
      lines.add(gear);
      gear.getInstalled().forEach(child -> {
        lines.add(child);
        deviceOf.put(child, gear);
      });
    });
    if (lines.isEmpty()) {
      box.getChildren().add(AppText.small("Keine Ausrüstung"));
      return box;
    }
    DataGrid<Gear> grid = new DataGrid<>(List.of(
        GridColumn.node("Gegenstand", (Gear gear) -> name(gear, deviceOf.get(gear))).growing(),
        GridColumn.number("Preis", gear -> price(vehicle, gear)),
        GridColumn.action(gear -> actions(vehicle, gear, deviceOf.get(gear), actions))))
        .expandable(gear -> details(vehicle, gear, deviceOf.get(gear), actions), open);
    grid.show(lines);
    box.getChildren().add(grid);
    return box;
  }

  /** Name (Einbauten mit „↳“), darunter klein GRW-Tabelle, Kapazität und bei teilbaren Gegenständen die Menge. */
  private static @NonNull Node name(@NonNull Gear gear, @Nullable Gear device) {
    GearDetails d = GearDetails.of(gear);
    AppText name = AppText.body((device == null ? "" : "↳\u00A0") + d.name());
    name.setWrapText(true);
    List<String> kind = new ArrayList<>(List.of(d.category()));
    if (!d.capacity().isEmpty()) {
      kind.add(d.capacity());
    }
    if (!gear.getData().isSingleItem()) {
      kind.add(gear.getData().unit().format(gear.getQuantity()));
    }
    AppText small = AppText.small(String.join(" · ", kind));
    small.setWrapText(true);
    return new VBox(name, small);
  }

  /**
   * Preis ohne Einbauten, die ihre eigenen Zeilen haben; „inkl. Einbauten“ wäre doppelt. Mitgeliefertes kostet nichts
   * extra.
   */
  private static @NonNull String price(@NonNull Vehicle vehicle, @NonNull Gear gear) {
    return vehicle.isIncluded(gear) ? "mitgeliefert" : Numbers.nuyen(gear.getOwnNuyenCost());
  }

  /** Stepper in Packungsschritten für teilbare gekaufte Gegenstände im Fahrzeug, sonst {@code null}. */
  private static @Nullable Node stepper(@NonNull Vehicle vehicle, @NonNull Gear gear, @Nullable Gear device,
      @NonNull VehicleActions actions) {
    GearData data = gear.getData();
    if (data.isSingleItem() || device != null || vehicle.isIncluded(gear)) {
      return null;
    }
    Stepper stepper = new Stepper();
    stepper.show(new StepperState(gear.getQuantity(), data.packSize(), Integer.MAX_VALUE, null,
        "Mindestens eine Packung bleibt; ganz weg über Entfernen"));
    stepper.setOnIncrease(() -> actions.addPack(gear));
    stepper.setOnDecrease(() -> actions.removePack(gear));
    AppText hint = AppText.small("In Packungen zu " + data.unit().format(data.packSize())
        + "; weniger gilt als verbraucht, ohne Erstattung.");
    hint.setWrapText(true);
    HBox box = new HBox(8, stepper, hint);
    box.setAlignment(Pos.CENTER_LEFT);
    return box;
  }

  private static @NonNull Node actions(@NonNull Vehicle vehicle, @NonNull Gear gear, @Nullable Gear device,
      @NonNull VehicleActions actions) {
    HBox box = new HBox(4);
    box.setAlignment(Pos.CENTER_RIGHT);
    if (!gear.getData().accepts().isEmpty()) {
      AppButton install = AppButton.icon(FontAwesomeSolid.PUZZLE_PIECE, "In " + gear.getDisplayName() + " einbauen",
          () -> actions.install(vehicle, gear));
      String problem = gear.installProblem();
      if (problem != null) {
        install.block(problem);
      }
      box.getChildren().add(install.compact());
    }
    AppButton remove = AppButton.icon(FontAwesomeSolid.TRASH, gear.getDisplayName()
        + (device == null ? " entfernen" : " ausbauen"), () -> actions.removeGear(vehicle, gear, device));
    String problem = vehicle.gearRemovalProblem(gear);
    if (problem != null) {
      remove.block(problem);
    }
    box.getChildren().add(remove.compact());
    return box;
  }

  /**
   * Was nicht in die Zeile passt: der Mengen-Stepper, Stufe, Verfügbarkeit, Gerätestufe, Kampf- und Matrixwerte,
   * Hinweis und Quelle.
   */
  private static @NonNull Node details(@NonNull Vehicle vehicle, @NonNull Gear gear, @Nullable Gear device,
      @NonNull VehicleActions actions) {
    GearDetails d = GearDetails.of(gear);
    List<String> values = new ArrayList<>();
    if (gear.getData().hasRating()) {
      values.add("Stufe " + d.rating());
    }
    values.add("Verf. " + d.availability());
    values.add(d.packPrice());
    if (!d.extraLabel().isEmpty() && !d.extra().isEmpty()) {
      values.add(d.extraLabel() + ": " + d.extra());
    }
    GearCombatStats combat = d.combat();
    if (combat != null) {
      values.add((d.ammunition() ? "Schadensmod. " : "Schaden ") + combat.damage());
      values.add((d.ammunition() ? "PB-Mod. " : "PB ") + combat.armorPiercing());
      values.add(d.ammunition() ? "Panzerung " + combat.armorType() : "Sprengwirkung " + combat.blast());
    }
    if (gear.getData().deviceRating() > 0) {
      values.add("Gerätestufe " + d.deviceRating());
    }
    if (d.commlink()) {
      values.add("Prozessor %s · Signal %s · Firewall %s · System %s · Programme %s".formatted(d.processor(),
          d.signal(), d.firewall(), d.system(), d.processorLimit()));
    }
    AppText text = AppText.small(String.join(" · ", values));
    text.setWrapText(true);
    VBox box = new VBox(4, text);
    Node stepper = stepper(vehicle, gear, device, actions);
    if (stepper != null) {
      box.getChildren().addFirst(stepper);
    }
    if (!d.note().isEmpty()) {
      AppText note = AppText.small(d.note());
      note.setWrapText(true);
      box.getChildren().add(note);
    }
    box.getChildren().add(AppText.small(d.source()));
    return box;
  }
}
