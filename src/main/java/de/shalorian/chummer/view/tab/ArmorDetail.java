package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.armor.Armor;
import de.shalorian.chummer.model.character.armor.ArmorMod;
import de.shalorian.chummer.model.character.armor.ArmorModData;
import de.shalorian.chummer.model.character.armor.SpecialProtection;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Banner;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.StatTile;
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
 * Einzelheiten eines Rüstungsteils rechts neben der Liste (ADR-098), Texte aus {@link ArmorDetails}:
 * <ol>
 *   <li>Kategorie, Name und Quelle, daneben der Haken „angelegt“: Nur angelegte Teile schützen (GRW S. 190);</li>
 *   <li>Werte als Kacheln: Ballistik und Stoß samt Zubehör, bei Helmen und Schilden als Bonus (S. 372), Verfügbarkeit,
 *       Preis samt Einbauten und je Sonderschutz der Modifikationen eine Kachel (S. 372);</li>
 *   <li>Hinweise: Schild mit −1 auf körperliche Proben (S. 372), Teil oder Einbau stellt eine Waffe (S. 373);</li>
 *   <li>Einbauten als Tabelle mit „Einbauen“ und „Ausbauen“: Zubehör gehört zu einem Teil, Modifikationen passen nur an
 *       Teile, die sie aufnehmen, und manche brauchen eine andere am selben Teil (S. 372/373).</li>
 * </ol>
 * Abweichend von der Vorlage stehen die Knöpfe im Abschnitt statt in einer Leiste, und die Einbauten haben Aktionen.
 */
final class ArmorDetail {

  private static final double TILE_WIDTH = 96;

  private ArmorDetail() {
  }

  static @NonNull Node of(@NonNull Armor piece, @NonNull ArmorActions actions) {
    ArmorDetails d = ArmorDetails.of(piece);
    VBox detail = new VBox(16, head(piece, d, actions), values(piece, d));
    hints(piece).forEach(hint -> detail.getChildren().add(Banner.info(hint)));
    detail.getChildren().add(mods(piece, actions));
    return detail;
  }

  private static @NonNull Node head(@NonNull Armor piece, @NonNull ArmorDetails d, @NonNull ArmorActions actions) {
    AppText title = AppText.headline(d.name());
    title.setWrapText(true);
    VBox text = new VBox(4, AppText.overline(d.category()), title,
        AppText.small(d.source()));
    HBox.setHgrow(text, Priority.ALWAYS);
    CheckBox equipped = new CheckBox("angelegt");
    equipped.setSelected(piece.isEquipped());
    equipped.setTooltip(new Tooltip("Nur angelegte Rüstung schützt und behindert (GRW S. 190)"));
    equipped.setOnAction(_ -> actions.setEquipped(piece, equipped.isSelected()));
    equipped.setMinWidth(Region.USE_PREF_SIZE);
    HBox head = new HBox(12, text, equipped);
    head.setAlignment(Pos.TOP_LEFT);
    return head;
  }

  private static @NonNull Node values(@NonNull Armor piece, @NonNull ArmorDetails d) {
    String rule = piece.getData().category().isBonus()
        ? "Helme und Schilde addieren ihren Wert zur getragenen Panzerung (GRW S. 372)"
        : "Von mehreren angelegten Teilen zählt nur das höchste (GRW S. 190)";
    Integer chosen = piece.getChosenPrice();
    String price = chosen == null ? "Preis samt Einbauten"
        : "Samt Einbauten; gewählter Kleidungspreis " + Numbers.nuyen(chosen);
    List<Node> tiles = new ArrayList<>(List.of(
        tile("Ballistik", d.ballistic(), "Ballistik samt Zubehör. " + rule),
        tile("Stoß", d.impact(), "Stoß samt Zubehör. " + rule),
        tile("Verfügb.", d.availability(), "Verfügbarkeit"),
        tile("Preis", d.price(), price)));
    for (SpecialProtection special : d.special()) {
      tiles.add(tile(special.label(), special.value(), "Sonderschutz durch Modifikation (GRW S. 372)"));
    }
    return new AdaptiveGrid(TILE_WIDTH, 4, tiles.toArray(Node[]::new));
  }

  private static @NonNull List<String> hints(@NonNull Armor piece) {
    List<String> hints = new ArrayList<>();
    if (piece.getData().shield()) {
      hints.add("Schild: −1 auf körperliche Proben (GRW S. 372).");
    }
    boolean weapon = !piece.getData().weapon().isEmpty()
        || piece.getMods().stream().anyMatch(mod -> !mod.getData().weapon().isEmpty());
    if (weapon) {
      hints.add(piece.isEquipped() ? "Angelegt als Nahkampfwaffe auf der Seite Waffen."
          : "Angelegt als Nahkampfwaffe auf der Seite Waffen verfügbar.");
    }
    return hints;
  }

  private static @NonNull Node mods(@NonNull Armor piece, @NonNull ArmorActions actions) {
    AppButton install = AppButton.secondary("Einbauen", () -> actions.install(piece))
        .withIcon(FontAwesomeSolid.PUZZLE_PIECE);
    String problem = piece.installProblem();
    VBox box = new VBox(8, sectionHead("Einbauten", install));
    if (problem != null) {
      install.block(problem);
      return box;
    }
    if (piece.getMods().isEmpty()) {
      box.getChildren().add(AppText.small("Keine Einbauten"));
      return box;
    }
    DataGrid<ArmorMod> grid = new DataGrid<>(List.of(
        GridColumn.node("Einbau", ArmorDetail::modName).growing(),
        GridColumn.text("Verfügb.", mod -> piece.availabilityText(mod.getData(), mod.getRating())),
        GridColumn.number("Preis", mod -> Numbers.nuyen(mod.getNuyenCost())),
        GridColumn.node("", mod -> actionBox(uninstallButton(piece, mod, actions)))));
    grid.show(piece.getMods());
    box.getChildren().add(grid);
    return box;
  }

  private static @NonNull AppButton uninstallButton(@NonNull Armor piece, @NonNull ArmorMod mod,
      @NonNull ArmorActions actions) {
    AppButton button = AppButton.icon(FontAwesomeSolid.TRASH, mod.getDisplayName() + " ausbauen",
        () -> actions.uninstall(piece, mod)).compact();
    String problem = piece.uninstallProblem(mod);
    if (problem != null) {
      button.block(problem);
    }
    return button;
  }

  /** Name mit Stufe, darunter Art und Wirkung; Notiz und Quelle im Tooltip. */
  private static @NonNull Node modName(@NonNull ArmorMod mod) {
    ArmorModData data = mod.getData();
    AppText name = AppText.body(mod.getDisplayName());
    name.setWrapText(true);
    String source = data.source() + " S. " + data.page();
    name.setTooltip(new Tooltip(data.note().isEmpty() ? source : data.note() + "\n" + source));
    AppText effect = AppText.small(data.kind().getDisplayName() + " · " + data.effectText(mod.getRating()));
    effect.setWrapText(true);
    return new VBox(name, effect);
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
