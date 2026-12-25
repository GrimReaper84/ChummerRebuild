package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearData;
import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.model.character.vehicle.VehicleModification;
import de.shalorian.chummer.model.character.vehicle.WeaponMount;
import de.shalorian.chummer.model.character.weapon.Weapon;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.GearSelectDialogController;
import de.shalorian.chummer.view.dialog.VehicleSelectDialogController;
import de.shalorian.chummer.view.dialog.WeaponSelectDialogController;
import java.io.IOException;
import java.util.function.Consumer;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Aktionen der Seite Fahrzeuge &amp; Drohnen (ADR-100): Kauf von Fahrzeugen, Riggeradapter, Halterungen (GRW S. 395,
 * 396), Waffen, Ausrüstung samt Einbauten und Matrix-Upgrades (S. 260/261) über die Auswahldialoge; Menge, Verkauf,
 * Ausbauen und Entfernen; Schaden am Zustandsmonitor (S. 197). Bei der Erschaffung zählt ein Kauf gegen das
 * Ressourcengeld, im Karrieremodus wird er nach Bestätigung abgebucht ({@link TabServices#purchaseFailed}). Entfernen
 * und Ausbauen fragen nach ({@link TabServices#confirmRemoval}). Mitgelieferte Teile sperrt die Seite mit Grund; die
 * Handler prüfen nur, was erst nach der Auswahl im Dialog feststeht.
 */
final class VehicleActions {

  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull Runnable onChanged;
  private final @NonNull Runnable onRedraw;

  /**
   * @param onChanged zieht die Seite nach und meldet die geänderten Kosten an den Charakterbogen
   * @param onRedraw  zieht nur die Seite nach (Schaden ändert keine Kosten)
   */
  VehicleActions(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull Runnable onChanged,
      @NonNull Runnable onRedraw) {
    this.host = host;
    this.character = character;
    this.onChanged = onChanged;
    this.onRedraw = onRedraw;
  }

  private void change(@NonNull Runnable mutation) {
    mutation.run();
    onChanged.run();
  }

  /** Öffnet den Katalog und kauft die Wahl; {@code bought} wählt danach das neue Fahrzeug aus. */
  void addVehicle(@NonNull Consumer<Vehicle> bought) {
    try {
      DialogHandle dialog = host.services().openDialog("VehicleSelectDialog.fxml", "Fahrzeug hinzufügen");
      VehicleSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(vehicle -> {
        if (host.services().purchaseFailed(character, vehicle.getName(), vehicle.getNuyenCost())) {
          return;
        }
        change(() -> character.getEquipment().addVehicle(vehicle));
        bought.accept(vehicle);
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Verkauf im Karrieremodus mit Erlösabfrage (GRW S. 358), samt Ausstattung. */
  void sell(@NonNull Vehicle vehicle) {
    if (host.services().sell(character, vehicle.getName(), vehicle.getNuyenCost())) {
      change(() -> character.getEquipment().removeVehicle(vehicle));
    }
  }

  void remove(@NonNull Vehicle vehicle) {
    if (host.services().confirmRemoval(character,
        "Fahrzeug entfernen?", "„%s“ wird samt Ausstattung entfernt.".formatted(vehicle.getName()),
        "Entfernen")) {
      change(() -> character.getEquipment().removeVehicle(vehicle));
    }
  }

  void addRiggerAdapter(@NonNull Vehicle vehicle) {
    if (modificationFailed(vehicle, VehicleModification.RIGGER_ADAPTER)) {
      return;
    }
    change(vehicle::installRiggerAdapter);
  }

  void removeRiggerAdapter(@NonNull Vehicle vehicle) {
    if (host.services().confirmRemoval(character,
        "Riggeradapter ausbauen?", "Der Riggeradapter wird aus „%s“ ausgebaut.".formatted(vehicle.getName()),
        "Ausbauen")) {
      change(vehicle::removeRiggerAdapter);
    }
  }

  void addMount(@NonNull Vehicle vehicle) {
    if (modificationFailed(vehicle, VehicleModification.WEAPON_MOUNT)) {
      return;
    }
    change(vehicle::addMount);
  }

  /** Baut eine nachgerüstete Halterung samt Waffe aus. */
  void removeMount(@NonNull Vehicle vehicle, @NonNull WeaponMount mount) {
    Weapon weapon = mount.getWeapon();
    String text = "Die Halterung wird aus „%s“ ausgebaut".formatted(vehicle.getName())
        + (weapon == null ? "." : ", samt „%s“.".formatted(weapon.getDisplayName()));
    if (host.services().confirmRemoval(character, "Halterung ausbauen?", text, "Ausbauen")) {
      change(() -> vehicle.removeMount(mount));
    }
  }

  /** Öffnet die Waffenauswahl für die leere Halterung {@code mount}; ob die Waffe passt, prüft das Fahrzeug. */
  void mountWeapon(@NonNull Vehicle vehicle, @NonNull WeaponMount mount) {
    try {
      DialogHandle dialog = host.services().openDialog("WeaponSelectDialog.fxml", "Waffe für " + vehicle.getName());
      WeaponSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setMountTarget(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(weapon -> {
        String problem = vehicle.weaponProblem(mount, weapon.getData());
        if (problem != null) {
          host.services().warn("Waffe passt nicht", problem);
          return;
        }
        if (host.services().purchaseFailed(character,
            weapon.getDisplayName() + " für " + vehicle.getName(), weapon.getTotalNuyenCost())) {
          return;
        }
        change(() -> vehicle.mountWeapon(mount, weapon));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  void unmountWeapon(@NonNull Vehicle vehicle, @NonNull WeaponMount mount) {
    Weapon weapon = mount.getWeapon();
    if (weapon != null && host.services().confirmRemoval(character,
        "Waffe herausnehmen?", "„%s“ wird aus „%s“ entfernt."
        .formatted(weapon.getDisplayName(), vehicle.getName()), "Herausnehmen")) {
      change(() -> vehicle.unmountWeapon(mount));
    }
  }

  /** Legt einen Gegenstand ins Fahrzeug; gleiche werden zusammengeführt ({@link Vehicle#addGear}). */
  void addGear(@NonNull Vehicle vehicle) {
    try {
      DialogHandle dialog = host.services().openDialog("GearSelectDialog.fxml", "Ausrüstung für " + vehicle.getName());
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(gear -> {
        if (host.services().purchaseFailed(character,
            gear.getDisplayName() + " für " + vehicle.getName(), gear.getNuyenCost())) {
          return;
        }
        change(() -> vehicle.addGear(gear));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Öffnet die Auswahl gefiltert auf das, was {@code device} aufnimmt (z.B. Sensoren im Sensorpaket, GRW S. 380). */
  void install(@NonNull Vehicle vehicle, @NonNull Gear device) {
    try {
      DialogHandle dialog = host.services().openDialog("GearSelectDialog.fxml", "Einbau in " + device.getDisplayName());
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setInstallTarget(character, device);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(child -> {
        if (host.services().purchaseFailed(character,
            child.getDisplayName() + " für " + vehicle.getName(), child.getNuyenCost())) {
          return;
        }
        change(() -> device.install(child));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Entfernt einen Gegenstand samt Einbauten bzw. baut einen Einbau aus seinem Gerät aus. */
  void removeGear(@NonNull Vehicle vehicle, @NonNull Gear gear, @Nullable Gear device) {
    boolean confirmed = device == null
        ? host.services().confirmRemoval(character,
            "Gegenstand entfernen?", "„%s“ wird %sentfernt.".formatted(gear.getDisplayName(),
            gear.getInstalled().isEmpty() ? "" : "mit allen Einbauten "), "Entfernen")
        : host.services().confirmRemoval(character,
            "Einbau ausbauen?", "„%s“ wird aus „%s“ ausgebaut.".formatted(gear.getDisplayName(),
            device.getDisplayName()), "Ausbauen");
    if (confirmed) {
      change(() -> vehicle.removeGear(gear));
    }
  }

  /** Eine Packung mehr; kostet im Karrieremodus den Packungspreis. */
  void addPack(@NonNull Gear gear) {
    GearData data = gear.getData();
    if (host.services().purchaseFailed(character,
        data.name() + " +" + data.unit().format(data.packSize()), gear.getPackPrice())) {
      return;
    }
    change(gear::addPack);
  }

  /** Eine Packung weniger (verbraucht, ohne Erstattung); die letzte geht nur über Entfernen. */
  void removePack(@NonNull Gear gear) {
    if (gear.canRemovePack()) {
      change(gear::removePack);
    }
  }

  /** Kauft ein Hardware-Modul oder Softwarepaket (GRW S. 260/261); der Dialog zeigt nur, was passt. */
  void addMatrixUpgrade(@NonNull Vehicle vehicle) {
    try {
      DialogHandle dialog = host.services().openDialog("GearSelectDialog.fxml",
          "Matrix-Upgrade für " + vehicle.getName());
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setVehicleUpgradeTarget(character, vehicle);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(upgrade -> {
        if (host.services().purchaseFailed(character,
            upgrade.getDisplayName() + " für " + vehicle.getName(), upgrade.getNuyenCost())) {
          return;
        }
        change(() -> vehicle.addMatrixUpgrade(upgrade));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  void removeMatrixUpgrade(@NonNull Vehicle vehicle, @NonNull Gear upgrade) {
    if (host.services().confirmRemoval(character,
        "Upgrade ausbauen?", "„%s“ wird aus „%s“ ausgebaut.".formatted(upgrade.getDisplayName(),
        vehicle.getName()), "Ausbauen")) {
      change(() -> vehicle.removeMatrixUpgrade(upgrade));
    }
  }

  /** Schaden am Zustandsmonitor (nur Karriere, die Kästchen sperren sonst selbst). */
  void setDamage(@NonNull Vehicle vehicle, int damage) {
    vehicle.setDamage(damage);
    onRedraw.run();
  }

  /**
   * Prüft die Verfügbarkeit einer Modifikation und bucht sie im Karrieremodus ab. Die beiden GRW-Modifikationen
   * (Verf. 4 bzw. 8V, GRW S. 395) liegen unter der Erschaffungsgrenze, die Prüfung schlägt derzeit also nie an; sie
   * bleibt für künftige Modifikationen aus weiteren Tabellen.
   *
   * @return true, wenn nicht eingebaut werden darf
   */
  private boolean modificationFailed(@NonNull Vehicle vehicle, @NonNull VehicleModification mod) {
    if (!character.getEquipment().isAvailableForInstall(mod.availability(), 0)) {
      host.services().warn("Nicht verfügbar", mod.getDisplayName() + " ist bei der Erschaffung nicht verfügbar");
      return true;
    }
    return host.services().purchaseFailed(character, mod.getDisplayName() + " für " + vehicle.getName(), mod.cost());
  }
}
