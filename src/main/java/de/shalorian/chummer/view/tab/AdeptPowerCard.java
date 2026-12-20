package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.adept.AdeptPower;
import de.shalorian.chummer.model.character.adept.AdeptPowers;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.Banner;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.component.StepperState;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import java.util.List;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte „Aktive Kräfte“ der Seite Adeptenkräfte wie in der Vorlage (ADR-091, GRW S. 229–232): im Kopf die Zahl der
 * Kräfte und „Kraft hinzufügen“ (ohne übrige Kraftpunkte mit Grund gesperrt), darunter überzogene Kraftpunkte oder
 * Stufen über der Höchststufe als Hinweis und die Tabelle mit Name und Kurzwirkung, Stufe, Kosten in Kraftpunkten, Seite
 * und Entfernen. Jede Änderung meldet {@link CharacterTabHost#onAdeptPowersChanged()}, das die Seite neu baut.
 */
final class AdeptPowerCard extends Card {

  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull Badge count = new Badge("", Tone.NEUTRAL);
  private final @NonNull AppButton add;
  private final @NonNull VBox problems = new VBox(8);
  private final @NonNull DataGrid<AdeptPower> grid;

  /** @param onAdd öffnet die Kraftauswahl */
  AdeptPowerCard(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull Runnable onAdd) {
    this.host = host;
    this.character = character;
    setKind(CardKind.SECTION);
    setTitle("Aktive Kräfte");
    add = AppButton.add("Kraft hinzufügen", onAdd);
    HBox trailing = new HBox(8, count, add);
    trailing.setAlignment(Pos.CENTER_RIGHT);
    setTrailing(trailing);
    grid = new DataGrid<>(List.of(
        GridColumn.<AdeptPower>node("Kraft", AdeptPowerCard::name).growing(),
        new GridColumn<>("Stufe", this::level, HPos.CENTER, false),
        GridColumn.number("Kraftpunkte", power -> AdeptPowers.formatPoints(character.getAdeptPowers().getCost(power))),
        GridColumn.text("Seite", power -> "GRW S. " + Numbers.integer(power.getData().page())),
        GridColumn.node("", this::remove)))
        .withEmptyState(new EmptyState("Noch keine Kräfte", "Kräfte kosten Kraftpunkte, keine BP und kein Karma.",
            null));
    getContent().addAll(problems, grid);
    refresh();
  }

  /** Zieht Zahl, Sperre, Hinweise und Zeilen nach (Kosten und Höchststufen hängen an Magie und Attributen). */
  void refresh() {
    AdeptPowers powers = character.getAdeptPowers();
    int size = powers.getPowers().size();
    count.setText(Numbers.integer(size) + (size == 1 ? " Kraft" : " Kräfte"));
    String purchaseProblem = powers.getPurchaseProblem();
    if (purchaseProblem == null) {
      add.unblock();
    } else {
      add.block(purchaseProblem);
    }
    String problem = powers.getProblem();
    problems.getChildren().setAll(problem == null ? List.of() : List.of(Banner.warning(problem)));
    problems.setVisible(problem != null);
    problems.setManaged(problem != null);
    grid.show(powers.getPowers());
  }

  private static @NonNull Node name(@NonNull AdeptPower power) {
    return new VBox(2, AppText.body(power.displayName()), AppText.small(power.getData().note()));
  }

  /** Stepper bei Stufenkräften; der Höchstwert ist mindestens 1, eine Stufe darüber meldet der Hinweis der Karte. */
  private @NonNull Node level(@NonNull AdeptPower power) {
    if (!power.getData().leveled()) {
      return AppText.numberSmall("–");
    }
    AdeptPowers powers = character.getAdeptPowers();
    int max = Math.max(1, powers.getMaxLevel(power.getData(), power.getChoice()));
    Stepper stepper = new Stepper();
    stepper.show(new StepperState(power.getLevel(), 1, max, powers.getRaiseProblem(power)));
    stepper.setOnIncrease(() -> raise(power));
    stepper.setOnDecrease(() -> lower(power));
    return stepper;
  }

  private void raise(@NonNull AdeptPower power) {
    String problem = character.getAdeptPowers().getRaiseProblem(power);
    if (problem != null) {
      host.services().warn("Stufe steigern", problem);
      return;
    }
    character.getAdeptPowers().raise(power);
    host.onAdeptPowersChanged();
  }

  private void lower(@NonNull AdeptPower power) {
    if (character.getAdeptPowers().canLower(power)) {
      character.getAdeptPowers().lower(power);
      host.onAdeptPowersChanged();
    }
  }

  private @NonNull Node remove(@NonNull AdeptPower power) {
    return AppButton.icon(FontAwesomeSolid.TRASH, power.displayName() + " entfernen", () -> confirmRemove(power))
        .compact();
  }

  /** Fragt immer nach; Folgen wie gesperrte Fertigkeiten (Astrale Wahrnehmung) stehen im Text. */
  private void confirmRemove(@NonNull AdeptPower power) {
    List<String> consequences = character.getAdeptPowerRemovalConsequences(power);
    String text = power.displayName() + " wird entfernt."
        + (consequences.isEmpty() ? "" : "\n\n" + String.join("\n", consequences));
    if (!AppDialogs.confirmDanger(host.services().owner(), "Kraft entfernen?", text, "Kraft entfernen")) {
      return;
    }
    character.removeAdeptPower(power);
    host.onAdeptPowersChanged();
  }
}
