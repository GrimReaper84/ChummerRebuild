package de.shalorian.chummer.view.component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Tabelle mit Kopf, Trennlinien und Hervorhebung der Zeile unter der Maus. Spalten sind so breit wie ihr Inhalt; den
 * Rest teilen sich die mit {@link GridColumn#growing()}.
 *
 * <pre>{@code
 * DataGrid<Weapon> grid = new DataGrid<Weapon>(List.of(
 *         GridColumn.text("Waffe", Weapon::getName).growing(),
 *         GridColumn.number("Preis", weapon -> Numbers.nuyen(weapon.getCost())),
 *         GridColumn.node("", this::removeButton)))
 *     .searchable("Waffe suchen…", Weapon::getName)
 *     .withEmptyState(new EmptyState("Noch keine Waffen", "Gekaufte Waffen erscheinen hier.", null));
 * grid.show(weapons);
 * }</pre>
 *
 * <p>Innen ein {@code GridPane} statt des sonst üblichen {@code MigPane}: Der Zeilenhintergrund liegt unter den Zellen,
 * und {@code MigPane} ordnet mehrere Knoten einer Zelle nebeneinander an.
 *
 * <p>Die Zellen entstehen einmal je {@link #show}; die Suche blendet Zeilen nur aus, damit Knöpfe und Stepper darin
 * ihre Verdrahtung behalten. Für sehr lange oder sortierbare Listen ist {@code TableView} besser.
 *
 * @param <T> Typ der Zeilen
 */
public class DataGrid<T> extends VBox {

  private static final @NonNull PseudoClass HOVERED = PseudoClass.getPseudoClass("row-hover");

  private final @NonNull List<GridColumn<T>> columns;
  private final @NonNull GridPane grid = new GridPane();
  private final @NonNull HBox toolbar = new HBox();
  private final @NonNull SearchField search = new SearchField();
  private final @NonNull AppText count = AppText.small("");
  private final @NonNull AppText noMatch = AppText.small("Kein Eintrag passt zur Suche.");
  /** Knoten je Zeile, in der Reihenfolge von {@link #rows}. */
  private final @NonNull List<List<Node>> rowNodes = new ArrayList<>();
  private final @NonNull List<T> rows = new ArrayList<>();
  private @Nullable Function<T, String> searchText;
  private @Nullable EmptyState emptyState;

  public DataGrid(@NonNull List<GridColumn<T>> columns) {
    this.columns = List.copyOf(columns);
    getStyleClass().add("app-grid");
    for (GridColumn<T> column : columns) {
      ColumnConstraints constraints = new ColumnConstraints();
      constraints.setHgrow(column.grow() ? Priority.ALWAYS : Priority.NEVER);
      grid.getColumnConstraints().add(constraints);
    }
    if (columns.stream().noneMatch(GridColumn::grow)) {
      // ohne wachsende Spalte bleibt der übrige Platz rechts statt zwischen den Spalten
      ColumnConstraints filler = new ColumnConstraints();
      filler.setHgrow(Priority.ALWAYS);
      grid.getColumnConstraints().add(filler);
    }
    toolbar.getStyleClass().add("app-grid-toolbar");
    toolbar.setAlignment(Pos.CENTER_LEFT);
    Region gap = new Region();
    HBox.setHgrow(gap, Priority.ALWAYS);
    toolbar.getChildren().addAll(search, gap, count);
    noMatch.getStyleClass().add("app-grid-no-match");
    search.textProperty().addListener((_, _, _) -> applySearch());
    show(List.of());
  }

  /** Suchleiste über der Tabelle; {@code text} liefert, worin gesucht wird. */
  public @NonNull DataGrid<T> searchable(@NonNull String prompt, @NonNull Function<T, String> text) {
    searchText = text;
    search.setPromptText(prompt);
    show(List.copyOf(rows));
    return this;
  }

  /** Was ohne Zeilen statt der Tabelle erscheint. */
  public @NonNull DataGrid<T> withEmptyState(@NonNull EmptyState state) {
    emptyState = state;
    show(List.copyOf(rows));
    return this;
  }

  /** Ersetzt alle Zeilen; eine eingegebene Suche bleibt. */
  public final void show(@NonNull List<T> newRows) {
    rows.clear();
    rows.addAll(newRows);
    rowNodes.clear();
    grid.getChildren().clear();
    getChildren().clear();
    if (rows.isEmpty() && emptyState != null) {
      getChildren().add(emptyState);
      return;
    }
    addHeader();
    for (int i = 0; i < rows.size(); i++) {
      rowNodes.add(addRow(rows.get(i), i + 1));
    }
    if (searchText != null) {
      getChildren().add(toolbar);
    }
    getChildren().addAll(grid, noMatch);
    applySearch();
  }

  private void addHeader() {
    addBackground("app-grid-header", 0);
    for (int i = 0; i < columns.size(); i++) {
      GridColumn<T> column = columns.get(i);
      if (!column.header().isEmpty()) {
        addCell(AppText.overline(column.header()), column, i, 0);
      }
    }
  }

  private @NonNull List<Node> addRow(@NonNull T row, int index) {
    Region background = addBackground("app-grid-row", index);
    List<Node> nodes = new ArrayList<>(List.of(background));
    for (int i = 0; i < columns.size(); i++) {
      nodes.add(addCell(columns.get(i).cell().apply(row), columns.get(i), i, index));
    }
    // Die Zellen liegen über dem Hintergrund und nehmen ihm die Maus ab, deshalb zählt jede Zelle der Zeile mit.
    for (Node node : nodes) {
      node.hoverProperty().addListener((_, _, _) ->
          background.pseudoClassStateChanged(HOVERED, nodes.stream().anyMatch(Node::isHover)));
    }
    return nodes;
  }

  private @NonNull Region addBackground(@NonNull String style, int row) {
    Region background = new Region();
    background.getStyleClass().add(style);
    grid.add(background, 0, row, grid.getColumnConstraints().size(), 1);
    return background;
  }

  private @NonNull Node addCell(@NonNull Node content, @NonNull GridColumn<T> column, int col, int row) {
    if (content instanceof Region region && !column.grow()) {
      region.setMinWidth(Region.USE_PREF_SIZE);
    }
    HBox cell = new HBox(content);
    cell.getStyleClass().add("app-grid-cell");
    cell.setAlignment(switch (column.alignment()) {
      case LEFT -> Pos.CENTER_LEFT;
      case CENTER -> Pos.CENTER;
      case RIGHT -> Pos.CENTER_RIGHT;
    });
    if (!column.grow()) {
      cell.setMinWidth(Region.USE_PREF_SIZE);
    }
    grid.add(cell, col, row);
    return cell;
  }

  private void applySearch() {
    int visible = 0;
    for (int i = 0; i < rowNodes.size(); i++) {
      boolean matches = searchText == null || SearchText.matches(searchText.apply(rows.get(i)), search.getText());
      for (Node node : rowNodes.get(i)) {
        node.setVisible(matches);
        node.setManaged(matches);
      }
      visible += matches ? 1 : 0;
    }
    count.setText("%d von %d".formatted(visible, rows.size()));
    boolean nothingFound = visible == 0 && !rows.isEmpty();
    noMatch.setVisible(nothingFound);
    noMatch.setManaged(nothingFound);
  }
}
