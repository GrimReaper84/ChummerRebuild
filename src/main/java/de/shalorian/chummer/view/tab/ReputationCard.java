package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.reputation.Reputation;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.grid.RowModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte Ruf: Straßenruf, Schlechter Ruf und Prominenz mit Herleitung (GRW S. 308/309), in der Karriere dazu die Punkte
 * der Spielleitung und das Opfern von Straßenruf. Die Werte laufen über die Refresh-Liste, weil sie an Karma-Log,
 * Gaben, Handicaps und Charisma hängen.
 */
final class ReputationCard extends Card {

  /** Obergrenze der Spielleiter-Eingaben je Wert; eine reine Bediengrenze, das GRW nennt keine. */
  private static final int ADJUSTMENT_LIMIT = 30;

  private final @NonNull IncrementWiring wiring;
  private final @NonNull List<Runnable> refreshers;

  ReputationCard(@NonNull Character character, @NonNull CharacterTabHost host, @NonNull IncrementWiring wiring,
      @NonNull List<Runnable> refreshers) {
    this.wiring = wiring;
    this.refreshers = refreshers;
    setKind(CardKind.SECTION);
    setTitle("Ruf");
    boolean career = character.isCreated();
    if (career) {
      setTrailing(burnButton(character, host));
    }
    Reputation reputation = character.getReputation();
    List<ReputationRow> rows = List.of(
        new ReputationRow("Straßenruf", character::getStreetCred, career
            ? adjustmentModel(reputation::getStreetCredBonus, reputation::setStreetCredBonus, 0) : null),
        new ReputationRow("Schlechter Ruf", character::getNotoriety, career
            ? adjustmentModel(reputation::getNotorietyBonus, reputation::setNotorietyBonus, 0) : null),
        new ReputationRow("Prominenz", character::getPublicAwareness, career
            ? adjustmentModel(reputation::getAwarenessAdjustment, reputation::setAwarenessAdjustment, -ADJUSTMENT_LIMIT)
            : null));
    List<GridColumn<ReputationRow>> columns = new ArrayList<>(List.of(
        GridColumn.text("Kategorie", ReputationRow::name),
        new GridColumn<>("Wert", this::value, HPos.RIGHT, false)));
    if (career) {
      columns.add(GridColumn.node("Spielleiter", this::gm));
    }
    columns.add(GridColumn.<ReputationRow>node("Herleitung", this::breakdown).growing());
    DataGrid<ReputationRow> grid = new DataGrid<>(columns);
    grid.show(rows);
    AppText hint = AppText.small("");
    Runnable refreshHint = () -> hint.setText(("Straßenruf zählt als Würfelbonus höchstens bis Charisma (%d). Der"
        + " Schlechte Ruf wird bei Vertrauensproben abgezogen, beim Einschüchtern addiert (GRW S. 308/309).")
        .formatted(character.getAugmentedAttributeValue(AttributeType.CHA)));
    refreshers.add(refreshHint);
    refreshHint.run();
    getContent().addAll(grid, hint);
  }

  /** Gesperrt mit Grund statt ausgegraut (ADR-069); die Rückfrage nennt, was das Opfern bewirkt (GRW S. 308). */
  private @NonNull AppButton burnButton(@NonNull Character character, @NonNull CharacterTabHost host) {
    AppButton burn = AppButton.secondary("2 Straßenruf opfern", () -> {
      if (character.canBurnStreetCred() && host.services().confirmYesNo("Straßenruf opfern",
          "2 Punkte Straßenruf dauerhaft opfern?", "Der Schlechte Ruf sinkt dafür um 1 (GRW S. 308).")) {
        character.burnStreetCred();
        host.refreshRows();
      }
    }).withIcon(FontAwesomeSolid.FIRE);
    Runnable refresh = () -> {
      String problem = character.getStreetCredBurnProblem();
      if (problem == null) {
        burn.unblock();
      } else {
        burn.block(problem);
      }
    };
    refreshers.add(refresh);
    refresh.run();
    return burn;
  }

  private @NonNull Node value(@NonNull ReputationRow row) {
    AppText value = AppText.number("");
    Runnable refresh = () -> value.setText(Numbers.integer(row.score().get().value()));
    refreshers.add(refresh);
    refresh.run();
    return value;
  }

  private @NonNull Node gm(@NonNull ReputationRow row) {
    RowModel model = row.gm();
    if (model == null) {
      return new Region();
    }
    Stepper stepper = new Stepper();
    wiring.wireFree(refreshers, stepper.controls(new Label()), model);
    // hervorgehoben, sobald die Spielleitung etwas eingetragen hat; die Prominenz darf auch unter 0
    Runnable refreshActive = () -> stepper.setActive(model.value() != 0);
    refreshers.add(refreshActive);
    refreshActive.run();
    return stepper;
  }

  private @NonNull Node breakdown(@NonNull ReputationRow row) {
    AppText breakdown = AppText.small("");
    Runnable refresh = () -> breakdown.setText(row.score().get().breakdown());
    refreshers.add(refresh);
    refresh.run();
    return breakdown;
  }

  /** +/−-Modell für die Ruf-Eingaben der Spielleitung; keine Buchung, kein Log (ADR-059). */
  private static @NonNull RowModel adjustmentModel(@NonNull IntSupplier getter, @NonNull IntConsumer setter, int min) {
    return new RowModel() {
      @Override
      public int value() {
        return getter.getAsInt();
      }

      @Override
      public int min() {
        return min;
      }

      @Override
      public int max() {
        return ADJUSTMENT_LIMIT;
      }

      @Override
      public int bpStepCost() {
        return 0;
      }

      @Override
      public @NonNull String bpDisplayText() {
        return "";
      }

      @Override
      public int karmaStepCost() {
        return 0;
      }

      @Override
      public void increment() {
        setter.accept(getter.getAsInt() + 1);
      }

      @Override
      public void decrement() {
        setter.accept(getter.getAsInt() - 1);
      }

      @Override
      public @NonNull String actionLabel(int from, int to) {
        return "Spielleiter " + from + " → " + to;
      }
    };
  }
}
