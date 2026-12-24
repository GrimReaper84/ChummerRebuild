package de.shalorian.chummer.view.component;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Zeile einer {@link PageHeaderBar}: links der linke Teil, der rechte am rechten Rand, solange beide nebeneinander
 * passen ({@link HeaderRowLayout}); sonst steht der rechte linksbündig darunter. Die Zeile ordnet selbst an und setzt
 * keine Größen an ihren Teilen, deshalb hängt ihre Mindestbreite nie von einer früheren Breite ab.
 */
final class HeaderRow extends Pane {

  private static final double GAP = 24;
  private static final double LINE_GAP = 12;

  private @Nullable Node leading;
  private @Nullable Node trailing;

  /** Setzt beide Teile; {@code null} für keinen. */
  void setParts(@Nullable Node newLeading, @Nullable Node newTrailing) {
    leading = newLeading;
    trailing = newTrailing;
    getChildren().clear();
    if (leading != null) {
      getChildren().add(leading);
    }
    if (trailing != null) {
      getChildren().add(trailing);
    }
  }

  @Nullable Node leading() {
    return leading;
  }

  @Nullable Node trailing() {
    return trailing;
  }

  /** Die Höhe hängt von der Breite ab, weil sie über eine oder zwei Zeilen entscheidet. */
  @Override
  public @NonNull Orientation getContentBias() {
    return Orientation.HORIZONTAL;
  }

  @Override
  protected double computeMinWidth(double height) {
    return horizontalInsets() + Math.max(minWidthOf(leading), minWidthOf(trailing));
  }

  @Override
  protected double computePrefWidth(double height) {
    double leadingWidth = prefWidthOf(leading);
    double trailingWidth = prefWidthOf(trailing);
    double gap = leadingWidth > 0 && trailingWidth > 0 ? GAP : 0;
    return horizontalInsets() + leadingWidth + gap + trailingWidth;
  }

  @Override
  protected double computeMinHeight(double width) {
    return computePrefHeight(width);
  }

  @Override
  protected double computePrefHeight(double width) {
    double inner = width < 0 ? computePrefWidth(-1) - horizontalInsets() : width - horizontalInsets();
    double leadingHeight = prefHeightOf(leading, inner);
    double trailingHeight = prefHeightOf(trailing, inner);
    double height = oneLine(inner) ? Math.max(leadingHeight, trailingHeight)
        : leadingHeight + LINE_GAP + trailingHeight;
    return getInsets().getTop() + height + getInsets().getBottom();
  }

  @Override
  protected void layoutChildren() {
    Insets insets = getInsets();
    double inner = getWidth() - horizontalInsets();
    double leadingWidth = Math.min(prefWidthOf(leading), inner);
    double trailingWidth = Math.min(prefWidthOf(trailing), inner);
    double leadingHeight = prefHeightOf(leading, leadingWidth);
    double trailingHeight = prefHeightOf(trailing, trailingWidth);
    if (oneLine(inner)) {
      double lineHeight = Math.max(leadingHeight, trailingHeight);
      if (leading != null) {
        layoutInArea(leading, insets.getLeft(), insets.getTop(), leadingWidth, lineHeight, 0, HPos.LEFT, VPos.CENTER);
      }
      if (trailing != null) {
        layoutInArea(trailing, insets.getLeft() + inner - trailingWidth, insets.getTop(), trailingWidth, lineHeight,
            0, HPos.RIGHT, VPos.CENTER);
      }
      return;
    }
    if (leading != null) {
      layoutInArea(leading, insets.getLeft(), insets.getTop(), leadingWidth, leadingHeight, 0, HPos.LEFT, VPos.CENTER);
    }
    if (trailing != null) {
      layoutInArea(trailing, insets.getLeft(), insets.getTop() + leadingHeight + LINE_GAP, trailingWidth,
          trailingHeight, 0, HPos.LEFT, VPos.CENTER);
    }
  }

  private boolean oneLine(double inner) {
    return HeaderRowLayout.oneLine(inner, prefWidthOf(leading), prefWidthOf(trailing), GAP);
  }

  private static double minWidthOf(@Nullable Node node) {
    return node == null ? 0 : node.minWidth(-1);
  }

  private static double prefWidthOf(@Nullable Node node) {
    return node == null ? 0 : node.prefWidth(-1);
  }

  /** Höhe für die Breite, die der Teil bekommt; ein umbrechender Text wird dadurch höher. */
  private static double prefHeightOf(@Nullable Node node, double width) {
    return node == null ? 0 : node.prefHeight(Math.min(node.prefWidth(-1), width));
  }

  private double horizontalInsets() {
    return getInsets().getLeft() + getInsets().getRight();
  }
}
