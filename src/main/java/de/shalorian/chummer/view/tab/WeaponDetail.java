package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.equipment.Equipment;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.skill.DicePool;
import de.shalorian.chummer.model.character.weapon.AccessoryData;
import de.shalorian.chummer.model.character.weapon.IncludedAccessory;
import de.shalorian.chummer.model.character.weapon.Mount;
import de.shalorian.chummer.model.character.weapon.Weapon;
import de.shalorian.chummer.model.character.weapon.WeaponAccessory;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Banner;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.FormField;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.StatTile;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.component.StepperState;
import de.shalorian.chummer.view.converter.AmmoStringConverter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Einzelheiten einer Waffe rechts neben der Waffenliste (ADR-096), Texte aus {@link WeaponDetails}:
 * <ol>
 *   <li>Kategorie, Name und der Würfelpool mit Aufschlüsselung im Tooltip;</li>
 *   <li>Werte als Kacheln (Schaden mit der GRW-Formel im Tooltip, PB, RK, RW, Modus, Munition, Verfügbarkeit, Preis,
 *       Würfelpool und bei Munitionswaffen die Panzerung gegen die geladene Munition, GRW S. 369);</li>
 *   <li>Hinweise der Waffe als Banner;</li>
 *   <li>Reichweiten mit den Modifikatoren der GRW-Tabelle (S. 179);</li>
 *   <li>die geladene Munition (eine Sorte je Waffe, S. 369);</li>
 *   <li>Zubehör mit „Einbauen“: mitgelieferte Teile sind im Preis enthalten und belegen keine Halterung (S. 357), fest
 *       eingebaute bleiben drin (S. 367);</li>
 *   <li>beim Bogen die Pfeile mit Menge und Schaden nach der niedrigeren Stufe von Pfeil und Bogen (S. 361);</li>
 *   <li>Hinweis und Quelle.</li>
 * </ol>
 * Abweichend von der Vorlage fehlt die Tarnstufe (das Modell kennt keinen Tarnwert je Waffe), und die Knöpfe stehen in
 * den Abschnitten statt in einer Leiste über Liste und Detail.
 */
final class WeaponDetail {

  /** Beschriftungen der Reichweitenstufen mit den Modifikatoren laut GRW S. 179. */
  private static final List<String> RANGE_LABELS = List.of("Kurz ±0", "Mittel −1", "Weit −3", "Extrem −6");
  private static final double TILE_WIDTH = 96;
  private static final double AMMO_WIDTH = 260;

  private WeaponDetail() {
  }

  static @NonNull Node of(@NonNull Character character, @NonNull Weapon weapon, @NonNull WeaponActions actions) {
    WeaponDetails d = WeaponDetails.of(weapon, character);
    AppText title = AppText.headline(d.name());
    title.setWrapText(true);
    VBox detail = new VBox(16, new VBox(4, AppText.overline(d.category()), title, pool(d)), values(weapon, d));
    character.getEquipment().getWeaponHints(weapon).forEach(hint -> detail.getChildren().add(Banner.info(hint)));
    detail.getChildren().add(ranges(d));
    if (weapon.loadsAmmunition()) {
      detail.getChildren().add(ammo(character, weapon, actions));
    }
    if (weapon.getAccessoryProblem() == null) {
      detail.getChildren().add(accessories(character, weapon, actions));
    }
    if (weapon.takesArrows()) {
      detail.getChildren().add(arrows(weapon, actions));
    }
    detail.getChildren().add(noteAndSource(d));
    return detail;
  }

  /** „Pistolen 4: 8 Würfel“, mit Spezialisierung „8 (10)“; ohne mögliche Probe ein Hinweis. */
  private static @NonNull Node pool(@NonNull WeaponDetails d) {
    Optional<DicePool> pool = Optional.ofNullable(d.dicePool());
    if (pool.isEmpty()) {
      return AppText.small(d.skill() + ": keine Probe möglich");
    }
    AppText text = AppText.small(d.skill() + ": " + DicePoolLabel.text(pool, d.specialization()) + " Würfel");
    text.setTooltip(new Tooltip(DicePoolLabel.tooltip(pool, d.specialization())));
    return text;
  }

  private static @NonNull Node values(@NonNull Weapon weapon, @NonNull WeaponDetails d) {
    Optional<DicePool> pool = Optional.ofNullable(d.dicePool());
    List<Node> tiles = new ArrayList<>(List.of(
        tile("Schaden", d.damage(), d.damageFormula().isEmpty() ? "Schaden" : "GRW-Formel: " + d.damageFormula()),
        tile("PB", d.armorPiercing(), "Panzerungsbrechend"),
        tile("RK", d.recoil(), "Rückstoßkompensation, mit Zubehör in Klammern"),
        tile("RW", d.reach(), "Reichweite im Nahkampf"),
        tile("Modus", d.mode(), "Feuermodi"),
        tile("Munition", d.ammo(), "Magazin bzw. Ladung"),
        tile("Verfügb.", d.availability(), "Verfügbarkeit"),
        tile("Preis", Numbers.nuyen(weapon.getNuyenCost()),
            "Gesamt mit Zubehör und Pfeilen: " + Numbers.nuyen(weapon.getTotalNuyenCost())),
        tile("Würfelpool", DicePoolLabel.text(pool, d.specialization()),
            DicePoolLabel.tooltip(pool, d.specialization()))));
    if (!d.armorType().isEmpty()) {
      tiles.add(tile("Panzerung", d.armorType(), "Panzerung gegen die geladene Munition (GRW S. 369)"));
    }
    return new AdaptiveGrid(TILE_WIDTH, 5, tiles.toArray(Node[]::new));
  }

