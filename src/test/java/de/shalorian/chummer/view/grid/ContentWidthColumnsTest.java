package de.shalorian.chummer.view.grid;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

/** Breitenverteilung der beiden Spalten des Fertigkeiten-Tabs, ohne JavaFX-Oberfläche. */
class ContentWidthColumnsTest {

  private static final double DELTA = 1e-9;

  @Test
  void bothColumnsGetTheirContentWidthWhenTheyFit() {
    // freier Raum bleibt rechts: 1000 verfügbar, 700 + 250 belegt
    assertArrayEquals(new double[] {700, 250}, ContentWidthColumns.columnWidths(1000, 700, 250, 420, 200), DELTA);
  }

  @Test
  void tooNarrowSplitsTwoThirdsToOneThird() {
    assertArrayEquals(new double[] {600, 300}, ContentWidthColumns.columnWidths(900, 700, 400, 420, 200), DELTA);
  }

  @Test
  void secondColumnNeverGetsMoreThanItNeeds() {
    // ein Drittel von 900 wäre 300, die zweite Spalte braucht nur 250; den Rest bekommt die erste
    assertArrayEquals(new double[] {650, 250}, ContentWidthColumns.columnWidths(900, 800, 250, 420, 200), DELTA);
  }

  @Test
  void firstColumnNeverGetsMoreThanItNeeds() {
    // zwei Drittel von 900 wären 600, die erste braucht nur 500; den Rest bekommt die zweite
    assertArrayEquals(new double[] {500, 400}, ContentWidthColumns.columnWidths(900, 500, 450, 420, 200), DELTA);
  }

  @Test
  void minimumWidthsAreKept() {
    // ein Drittel von 600 wäre 200, die zweite Spalte braucht mindestens 300
    assertArrayEquals(new double[] {420, 300}, ContentWidthColumns.columnWidths(600, 700, 400, 420, 300), DELTA);
  }

  @Test
  void needBelowMinimumCountsAsMinimum() {
    // keine Wissensfertigkeiten: Bedarf 250, Mindestbreite 300; auch im breiten Fenster mindestens 300
    assertArrayEquals(new double[] {700, 300}, ContentWidthColumns.columnWidths(1200, 700, 250, 420, 300), DELTA);
  }

  @Test
  void narrowerThanBothMinimumsKeepsMinimums() {
    // 500 reicht nicht für 420 + 300; beide bleiben auf ihrer Mindestbreite, der Container schneidet rechts ab
    assertArrayEquals(new double[] {420, 300}, ContentWidthColumns.columnWidths(500, 700, 400, 420, 300), DELTA);
  }
}
