package de.shalorian.chummer.view.component;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Kopf eines Abschnitts innerhalb einer Karte oder eines Detailbereichs: links die Überschrift als Overline, rechts eine
 * Aktion, z.B. „Einbauen“ über der Tabelle der Einbauten.
 *
 * <pre>{@code
 * new SectionHeader("Zubehör", AppButton.secondary("Einbauen", this::install))
 * }</pre>
 */
public class SectionHeader extends HBox {

  private final @NonNull AppText title = AppText.overline("");
  private final @NonNull Region gap = new Region();

  public SectionHeader() {
    getStyleClass().add("app-section-header");
    setAlignment(Pos.CENTER_LEFT);
    HBox.setHgrow(gap, Priority.ALWAYS);
    getChildren().addAll(title, gap);
  }

  public SectionHeader(@NonNull String title, @Nullable Node action) {
    this();
    setTitle(title);
    setAction(action);
  }

  public @NonNull String getTitle() {
    return title.getText();
  }

  public final void setTitle(@NonNull String value) {
    title.setText(value);
  }

  public @Nullable Node getAction() {
    return getChildren().size() > 2 ? getChildren().getLast() : null;
  }

  public final void setAction(@Nullable Node action) {
    getChildren().setAll(title, gap);
    if (action != null) {
      getChildren().add(action);
    }
  }
}
