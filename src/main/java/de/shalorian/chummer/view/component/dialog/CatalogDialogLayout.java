package de.shalorian.chummer.view.component.dialog;

import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.SearchField;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Gehäuse der Katalogdialoge: oben Suche und Filter, links die Liste, rechts Einzelheiten und Auswirkung. Es ordnet nur
 * an; gefiltert und gebucht wird im Controller ({@code CatalogSelectDialogController}).
 *
 * <pre>{@code
 * <CatalogDialogLayout title="Zauber hinzufügen" iconLiteral="fas-magic">
 *   <filters><SearchField fx:id="searchField"/><ComboBox fx:id="categoryBox"/></filters>
 *   <list><ListView fx:id="itemListView"/></list>
 *   <detail><AppText fx:id="nameLabel" kind="SECTION"/></detail>
 *   <impact><ChangeRow fx:id="karmaRow" label="Karma"/></impact>
 *   <actions><AppButton text="Abbrechen" onAction="#onCancel"/></actions>
 * </CatalogDialogLayout>
 * }</pre>
 */
public class CatalogDialogLayout extends DialogFrame {

  /** Anteil der Liste an der Breite, wie in der Vorlage. */
  private static final double LIST_PERCENT = 57;

  private final @NonNull HBox filters = new HBox();
  private final @NonNull StackPane listBox = new StackPane();
  private final @NonNull VBox detail = new VBox();
  private final @NonNull Card impact = Card.flat("Auswirkung");

  public CatalogDialogLayout() {
    getStyleClass().add("app-catalog");
    setSize(DialogSize.XXL);
    filters.getStyleClass().add("app-catalog-filters");
    filters.setAlignment(Pos.CENTER_LEFT);
    filters.getChildren().subscribe(() -> {
      showOnlyFilled(filters, filters.getChildren());
      filters.getChildren().stream().filter(SearchField.class::isInstance)
          .forEach(field -> HBox.setHgrow(field, Priority.ALWAYS));
    });
    listBox.getStyleClass().add("app-catalog-list");
    detail.getStyleClass().add("app-catalog-detail-content");
    impact.getContent().subscribe(() -> showOnlyFilled(impact, impact.getContent()));
    showOnlyFilled(filters, filters.getChildren());
    showOnlyFilled(impact, impact.getContent());

    VBox right = new VBox(detail, impact);
    right.getStyleClass().add("app-catalog-detail");
    VBox.setVgrow(detail, Priority.ALWAYS);
    GridPane body = new GridPane();
    ColumnConstraints left = new ColumnConstraints();
    left.setPercentWidth(LIST_PERCENT);
    ColumnConstraints rest = new ColumnConstraints();
    rest.setPercentWidth(100 - LIST_PERCENT);
    body.getColumnConstraints().addAll(left, rest);
    RowConstraints row = new RowConstraints();
    row.setVgrow(Priority.ALWAYS);
    body.getRowConstraints().add(row);
    body.add(listBox, 0, 0);
    body.add(right, 1, 0);
    VBox.setVgrow(body, Priority.ALWAYS);
    getContent().setAll(filters, body);
  }

  private static void showOnlyFilled(@NonNull Node box, @NonNull ObservableList<Node> children) {
    box.setVisible(!children.isEmpty());
    box.setManaged(!children.isEmpty());
  }

  /** Suche und Filter in einer Zeile; ein {@code SearchField} nimmt den übrigen Platz. */
  public @NonNull ObservableList<Node> getFilters() {
    return filters.getChildren();
  }

  /** Einzelheiten des gewählten Eintrags und seine Einstellungen. */
  public @NonNull ObservableList<Node> getDetail() {
    return detail.getChildren();
  }

  /** Zeilen der Karte „Auswirkung“, meist {@code ChangeRow}; leer bleibt sie weg. */
  public @NonNull ObservableList<Node> getImpact() {
    return impact.getContent();
  }

  /** Die Liste selbst, z.B. {@code ListView} oder {@code TableView}. */
  public @NonNull ObservableList<Node> getList() {
    return listBox.getChildren();
  }
}
