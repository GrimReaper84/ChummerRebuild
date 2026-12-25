package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Tone;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** Zeile „Beschriftung … Wert“ der Karten im Status-Panel, Einzelheiten im Tooltip. */
final class StatusRows {

  private StatusRows() {
  }

  /**
   * @param tone    Ton des Werts, {@code null} für normal
   * @param tooltip Einzelheiten zur ganzen Zeile, {@code null} ohne
   */
  static @NonNull HBox row(@NonNull Node label, @NonNull String value, @Nullable Tone tone, @Nullable String tooltip) {
    AppText number = AppText.number(value);
    if (tone != null) {
      number.setTone(tone);
    }
    number.setMinWidth(Region.USE_PREF_SIZE);
    // die Beschriftung bricht nie mitten im Wort; lange Fahrzeugnamen kürzt ihr Knopf selbst
    if (label instanceof AppText text) {
      text.setMinWidth(Region.USE_PREF_SIZE);
    }
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    HBox row = new HBox(8, label, spacer, number);
    row.setAlignment(Pos.CENTER_LEFT);
    if (tooltip != null) {
      Tooltip.install(row, new Tooltip(tooltip));
    }
    return row;
  }

  static @NonNull HBox row(@NonNull String label, @NonNull String value, @Nullable Tone tone,
      @Nullable String tooltip) {
    return row(AppText.body(label), value, tone, tooltip);
  }

  /** Kleine graue Zeile, die umbricht. */
  static @NonNull AppText note(@NonNull String text) {
    AppText note = AppText.small(text);
    note.setWrapText(true);
    return note;
  }
}
