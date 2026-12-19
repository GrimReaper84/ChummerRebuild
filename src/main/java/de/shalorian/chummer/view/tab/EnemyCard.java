package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.contact.Enemy;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.grid.RowModel;
import java.util.List;
import javafx.scene.Node;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Karte Feinde (RK S. 110, 140): Connection und Feindschaftsstufe als Stepper, je Feind der Bonus aus Connection plus
 * Feindschaft und bei der Erschaffung die Summe gegen die Grenze von 25 GP. Die Sperren kommen aus dem Modell.
 */
final class EnemyCard extends Card {

  private final @NonNull Character character;
  private final @NonNull ContactActions actions;
  private final @NonNull IncrementWiring wiring;
  private final @NonNull List<Runnable> refreshers;
  private final boolean rk;

  EnemyCard(@NonNull Character character, @NonNull ContactActions actions, @NonNull IncrementWiring wiring,
      @NonNull List<Runnable> refreshers, boolean rk) {
    this.character = character;
    this.actions = actions;
    this.wiring = wiring;
    this.refreshers = refreshers;
    this.rk = rk;
    setKind(CardKind.SECTION);
    setTitle("Feinde");
    AppButton add = AppButton.add("Feind hinzufügen", actions::addEnemy);
    // folgt jeder Änderung, weil die Stepper der Feinde die Karte nicht neu bauen
    Runnable refreshAdd = () -> {
      String problem = character.getEnemyChangeProblem(2);
      if (problem == null) {
        add.unblock();
      } else {
        add.block(problem);
      }
    };
    refreshers.add(refreshAdd);
    refreshAdd.run();
    setTrailing(add);
    if (!character.isCreated()) {
      Runnable refreshLimit = () -> setSubtitle(Numbers.integer(character.getQualityCreationCost(
          character.getEnemyBonus())) + " von " + character.qualityPointsText(Character.MAX_ENEMY_BONUS));
      refreshers.add(refreshLimit);
      refreshLimit.run();
    }
    DataGrid<Enemy> grid = new DataGrid<>(List.of(
        GridColumn.<Enemy>node("Feind", this::name).growing(),
        GridColumn.node("Verbindung", this::connection),
        GridColumn.node("Feindschaft", this::enmity),
        GridColumn.node("", this::buttons)))
        .withEmptyState(new EmptyState("Keine Feinde", ("Jeder Feind bringt %s in Höhe von Connection plus"
            + " Feindschaftsstufe%s und +1 Schlechten Ruf (RK S. 110).").formatted(
                character.getCreationMethod().getUnit(), character.isKarmaCreation() ? " (× 2)" : ""), null));
    grid.show(character.getEnemies());
    getContent().add(grid);
  }

  private @NonNull Node name(@NonNull Enemy enemy) {
    // Bonus immer, unabhängig von der Kostenanzeige: Er bringt BP, statt sie zu kosten
    return ContactRows.name(enemy.getConnection(), rk, null,
        () -> "Bonus: " + character.qualityPointsText(enemy.getBonus()),
        () -> "Feindschaft " + Numbers.integer(enemy.getEnmity()) + ": " + Enemy.enmityDescription(enemy.getEnmity()),
        refreshers);
  }

  private @NonNull Node connection(@NonNull Enemy enemy) {
    return wiring.freeStepper(refreshers, ContactRows.connectionModel(enemy.getConnection(),
        character.getEnemyChangeProblem(0), delta -> character.getEnemyModifierProblem(enemy, delta)));
  }

  private @NonNull Node enmity(@NonNull Enemy enemy) {
    Contact connection = enemy.getConnection();
    RowModel model = new RatingModel(connection.getName() + " Feindschaft", enemy::getEnmity, enemy::setEnmity,
        Enemy.MIN_ENMITY, Enemy.MAX_ENMITY, character.getEnemyChangeProblem(0)) {
      @Override
      public @Nullable String incrementProblem() {
        String problem = super.incrementProblem();
        return problem != null ? problem : character.getEnemyChangeProblem(1);
      }
    };
    return wiring.freeStepper(refreshers, model);
  }

  private @NonNull Node buttons(@NonNull Enemy enemy) {
    return ContactRows.buttons(enemy.getConnection().getName(), () -> actions.editEnemy(enemy),
        () -> actions.removeEnemy(enemy), character.getEnemyChangeProblem(0));
  }
}
