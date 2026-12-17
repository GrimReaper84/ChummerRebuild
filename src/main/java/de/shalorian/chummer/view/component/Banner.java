package de.shalorian.chummer.view.component;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Dauerhafter Hinweis im Inhalt, solange sein Anlass besteht, z.B. „Das Nuyen-Budget reicht nicht.“ Für kurze Meldungen
 * nach einer Aktion dient {@link Notices}. Der Text ist ein ganzer Satz mit Punkt.
 */
public class Banner extends HBox {

  private final @NonNull FontIcon icon = new FontIcon(FontAwesomeSolid.INFO_CIRCLE);
  private final @NonNull AppText label = AppText.body("");
  private @NonNull Tone tone = Tone.ACCENT;

  public Banner() {
    getStyleClass().add("app-banner");
    setAlignment(Pos.CENTER_LEFT);
    HBox.setHgrow(label, Priority.ALWAYS);
    label.setMaxWidth(Double.MAX_VALUE);
    getChildren().addAll(icon, label);
    tone.applyTo(this);
  }

  private Banner(@NonNull Tone tone, @NonNull String text) {
    this();
    setTone(tone);
    setText(text);
  }

  public static @NonNull Banner info(@NonNull String text) {
    return new Banner(Tone.ACCENT, text);
  }

  public static @NonNull Banner warning(@NonNull String text) {
    return new Banner(Tone.WARNING, text);
  }

  public static @NonNull Banner error(@NonNull String text) {
    return new Banner(Tone.ERROR, text);
  }

  /** Knopf rechts, der den Anlass behebt. */
  public @NonNull Banner withAction(@NonNull AppButton action) {
    setAction(action);
    return this;
  }

  public @Nullable AppButton getAction() {
    return getChildren().getLast() instanceof AppButton action ? action : null;
  }

  public void setAction(@Nullable AppButton action) {
    getChildren().setAll(icon, label);
    if (action != null) {
      action.setCompact(true);
      getChildren().add(action);
    }
  }

  public @NonNull String getText() {
    return label.getText();
  }

  public final void setText(@NonNull String text) {
    label.setText(text);
  }

  public @NonNull Tone getTone() {
    return tone;
  }

  public final void setTone(@NonNull Tone newTone) {
    tone = newTone;
    newTone.applyTo(this);
    icon.setIconCode(newTone == Tone.WARNING || newTone == Tone.ERROR ? FontAwesomeSolid.EXCLAMATION_TRIANGLE
        : FontAwesomeSolid.INFO_CIRCLE);
  }
}
