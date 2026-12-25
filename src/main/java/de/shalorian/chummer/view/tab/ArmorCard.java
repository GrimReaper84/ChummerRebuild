package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.armor.Armor;
import de.shalorian.chummer.model.character.armor.ArmorCategory;
import de.shalorian.chummer.model.character.armor.ArmorMod;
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
 * Karte „Rüstung“ der gleichnamigen Seite (ADR-098): im Kopf „Rüstung hinzufügen“, „Verkaufen“ (nur Karriere) und
 * „Entfernen“ für das gewählte Teil, darunter links die Teile nach Kategorie in der Reihenfolge der GRW-Tabellen
 * (S. 373) mit dem Schutz rechts und ihren Einbauten als „↳“-Zeilen, rechts die Einzelheiten ({@link ArmorDetail}).
 * Abgelegte Teile tragen „(abgelegt)“. Rüstungsteile sind dauerhafte Instanzen; die Auswahl bleibt deshalb über
 * Neuaufbauten erhalten, solange das Teil noch da ist.
 */
final class ArmorCard extends Card {

  private final @NonNull Character character;
  private final @NonNull ArmorActions actions;
  private final @NonNull MasterDetail<Armor> pieces;
  private final @NonNull AppButton sell;
  private final @NonNull AppButton remove;

  ArmorCard(@NonNull Character character, @NonNull ArmorActions actions) {
    this.character = character;
    this.actions = actions;
    setKind(CardKind.SECTION);
    setTitle("Rüstung");
    AppButton add = AppButton.add("Rüstung hinzufügen", () -> actions.addArmor(this::select));
    sell = AppButton.secondary("Verkaufen", this::sellSelected).withIcon(FontAwesomeSolid.HAND_HOLDING_USD);
    remove = AppButton.danger("Entfernen", this::removeSelected);
    HBox trailing = new HBox(8, add, sell, remove);
    trailing.setAlignment(Pos.CENTER_RIGHT);
    setTrailing(trailing);
    pieces = new MasterDetail<Armor>(ArmorCard::label, piece -> ArmorDetails.of(piece).protection(),
        piece -> ArmorDetail.of(piece, actions))
        .withEmptyState(new EmptyState("Noch keine Rüstung", "Gekaufte Rüstung erscheint hier.", null))
        .withSubLines(piece -> piece.getMods().stream().map(ArmorMod::getDisplayName).toList());
    pieces.selectedProperty().subscribe(this::updateButtons);
    getContent().add(pieces);
    refresh();
  }

  /** Baut Liste und Einzelheiten neu; die Auswahl bleibt, solange das Teil noch da ist. */
  void refresh() {
    Map<ArmorCategory, List<Armor>> byCategory = new EnumMap<>(ArmorCategory.class);
    character.getEquipment().getArmor().forEach(piece ->
        byCategory.computeIfAbsent(piece.getData().category(), _ -> new ArrayList<>()).add(piece));
    pieces.showSections(byCategory.entrySet().stream()
        .map(entry -> new GridSection<>(entry.getKey().getDisplayName(), entry.getValue())).toList());
    // nach dem Abschluss der Erschaffung bleibt die Karte, also hier statt im Konstruktor
    sell.setVisible(character.isCreated());
    sell.setManaged(character.isCreated());
    updateButtons(pieces.getSelected());
  }

  private void select(@NonNull Armor piece) {
    pieces.select(piece);
  }

  private void updateButtons(@Nullable Armor selected) {
    for (AppButton button : List.of(sell, remove)) {
      if (selected == null) {
        button.block("Keine Rüstung gewählt");
      } else {
        button.unblock();
      }
    }
  }

  private void sellSelected() {
    Armor piece = pieces.getSelected();
    if (piece != null) {
      actions.sell(piece);
    }
  }

  private void removeSelected() {
    Armor piece = pieces.getSelected();
    if (piece != null) {
      actions.remove(piece);
    }
  }

  private static @NonNull String label(@NonNull Armor piece) {
    return piece.isEquipped() ? piece.getName() : piece.getName() + " (abgelegt)";
  }
}
