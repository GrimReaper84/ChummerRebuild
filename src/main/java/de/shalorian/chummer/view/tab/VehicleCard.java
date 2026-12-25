package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.model.character.vehicle.VehicleCategory;
import de.shalorian.chummer.model.character.vehicle.WeaponMount;
import de.shalorian.chummer.model.character.weapon.Weapon;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridSection;
import de.shalorian.chummer.view.component.MasterDetail;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte „Fahrzeuge &amp; Drohnen“ der gleichnamigen Seite (ADR-100): im Kopf „Fahrzeug hinzufügen“, „Verkaufen“ (nur
 * Karriere, samt Ausstattung) und „Entfernen“ für das gewählte Fahrzeug, darunter links die Fahrzeuge nach den
 * Kategorien der GRW-Fahrzeugtabelle (S. 397) mit dem Gesamtpreis rechts und den eingesetzten Waffen als „↳“-Zeilen,
 * rechts die Einzelheiten ({@link VehicleDetail}). Fahrzeuge sind dauerhafte Instanzen; die Auswahl bleibt deshalb
 * über Neuaufbauten erhalten, ebenso die aufgeklappten Zeilen der Halterungen und der Ausrüstung.
 */
final class VehicleCard extends Card {

  private final @NonNull Character character;
  private final @NonNull VehicleActions actions;
  private final @NonNull MasterDetail<Vehicle> items;
  private final @NonNull AppButton sell;
  private final @NonNull AppButton remove;
  /** Aufgeklappte Zeilen der Tabellen im Detail; hier statt im Detail, weil jede Änderung das Detail neu baut. */
  private final @NonNull Set<WeaponMount> openMounts = Collections.newSetFromMap(new IdentityHashMap<>());
  private final @NonNull Set<Gear> openGear = Collections.newSetFromMap(new IdentityHashMap<>());

  VehicleCard(@NonNull Character character, @NonNull VehicleActions actions) {
    this.character = character;
    this.actions = actions;
    setKind(CardKind.SECTION);
    setTitle("Fahrzeuge & Drohnen");
    AppButton add = AppButton.add("Fahrzeug hinzufügen", () -> actions.addVehicle(this::select));
    sell = AppButton.secondary("Verkaufen", this::sellSelected).withIcon(FontAwesomeSolid.HAND_HOLDING_USD);
    remove = AppButton.danger("Entfernen", this::removeSelected);
    HBox trailing = new HBox(8, add, sell, remove);
    trailing.setAlignment(Pos.CENTER_RIGHT);
    setTrailing(trailing);
    items = new MasterDetail<Vehicle>(Vehicle::getName, vehicle -> Numbers.nuyen(vehicle.getNuyenCost()),
        vehicle -> VehicleDetail.of(character, vehicle, actions, openMounts, openGear))
        .withEmptyState(new EmptyState("Noch keine Fahrzeuge", "Gekaufte Fahrzeuge und Drohnen erscheinen hier.",
            null))
        .withSubLines(vehicle -> vehicle.getMountedWeapons().stream().map(Weapon::getDisplayName).toList());
    items.selectedProperty().subscribe(this::updateButtons);
    getContent().add(items);
    refresh();
  }

  /** Baut Liste und Einzelheiten neu; die Auswahl bleibt, solange das Fahrzeug noch da ist. */
  void refresh() {
    Map<VehicleCategory, List<Vehicle>> byCategory = new EnumMap<>(VehicleCategory.class);
    character.getEquipment().getVehicles().forEach(vehicle ->
        byCategory.computeIfAbsent(vehicle.getData().category(), _ -> new ArrayList<>()).add(vehicle));
    items.showSections(byCategory.entrySet().stream()
        .map(entry -> new GridSection<>(entry.getKey().getDisplayName(), entry.getValue())).toList());
    // nach dem Abschluss der Erschaffung bleibt die Karte, also hier statt im Konstruktor
    sell.setVisible(character.isCreated());
    sell.setManaged(character.isCreated());
    updateButtons(items.getSelected());
  }

  private void select(@NonNull Vehicle vehicle) {
    items.select(vehicle);
  }

  private void updateButtons(@Nullable Vehicle selected) {
    for (AppButton button : List.of(sell, remove)) {
      if (selected == null) {
        button.block("Kein Fahrzeug gewählt");
      } else {
        button.unblock();
      }
    }
  }

  private void sellSelected() {
    Vehicle vehicle = items.getSelected();
    if (vehicle != null) {
      actions.sell(vehicle);
    }
  }

  private void removeSelected() {
    Vehicle vehicle = items.getSelected();
    if (vehicle != null) {
      actions.remove(vehicle);
    }
  }
}
