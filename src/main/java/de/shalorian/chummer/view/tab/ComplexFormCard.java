package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.technomancer.ComplexForm;
import de.shalorian.chummer.model.character.technomancer.ComplexFormData;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.SegmentedControl;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.dialog.ComplexFormSelectDialogController;
import de.shalorian.chummer.view.dialog.DialogHandle;
import java.io.IOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte „Komplexe Formen“ der Seite Technomancer wie in der Vorlage (ADR-092): im Kopf „Form hinzufügen“ (ohne
 * Resonanz bzw. an der Obergrenze der Erschaffung, GRW S. 112, mit Grund gesperrt), darunter Filter-Chips je Kategorie
 * (wie bei den Zaubern über der Tabelle, damit der Kopf schmal bleibt) und die Tabelle mit Form (Seite im Tooltip),
 * Kategorie, Fertigkeit, Stufe mit BP- bzw. Karmakosten und Entfernen. Entfernen fragt nach; in der Karriere wird das
 * Karma nicht erstattet.
 */
final class ComplexFormCard extends Card {

  /** Chip für alle Kategorien; die übrigen Chips sind die Kategorienamen. */
  private static final String ALL = "";
  private static final Collator COLLATOR = Collator.getInstance(Locale.GERMAN);

  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull IncrementWiring wiring;
  private final @NonNull Runnable onChange;
  private final @NonNull SegmentedControl<String> chips = new SegmentedControl<String>().asChips();
  private final @NonNull AppButton add = AppButton.add("Form hinzufügen", this::add);
  private final @NonNull DataGrid<ComplexForm> grid;
  /** Anzeige der Stepper; wird bei jedem Neuzeigen der Zeilen neu gefüllt. */
  private final @NonNull List<Runnable> refreshers = new ArrayList<>();
  /** Kostenanzeige je Zeile: der Stepper schreibt hinein, die Spalte „Kosten“ zeigt sie. */
  private final @NonNull Map<ComplexForm, AppText> costs = new HashMap<>();
  private @NonNull String category = ALL;

  /** @param onChange zieht nach einer Änderung die übrigen Teile der Seite nach (Zahl im Kopf) */
  ComplexFormCard(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull IncrementWiring wiring,
      @NonNull Runnable onChange) {
    this.host = host;
    this.character = character;
    this.wiring = wiring;
    this.onChange = onChange;
    setKind(CardKind.SECTION);
    setTitle("Komplexe Formen");
    setTrailing(add);
    grid = new DataGrid<>(List.of(
        GridColumn.<ComplexForm>node("Komplexe Form", ComplexFormCard::name),
        GridColumn.text("Kategorie", form -> form.getData().category()),
        // die Fertigkeit bricht um statt des Namens, z.B. „Elektronische Kriegsführung“ bei schmalem Fenster
        GridColumn.<ComplexForm>node("Fertigkeit", form -> AppText.body(form.getData().skill())).growing(),
        new GridColumn<>("Stufe", this::rating, HPos.CENTER, false),
        GridColumn.node(wiring.isCostColumnShown() ? "Kosten" : "", this::cost),
        GridColumn.node("", this::remove)))
        .withEmptyState(new EmptyState("Noch keine Komplexen Formen", "Gelernte Formen erscheinen hier.", null));
    chips.valueProperty().subscribe(value -> {
      if (value != null) {
        category = value;
        grid.setFilter(form -> ALL.equals(category) || form.getData().category().equals(category));
      }
    });
    getContent().addAll(chips, grid);
    rebuild();
  }

  /**
   * Zieht Stufen, Kosten und die Sperre von „Form hinzufügen“ nach (z.B. nach geänderter Resonanz oder nach einem
   * Stepper-Klick). Die Zeilen bleiben, damit der geklickte Stepper den Fokus behält.
   */
  void refresh() {
    refreshers.forEach(Runnable::run);
    updateAdd();
  }

  private void updateAdd() {
    String problem = character.getComplexFormAddProblem();
    if (problem == null) {
      add.unblock();
    } else {
      add.block(problem);
    }
  }

