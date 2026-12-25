package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearCombatStats;
import de.shalorian.chummer.model.character.gear.GearData;
import de.shalorian.chummer.model.character.gear.MatrixStats;
import de.shalorian.chummer.model.character.gear.SkillsoftStatus;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.SectionHeader;
import de.shalorian.chummer.view.component.StatTile;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.component.StepperState;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Einzelheiten eines Gegenstands rechts neben der Liste (ADR-099), Texte aus {@link GearDetails}:
 * <ol>
 *   <li>GRW-Tabelle, Name, Quelle und Packungspreis, rechts die Menge in Packungsschritten (weniger ist
 *       Verbrauch);</li>
 *   <li>Werte als Kacheln: Stufe und Gerätestufe (wo vorhanden), Verfügbarkeit, Preis samt Einbauten, Kapazität
 *       (GRW S. 379/380), Kampfwerte von Munition und Sprengmitteln (S. 369 ff.), beim Kommlink die Matrixwerte mit
 *       den Begrenzungen durch Prozessor und Prozessorlimit (S. 260/261);</li>
 *   <li>Eigenschaften (Zusatztext wie Fertigkeit oder SIN-Name);</li>
 *   <li>bei Foki Binden/Lösen und „aktiv“ (S. 233/234), bei Talentsofts Wirkung und „geladen“ (S. 377, 389);</li>
 *   <li>bei Geräten die Einbauten als Tabelle mit „Einbauen“, bei Programmen mit „läuft“ und der wirksamen Stufe
 *       (S. 261);</li>
 *   <li>Hinweis und Quelle.</li>
 * </ol>
 * Abweichend von der Vorlage stehen die Knöpfe im Abschnitt statt in einer Leiste, und Einbauten werden in der Tabelle
 * bedient statt als eigene Einträge (Nutzerentscheidung 2026-12-25).
 */
final class GearDetail {

  private static final double TILE_WIDTH = 96;

  private GearDetail() {
  }

  static @NonNull Node of(@NonNull Character character, @NonNull Gear gear, @NonNull GearActions actions) {
    GearDetails d = GearDetails.of(gear);
    VBox detail = new VBox(16, head(gear, d, actions), values(gear, d));
    if (!d.extraLabel().isEmpty() && !d.extra().isEmpty()) {
      AppText extra = AppText.body(d.extraLabel() + ": " + d.extra());
      extra.setWrapText(true);
      detail.getChildren().add(new VBox(4, AppText.overline("Eigenschaften"), extra));
    }
    if (gear.isFocus()) {
      detail.getChildren().add(focus(gear, actions));
    }
    if (gear.isSkillsoft()) {
      detail.getChildren().add(skillsoft(character, gear, actions));
    }
    if (!gear.getData().accepts().isEmpty()) {
      detail.getChildren().add(installed(gear, actions));
    }
    detail.getChildren().add(noteAndSource(d));
    return detail;
  }

  private static @NonNull Node head(@NonNull Gear gear, @NonNull GearDetails d, @NonNull GearActions actions) {
    AppText title = AppText.headline(d.name());
    title.setWrapText(true);
    VBox text = new VBox(4, AppText.overline(d.category()), title, AppText.small(d.source() + " · " + d.packPrice()));
    HBox.setHgrow(text, Priority.ALWAYS);
    HBox head = new HBox(12, text);
    head.setAlignment(Pos.TOP_LEFT);
    GearData data = gear.getData();
    if (!data.isSingleItem()) {
      Stepper stepper = new Stepper();
      stepper.show(new StepperState(gear.getQuantity(), data.packSize(), Integer.MAX_VALUE, null,
          "Mindestens eine Packung bleibt; ganz weg über Entfernen"));
      stepper.setOnIncrease(() -> actions.addPack(gear));
      stepper.setOnDecrease(() -> actions.removePack(gear));
      Tooltip.install(stepper, new Tooltip("In Packungen zu " + data.unit().format(data.packSize())
          + "; weniger gilt als verbraucht, ohne Erstattung"));
      HBox quantity = new HBox(8, stepper, AppText.small(data.unit().getPlural()));
      quantity.setAlignment(Pos.CENTER_LEFT);
      quantity.setMinWidth(Region.USE_PREF_SIZE);
      head.getChildren().add(quantity);
    }
    return head;
  }

