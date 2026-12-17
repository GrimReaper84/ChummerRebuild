package de.shalorian.chummer.view.component;

/** Rechnung hinter {@link AdaptiveGrid}: wie viele gleich breite Spalten in eine Breite passen. */
final class ColumnCount {

  private ColumnCount() {
  }

  /**
   * Höchste Spaltenzahl bis {@code maxColumns}, bei der jede Spalte mindestens {@code minColumnWidth} breit ist; immer
   * mindestens eine.
   */
  static int fitting(double width, double minColumnWidth, double gap, int maxColumns) {
    int fitting = (int) Math.floor((width + gap) / (minColumnWidth + gap));
    return Math.clamp(fitting, 1, maxColumns);
  }
}
