package de.shalorian.chummer.view.component;

import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** Platzhalter für einen leeren Bereich: sagt, was hier stehen würde, und bietet die nächste Aktion an. */
public class EmptyState extends VBox {

  private final @NonNull AppText title = AppText.title("");
  private final @NonNull AppText text = AppText.small("");

  public EmptyState() {
    getStyleClass().add("app-empty-state");
    setAlignment(Pos.CENTER);
    text.setTextAlignment(TextAlignment.CENTER);
    getChildren().addAll(title, text);
  }

  public EmptyState(@NonNull String title, @NonNull String text, @Nullable AppButton action) {
    this();
    setTitle(title);
    setText(text);
    setAction(action);
  }

  public @NonNull String getTitle() {
    return title.getText();
  }

  public final void setTitle(@NonNull String value) {
    title.setText(value);
  }

  public @NonNull String getText() {
    return text.getText();
  }

  public final void setText(@NonNull String value) {
    text.setText(value);
  }

  public @Nullable AppButton getAction() {
    return getChildren().getLast() instanceof AppButton action ? action : null;
  }

  public final void setAction(@Nullable AppButton action) {
    getChildren().setAll(title, text);
    if (action != null) {
      getChildren().add(action);
    }
  }
}
