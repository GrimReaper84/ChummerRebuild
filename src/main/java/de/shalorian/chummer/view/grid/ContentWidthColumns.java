package de.shalorian.chummer.view.grid;

import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;

/**
 * Zwei Spalten nebeneinander, linksbündig in der Breite ihres Inhalts; freier Raum bleibt rechts neben der zweiten
 * Spalte. Reicht die Breite nicht für beide, bekommt die erste Spalte zwei Drittel, die zweite den Rest, jeweils nicht
 * unter ihre Mindestbreite und nicht über ihren Bedarf (ADR-072, Fertigkeiten | Wissensfertigkeiten). Beide Spalten
 * füllen die volle Höhe. Erwartet genau zwei verwaltete Kinder. Ist das Fenster schmaler als beide Mindestbreiten,
 * schneidet der Container rechts ab, statt über Nachbarbereiche (z.B. das statische Status-Panel) zu malen.
 */
public final class ContentWidthColumns extends Pane {

  private static final double FIRST_SHARE = 2.0 / 3;
  /**
   * Zuschlag je Spalte für die senkrechte Bildlaufleiste: Eine ScrollPane rechnet sie bei „nach Bedarf“ nicht in ihre
   * bevorzugte Breite ein; ohne Zuschlag fehlte dem Inhalt diese Breite, und es erschiene eine waagerechte Leiste.
   */
  static final double SCROLLBAR_ALLOWANCE = 16;

  public ContentWidthColumns() {
    Rectangle clip = new Rectangle();
    clip.widthProperty().bind(widthProperty());
    clip.heightProperty().bind(heightProperty());
    setClip(clip);
  }

  @Override
  protected void layoutChildren() {
    List<Node> columns = getManagedChildren();
    if (columns.size() != 2) {
      return;
    }
    Node first = columns.getFirst();
    Node second = columns.getLast();
    Insets insets = getInsets();
    double height = getHeight() - insets.getTop() - insets.getBottom();
    double[] widths = columnWidths(getWidth() - insets.getLeft() - insets.getRight(),
        neededWidth(first), neededWidth(second), first.minWidth(-1), second.minWidth(-1));
    first.resizeRelocate(insets.getLeft(), insets.getTop(), widths[0], height);
    second.resizeRelocate(insets.getLeft() + widths[0], insets.getTop(), widths[1], height);
  }

  @Override
  protected double computePrefWidth(double height) {
    return getInsets().getLeft() + getInsets().getRight()
        + getManagedChildren().stream().mapToDouble(ContentWidthColumns::neededWidth).sum();
  }

  @Override
  protected double computeMinWidth(double height) {
    return getInsets().getLeft() + getInsets().getRight()
        + getManagedChildren().stream().mapToDouble(node -> node.minWidth(-1)).sum();
  }

  /** Bedarf einer Spalte: bevorzugte Breite plus Platz für die senkrechte Bildlaufleiste. */
  private static double neededWidth(Node column) {
    return column.prefWidth(-1) + SCROLLBAR_ALLOWANCE;
  }

  /**
   * Breiten beider Spalten für die verfügbare Breite: der Bedarf, wenn beide passen, sonst zwei Drittel zu einem
   * Drittel, wobei eine Spalte nie mehr als ihren Bedarf bekommt (der Rest geht an die andere) und nie weniger als
   * ihre Mindestbreite. Ein Bedarf unter der Mindestbreite zählt als Mindestbreite, damit eine Spalte im breiten
   * Fenster nicht schmaler ist als im engen.
   *
   * @return {@code {erste, zweite}}; ihre Summe übersteigt {@code available}, wenn nicht einmal die Mindestbreiten
   *     passen
   */
  static double[] columnWidths(double available, double firstNeed, double secondNeed, double firstMin,
      double secondMin) {
    double firstPref = Math.max(firstNeed, firstMin);
    double secondPref = Math.max(secondNeed, secondMin);
    if (available >= firstPref + secondPref) {
      return new double[] {firstPref, secondPref};
    }
    double first = Math.clamp(available * FIRST_SHARE, firstMin, firstPref);
    double second = available - first;
    if (second > secondPref) {
      second = secondPref;
      first = available - second;
    } else if (second < secondMin) {
      second = secondMin;
      first = Math.max(firstMin, available - secondMin);
    }
    return new double[] {first, second};
  }
}
