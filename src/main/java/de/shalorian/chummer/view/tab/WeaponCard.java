package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.weapon.IncludedAccessory;
import de.shalorian.chummer.model.character.weapon.Weapon;
import de.shalorian.chummer.model.character.weapon.WeaponAccessory;
import de.shalorian.chummer.model.character.weapon.WeaponCategory;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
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
 * Karte „Waffen“ der gleichnamigen Seite (ADR-096): im Kopf „Waffe hinzufügen“, „Verkaufen“ (nur Karriere) und
 * „Entfernen“ für die gewählte Waffe, darunter links die Waffen nach Kategorie in der Reihenfolge der GRW-Tabellen mit
 * dem Schaden rechts und ihrem Zubehör und ihren Pfeilen als „↳“-Zeilen, rechts die Einzelheiten ({@link
 * WeaponDetail}). Der waffenlose Angriff (GRW S. 188) steht immer vorne in der Gruppe Waffenlos, Waffen aus Rüstung,
 * Implantaten und Gaben mit ihrer Herkunft in Klammern; beide lassen sich nicht entfernen, der Knopf nennt den Grund.
 *
 * <p>Waffen aus Rüstung, Implantaten und Gaben sowie der waffenlose Angriff entstehen bei jedem Aufbau neu. Damit die
 * Auswahl nach einer Änderung bleibt, sucht {@link #refresh()} dieselbe Instanz und sonst eine Waffe mit gleichem Namen
 * und gleicher Herkunft.
 */
final class WeaponCard extends Card {

  private final @NonNull Character character;
  private final @NonNull WeaponActions actions;
  private final @NonNull MasterDetail<Weapon> weapons;
  private final @NonNull AppButton sell;
  private final @NonNull AppButton remove;

  /** @param onChanged zieht nach einer Änderung die Seite nach und meldet sie an den Charakterbogen */
  WeaponCard(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull Runnable onChanged) {
    this.character = character;
    this.actions = new WeaponActions(host, character, onChanged);
    setKind(CardKind.SECTION);
    setTitle("Waffen");
    AppButton add = AppButton.add("Waffe hinzufügen", () -> actions.addWeapon(this::select));
    sell = AppButton.secondary("Verkaufen", this::sellSelected).withIcon(FontAwesomeSolid.HAND_HOLDING_USD);
    remove = AppButton.danger("Entfernen", this::removeSelected);
    HBox trailing = new HBox(8, add, sell, remove);
    trailing.setAlignment(Pos.CENTER_RIGHT);
    setTrailing(trailing);
    weapons = new MasterDetail<Weapon>(WeaponCard::label,
        weapon -> character.getEquipment().getWeaponDamageText(weapon),
        weapon -> WeaponDetail.of(character, weapon, actions))
        .withSubLines(WeaponCard::subLines);
    weapons.selectedProperty().subscribe(this::updateButtons);
    getContent().add(weapons);
    refresh();
  }

  /** Baut Liste und Einzelheiten neu; die Auswahl bleibt, solange die Waffe noch da ist. */
  void refresh() {
    Weapon previous = weapons.getSelected();
    List<Weapon> all = new ArrayList<>(List.of(character.getEquipment().getUnarmedAttack()));
    all.addAll(character.getEquipment().getAllWeapons());
    Map<WeaponCategory, List<Weapon>> byCategory = new EnumMap<>(WeaponCategory.class);
    all.forEach(weapon -> byCategory.computeIfAbsent(weapon.getData().category(), _ -> new ArrayList<>()).add(weapon));
    weapons.showSections(byCategory.entrySet().stream()
        .map(entry -> new GridSection<>(entry.getKey().getDisplayName(), entry.getValue())).toList());
    Weapon match = match(previous, all);
    if (match != null) {
      weapons.select(match);
    }
    // nach dem Abschluss der Erschaffung bleibt die Karte, also hier statt im Konstruktor
    sell.setVisible(character.isCreated());
    sell.setManaged(character.isCreated());
    updateButtons(weapons.getSelected());
  }

  private void select(@NonNull Weapon weapon) {
    weapons.select(weapon);
  }

  /** Dieselbe Instanz, sonst eine neu erzeugte eingebaute Waffe mit gleichem Namen und gleicher Herkunft. */
  @SuppressWarnings("ReferenceEquality") // Identität gewollt: gekaufte Waffen gleichen Namens sind verschieden
  private static @Nullable Weapon match(@Nullable Weapon previous, @NonNull List<Weapon> all) {
    if (previous == null) {
      return null;
    }
    for (Weapon weapon : all) {
      if (weapon == previous) {
        return weapon;
      }
    }
    if (!previous.getData().builtIn()) {
      return null;
    }
    return all.stream()
        .filter(weapon -> weapon.getData().builtIn() && weapon.getName().equals(previous.getName())
            && weapon.getBuiltInSource().equals(previous.getBuiltInSource()))
        .findFirst().orElse(null);
  }

  private void updateButtons(@Nullable Weapon selected) {
    String problem = selected == null ? "Keine Waffe gewählt" : selected.getRemovalProblem();
    for (AppButton button : List.of(sell, remove)) {
      if (problem == null) {
        button.unblock();
      } else {
        button.block(problem);
      }
    }
  }

  private void sellSelected() {
    Weapon weapon = weapons.getSelected();
    if (weapon != null) {
      actions.sell(weapon);
    }
  }

  private void removeSelected() {
    Weapon weapon = weapons.getSelected();
    if (weapon != null) {
      actions.removeWeapon(weapon);
    }
  }

  /** Name, bei eingebauten Waffen mit Herkunft, z.B. „Schutzschild (aus Rüstung)“. */
  private static @NonNull String label(@NonNull Weapon weapon) {
    String source = weapon.getBuiltInSource();
    return source.isEmpty() ? weapon.getDisplayName() : weapon.getDisplayName() + " (" + source + ")";
  }

  /** Mitgeliefertes und gekauftes Zubehör sowie die Pfeile, je eine Zeile. */
  private static @NonNull List<String> subLines(@NonNull Weapon weapon) {
    List<String> lines = new ArrayList<>();
    for (IncludedAccessory included : weapon.getIncluded()) {
      lines.add(included.name() + " (mitgeliefert)");
    }
    for (WeaponAccessory accessory : weapon.getAccessories()) {
      lines.add(accessory.getDisplayName());
    }
    for (Gear arrows : weapon.getArrows()) {
      lines.add(arrows.getDisplayName());
    }
    return lines;
  }
}