  /** Zeigt Chips und Zeilen neu, nach Hinzufügen oder Entfernen; die gewählte Kategorie bleibt, wenn es sie gibt. */
  private void rebuild() {
    List<ComplexForm> sorted = character.getComplexForms().stream()
        .sorted(Comparator.comparing((ComplexForm form) -> form.getData().category(), COLLATOR)
            .thenComparing(ComplexForm::getName, COLLATOR))
        .toList();
    Map<String, Integer> counts = new LinkedHashMap<>();
    sorted.forEach(form -> counts.merge(form.getData().category(), 1, Integer::sum));
    String keep = category;
    List<String> options = new ArrayList<>(List.of(ALL));
    options.addAll(counts.keySet());
    chips.setOptions(options, option -> "%s (%s)".formatted(ALL.equals(option) ? "Alle" : option,
        Numbers.integer(ALL.equals(option) ? sorted.size() : counts.get(option))));
    chips.select(options.contains(keep) ? keep : ALL);
    chips.setVisible(!sorted.isEmpty());
    chips.setManaged(!sorted.isEmpty());
    refreshers.clear();
    costs.clear();
    sorted.forEach(form -> {
      AppText cost = AppText.numberSmall("");
      cost.setMinWidth(Region.USE_PREF_SIZE);
      costs.put(form, cost);
    });
    grid.show(sorted);
    refresh();
  }

  private static @NonNull Node name(@NonNull ComplexForm form) {
    ComplexFormData data = form.getData();
    AppText name = AppText.body(form.getName());
    name.setMinWidth(Region.USE_PREF_SIZE);
    String page = data.pageReference(data.page());
    if (!page.isEmpty()) {
      name.setTooltip(new Tooltip(page));
    }
    return name;
  }

  /** Stepper mit BP- bzw. Karmakosten über {@link IncrementWiring}; die Kosten schreibt er in die Spalte. */
  private @NonNull Node rating(@NonNull ComplexForm form) {
    return wiring.stepper(refreshers, new ComplexFormRowModel(character, form), character,
        LogCategory.MAGIC_RESONANCE, cost(form));
  }

  private @NonNull AppText cost(@NonNull ComplexForm form) {
    return Objects.requireNonNull(costs.get(form), form.getName());
  }

  private @NonNull Node remove(@NonNull ComplexForm form) {
    return AppButton.icon(FontAwesomeSolid.TRASH, form.getName() + " entfernen", () -> confirmRemove(form)).compact();
  }

  /**
   * Öffnet die Auswahl und lernt die Form mit Stufe 1. Sperre und fehlende BP prüft der Klick, weil die Sperre nur
   * bei {@link #refresh} nachgezogen wird; in der Karriere wird das Karma gebucht.
   */
  private void add() {
    String problem = character.getComplexFormAddProblem();
    if (problem != null) {
      host.services().warn("Form hinzufügen", problem);
      return;
    }
    String bpProblem = character.getCreationShortfallProblem(character.creationCost(
        ComplexForm.MIN_RATING * ComplexForm.BP_PER_RATING, ComplexForm.KARMA_NEW));
    if (bpProblem != null) {
      host.services().warn("Form hinzufügen", bpProblem);
      return;
    }
    try {
      DialogHandle dialog = host.services().openDialog("ComplexFormSelectDialog.fxml", "Komplexe Form hinzufügen");
      ComplexFormSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(data -> {
        if (character.isCreated() && host.services().karmaChargeFailed(character, LogCategory.MAGIC_RESONANCE,
            "Komplexe Form gelernt: " + data.name(), ComplexForm.KARMA_NEW)) {
          return;
        }
        character.addComplexForm(data);
        if (!ALL.equals(category) && !category.equals(data.category())) {
          // sonst blendet der Filter die neue Form aus
          category = ALL;
        }
        changed();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  private void confirmRemove(@NonNull ComplexForm form) {
    String text = character.isCreated()
        ? "„%s“ wird entfernt. Das Karma für die Form wird nicht erstattet.".formatted(form.getName())
        : "„%s“ wird entfernt.".formatted(form.getName());
    if (!AppDialogs.confirmDanger(host.services().owner(), "Komplexe Form entfernen?", text, "Form entfernen")) {
      return;
    }
    character.removeComplexForm(form.getName());
    changed();
  }

  private void changed() {
    rebuild();
    onChange.run();
    host.onBpChanged();
  }
}