  private static @NonNull Node ranges(@NonNull WeaponDetails d) {
    VBox box = new VBox(8, AppText.overline("Reichweiten"));
    if (d.rangeBands().isEmpty()) {
      box.getChildren().add(AppText.small("Nahkampfwaffe, Reichweite siehe RW"));
      return box;
    }
    List<Node> tiles = new ArrayList<>();
    for (int i = 0; i < RANGE_LABELS.size() && i < d.rangeBands().size(); i++) {
      tiles.add(tile(RANGE_LABELS.get(i), d.rangeBands().get(i), RANGE_LABELS.get(i) + " (GRW S. 179)"));
    }
    AppText note = AppText.small(d.rangeNote());
    note.setWrapText(true);
    AdaptiveGrid grid = new AdaptiveGrid(TILE_WIDTH, 4, tiles.toArray(Node[]::new));
    // vier Stufen in 4 oder 2 Spalten, damit keine allein in der Zeile steht
    grid.setColumnStep(2);
    box.getChildren().addAll(grid, note);
    return box;
  }

  /** Auswahl der geladenen Munition; leer heißt Standardmunition, „Standard“ entlädt wieder. */
  private static @NonNull Node ammo(@NonNull Character character, @NonNull Weapon weapon,
      @NonNull WeaponActions actions) {
    Equipment equipment = character.getEquipment();
    ComboBox<Gear> box = new ComboBox<>();
    box.setConverter(new AmmoStringConverter());
    box.setPromptText("Standardmunition");
    // feste Breite: sonst springt das Feld mit der Länge des gewählten Namens
    box.setPrefWidth(AMMO_WIDTH);
    box.setMinWidth(Region.USE_PREF_SIZE);
    box.getItems().setAll(equipment.getAmmoCandidates(weapon));
    Gear loaded = equipment.getLoadedAmmo(weapon);
    box.setValue(loaded);
    box.setOnAction(_ -> actions.loadAmmo(weapon, box.getValue()));
    FormField field = new FormField("Geladene Munition", box);
    if (box.getItems().isEmpty()) {
      field.setHint("Keine passende Munition in der Ausrüstung");
    }
    AppButton standard = AppButton.secondary("Standard", () -> actions.loadAmmo(weapon, null));
    if (loaded == null) {
      standard.block("Standardmunition ist geladen");
    }
    HBox row = new HBox(8, field, standard);
    row.setAlignment(Pos.BOTTOM_LEFT);
    return row;
  }

  private static @NonNull Node accessories(@NonNull Character character, @NonNull Weapon weapon,
      @NonNull WeaponActions actions) {
    AppButton install = AppButton.secondary("Einbauen", () -> actions.installAccessory(weapon))
        .withIcon(FontAwesomeSolid.PUZZLE_PIECE);
    List<AccessoryLine> lines = new ArrayList<>();
    String includedProblem = Weapon.includedRemovalProblem(character.getRuleOptions());
    for (IncludedAccessory included : weapon.getIncluded()) {
      AppButton remove = AppButton.icon(FontAwesomeSolid.TRASH, included.name() + " ausbauen",
          () -> actions.removeIncluded(weapon, included)).compact();
      if (includedProblem != null) {
        remove.block(includedProblem);
      }
      lines.add(new AccessoryLine(included.name(), "mitgeliefert",
          "Im Preis enthalten, belegt keine Halterung, RK steckt im Tabellenwert der Waffe (GRW S. 357)",
          Numbers.NO_VALUE, Numbers.NO_VALUE, "im Preis", remove));
    }
    for (WeaponAccessory accessory : weapon.getAccessories()) {
      lines.add(accessoryLine(weapon, accessory, actions));
    }
    VBox box = new VBox(8, sectionHead("Zubehör", install));
    if (lines.isEmpty()) {
      box.getChildren().add(AppText.small("Kein Zubehör eingebaut"));
      return box;
    }
    DataGrid<AccessoryLine> grid = new DataGrid<>(List.of(
        GridColumn.node("Teil", WeaponDetail::accessoryName).growing(),
        GridColumn.text("Halterung", AccessoryLine::mount),
        GridColumn.number("RK", AccessoryLine::recoil),
        GridColumn.number("Preis", AccessoryLine::price),
        GridColumn.node("", line -> actionBox(line.action()))));
    grid.show(lines);
    box.getChildren().add(grid);
    return box;
  }

