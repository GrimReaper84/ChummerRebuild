package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.quality.ManicPhase;
import de.shalorian.chummer.model.character.quality.QualityBonusType;
import de.shalorian.chummer.model.character.situation.SituationalPool;
import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Banner;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.SegmentedControl;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Inhalt des Status-Panels nach den Vorlagen des Designsystems (ADR-101, Zustandsmonitor und Initiative nur hier nach
 * ADR-065). Von oben nach unten: Kopf mit Name, Metatyp und Pin, Initiative ({@link StatusInitiativeCard}),
 * Zustandsmonitor ({@link StatusMonitorCard}), Fahrzeug- und Drohnenzustand ({@link StatusVehicleCard}, nur wenn
 * vorhanden), Panzerung und Essenz, Sonderattribute ({@link StatusAttributeCards}), Manisch-depressiv, situative Pools
 * und Hinweise ({@link StatusHints}). Wird bei jeder Änderung neu gebaut.
 */
public final class StatusOverviewBuilder {

  private static final double SPACING = 12;

  private StatusOverviewBuilder() {
  }

  /**
   * Baut die Übersicht für {@code character}.
   *
   * @param services      Rückfragen (Edge verheizen)
   * @param state         was zugeklappt ist, über Neuaufbauten hinweg
   * @param headerActions Pin und Schließen des Panels, rechts im Kopf
   * @param onChanged     nach Schaden, Edge, Kommlink-Wahl oder Phasenwechsel, damit alle Anzeigen nachziehen
   * @param showVehicle   Sprung zur Fahrzeugseite mit diesem Fahrzeug
   */
  public static @NonNull Node build(@NonNull Character character, @NonNull TabServices services,
      @NonNull StatusPanelState state, @NonNull Node headerActions, @NonNull Runnable onChanged,
      @NonNull Consumer<Vehicle> showVehicle) {
    VBox root = new VBox(SPACING, header(character, headerActions),
        StatusInitiativeCard.of(character, onChanged), StatusMonitorCard.of(character, onChanged));
    List<Vehicle> vehicles = character.getEquipment().getVehicles();
    List<Vehicle> cars = vehicles.stream().filter(v -> !v.getData().category().isDrone()).toList();
    List<Vehicle> drones = vehicles.stream().filter(v -> v.getData().category().isDrone()).toList();
    if (!cars.isEmpty()) {
      root.getChildren().add(StatusVehicleCard.of(character, cars, false, state, onChanged, showVehicle));
    }
    if (!drones.isEmpty()) {
      root.getChildren().add(StatusVehicleCard.of(character, drones, true, state, onChanged, showVehicle));
    }
    root.getChildren().addAll(StatusAttributeCards.protectionAndEssence(character),
        StatusAttributeCards.specialAttributes(character, services, onChanged));
    if (character.hasQualityBonus(QualityBonusType.MANIC_DEPRESSIVE)) {
      root.getChildren().add(manicPhase(character, onChanged));
    }
    List<SituationalPool> pools = character.getSituationalPools();
    if (!pools.isEmpty()) {
      root.getChildren().add(situationalPools(pools));
    }
    for (String hint : StatusHints.of(character)) {
      root.getChildren().add(Banner.warning(hint));
    }
    return root;
  }

  /** Name, darunter der Metatyp; der Modus steht nur bei der Erschaffung dabei, im Spiel ist die Karriere normal. */
  private static @NonNull Node header(@NonNull Character c, @NonNull Node actions) {
    AppText name = AppText.headline(c.getName());
    name.setWrapText(true);
    VBox titles = new VBox(2, name,
        AppText.small(c.getMetatype().name() + (c.isCreated() ? "" : " · Erschaffung")));
    HBox.setHgrow(titles, Priority.ALWAYS);
    HBox header = new HBox(8, titles, actions);
    header.setAlignment(Pos.TOP_LEFT);
    return header;
  }

  /** Phase von Manisch-depressiv (RK S. 112); ein Wechsel baut alle Pools neu auf. */
  private static @NonNull Node manicPhase(@NonNull Character c, @NonNull Runnable onChanged) {
    SegmentedControl<ManicPhase> phases = new SegmentedControl<>(List.of(ManicPhase.values()),
        ManicPhase::getDisplayName);
    phases.select(c.getManicPhase());
    phases.valueProperty().addListener((_, _, phase) -> {
      if (phase != null && phase != c.getManicPhase()) {
        c.setManicPhase(phase);
        onChanged.run();
      }
    });
    Tooltip.install(phases, new Tooltip("RK S. 112: Die Spielleitung würfelt die Phase täglich mit 1W6 aus"));
    return Card.flat("Manisch-depressiv", phases);
  }

  /** Situative Würfelpools: Anlass und Würfel, Aufschlüsselung im Tooltip (Plan Magie abrunden). */
  private static @NonNull Node situationalPools(@NonNull List<SituationalPool> pools) {
    Card card = Card.flat("Situative Pools");
    for (SituationalPool pool : pools) {
      card.getContent().add(StatusRows.row(AppText.small(pool.label()), pool.diceText(), null, pool.breakdown()));
    }
    return card;
  }
}
