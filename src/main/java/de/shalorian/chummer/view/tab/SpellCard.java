package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.magic.SpellData;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridSection;
import de.shalorian.chummer.view.component.MasterDetail;
import de.shalorian.chummer.view.component.SegmentedControl;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.SpellSelectDialogController;
import java.io.IOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Karte „Zauber“ der Seite Magie: Filter nach Kategorie als Chips, links die gelernten Zauber nach Kategorie (Entzug
 * rechts in der Zeile), rechts die Einzelheiten des gewählten ({@link SpellDetail}). „Zauber hinzufügen“ prüft das
 * Zauberlimit der Erschaffung (gesperrt mit Grund) und die Restpunkte, in der Karriere kostet jeder Zauber Karma mit
 * Bestätigung ({@link TabServices#karmaChargeFailed}). „Entfernen“ fragt nach; Karma wird dabei nicht erstattet.
 */
final class SpellCard extends Card {

  /** Chip für alle Kategorien; die übrigen Chips sind die Kategorienamen. */
  private static final String ALL = "";
  private static final Collator COLLATOR = Collator.getInstance(Locale.GERMAN);

  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull Runnable onChange;
  private final @NonNull SegmentedControl<String> chips = new SegmentedControl<String>().asChips();
  private final @NonNull MasterDetail<SpellData> spells;
  private final @NonNull AppButton add = AppButton.add("Zauber hinzufügen", this::add);
  private final @NonNull AppButton remove = AppButton.danger("Entfernen", this::removeSelected);
  private @NonNull String category = ALL;

  /** @param onChange zieht nach einer Änderung die übrigen Karten der Seite nach */
  SpellCard(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull Runnable onChange) {
    this.host = host;
    this.character = character;
    this.onChange = onChange;
    setKind(CardKind.SECTION);
    setTitle("Zauber");
    HBox trailing = new HBox(8, add, remove);
    trailing.setAlignment(Pos.CENTER_RIGHT);
    setTrailing(trailing);
    spells = new MasterDetail<>(SpellData::name, SpellData::dv, spell -> SpellDetail.of(character, spell))
        .withEmptyState(new EmptyState("Noch keine Zauber", "Gelernte Zauber erscheinen hier.", null));
    spells.selectedProperty().subscribe(this::updateRemove);
    chips.valueProperty().subscribe(value -> {
      if (value != null) {
        category = value;
        spells.setFilter(spell -> ALL.equals(category) || spell.category().equals(category));
      }
    });
    getContent().addAll(chips, spells);
    refresh();
  }

  /** Zieht Liste, Chips und die Sperre von „Zauber hinzufügen“ nach; Auswahl und Kategorie bleiben, wenn möglich. */
  void refresh() {
    List<SpellData> sorted = character.getSpells().stream()
        .sorted(Comparator.comparing(SpellData::category, COLLATOR).thenComparing(SpellData::name, COLLATOR))
        .toList();
    Map<String, List<SpellData>> byCategory = new LinkedHashMap<>();
    sorted.forEach(spell -> byCategory.computeIfAbsent(spell.category(), _ -> new ArrayList<>()).add(spell));
    String keep = category;
    List<String> options = new ArrayList<>(List.of(ALL));
    options.addAll(byCategory.keySet());
    chips.setOptions(options, option -> ALL.equals(option) ? "Alle (" + Numbers.integer(sorted.size()) + ")" : option);
    chips.select(options.contains(keep) ? keep : ALL);
    boolean visible = !sorted.isEmpty();
    chips.setVisible(visible);
    chips.setManaged(visible);
    spells.showSections(byCategory.entrySet().stream()
        .map(entry -> new GridSection<>(entry.getKey(), entry.getValue())).toList());
    String limit = character.getSpellLimitProblem();
    if (limit != null) {
      add.block(limit);
    } else {
      add.unblock();
    }
    updateRemove(spells.getSelected());
  }

  private void updateRemove(@Nullable SpellData selected) {
    if (selected == null) {
      remove.block("Kein Zauber gewählt");
    } else {
      remove.unblock();
    }
  }

  /**
   * Öffnet die Zauberauswahl und fügt den gewählten Zauber hinzu. Das Zauberlimit prüft der Klick erneut, weil die
   * Sperre nur bei {@link #refresh} nachgezogen wird.
   */
  private void add() {
    String limit = character.getSpellLimitProblem();
    if (limit != null) {
      host.services().warn("Zauber hinzufügen", limit);
      return;
    }
    String bpProblem = character.getCreationShortfallProblem(character.getSpellCreationCost());
    if (bpProblem != null) {
      host.services().warn("Zauber hinzufügen", bpProblem);
      return;
    }
    try {
      DialogHandle dialog = host.services().openDialog("SpellSelectDialog.fxml", "Zauber hinzufügen");
      SpellSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(spell -> {
        if (character.isCreated() && host.services().karmaChargeFailed(character, LogCategory.MAGIC_RESONANCE,
            "Zauber gelernt: " + spell.name(), character.getSpellKarmaCost())) {
          return;
        }
        character.addSpell(spell);
        changed();
        if (!ALL.equals(category) && !category.equals(spell.category())) {
          // sonst blendet der Filter den neuen Zauber aus
          chips.select(ALL);
        }
        spells.select(spell);
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  private void removeSelected() {
    SpellData spell = spells.getSelected();
    if (spell == null) {
      return;
    }
    String text = character.isCreated()
        ? "„%s“ wird entfernt. Das Karma für den Zauber wird nicht erstattet.".formatted(spell.name())
        : "„%s“ wird entfernt.".formatted(spell.name());
    if (!AppDialogs.confirmDanger(host.services().owner(), "Zauber entfernen?", text, "Zauber entfernen")) {
      return;
    }
    character.removeSpell(spell.name());
    changed();
  }

  private void changed() {
    refresh();
    onChange.run();
    host.onBpChanged();
  }
}
