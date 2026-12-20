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

  /**
   * Wie {@link #fitting(double, double, double, int)}, aber ab {@code step} Spalten nur Vielfache davon, damit keine
   * Zeile halb leer bleibt (z.B. sechs Kacheln in 6 oder 3 Spalten). Passen weniger als {@code step}, gilt die Zahl, die
   * passt.
   */
  static int fitting(double width, double minColumnWidth, double gap, int maxColumns, int step) {
    int fitting = fitting(width, minColumnWidth, gap, maxColumns);
    return step > 1 && fitting >= step ? fitting / step * step : fitting;
  }
}
