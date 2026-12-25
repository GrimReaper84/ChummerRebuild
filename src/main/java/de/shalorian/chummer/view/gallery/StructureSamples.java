package de.shalorian.chummer.view.gallery;

import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.GridSection;
import de.shalorian.chummer.view.component.LockedValue;
import de.shalorian.chummer.view.component.MasterDetail;
import de.shalorian.chummer.view.component.PageHeaderBar;
import de.shalorian.chummer.view.component.SectionHeader;
import de.shalorian.chummer.view.component.SegmentedControl;
import de.shalorian.chummer.view.component.StatTile;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.component.StepperState;
import de.shalorian.chummer.view.component.SubTabs;
import java.util.List;
import java.util.function.Function;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/** Muster der Struktur-Bausteine: Umschalter, Reiter, Tabelle. */
final class StructureSamples {

  private StructureSamples() {
  }

  static @NonNull List<Node> sections() {
    return List.of(
        GallerySupport.section("Umschalter", GallerySupport.row(
            new SegmentedControl<>(List.of("Nach Kategorie", "Nach Alphabet"), Function.identity())
                .withIcons(text -> "Nach Alphabet".equals(text) ? FontAwesomeSolid.SORT_ALPHA_DOWN
                    : FontAwesomeSolid.LAYER_GROUP),
            new SegmentedControl<>(List.of("Alle", "Pistolen", "Gewehre", "Nahkampf"), Function.identity())
                .asChips())),
        GallerySupport.section("Kopfleiste einer Seite", pageHeaderBar()),
        GallerySupport.section("Raster, Spaltenzahl nach Breite", new AdaptiveGrid(200, 4, Card.flat("Eins"),
            Card.flat("Zwei"), Card.flat("Drei"), Card.flat("Vier"))),
        GallerySupport.section("Berechnete Werte", new AdaptiveGrid(145, 4, statTile("Selbstbeherrschung", "WIL + CHA", 8),
            statTile("Heben und Tragen", "STR + KON", 12))),
        GallerySupport.section("Gesperrter Wert", lockedValue()),
        GallerySupport.section("Reiter innerhalb einer Seite", subTabs()),
        GallerySupport.section("Abschnittskopf mit Aktion", new SectionHeader("Zubehör",
            AppButton.secondary("Einbauen", GallerySupport::nothing).withIcon(FontAwesomeSolid.PUZZLE_PIECE))),
        GallerySupport.section("Tabelle", grid()),
        GallerySupport.section("Tabelle, aufklappbar", expandableGrid()),
        GallerySupport.section("Liste mit Einzelheiten", masterDetail()),
        GallerySupport.section("Tabelle ohne Einträge", new DataGrid<>(columns())
            .withEmptyState(new EmptyState("Noch keine Fertigkeiten", "Gesteigerte Fertigkeiten erscheinen hier.",
                AppButton.add("Fertigkeit hinzufügen", GallerySupport::nothing)))));
  }

  private static @NonNull Node pageHeaderBar() {
    HBox leading = new HBox(12, AppText.overline("Tradition"), AppText.body("Hermetisch"));
    leading.setAlignment(Pos.CENTER_LEFT);
    HBox trailing = new HBox(8, AppText.small("Kraftpunkte:"), AppText.numberSmall("4,5 / 5"));
    trailing.setAlignment(Pos.CENTER_LEFT);
    PageHeaderBar bar = new PageHeaderBar();
    bar.setLeading(leading);
    bar.setTrailing(trailing);
    return bar;
  }

  private static @NonNull Node lockedValue() {
    LockedValue value = new LockedValue("Teil der Gruppe Schusswaffen: erst auskoppeln");
    value.show(Numbers.integer(3));
    return value;
  }

  private static @NonNull Node statTile(@NonNull String label, @NonNull String origin, int value) {
    StatTile tile = new StatTile(label, origin);
    tile.show(Numbers.integer(value), "Aufschlüsselung im Tooltip");
    return tile;
  }

  private static @NonNull Node subTabs() {
    SubTabs tabs = new SubTabs();
    tabs.addTab("Aktive Fertigkeiten", panel("Inhalt des ersten Reiters über die volle Breite."));
    tabs.addTab("Wissensfertigkeiten", panel("Inhalt des zweiten Reiters."));
    return tabs;
  }

  private static @NonNull Node panel(@NonNull String text) {
    AppText label = AppText.body(text);
    label.setPadding(new Insets(16, 0, 0, 0));
    return label;
  }

  private static @NonNull Node grid() {
    DataGrid<SampleSkill> grid = new DataGrid<>(columns()).searchable("Fertigkeit suchen…", SampleSkill::name);
    grid.showSections(List.of(
        new GridSection<>("Magie", List.of(new SampleSkill("Spruchzauberei", "MAG", 5, 10))),
        new GridSection<>("Sozial", List.of(new SampleSkill("Führung", "CHA", 0, 2),
            new SampleSkill("Gebräuche", "CHA", 2, 6)))));
    return grid;
  }

  private static @NonNull Node expandableGrid() {
    DataGrid<SampleSkill> grid = new DataGrid<>(columns())
        .expandable(skill -> AppText.small("Spezialisierungen, Quelle und Wirkung von " + skill.name()));
    grid.show(List.of(new SampleSkill("Spruchzauberei", "MAG", 5, 10), new SampleSkill("Herbeirufen", "MAG", 3, 8)));
    return grid;
  }

  private static @NonNull Node masterDetail() {
    MasterDetail<SampleSkill> view = new MasterDetail<>(SampleSkill::name, skill -> Numbers.integer(skill.pool()),
        skill -> new VBox(8, AppText.overline(skill.attribute()), AppText.headline(skill.name()),
            AppText.body("Stufe " + Numbers.integer(skill.rating()) + ", Pool " + Numbers.integer(skill.pool()))))
        .withSubLines(skill -> skill.rating() > 4 ? List.of("Spezialisierung Kampfzauber") : List.of());
    view.showSections(List.of(
        new GridSection<>("Magie", List.of(new SampleSkill("Spruchzauberei", "MAG", 5, 10),
            new SampleSkill("Herbeirufen", "MAG", 3, 8))),
        new GridSection<>("Sozial", List.of(new SampleSkill("Führung", "CHA", 0, 2),
            new SampleSkill("Gebräuche", "CHA", 2, 6)))));
    return view;
  }

  private static @NonNull List<GridColumn<SampleSkill>> columns() {
    return List.of(
        GridColumn.text("Fertigkeit", SampleSkill::name).growing(),
        GridColumn.text("Attr.", SampleSkill::attribute),
        GridColumn.node("Stufe", skill -> {
          Stepper stepper = new Stepper();
          stepper.show(StepperState.of(skill.rating(), 0, 6));
          return stepper;
        }),
        GridColumn.number("Pool", skill -> Numbers.integer(skill.pool())),
        GridColumn.action(_ -> AppButton.icon(FontAwesomeSolid.TRASH, "Entfernen", GallerySupport::nothing)
            .compact()));
  }
}
