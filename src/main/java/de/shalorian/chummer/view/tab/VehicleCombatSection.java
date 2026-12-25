package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.skill.DicePool;
import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.model.character.vehicle.VehiclePoolCell;
import de.shalorian.chummer.model.character.vehicle.VehiclePoolRow;
import de.shalorian.chummer.model.character.vehicle.VehiclePools;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Banner;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.SectionHeader;
import de.shalorian.chummer.view.grid.ConditionBoxes;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Kampfwerte im Detail eines Fahrzeugs (ADR-100): die Pools der Tabelle „Häufige Rigger-/Drohnenproben“ (GRW S. 287)
 * je Steuerungsart, mit Aufschlüsselung im Tooltip, und der Zustandsmonitor (S. 197; Schaden eintragen nur im
 * Karrieremodus, wie beim Charakter). Die Fahrzeugprobe des Fahrers (S. 198) steht im Kopf des Details.
 */
final class VehicleCombatSection {

  private static final int BOXES_PER_ROW = 10;

  private VehicleCombatSection() {
  }

  static @NonNull Node pools(@NonNull Character character, @NonNull Vehicle vehicle) {
    VBox box = new VBox(8, new SectionHeader("Würfelpools (GRW S. 287)",
        AppText.small("Fertigkeit: " + vehicle.getData().skill())));
    DataGrid<VehiclePoolRow> grid = new DataGrid<>(List.of(
        GridColumn.text("Probe", VehiclePoolRow::test).growing(),
        GridColumn.node("Hineingespr.", cell(VehiclePoolRow::jumpedIn)),
        GridColumn.node("Autonom", cell(VehiclePoolRow::autonomous)),
        GridColumn.node("Fernst.", cell(VehiclePoolRow::remote))));
    grid.show(VehiclePools.of(character, vehicle));
    box.getChildren().add(grid);
    if (vehicle.hasRiggerAdapter() && !character.getMatrixAccess().isVirtual()) {
      box.getChildren().add(Banner.info("Hineinspringen geht nur in VR (GRW S. 286): "
          + Optional.ofNullable(character.getMatrixAccessHint()).orElse("VR fehlt")));
    }
    return box;
  }

  /** Zahl der Würfel mit Aufschlüsselung im Tooltip, „–“ mit dem Grund, wo die Probe nicht geht. */
  private static @NonNull Function<VehiclePoolRow, Node> cell(@NonNull Function<VehiclePoolRow, VehiclePoolCell> of) {
    return row -> {
      VehiclePoolCell cell = of.apply(row);
      DicePool pool = cell.pool();
      AppText value = AppText.numberSmall(pool == null ? Numbers.NO_VALUE : Numbers.integer(pool.dice()));
      value.setTooltip(new Tooltip(pool == null ? cell.note() : pool.breakdown()));
      return value;
    };
  }

  /** Kästchen n setzt den Schaden auf n, ein Klick auf das letzte gefüllte leert es (wie im Status-Panel). */
  static @NonNull Node damage(@NonNull Character character, @NonNull Vehicle vehicle,
      @NonNull VehicleActions actions) {
    VBox box = new VBox(8, new SectionHeader("Zustandsmonitor", AppText.numberSmall(
        "%d / %d".formatted(vehicle.getDamage(), vehicle.getConditionMonitor()))),
        ConditionBoxes.grid(vehicle.getConditionMonitor(), vehicle.getDamage(), BOXES_PER_ROW, character.isCreated(),
            damage -> actions.setDamage(vehicle, damage)));
    if (!character.isCreated()) {
      box.getChildren().add(AppText.small("Schaden wird im Karrieremodus eingetragen."));
    }
    return box;
  }
}