  private static @NonNull Node values(@NonNull Gear gear, @NonNull GearDetails d) {
    boolean withInstalls = !gear.getInstalled().isEmpty();
    List<Node> tiles = new ArrayList<>();
    // Stufe und Gerätestufe nur, wo es sie gibt; sonst stünden leere Kacheln da
    if (gear.getData().hasRating()) {
      tiles.add(StatTile.of("Stufe", d.rating(), "Gewählte Stufe"));
    }
    if (gear.getData().deviceRating() > 0) {
      tiles.add(StatTile.of("Gerätest.", d.deviceRating(), "Gerätestufe laut Tabelle"));
    }
    tiles.addAll(List.of(
        StatTile.of("Verfügb.", d.availability(), "Verfügbarkeit"),
        StatTile.of(withInstalls ? "Gesamtpreis" : "Preis", d.totalCost(),
            (withInstalls ? "Samt Einbauten; " : "") + d.packPrice())));
    if (!d.capacity().isEmpty()) {
      tiles.add(StatTile.of("Kapazität", d.capacity(), "Belegte Kapazität bzw. Bedarf als Einbau (GRW S. 379/380)"));
    }
    GearCombatStats combat = d.combat();
    if (combat != null) {
      boolean ammo = d.ammunition();
      tiles.add(StatTile.of(ammo ? "Schadensmod." : "Schaden", combat.damage(),
          ammo ? "Ändert den Schaden der Waffe (GRW S. 369)" : "Schaden"));
      tiles.add(StatTile.of(ammo ? "PB-Mod." : "PB", combat.armorPiercing(),
          ammo ? "Ändert die Panzerungsbrechung der Waffe (GRW S. 369)" : "Panzerungsbrechend"));
      tiles.add(ammo ? StatTile.of("Panzerung", combat.armorType(), "Panzerung, gegen die die Munition wirkt")
          : StatTile.of("Sprengwirkung", combat.blast(), "Abnahme des Schadens mit der Entfernung"));
    }
    if (d.commlink()) {
      tiles.add(StatTile.of("Prozessor", d.processor(), "Wirksamer Prozessor (GRW S. 261)"));
      tiles.add(StatTile.of("Signal", d.signal(), "Signal"));
      tiles.add(StatTile.of("Firewall", d.firewall(), "Firewall des Betriebssystems"));
      tiles.add(StatTile.of("System", d.system(), "Wirksames System, höchstens Prozessor (GRW S. 260)"));
      tiles.add(StatTile.of("Programme", d.processorLimit(),
          "Laufende Programme gegen das Prozessorlimit (GRW S. 261)"));
    }
    return new AdaptiveGrid(TILE_WIDTH, 4, tiles.toArray(Node[]::new));
  }

  private static @NonNull Node focus(@NonNull Gear focus, @NonNull GearActions actions) {
    AppButton toggle = AppButton.secondary(focus.isBound() ? "Lösen" : "Binden", () -> actions.toggleBinding(focus));
    VBox box = new VBox(8, new SectionHeader("Fokus", toggle),
        AppText.small(focus.isBound() ? "gebunden" : "ungebunden"));
    if (focus.isBound()) {
      CheckBox active = new CheckBox("aktiv");
      active.setSelected(focus.isFocusActive());
      active.setOnAction(_ -> {
        if (!actions.setFocusActive(focus, active.isSelected())) {
          active.setSelected(!active.isSelected());
        }
      });
      box.getChildren().add(active);
    }
    return box;
  }

