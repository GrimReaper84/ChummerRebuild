package de.shalorian.chummer.view.component;

import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import org.jspecify.annotations.NonNull;

/**
 * Raster mit gleich breiten Spalten, das so viele Spalten zeigt, wie nebeneinander passen. Es füllt sich zeilenweise; alle
 * Elemente einer Zeile sind gleich hoch:
 *
 * <pre>{@code
 * new AdaptiveGrid(120, 4, new FormField("Alter", age), new FormField("Größe", height));
 * }</pre>
 *
 * <p>Mit {@link #setColumnStep} nur Vielfache einer Spaltenzahl, z.B. sechs Kacheln in 6 oder 3 Spalten.
 *
 * <p>In FXML: {@code <AdaptiveGrid minColumnWidth="120" maxColumns="4">…</AdaptiveGrid>}.
 */
public class AdaptiveGrid extends Pane {

  private static final double GAP = 16;

  private double minColumnWidth = 120;
  private int maxColumns = 2;
  private int columnStep = 1;

  public AdaptiveGrid() {
    // Werte kommen über die Setter
  }

  public AdaptiveGrid(double minColumnWidth, int maxColumns, @NonNull Node... children) {
    this.minColumnWidth = minColumnWidth;
    this.maxColumns = maxColumns;
    getChildren().addAll(children);
  }

  public double getMinColumnWidth() {
    return minColumnWidth;
  }

  /** Breite, unter der eine Spalte wegfällt. */
  public void setMinColumnWidth(double minColumnWidth) {
    this.minColumnWidth = minColumnWidth;
    requestLayout();
  }

  public int getMaxColumns() {
    return maxColumns;
  }

  public void setMaxColumns(int maxColumns) {
    this.maxColumns = maxColumns;
    requestLayout();
  }

  public int getColumnStep() {
    return columnStep;
  }

  /** Ab dieser Spaltenzahl nur Vielfache davon (Standard 1: jede Zahl), damit keine Zeile halb leer bleibt. */
  public void setColumnStep(int columnStep) {
    this.columnStep = columnStep;
    requestLayout();
  }

  /** Die Höhe hängt von der Breite ab, weil sie die Spaltenzahl bestimmt. */
  @Override
  public @NonNull Orientation getContentBias() {
    return Orientation.HORIZONTAL;
  }

  @Override
  protected double computeMinWidth(double height) {
    return horizontalInsets();
  }

  @Override
  protected double computePrefWidth(double height) {
    return horizontalInsets() + maxColumns * minColumnWidth + (maxColumns - 1) * GAP;
  }

  @Override
  protected double computeMinHeight(double width) {
    return computePrefHeight(width);
  }

  @Override
  protected double computePrefHeight(double width) {
    double inner = (width < 0 ? computePrefWidth(-1) : width) - horizontalInsets();
    return getInsets().getTop() + arrange(inner, false) + getInsets().getBottom();
  }

  @Override
  protected void layoutChildren() {
    arrange(getWidth() - horizontalInsets(), true);
  }

  /** Berechnet die Zeilen für die Breite {@code inner}, setzt sie bei {@code place} und liefert ihre Gesamthöhe. */
  private double arrange(double inner, boolean place) {
    List<Node> nodes = getManagedChildren();
    int columns = ColumnCount.fitting(inner, minColumnWidth, GAP, maxColumns, columnStep);
    double columnWidth = Math.max(0, (inner - (columns - 1) * GAP) / columns);
    Insets insets = getInsets();
    double y = 0;
    for (int start = 0; start < nodes.size(); start += columns) {
      List<Node> row = nodes.subList(start, Math.min(start + columns, nodes.size()));
      double rowHeight = snapSizeY(row.stream().mapToDouble(node -> node.prefHeight(columnWidth)).max().orElse(0));
      y += start == 0 ? 0 : GAP;
      if (place) {
        for (int column = 0; column < row.size(); column++) {
          row.get(column).resizeRelocate(snapPositionX(insets.getLeft() + column * (columnWidth + GAP)),
              snapPositionY(insets.getTop() + y), columnWidth, rowHeight);
        }
      }
      y += rowHeight;
    }
    return y;
  }

  private double horizontalInsets() {
    return getInsets().getLeft() + getInsets().getRight();
  }
}
