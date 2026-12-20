package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.spirit.Spirit;
import de.shalorian.chummer.model.character.spirit.SpiritData;
import de.shalorian.chummer.model.character.spirit.SpiritKind;
import de.shalorian.chummer.model.character.spirit.Spirits;
import de.shalorian.chummer.model.critter.CritterPowerData;
import de.shalorian.chummer.model.critter.CritterPowerDataLoader;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.Banner;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.FormField;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.component.StepperState;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.SpiritSelectDialogController;
import java.io.IOException;
import java.util.List;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte Geister (Seite Magie) bzw. Sprites (Seite Technomancer), GRW S. 112/113, 222, 281/282: im Kopf die Zahl der
 * gebundenen bzw. registrierten Einträge gegen Charisma (bei der Erschaffung mit den Kosten) und „Hinzufügen“, darunter
 * Hinweise auf Einträge, die nicht mehr den Regeln entsprechen, und die Tabelle mit Art, Kraft bzw. Stufe, Diensten,
 * Zustand und Entfernen. Aufgeklappt zeigt ein Eintrag Werteblock, Bewegung, Fertigkeiten, Kräfte (Wirkung als Tooltip,
 * gemeinsamer Kräftekatalog, ADR-064), gewählte Optionen, Schwächen und die Quelle; fehlende Optionen lassen sich dort
 * nachtragen. Nach jeder Änderung zieht die Karte sich selbst nach und meldet BP über {@link CharacterTabHost}; der Tab
 * ruft {@link #refresh} nach Änderungen an Charisma, Magie und Fertigkeiten.
 */
final class SpiritCard extends Card {

  private final @NonNull SpiritKind kind;
  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull Runnable onChange;
  private final @NonNull Badge count = new Badge("", Tone.NEUTRAL);
  private final @NonNull AppText cost = AppText.small("");
  private final @NonNull VBox problems = new VBox(8);
  private final @NonNull DataGrid<Spirit> grid;

  /** Karte mit der Zahl der gebundenen bzw. registrierten Einträge im Kopf, für Seiten ohne eigene Zusammenfassung. */
  SpiritCard(@NonNull SpiritKind kind, @NonNull CharacterTabHost host, @NonNull Character character) {
    this(kind, host, character, () -> {
      // auf solchen Seiten hängt nichts weiter an den Einträgen
    }, true);
  }

  /**
   * Karte für eine Seite, deren Kopf die Zahl der gebundenen Einträge schon zeigt (Magie); die Karte lässt sie weg.
   *
   * @param onChange zieht nach einer Änderung die übrigen Teile der Seite nach, z.B. die Zusammenfassung im Kopf
   */
  SpiritCard(@NonNull SpiritKind kind, @NonNull CharacterTabHost host, @NonNull Character character,
      @NonNull Runnable onChange) {
    this(kind, host, character, onChange, false);
  }

  private SpiritCard(@NonNull SpiritKind kind, @NonNull CharacterTabHost host, @NonNull Character character,
      @NonNull Runnable onChange, boolean showCount) {
    this.kind = kind;
    this.host = host;
    this.character = character;
    this.onChange = onChange;
    setKind(CardKind.SECTION);
    setTitle(kind.getPluralName());
    count.setVisible(showCount);
    count.setManaged(showCount);
    HBox trailing = new HBox(8, cost, count, AppButton.add(kind.getDisplayName() + " hinzufügen", this::add));
    trailing.setAlignment(Pos.CENTER_RIGHT);
    setTrailing(trailing);
    grid = new DataGrid<>(List.of(
        GridColumn.<Spirit>node(kind.getDisplayName(), this::name).growing(),
        GridColumn.number(kind.getPowerName(), spirit -> Numbers.integer(spirit.getForce())),
        new GridColumn<>("Dienste", this::services, HPos.CENTER, false),
        GridColumn.node("Zustand", this::state),
        GridColumn.node("", this::remove)))
        .expandable(this::details)
        .withEmptyState(new EmptyState("Keine " + kind.getPluralName(), emptyText(kind), null));
    getContent().addAll(problems, grid);
    refresh();
  }

  /** Zieht Kopf, Hinweise und Zeilen nach; aufgeklappte Einträge bleiben offen. */
  void refresh() {
    Spirits spirits = character.getSpirits();
    count.setText("%s %s / Charisma %s".formatted(kind.getBoundName(), Numbers.integer(spirits.countBound(kind)),
        Numbers.integer(spirits.getBoundLimit())));
    cost.setText(character.isCreated() ? ""
        : Numbers.integer(character.getSpiritsCreationCost()) + " " + character.getCreationMethod().getUnit());
    cost.setVisible(!character.isCreated());
    cost.setManaged(!character.isCreated());
    problems.getChildren().setAll(spirits.getProblems(kind).stream().map(Banner::warning).toList());
    problems.setVisible(!problems.getChildren().isEmpty());
    problems.setManaged(!problems.getChildren().isEmpty());
    grid.show(spirits.getEntries(kind));
  }

  private static @NonNull String emptyText(@NonNull SpiritKind kind) {
    return kind == SpiritKind.SPRITE ? "Kompilierte Sprites erscheinen hier."
        : "Herbeigerufene Geister erscheinen hier.";
  }

  private @NonNull Node name(@NonNull Spirit spirit) {
    SpiritData data = spirit.getData();
    String category = data.categoryIn(character.getTradition());
    return AppText.body(category == null ? data.name() : data.name() + " · " + category);
  }

  private @NonNull Node services(@NonNull Spirit spirit) {
    Stepper stepper = new Stepper();
    int value = spirit.getServices();
    stepper.show(new StepperState(value, 0, Integer.MAX_VALUE, servicesProblem(spirit, value + 1)));
    stepper.setOnIncrease(() -> changeServices(spirit, spirit.getServices() + 1));
    stepper.setOnDecrease(() -> changeServices(spirit, spirit.getServices() - 1));
    return stepper;
  }

  private @NonNull Node state(@NonNull Spirit spirit) {
    boolean bound = spirit.isBound();
    String label = bound ? kind.getBoundName() : kind.getUnboundName();
    AppButton button = AppButton.secondary(label, () -> toggleBound(spirit))
        .compact()
        .withHint(bound ? "Klicken zum Lösen" : "Klicken zum " + kind.getBindVerb());
    String problem = character.getSpirits().getBindProblem(spirit);
    if (problem != null) {
      button.block(problem);
    }
    return button;
  }

  private @NonNull Node remove(@NonNull Spirit spirit) {
    return AppButton.icon(FontAwesomeSolid.TRASH, spirit.getData().name() + " entfernen", () -> {
      character.getSpirits().remove(spirit);
      changed();
    }).compact();
  }

  /**
   * Aufgeklappter Teil: Werteblock, Bewegung, Fertigkeiten und Komplexe Formen mit Kraft bzw. Stufe, Kräfte und
   * gewählte Optionen als Etiketten mit der Wirkung als Tooltip, Schwächen und Quelle; fehlen Optionen, eine Auswahl
   * zum Nachtragen.
   */
  private @NonNull Node details(@NonNull Spirit spirit) {
    SpiritData data = spirit.getData();
    int force = spirit.getForce();
    VBox details = new VBox(8);
    details.getChildren().add(text(data.statsText(force)));
    if (!data.movement().isEmpty()) {
      details.getChildren().add(text("Bewegung: " + data.movement()));
    }
    String level = Numbers.integer(force);
    details.getChildren().add(text("Fertigkeiten (" + level + "): " + String.join(", ", data.skills())));
    if (!data.complexForms().isEmpty()) {
      details.getChildren().add(text("Komplexe Formen (" + level + "): " + String.join(", ", data.complexForms())));
    }
    details.getChildren().add(powerLine("Kräfte", data.powers()));
    String optionsTitle = "%s (%s von %s)".formatted(kind.getOptionsName(), Numbers.integer(spirit.getOptions().size()),
        Numbers.integer(data.optionalCount(force)));
    details.getChildren().add(spirit.getOptions().isEmpty() ? text(optionsTitle + ": keine")
        : powerLine(optionsTitle, spirit.getOptions()));
    if (spirit.getMissingOptionCount() > 0) {
      details.getChildren().add(optionAdder(spirit));
    }
    if (!data.weaknesses().isEmpty()) {
      details.getChildren().add(text("Schwächen: " + String.join(", ", data.weaknesses())));
    }
    String page = data.pageReference(data.page());
    if (!page.isEmpty()) {
      details.getChildren().add(text("Quelle: " + page));
    }
    return details;
  }

  /** {@code title} und je Kraft ein Etikett; Kräfte aus dem Katalog tragen ihre Wirkung als Tooltip. */
  private static @NonNull Node powerLine(@NonNull String title, @NonNull List<String> powers) {
    FlowPane line = new FlowPane(8, 4, text(title + ":"));
    line.setAlignment(Pos.CENTER_LEFT);
    for (String power : powers) {
      Badge badge = new Badge(power, Tone.NEUTRAL);
      CritterPowerData powerData = CritterPowerDataLoader.findForEntry(power);
      if (powerData != null) {
        badge.setTooltip(new Tooltip(powerData.describe()));
      }
      line.getChildren().add(badge);
    }
    return line;
  }

  /** Nachtragen einer fehlenden Option; einmal gewählte bleiben (GRW S. 347, 282). */
  private @NonNull Node optionAdder(@NonNull Spirit spirit) {
    ComboBox<String> choice = new ComboBox<>();
    choice.getItems().setAll(spirit.getData().optional().stream().filter(o -> !spirit.getOptions().contains(o))
        .toList());
    AppButton add = AppButton.secondary("Nachtragen", () -> {
      String option = choice.getValue();
      if (option != null) {
        character.getSpirits().addMissingOption(spirit, option);
        changed();
      }
    });
    add.block("Erst eine Option wählen");
    choice.valueProperty().addListener((_, _, option) -> {
      if (option == null) {
        add.block("Erst eine Option wählen");
      } else {
        add.unblock();
      }
    });
    HBox row = new HBox(8, new FormField(kind.getOptionsName() + " nachtragen", choice), add);
    row.setAlignment(Pos.BOTTOM_LEFT);
    return row;
  }

  private static @NonNull Node text(@NonNull String text) {
    AppText label = AppText.small(text);
    label.setWrapText(true);
    return label;
  }

  /**
   * Grund, aus dem die Dienste nicht auf {@code services} steigen können: Regel aus {@link Spirits} und bei der
   * Erschaffung die BP bzw. das Karma (je Dienst eines gebundenen Eintrags 1 BP, GRW S. 112/113, bzw. 2 Karma,
   * RK S. 46).
   */
  private @Nullable String servicesProblem(@NonNull Spirit spirit, int services) {
    String problem = character.getSpirits().getServicesProblem(spirit, services);
    if (problem == null && spirit.isBound() && services > spirit.getServices()) {
      problem = character.getCreationShortfallProblem(
          (services - spirit.getServices()) * character.getServiceCreationCost());
    }
    return problem;
  }

  private void changeServices(@NonNull Spirit spirit, int services) {
    String problem = servicesProblem(spirit, services);
    if (problem != null) {
      host.services().warn("Dienste", problem);
      return;
    }
    character.getSpirits().setServices(spirit, services);
    changed();
  }

  private void toggleBound(@NonNull Spirit spirit) {
    if (!spirit.isBound()) {
      String problem = character.getSpirits().getBindProblem(spirit);
      if (problem != null) {
        host.services().warn(kind.getDisplayName(), problem);
        return;
      }
    }
    character.getSpirits().setBound(spirit, !spirit.isBound());
    changed();
  }

  private void add() {
    try {
      DialogHandle dialog = host.services().openDialog("SpiritSelectDialog.fxml",
          kind.getDisplayName() + " hinzufügen");
      SpiritSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setTarget(character, kind);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(spirit -> {
        character.getSpirits().add(spirit);
        changed();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  private void changed() {
    refresh();
    onChange.run();
    host.onBpChanged();
  }
}
