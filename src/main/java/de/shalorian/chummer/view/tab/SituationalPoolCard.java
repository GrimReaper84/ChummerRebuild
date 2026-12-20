package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.situation.SituationalPool;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import java.util.List;
import org.jspecify.annotations.NonNull;

/**
 * Karte „Situative Würfelpools“ (Seiten Magie und Adeptenkräfte): je Anlass der Pool mit allen Boni, die nur dort
 * gelten (Foki, Schutzpatron, Adeptenkräfte), und ihre Aufschlüsselung. {@link #refresh} füllt sie neu, damit Attribut-
 * und Fertigkeitsänderungen sofort sichtbar sind.
 */
final class SituationalPoolCard extends Card {

  private final @NonNull Character character;
  private final @NonNull DataGrid<SituationalPool> grid = new DataGrid<>(List.of(
      GridColumn.text("Anlass", SituationalPool::label),
      GridColumn.number("Würfel", SituationalPool::diceText),
      GridColumn.text("Aufschlüsselung", SituationalPool::breakdown).growing()))
      .withEmptyState(new EmptyState("Keine aktiven situativen Boni",
          "Aktive Foki, Schutzpatron oder Adeptenkräfte geben hier zusätzliche Würfel.", null));

  SituationalPoolCard(@NonNull Character character) {
    this.character = character;
    setKind(CardKind.SECTION);
    setTitle("Situative Würfelpools");
    getContent().add(grid);
    refresh();
  }

  void refresh() {
    grid.show(character.getSituationalPools());
  }
}
