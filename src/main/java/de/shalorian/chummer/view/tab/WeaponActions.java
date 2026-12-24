package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearData;
import de.shalorian.chummer.model.character.weapon.AccessoryData;
import de.shalorian.chummer.model.character.weapon.IncludedAccessory;
import de.shalorian.chummer.model.character.weapon.Weapon;
import de.shalorian.chummer.model.character.weapon.WeaponAccessory;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.dialog.AccessorySelectDialogController;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.GearSelectDialogController;
import de.shalorian.chummer.view.dialog.WeaponSelectDialogController;
import java.io.IOException;
import java.util.function.Consumer;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Aktionen der Seite Waffen (ADR-096): Kauf von Waffen, Zubehör und Pfeilen über die Auswahldialoge, Verkauf,
 * Munition laden, Pfeilmenge ändern und Entfernen. Bei der Erschaffung zählt ein Kauf gegen das Ressourcengeld, im
 * Karrieremodus wird er nach Bestätigung abgebucht ({@link TabServices#nuyenChargeFailed}). Jedes Entfernen fragt
 * nach, in der Karriere mit dem Hinweis, dass bezahlte Nuyen verloren sind. Nach jeder Änderung läuft
 * {@code onChanged}.
 */
final class WeaponActions {

  private static final String NO_REFUND = " Bezahlte Nuyen werden nicht erstattet.";

  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull Runnable onChanged;

  /** @param onChanged zieht die Seite nach und meldet die Änderung an den Charakterbogen */
  WeaponActions(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull Runnable onChanged) {
    this.host = host;
    this.character = character;
    this.onChanged = onChanged;
  }

  /** Führt eine Änderung aus und zieht die Anzeigen nach. */
  private void change(@NonNull Runnable mutation) {
    mutation.run();
    onChanged.run();
  }

  /** Öffnet die Waffenauswahl und kauft die Wahl; {@code bought} wählt die neue Waffe danach aus. */
  void addWeapon(@NonNull Consumer<Weapon> bought) {
    try {
      DialogHandle dialog = host.services().openDialog("WeaponSelectDialog.fxml", "Waffe hinzufügen");
      WeaponSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(weapon -> {
        if (chargeFailed(weapon.getDisplayName(), weapon.getNuyenCost())) {
          return;
        }
        change(() -> character.getEquipment().addWeapon(weapon));
        bought.accept(weapon);
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Öffnet die Zubehörauswahl für {@code weapon}; ersetzt oder doppelt das Teil ein mitgeliefertes, fragt es nach. */
  void installAccessory(@NonNull Weapon weapon) {
    String problem = weapon.getAccessoryProblem();
    if (problem != null) {
      host.services().warn("Zubehör einbauen", problem);
      return;
    }
    try {
      DialogHandle dialog = host.services().openDialog("AccessorySelectDialog.fxml",
          "Zubehör für " + weapon.getDisplayName());
      AccessorySelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setWeapon(character, weapon);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(accessory -> {
        if (!confirmIncludedConflict(weapon, accessory.data())
            || chargeFailed(accessory.getName() + " für " + weapon.getDisplayName(),
            weapon.getAccessoryNuyenCost(accessory.data()))) {
          return;
        }
        change(() -> weapon.addAccessory(accessory));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Rückfrage, wenn das neue Teil ein mitgeliefertes ersetzt oder ihm gleicht (ADR-071); {@code true} = fortfahren. */
  private boolean confirmIncludedConflict(@NonNull Weapon weapon, @NonNull AccessoryData accessory) {
    IncludedAccessory replaced = weapon.replacementFor(accessory);
    if (replaced != null) {
      return AppDialogs.confirm(host.services().owner(), "Mitgeliefertes Teil ersetzen?",
          "„%s“ ersetzt das mitgelieferte „%s“.".formatted(accessory.name(), replaced.name()), "Ersetzen");
    }
    IncludedAccessory duplicate = weapon.includedDuplicate(accessory);
    return duplicate == null || AppDialogs.confirm(host.services().owner(), "Bereits mitgeliefert",
        "Die Waffe hat „%s“ schon mitgeliefert. Trotzdem einbauen?".formatted(duplicate.name()), "Einbauen");
  }

  /** Öffnet die Auswahl für Pfeile und gibt sie dem Bogen; gleiche Pfeile werden zusammengeführt. */
  void buyArrows(@NonNull Weapon bow) {
    try {
      DialogHandle dialog = host.services().openDialog("GearSelectDialog.fxml", "Pfeile für " + bow.getDisplayName());
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setArrowsOnly(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(arrows -> {
        if (chargeFailed(arrows.getDisplayName() + " für " + bow.getDisplayName(), arrows.getNuyenCost())) {
          return;
        }
        change(() -> bow.addArrows(arrows));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Eine Packung Pfeile mehr; kostet im Karrieremodus den Packungspreis. */
  void addArrowPack(@NonNull Gear arrows) {
    GearData data = arrows.getData();
    if (chargeFailed(data.name() + " +" + data.unit().format(data.packSize()), arrows.getPackPrice())) {
      return;
    }
    change(arrows::addPack);
  }

  /** Eine Packung Pfeile weniger (verbraucht, ohne Erstattung); die letzte geht nur über Entfernen. */
  void removeArrowPack(@NonNull Gear arrows) {
    if (arrows.canRemovePack()) {
      change(arrows::removePack);
    }
  }

  /** Lädt eine Munitionssorte aus der Ausrüstung, {@code null} entlädt auf Standardmunition (GRW S. 369). */
  void loadAmmo(@NonNull Weapon weapon, @Nullable Gear ammo) {
    change(() -> character.getEquipment().loadAmmo(weapon, ammo));
  }

  /** Verkauf im Karrieremodus mit Erlösabfrage (GRW S. 358), samt Zubehör und Pfeilen. */
  void sell(@NonNull Weapon weapon) {
    if (weapon.getRemovalProblem() == null
        && host.services().sell(character, weapon.getDisplayName(), weapon.getTotalNuyenCost())) {
      change(() -> character.getEquipment().removeWeapon(weapon));
    }
  }

  void removeWeapon(@NonNull Weapon weapon) {
    if (weapon.getRemovalProblem() != null) {
      return;
    }
    boolean withParts = !weapon.getAccessories().isEmpty() || !weapon.getArrows().isEmpty();
    String text = "„%s“ wird %sentfernt.".formatted(weapon.getDisplayName(),
        withParts ? "mit Zubehör und Pfeilen " : "");
    if (confirm("Waffe entfernen?", text, "Entfernen")) {
      change(() -> character.getEquipment().removeWeapon(weapon));
    }
  }

  void removeAccessory(@NonNull Weapon weapon, @NonNull WeaponAccessory accessory) {
    if (Weapon.accessoryRemovalProblem(accessory) != null) {
      return;
    }
    if (confirm("Zubehör ausbauen?", "„%s“ wird aus „%s“ ausgebaut.".formatted(accessory.getName(),
        weapon.getDisplayName()), "Ausbauen")) {
      change(() -> weapon.removeAccessory(accessory));
    }
  }

  /** Baut ein mitgeliefertes Teil aus, nur mit der Regel-Option dafür (ADR-071); erstattet wird nichts. */
  void removeIncluded(@NonNull Weapon weapon, @NonNull IncludedAccessory included) {
    if (Weapon.includedRemovalProblem(character.getRuleOptions()) != null) {
      return;
    }
    if (AppDialogs.confirmDanger(host.services().owner(), "Mitgeliefertes Teil ausbauen?",
        "„%s“ wird ohne Erstattung aus „%s“ ausgebaut.".formatted(included.name(), weapon.getDisplayName()),
        "Ausbauen")) {
      change(() -> weapon.removeIncluded(included.name()));
    }
  }

  void removeArrows(@NonNull Weapon bow, @NonNull Gear arrows) {
    if (confirm("Pfeile entfernen?", "„%s“ werden entfernt.".formatted(arrows.getDisplayName()), "Entfernen")) {
      change(() -> bow.removeArrows(arrows));
    }
  }

  /** Rückfrage vor dem Entfernen; im Karrieremodus mit dem Hinweis, dass nichts erstattet wird. */
  private boolean confirm(@NonNull String title, @NonNull String text, @NonNull String label) {
    return AppDialogs.confirmDanger(host.services().owner(), title, character.isCreated() ? text + NO_REFUND : text,
        label);
  }

  /** Im Karrieremodus wird der Preis nach Bestätigung abgebucht; {@code true}, wenn der Kauf abgebrochen wurde. */
  private boolean chargeFailed(@NonNull String label, int nuyenCost) {
    return character.isCreated() && host.services().nuyenChargeFailed(character, "Kauf: " + label, nuyenCost);
  }
}
