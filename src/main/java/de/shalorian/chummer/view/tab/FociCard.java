package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.magic.Foci;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.Banner;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.Tone;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Karte „Foki“ der Seite Magie (GRW S. 233/234): gekaufte Foki mit Kraft, Zustand und Bindungskosten, im Kopf die
 * gebundene Kraft gegen 5 × Magie und bei der Erschaffung die Kosten (die Zahl gebundener Foki steht im Seitenkopf),
 * darüber Hinweise bei Überschreitung. Binden und Aktivieren geschieht im Detail des Fokus im Bereich Ausrüstung; die
 * Karte zeigt nur den Stand und wird bei jedem {@link #refresh} neu gefüllt.
 */
final class FociCard extends Card {

  private final @NonNull Character character;
  /** Gebundene Kraft gegen 5 × Magie; die Zahl gebundener Foki steht im Kopf der Seite. */
  private final @NonNull Badge force = new Badge("", Tone.NEUTRAL);
  private final @NonNull AppText cost = AppText.small("");
  private final @NonNull VBox problems = new VBox(8);
  private final @NonNull DataGrid<Gear> grid;
  private final @NonNull AppText hint =
      AppText.small("Binden und Aktivieren im Bereich Ausrüstung, im Detail des Fokus.");

  FociCard(@NonNull Character character) {
    this.character = character;
    setKind(CardKind.SECTION);
    setTitle("Foki");
    HBox trailing = new HBox(8, cost, force);
    trailing.setAlignment(Pos.CENTER_RIGHT);
    setTrailing(trailing);
    // Bindungskosten je Modus: bei der Erschaffung 1 BP je Kraft (S. 112), danach und bei der Karma-Erschaffung
    // (RK S. 46) Kraft × Faktor Karma (S. 234); der Modus wechselt nur mit dem Abschluss, der die Seite neu baut
    boolean karma = character.isCreated() || character.isKarmaCreation();
    grid = new DataGrid<>(List.of(
        GridColumn.text("Fokus", Gear::getDisplayName).growing(),
        GridColumn.number("Kraft", focus -> Numbers.integer(focus.getRating())),
        GridColumn.text("Zustand", FociCard::state),
        GridColumn.number(karma ? "Bindung (Karma)" : "Bindung (BP)", focus -> Numbers.integer(
            karma ? character.getFoci().getBindingKarma(focus) : focus.getRating()))))
        .withEmptyState(new EmptyState("Keine Foki gekauft",
            "Gekaufte Foki aus dem Bereich Ausrüstung erscheinen hier.", null));
    getContent().addAll(problems, grid, hint);
    refresh();
  }

  void refresh() {
    Foci foci = character.getFoci();
    int forceLimit = Foci.FORCE_PER_MAGIC * foci.getMagic();
    force.setText("Kraft %s / %s".formatted(Numbers.integer(foci.getBoundForce()), Numbers.integer(forceLimit)));
    boolean creation = !character.isCreated();
    cost.setText(creation
        ? Numbers.integer(character.getFociCreationCost()) + " " + character.getCreationMethod().getUnit() : "");
    cost.setVisible(creation);
    cost.setManaged(creation);
    problems.getChildren().setAll(foci.getProblems().stream().map(Banner::warning).toList());
    problems.setVisible(!problems.getChildren().isEmpty());
    problems.setManaged(!problems.getChildren().isEmpty());
    List<Gear> all = foci.getAll();
    grid.show(all);
    hint.setVisible(!all.isEmpty());
    hint.setManaged(!all.isEmpty());
  }

  private static @NonNull String state(@NonNull Gear focus) {
    if (!focus.isBound()) {
      return "ungebunden";
    }
    return focus.isFocusActive() ? "gebunden, aktiv" : "gebunden";
  }
}
