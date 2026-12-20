package de.shalorian.chummer.view.component;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Separator;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Kopfleiste einer Seite ohne eigene Überschrift (die nennt schon der Rahmen): links Einstellungen der Seite, rechts
 * eine Zusammenfassung, darunter eine Trennlinie. Solange beide Teile in eine Zeile passen, steht der rechte Teil am
 * rechten Rand, sonst rutscht er in die nächste Zeile. Ohne linken Teil steht der rechte trotzdem rechts.
 *
 * <pre>{@code
 * PageHeaderBar bar = new PageHeaderBar();
 * bar.setLeading(traditionBox);
 * bar.setTrailing(summaryBox);
 * // nach geänderten Texten, damit der rechte Teil am Rand bleibt:
 * bar.relayout();
 * }</pre>
 */
public class PageHeaderBar extends VBox {

  private static final double GAP = 24;

  private final @NonNull FlowPane bar = new FlowPane(GAP, 12);
  /** Schiebt den rechten Teil an den Rand, solange beide in eine Zeile passen. */
  private final @NonNull Region spacer = new Region();
  private @Nullable Node leading;
  private @Nullable Node trailing;

  public PageHeaderBar() {
    getStyleClass().add("app-page-header-bar");
    bar.setAlignment(Pos.CENTER_LEFT);
    bar.widthProperty().addListener((_, _, _) -> relayout());
    getChildren().addAll(bar, new Separator());
  }

  public @Nullable Node getLeading() {
    return leading;
  }

  public final void setLeading(@Nullable Node node) {
    leading = node;
    rebuild();
  }

  public @Nullable Node getTrailing() {
    return trailing;
  }

  public final void setTrailing(@Nullable Node node) {
    trailing = node;
    rebuild();
  }

  /** Rechnet den Abstand neu, nachdem sich die Breite eines Teils geändert hat (z.B. neuer Text). */
  public void relayout() {
    double used = 0;
    if (leading != null) {
      used += leading.prefWidth(-1);
    }
    if (trailing != null) {
      used += trailing.prefWidth(-1);
    }
    double free = bar.getWidth() - used - GAP * Math.max(0, bar.getChildren().size() - 1);
    double width = Math.max(0, Math.floor(free));
    spacer.setMinWidth(width);
    spacer.setPrefWidth(width);
  }

  private void rebuild() {
    List<Node> children = new ArrayList<>();
    if (leading != null) {
      children.add(leading);
    }
    children.add(spacer);
    if (trailing != null) {
      children.add(trailing);
    }
    bar.getChildren().setAll(children);
    relayout();
  }
}