  private static @NonNull AccessoryLine accessoryLine(@NonNull Weapon weapon, @NonNull WeaponAccessory accessory,
      @NonNull WeaponActions actions) {
    AccessoryData data = accessory.data();
    AppButton remove = AppButton.icon(FontAwesomeSolid.TRASH, data.name() + " ausbauen",
        () -> actions.removeAccessory(weapon, accessory)).compact();
    String problem = Weapon.accessoryRemovalProblem(accessory);
    if (problem != null) {
      remove.block(problem);
    }
    String detail = data.isPermanent() ? "fest eingebaut"
        : accessory.replaces() != null ? "ersetzt das mitgelieferte " + accessory.replaces() : "";
    Mount mount = accessory.mount();
    return new AccessoryLine(data.name(), detail, data.note(),
        mount == null ? Numbers.NO_VALUE : mount.getDisplayName(), data.rcText(),
        Numbers.nuyen(weapon.getAccessoryNuyenCost(data)), remove);
  }

  private static @NonNull Node accessoryName(@NonNull AccessoryLine line) {
    AppText name = AppText.body(line.name());
    name.setWrapText(true);
    if (!line.tooltip().isEmpty()) {
      name.setTooltip(new Tooltip(line.tooltip()));
    }
    VBox cell = new VBox(name);
    if (!line.detail().isEmpty()) {
      AppText detail = AppText.small(line.detail());
      detail.setWrapText(true);
      cell.getChildren().add(detail);
    }
    return cell;
  }

  private static @NonNull Node arrows(@NonNull Weapon bow, @NonNull WeaponActions actions) {
    AppButton buy = AppButton.secondary("Pfeile kaufen", () -> actions.buyArrows(bow))
        .withIcon(FontAwesomeSolid.BULLSEYE);
    VBox box = new VBox(8, sectionHead("Pfeile", buy));
    if (bow.getArrows().isEmpty()) {
      box.getChildren().add(AppText.small("Noch keine Pfeile"));
      return box;
    }
    DataGrid<Gear> grid = new DataGrid<>(List.of(
        GridColumn.node("Pfeil", WeaponDetail::arrowName).growing(),
        GridColumn.number("Schaden", bow::getArrowDamageText),
        GridColumn.node("Menge", arrows -> quantity(arrows, actions)),
        GridColumn.number("Preis", arrows -> Numbers.nuyen(arrows.getNuyenCost())),
        GridColumn.node("", arrows -> actionBox(AppButton.icon(FontAwesomeSolid.TRASH,
            arrows.getDisplayName() + " entfernen", () -> actions.removeArrows(bow, arrows)).compact()))));
    grid.show(bow.getArrows());
    AppText note = AppText.small("Schaden nach der niedrigeren Stufe von Pfeil und Bogen (GRW S. 361)");
    note.setWrapText(true);
    box.getChildren().addAll(grid, note);
    return box;
  }

  private static @NonNull Node arrowName(@NonNull Gear arrows) {
    AppText name = AppText.body(arrows.getData().name());
    name.setWrapText(true);
    VBox cell = new VBox(name);
    if (arrows.getRating() > 0) {
      cell.getChildren().add(AppText.small("Stufe " + Numbers.integer(arrows.getRating())));
    }
    return cell;
  }

  /** Menge in Packungsschritten; „−“ verbraucht eine Packung, die letzte geht nur über Entfernen. */
  private static @NonNull Node quantity(@NonNull Gear arrows, @NonNull WeaponActions actions) {
    Stepper stepper = new Stepper();
    stepper.show(new StepperState(arrows.getQuantity(), arrows.getData().packSize(), Integer.MAX_VALUE, null));
    stepper.setOnIncrease(() -> actions.addArrowPack(arrows));
    stepper.setOnDecrease(() -> actions.removeArrowPack(arrows));
    return stepper;
  }

  private static @NonNull Node noteAndSource(@NonNull WeaponDetails d) {
    VBox box = new VBox(4, AppText.overline("Hinweis und Quelle"));
    if (!d.note().isEmpty()) {
      AppText note = AppText.body(d.note());
      note.setWrapText(true);
      box.getChildren().add(note);
    }
    box.getChildren().add(AppText.small(d.source()));
    return box;
  }

  private static @NonNull Node sectionHead(@NonNull String title, @NonNull Node action) {
    Region gap = new Region();
    HBox.setHgrow(gap, Priority.ALWAYS);
    HBox head = new HBox(8, AppText.overline(title), gap, action);
    head.setAlignment(Pos.CENTER_LEFT);
    return head;
  }

  /** Knopf rechtsbündig in der Zeile, ohne dass die Spalte ihn zusammendrückt. */
  private static @NonNull Node actionBox(@NonNull Node action) {
    HBox box = new HBox(action);
    box.setAlignment(Pos.CENTER_RIGHT);
    box.setMinWidth(Region.USE_PREF_SIZE);
    return box;
  }

  /** Kachel mit dem Wert; was er bedeutet, steht im Tooltip. */
  private static @NonNull Node tile(@NonNull String label, @NonNull String value, @NonNull String meaning) {
    StatTile tile = new StatTile(label, "");
    tile.show(value, meaning);
    return tile;
  }
}
