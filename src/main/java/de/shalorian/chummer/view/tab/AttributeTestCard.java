package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.condition.AttributeTest;
import de.shalorian.chummer.model.character.skill.DicePool;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.StatTile;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NonNull;

/** Die vier Attributproben (GRW S. 166/167) mit Formel und Würfelzahl; Aufschlüsselung und Seite im Tooltip (ADR-083). */
final class AttributeTestCard extends Card {

  /** Nötig, damit „Erinnerungsvermögen“ in eine Zeile passt. */
  private static final int TILE_MIN_WIDTH = 145;

  private final @NonNull List<Runnable> refreshers = new ArrayList<>();

  AttributeTestCard(@NonNull Character character) {
    setKind(CardKind.SECTION);
    setTitle("Attributproben");
    AdaptiveGrid tiles = new AdaptiveGrid(TILE_MIN_WIDTH, 2);
    for (AttributeTest test : AttributeTest.values()) {
      tiles.getChildren().add(tile(character, test));
    }
    getContent().add(tiles);
    refresh();
  }

  /** Zieht die Würfelzahlen nach, z.B. nach Schaden oder einem gesteigerten Attribut. */
  void refresh() {
    refreshers.forEach(Runnable::run);
  }

  private @NonNull StatTile tile(@NonNull Character character, @NonNull AttributeTest test) {
    StatTile tile = new StatTile(test.getDisplayName(),
        test.getFirst().getAbbreviation() + " + " + test.getSecond().getAbbreviation());
    refreshers.add(() -> {
      DicePool pool = character.getAttributeTestPool(test);
      tile.show(Numbers.integer(pool.dice()), "%s (GRW S. %d)".formatted(pool.breakdown(), test.getPage()));
    });
    return tile;
  }
}