  private static @NonNull Node skillsoft(@NonNull Character character, @NonNull Gear soft,
      @NonNull GearActions actions) {
    SkillsoftStatus status = character.getSkillsoftStatus(soft);
    String problem = status.problem();
    AppText effect = AppText.small(problem != null ? problem : "Wirkt mit Stufe " + Numbers.integer(status.rating()));
    effect.setWrapText(true);
    CheckBox loaded = new CheckBox("geladen");
    loaded.setSelected(soft.isRunning());
    loaded.setOnAction(_ -> {
      if (!actions.setLoaded(soft, loaded.isSelected())) {
        loaded.setSelected(!loaded.isSelected());
      }
    });
    return new VBox(8, AppText.overline("Talentsoft"), effect, loaded);
  }

  private static @NonNull Node installed(@NonNull Gear device, @NonNull GearActions actions) {
    AppButton install = AppButton.secondary("Einbauen", () -> actions.install(device))
        .withIcon(FontAwesomeSolid.PUZZLE_PIECE);
    String problem = device.installProblem();
    if (problem != null) {
      install.block(problem);
    }
    VBox box = new VBox(8, new SectionHeader("Einbauten", install));
    if (device.getInstalled().isEmpty()) {
      box.getChildren().add(AppText.small("Keine Einbauten"));
      return box;
    }
    List<GridColumn<Gear>> columns = new ArrayList<>(List.of(
        GridColumn.node("Einbau", GearDetail::installedName).growing(),
        GridColumn.number("Stufe", child -> GearDetails.of(child).rating())));
    MatrixStats stats = device.getMatrixStats();
    if (stats != null) {
      // nur Kommlinks führen Programme aus (GRW S. 261)
      columns.add(GridColumn.node("läuft", child -> running(child, stats, actions)));
    }
    columns.add(GridColumn.number("Preis", child -> Numbers.nuyen(child.getNuyenCost())));
    columns.add(GridColumn.action(child -> AppButton.icon(FontAwesomeSolid.TRASH,
        child.getDisplayName() + " ausbauen", () -> actions.uninstall(device, child)).compact()));
    DataGrid<Gear> grid = new DataGrid<>(columns);
    grid.show(device.getInstalled());
    box.getChildren().add(grid);
    return box;
  }

  /** Name, darunter klein die GRW-Tabelle und ggf. der Kapazitätsbedarf „[2]“. */
  private static @NonNull Node installedName(@NonNull Gear child) {
    GearDetails d = GearDetails.of(child);
    AppText name = AppText.body(d.name());
    name.setWrapText(true);
    if (!d.note().isEmpty()) {
      name.setTooltip(new Tooltip(d.note()));
    }
    AppText kind = AppText.small(d.capacity().isEmpty() ? d.category() : d.category() + " · " + d.capacity());
    kind.setWrapText(true);
    return new VBox(name, kind);
  }

  /** Schalter „läuft“ für Programme im Kommlink, darunter die wirksame Stufe; sonst leer. */
  private static @NonNull Node running(@NonNull Gear child, @NonNull MatrixStats stats,
      @NonNull GearActions actions) {
    if (!child.isProgram()) {
      return new Region();
    }
    CheckBox running = new CheckBox("läuft");
    running.setSelected(child.isRunning());
    running.setOnAction(_ -> actions.setRunning(child, running.isSelected()));
    AppText rating = AppText.small("wirkt mit St. " + Numbers.integer(stats.programRating(child.getRating())));
    return new VBox(2, running, rating);
  }

  private static @NonNull Node noteAndSource(@NonNull GearDetails d) {
    VBox box = new VBox(4, AppText.overline("Hinweis und Quelle"));
    if (!d.note().isEmpty()) {
      AppText note = AppText.body(d.note());
      note.setWrapText(true);
      box.getChildren().add(note);
    }
    box.getChildren().add(AppText.small(d.source()));
    return box;
  }
}
