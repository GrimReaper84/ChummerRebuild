package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearArea;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridSection;
import de.shalorian.chummer.view.component.MasterDetail;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte „Ausrüstung“ der gleichnamigen Seite (ADR-099): im Kopf „Gegenstand hinzufügen“, „Verkaufen“ (nur Karriere)
 * und „Entfernen“ für den gewählten Gegenstand, darunter links die Gegenstände nach Bereich der GRW-Ausrüstungsliste
 * mit der Stufe rechts und ihren Einbauten als „↳“-Zeilen, rechts die Einzelheiten ({@link GearDetail}).
 * Gegenstände sind dauerhafte Instanzen; die Auswahl bleibt deshalb über Neuaufbauten erhalten.
 */
final class GearCard extends Card {

  private final @NonNull Character character;
  private final @NonNull GearActions actions;
  private final @NonNull MasterDetail<Gear> items;
  private final @NonNull AppButton sell;
  private final @NonNull AppButton remove;

  GearCard(@NonNull Character character, @NonNull GearActions actions) {
    this.character = character;
    this.actions = actions;
    setKind(CardKind.SECTION);
    setTitle("Ausrüstung");
    AppButton add = AppButton.add("Gegenstand hinzufügen", () -> actions.addGear(this::select));
    sell = AppButton.secondary("Verkaufen", this::sellSelected).withIcon(FontAwesomeSolid.HAND_HOLDING_USD);
    remove = AppButton.danger("Entfernen", this::removeSelected);
    HBox trailing = new HBox(8, add, sell, remove);
    trailing.setAlignment(Pos.CENTER_RIGHT);
    setTrailing(trailing);
    items = new MasterDetail<Gear>(Gear::getDisplayName, GearCard::trailing,
        gear -> GearDetail.of(character, gear, actions))
        .withEmptyState(new EmptyState("Noch keine Ausrüstung", "Gekaufte Gegenstände erscheinen hier.", null))
        .withSubLines(gear -> gear.getInstalled().stream().map(Gear::getDisplayName).toList());
    items.selectedProperty().subscribe(this::updateButtons);
    getContent().add(items);
    refresh();
  }

  /** Baut Liste und Einzelheiten neu; die Auswahl bleibt, solange der Gegenstand noch da ist. */
  void refresh() {
    Map<GearArea, List<Gear>> byArea = new EnumMap<>(GearArea.class);
    character.getEquipment().getGear().forEach(gear ->
        byArea.computeIfAbsent(gear.getData().category().area(), _ -> new ArrayList<>()).add(gear));
    items.showSections(byArea.entrySet().stream()
        .map(entry -> new GridSection<>(entry.getKey().getDisplayName(), entry.getValue())).toList());
    // nach dem Abschluss der Erschaffung bleibt die Karte, also hier statt im Konstruktor
    sell.setVisible(character.isCreated());
    sell.setManaged(character.isCreated());
    updateButtons(items.getSelected());
  }

  private void select(@NonNull Gear gear) {
    items.select(gear);
  }

  private void updateButtons(@Nullable Gear selected) {
    for (AppButton button : List.of(sell, remove)) {
      if (selected == null) {
        button.block("Kein Gegenstand gewählt");
      } else {
        button.unblock();
      }
    }
  }

  private void sellSelected() {
    Gear gear = items.getSelected();
    if (gear != null) {
      actions.sell(gear);
    }
  }

  private void removeSelected() {
    Gear gear = items.getSelected();
    if (gear != null) {
      actions.remove(gear);
    }
  }

  /** „St. 4“ bei Gegenständen mit Stufe, sonst nichts; die Menge steht schon im Namen („30 Schuss“). */
  private static @NonNull String trailing(@NonNull Gear gear) {
    return gear.getData().hasRating() ? "St. " + Numbers.integer(gear.getRating()) : "";
  }
}
