package de.shalorian.chummer.view.component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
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
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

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
 * <p>Mit {@link #expandable} bekommt jede Zeile vorn einen Pfeil; aufgeklappt steht darunter eine Zeile über alle
 * Spalten mit Einzelheiten, z.B. den Kräften eines Geistes:
 *
 * <pre>{@code
 * DataGrid<Spirit> spirits = new DataGrid<Spirit>(List.of(
 *         GridColumn.text("Geist", spirit -> spirit.getData().name()).growing(),
 *         GridColumn.number("Kraft", spirit -> Numbers.integer(spirit.getForce()))))
 *     .expandable(spirit -> AppText.small(spirit.getData().statsText(spirit.getForce())));
 * }</pre>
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
  private final @NonNull AppText noMatch = AppText.small("Kein Eintrag passt zu Suche und Filter.");
  /** Knoten je Zeile, in der Reihenfolge von {@link #rows}. */
  private final @NonNull List<List<Node>> rowNodes = new ArrayList<>();
  private final @NonNull List<T> rows = new ArrayList<>();
  private @NonNull List<GridSection<T>> sections = List.of();
  /** Knoten je Zwischenüberschrift, in der Reihenfolge von {@link #sections}; leer ohne Überschrift. */
  private final @NonNull List<List<Node>> titleNodes = new ArrayList<>();
  private @NonNull Predicate<T> filter = _ -> true;
  private @Nullable Function<T, String> searchText;
  private @Nullable EmptyState emptyState;
  /** Baut die Einzelheiten einer aufgeklappten Zeile; {@code null}, solange die Tabelle nicht aufklappbar ist. */
  private @Nullable Function<T, Node> details;
  /** Aufgeklappte Zeilen (Identität); bleiben bei {@link #show}, solange die Zeile noch da ist. */
  private @NonNull Set<T> expanded = Collections.newSetFromMap(new IdentityHashMap<>());
  /** Knoten der Einzelheiten je Zeile, in der Reihenfolge von {@link #rows}; leer, wenn zugeklappt. */
  private final @NonNull List<List<Node>> detailNodes = new ArrayList<>();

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
    search.textProperty().addListener((_, _, _) -> applyFilter());
    show(List.of());
  }

  /** Suchleiste über der Tabelle; {@code text} liefert, worin gesucht wird. */
  public @NonNull DataGrid<T> searchable(@NonNull String prompt, @NonNull Function<T, String> text) {
    searchText = text;
    search.setPromptText(prompt);
    showSections(sections);
    return this;
  }

  /**
   * Zeilen lassen sich aufklappen; {@code rowDetails} baut, was darunter erscheint. Der Pfeil steht in einer eigenen
   * Spalte vor der ersten.
   */
  public @NonNull DataGrid<T> expandable(@NonNull Function<T, Node> rowDetails) {
    if (details == null) {
      grid.getColumnConstraints().addFirst(new ColumnConstraints());
    }
    details = rowDetails;
    showSections(sections);
    return this;
  }

  /**
   * Wie {@link #expandable(Function)}, aber der Aufklapp-Zustand gehört dem Aufrufer: Baut er die Tabelle nach einer
   * Änderung neu, bleiben dieselben Zeilen aufgeklappt. {@code keepExpanded} vergleicht nach Identität (z.B.
   * {@code Collections.newSetFromMap(new IdentityHashMap<>())}); Zeilen, die nicht mehr gezeigt werden, fallen heraus.
   */
  public @NonNull DataGrid<T> expandable(@NonNull Function<T, Node> rowDetails, @NonNull Set<T> keepExpanded) {
    expandable(rowDetails);
    // erst danach übernehmen: der Neuaufbau einer noch leeren Tabelle würde den Zustand sonst leeren
    expanded = keepExpanded;
    if (!rows.isEmpty()) {
      showSections(sections);
    }
    return this;
  }

  /** Was ohne Zeilen statt der Tabelle erscheint. */
  public @NonNull DataGrid<T> withEmptyState(@NonNull EmptyState state) {
    emptyState = state;
    showSections(sections);
    return this;
  }

  /**
   * Blendet Zeilen zusätzlich zur Suche aus, z.B. für einen Schalter außerhalb der Tabelle. Die Regel gilt auch für
   * später gezeigte Zeilen. Ändert sich, wovon sie abhängt, muss der Aufrufer sie erneut setzen.
   */
  public void setFilter(@NonNull Predicate<T> newFilter) {
    filter = newFilter;
    applyFilter();
  }

  /** Ersetzt alle Zeilen; Suche und Filter bleiben. */
  public final void show(@NonNull List<T> newRows) {
    showSections(List.of(new GridSection<>("", newRows)));
  }

  /** Wie {@link #show}, mit Zwischenüberschriften; eine Überschrift ohne sichtbare Zeile verschwindet. */
  public final void showSections(@NonNull List<GridSection<T>> newSections) {
    sections = List.copyOf(newSections);
    rows.clear();
    sections.forEach(section -> rows.addAll(section.rows()));
    rowNodes.clear();
    titleNodes.clear();
    detailNodes.clear();
    expanded.retainAll(rows);
    grid.getChildren().clear();
    getChildren().clear();
    if (rows.isEmpty() && emptyState != null) {
      getChildren().add(emptyState);
      return;
    }
    addHeader();
    int gridRow = 1;
    for (GridSection<T> section : sections) {
      titleNodes.add(section.title().isEmpty() ? List.of() : addTitle(section.title(), gridRow++));
      for (T row : section.rows()) {
        rowNodes.add(addRow(row, gridRow++));
        detailNodes.add(details != null && expanded.contains(row) ? addDetails(details.apply(row), gridRow++)
            : List.of());
      }
    }
    if (searchText != null) {
      getChildren().add(toolbar);
    }
    getChildren().addAll(grid, noMatch);
    applyFilter();
  }

  private void addHeader() {
    addBackground("app-grid-header", 0);
    for (int i = 0; i < columns.size(); i++) {
      GridColumn<T> column = columns.get(i);
      if (!column.header().isEmpty()) {
        AppText header = AppText.overline(column.header());
        header.setMinWidth(Region.USE_PREF_SIZE);
        addCell(header, column, i + firstColumn(), 0);
      }
    }
  }

  private @NonNull List<Node> addTitle(@NonNull String title, int index) {
    Region background = addBackground("app-grid-section", index);
    HBox cell = new HBox(AppText.overline(title));
    cell.getStyleClass().add("app-grid-cell");
    grid.add(cell, 0, index, columns.size() + firstColumn(), 1);
    return List.of(background, cell);
  }

  /** Zeile mit den Einzelheiten unter einer aufgeklappten Zeile, eingerückt unter den Pfeil. */
  private @NonNull List<Node> addDetails(@NonNull Node content, int index) {
    Region background = addBackground("app-grid-details", index);
    VBox cell = new VBox(content);
    cell.getStyleClass().add("app-grid-cell");
    grid.add(cell, 1, index, columns.size(), 1);
    return List.of(background, cell);
  }

  /** Spalte der ersten {@link GridColumn}: 1, wenn davor der Pfeil zum Aufklappen steht. */
  private int firstColumn() {
    return details == null ? 0 : 1;
  }

  private @NonNull List<Node> addRow(@NonNull T row, int index) {
    Region background = addBackground("app-grid-row", index);
    List<Node> nodes = new ArrayList<>(List.of(background));
    if (details != null) {
      nodes.add(addToggle(row, index));
    }
    for (int i = 0; i < columns.size(); i++) {
      nodes.add(addCell(columns.get(i).cell().apply(row), columns.get(i), i + firstColumn(), index));
    }
    // Die Zellen liegen über dem Hintergrund und nehmen ihm die Maus ab, deshalb zählt jede Zelle der Zeile mit.
    for (Node node : nodes) {
      node.hoverProperty().addListener((_, _, _) ->
          background.pseudoClassStateChanged(HOVERED, nodes.stream().anyMatch(Node::isHover)));
    }
    return nodes;
  }

  private @NonNull Node addToggle(@NonNull T row, int index) {
    boolean open = expanded.contains(row);
    AppButton toggle = AppButton.icon(open ? FontAwesomeSolid.CHEVRON_DOWN : FontAwesomeSolid.CHEVRON_RIGHT,
        open ? "Zuklappen" : "Aufklappen", () -> {
          if (!expanded.remove(row)) {
            expanded.add(row);
          }
          showSections(sections);
          focusToggle(row);
        }).compact();
    HBox cell = new HBox(toggle);
    cell.getStyleClass().add("app-grid-cell");
    cell.setFillHeight(false);
    cell.setAlignment(Pos.CENTER);
    cell.setMinWidth(Region.USE_PREF_SIZE);
    grid.add(cell, 0, index);
    return cell;
  }

  /** Nach dem Neuaufbau den Pfeil derselben Zeile fokussieren, damit die Tastatur dort weitermachen kann. */
  private void focusToggle(@NonNull T row) {
    int index = rows.indexOf(row);
    if (index >= 0 && rowNodes.get(index).get(1) instanceof HBox cell && !cell.getChildren().isEmpty()) {
      cell.getChildren().getFirst().requestFocus();
    }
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
    // sonst steht ein einzeiliger Name oben, während Stepper und Knöpfe der Zeile mittig stehen
    cell.setFillHeight(false);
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

  private void applyFilter() {
    if (rowNodes.isEmpty()) {
      return;
    }
    int visible = 0;
    int index = 0;
    for (int i = 0; i < sections.size(); i++) {
      int visibleBefore = visible;
      for (T row : sections.get(i).rows()) {
        boolean matches = matches(row);
        showNodes(detailNodes.get(index), matches);
        showNodes(rowNodes.get(index++), matches);
        visible += matches ? 1 : 0;
      }
      showNodes(titleNodes.get(i), visible > visibleBefore);
    }
    count.setText("%d von %d".formatted(visible, rows.size()));
    boolean nothingFound = visible == 0 && !rows.isEmpty();
    noMatch.setVisible(nothingFound);
    noMatch.setManaged(nothingFound);
  }

  private boolean matches(@NonNull T row) {
    return filter.test(row)
        && (searchText == null || SearchText.matches(searchText.apply(row), search.getText()));
  }

  private static void showNodes(@NonNull List<Node> nodes, boolean shown) {
    for (Node node : nodes) {
      node.setVisible(shown);
      node.setManaged(shown);
    }
  }
}
