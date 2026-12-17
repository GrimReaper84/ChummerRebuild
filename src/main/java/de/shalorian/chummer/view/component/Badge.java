package de.shalorian.chummer.view.component;

import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;

/**
 * Kleines Etikett für einen kurzen Wert, z.B. Verfügbarkeit oder Seitenangabe. Nicht für Sätze ({@link Banner}) und
 * nicht anklickbar ({@link AppButton}).
 */
public class Badge extends Label {

  private @NonNull Tone tone = Tone.NEUTRAL;

  public Badge() {
    getStyleClass().add("app-badge");
    tone.applyTo(this);
    setMinWidth(Region.USE_PREF_SIZE);
  }

  public Badge(@NonNull String text, @NonNull Tone tone) {
    this();
    setText(text);
    setTone(tone);
  }

  public @NonNull Tone getTone() {
    return tone;
  }

  public final void setTone(@NonNull Tone newTone) {
    tone = newTone;
    newTone.applyTo(this);
  }
}
