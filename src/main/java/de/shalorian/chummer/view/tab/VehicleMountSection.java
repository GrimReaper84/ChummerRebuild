package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.model.character.vehicle.VehicleModification;
import de.shalorian.chummer.model.character.vehicle.WeaponMount;
import de.shalorian.chummer.model.character.weapon.Weapon;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.SectionHeader;
import de.shalorian.chummer.view.component.StatTile;
import java.util.List;
import java.util.Set;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Abschnitt „Halterungen &amp; Waffen“ im Detail eines Fahrzeugs (ADR-100): „Halterung einbauen“ mit Sperrgrund
 * (höchstens Rumpf ÷ 3, GRW S. 395/396), darunter je Halterung eine aufklappbare Zeile mit Herkunft, Waffe, Preis und
 * den Knöpfen zum Einsetzen bzw. Herausnehmen der Waffe und zum Ausbauen der Halterung. Aufgeklappt stehen die Werte
 * und Reichweiten der Waffe (S. 179) wie auf der Waffen-Seite, ohne Würfelpools (Fahrzeugwaffen, S. 203, 287).
 */
final class VehicleMountSection {

  private static final double TILE_WIDTH = 96;

  private VehicleMountSection() {
  }

  /** @param open aufgeklappte Zeilen; gehört der Karte, damit sie nach einer Änderung aufgeklappt bleiben */
  static @NonNull Node of(@NonNull Vehicle vehicle, @NonNull VehicleActions actions, @NonNull Set<WeaponMount> open) {
    AppButton add = AppButton.secondary("Halterung einbauen", () -> actions.addMount(vehicle))
        .withIcon(FontAwesomeSolid.PLUS);
    String problem = vehicle.mountProblem();
    if (problem != null) {
      add.block(problem);
    }
    VBox box = new VBox(8, new SectionHeader("Halterungen & Waffen", add));
    if (vehicle.getMounts().isEmpty()) {
      box.getChildren().add(AppText.small("Keine Halterungen"));
      return box;
    }
    DataGrid<WeaponMount> grid = new DataGrid<>(List.of(
        GridColumn.node("Halterung", mount -> mountName(vehicle, mount)),
        GridColumn.node("Waffe", VehicleMountSection::weaponName).growing(),
        GridColumn.number("Preis", mount -> price(mount)),
        GridColumn.action(mount -> actions(vehicle, mount, actions))))
        .expandable(mount -> details(vehicle, mount), open);
    grid.show(vehicle.getMounts());
    box.getChildren().add(grid);
    return box;
  }

  private static @NonNull Node mountName(@NonNull Vehicle vehicle, @NonNull WeaponMount mount) {
    return new VBox(AppText.body("Halterung " + (vehicle.getMounts().indexOf(mount) + 1)),
        AppText.small(mount.isIncluded() ? "mitgeliefert" : "nachgerüstet"));
  }

  private static @NonNull Node weaponName(@NonNull WeaponMount mount) {
    Weapon weapon = mount.getWeapon();
    if (weapon == null) {
      return AppText.small("frei");
    }
    WeaponDetails d = WeaponDetails.ofMounted(weapon);
    AppText name = AppText.body(d.name());
    name.setWrapText(true);
    AppText values = AppText.small("Schaden %s · PB %s · %s".formatted(d.damage(), d.armorPiercing(), d.mode()));
    values.setWrapText(true);
    return new VBox(name, values);
  }

  /** Waffe samt Zubehör plus nachgerüstete Halterung; eine leere mitgelieferte kostet nichts extra. */
  private static @NonNull String price(@NonNull WeaponMount mount) {
    Weapon weapon = mount.getWeapon();
    int cost = (weapon == null ? 0 : weapon.getTotalNuyenCost())
        + (mount.isIncluded() ? 0 : VehicleModification.WEAPON_MOUNT.cost());
    return cost == 0 ? Numbers.NO_VALUE : Numbers.nuyen(cost);
  }

  private static @NonNull Node actions(@NonNull Vehicle vehicle, @NonNull WeaponMount mount,
      @NonNull VehicleActions actions) {
    Weapon weapon = mount.getWeapon();
    AppButton weaponButton = weapon == null
        ? AppButton.icon(FontAwesomeSolid.CROSSHAIRS, "Waffe einsetzen", () -> actions.mountWeapon(vehicle, mount))
        : AppButton.icon(FontAwesomeSolid.EJECT, weapon.getDisplayName() + " herausnehmen",
            () -> actions.unmountWeapon(vehicle, mount));
    AppButton remove = AppButton.icon(FontAwesomeSolid.TRASH, "Halterung ausbauen",
        () -> actions.removeMount(vehicle, mount));
    String problem = vehicle.mountRemovalProblem(mount);
    if (problem != null) {
      remove.block(problem);
    }
    HBox box = new HBox(4, weaponButton.compact(), remove.compact());
    box.setAlignment(Pos.CENTER_RIGHT);
    return box;
  }

  private static @NonNull Node details(@NonNull Vehicle vehicle, @NonNull WeaponMount mount) {
    AppText text = AppText.small(VehicleDetails.mountText(vehicle, mount) + ". Platz für eine Waffe bis LMG und "
        + "250 Schuss (GRW S. 395).");
    text.setWrapText(true);
    VBox box = new VBox(8, text);
    Weapon weapon = mount.getWeapon();
    if (weapon != null) {
      WeaponDetails d = WeaponDetails.ofMounted(weapon);
      box.getChildren().addAll(new AdaptiveGrid(TILE_WIDTH, 4,
              StatTile.of("Schaden", d.damage(), "Schaden"),
              StatTile.of("PB", d.armorPiercing(), "Panzerungsbrechend"),
              StatTile.of("RK", d.recoil(), "Rückstoßkompensation"),
              StatTile.of("Modus", d.mode(), "Feuermodi"),
              StatTile.of("Munition", d.ammo(), "Magazin bzw. Ladung"),
              StatTile.of("RW", d.reach(), "Reichweite im Nahkampf"),
              StatTile.of("Verfügb.", d.availability(), "Verfügbarkeit"),
              StatTile.of("Preis", Numbers.nuyen(weapon.getTotalNuyenCost()), "Waffe samt Zubehör")),
          WeaponDetail.ranges(d),
          AppText.small("Würfelpools für Fahrzeugwaffen folgen später (GRW S. 203, 287)."));
    }
    return box;
  }
}
