package de.shalorian.chummer.view.component;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;

/**
 * Zeile „Beschriftung … vorher → nachher“ für die Auswirkung einer Aktion, z.B. auf Nuyen oder Essenz. Die Werte sind
 * fertig formatiert ({@code utils.Numbers}). Ohne Vorher-Wert steht nur der neue Wert da.
 */
public class ChangeRow extends HBox {

  private final @NonNull AppText label = AppText.small("");
  private final @NonNull AppText before = AppText.numberSmall("");
  private final @NonNull AppText arrow = AppText.numberSmall("→");
  private final @NonNull AppText after = AppText.number("");
  private @NonNull Tone tone = Tone.ACCENT;

  public ChangeRow() {
    getStyleClass().add("app-change-row");
    setAlignment(Pos.CENTER_LEFT);
    Region gap = new Region();
    HBox.setHgrow(gap, Priority.ALWAYS);
    for (AppText value : new AppText[] {before, arrow, after}) {
      value.setMinWidth(Region.USE_PREF_SIZE);
    }
    getChildren().addAll(label, gap, before, arrow, after);
    setBefore("");
    setTone(Tone.ACCENT);
  }

  /** @param tone Ton des neuen Werts, z.B. {@link Tone#ERROR} bei überzogenem Budget */
  public ChangeRow(@NonNull String label, @NonNull String before, @NonNull String after, @NonNull Tone tone) {
    this();
    setLabel(label);
    setBefore(before);
    setAfter(after);
    setTone(tone);
  }

  public @NonNull String getLabel() {
    return label.getText();
  }

  public final void setLabel(@NonNull String text) {
    label.setText(text);
  }

  public @NonNull String getBefore() {
    return before.getText();
  }

  public final void setBefore(@NonNull String value) {
    before.setText(value);
    for (AppText node : new AppText[] {before, arrow}) {
      node.setVisible(!value.isEmpty());
      node.setManaged(!value.isEmpty());
    }
  }

  public @NonNull String getAfter() {
    return after.getText();
  }

  public final void setAfter(@NonNull String value) {
    after.setText(value);
  }

  public @NonNull Tone getTone() {
    return tone;
  }

  /** Ton des neuen Werts. */
  public final void setTone(@NonNull Tone newTone) {
    tone = newTone;
    after.setTone(newTone);
  }
}
