package de.shalorian.chummer.view.component;

import javafx.scene.Node;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Kopfleiste einer Seite ohne eigene Überschrift (die nennt schon der Rahmen): links Einstellungen der Seite, rechts
 * eine Zusammenfassung, darunter eine Trennlinie. Solange beide Teile in eine Zeile passen, steht der rechte Teil am
 * rechten Rand, sonst rutscht er linksbündig in die nächste Zeile ({@link HeaderRow}). Ohne linken Teil steht der
 * rechte trotzdem rechts. Geänderte Texte ordnet die Leiste selbst neu an (ADR-097).
 *
 * <pre>{@code
 * PageHeaderBar bar = new PageHeaderBar();
 * bar.setLeading(traditionBox);
 * bar.setTrailing(summaryBox);
 * }</pre>
 */
public class PageHeaderBar extends VBox {

  private final @NonNull HeaderRow row = new HeaderRow();

  public PageHeaderBar() {
    getStyleClass().add("app-page-header-bar");
    getChildren().addAll(row, new Separator());
  }

  public @Nullable Node getLeading() {
    return row.leading();
  }

  public final void setLeading(@Nullable Node node) {
    row.setParts(node, row.trailing());
  }

  public @Nullable Node getTrailing() {
    return row.trailing();
  }

  public final void setTrailing(@Nullable Node node) {
    row.setParts(row.leading(), node);
  }
}
