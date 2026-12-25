package de.shalorian.chummer.view.component;

import javafx.geometry.Pos;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Kleiner Container für einen berechneten Wert: oben die Bezeichnung, darunter die Herkunft und rechts die Zahl. Mehrere
 * stehen in einem {@link AdaptiveGrid} innerhalb einer {@link Card}:
 *
 * <pre>{@code
 * StatTile tile = new StatTile("Selbstbeherrschung", "WIL + CHA");
 * tile.show(Numbers.integer(pool.dice()), pool.breakdown());
 * }</pre>
 */
public class StatTile extends VBox {

  private final @NonNull AppText value = AppText.number("").withTone(Tone.ACCENT);
  private final @NonNull Tooltip tooltip = new Tooltip();
  private final @NonNull AppText originText;

  public StatTile(@NonNull String label, @NonNull String origin) {
    getStyleClass().add("app-stat-tile");
    originText = AppText.small(origin);
    originText.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(originText, Priority.ALWAYS);
    value.setMinWidth(Region.USE_PREF_SIZE);
    HBox bottom = new HBox(8, originText, value);
    bottom.setAlignment(Pos.BASELINE_LEFT);
    getChildren().addAll(AppText.small(label).withTone(Tone.NEUTRAL), bottom);
    Tooltip.install(this, tooltip);
  }

  /** Kachel ohne Herkunft, nur mit Wert; was er bedeutet, steht in {@code details} als Tooltip. */
  public static @NonNull StatTile of(@NonNull String label, @NonNull String number, @NonNull String details) {
    StatTile tile = new StatTile(label, "");
    tile.show(number, details);
    return tile;
  }

  /** Ändert die Herkunft, z.B. „WIL + Echo“, wenn ein weiterer Anteil dazukommt. */
  public void setOrigin(@NonNull String origin) {
    originText.setText(origin);
  }

  /** Zeigt den Wert; {@code number} kommt aus {@code utils.Numbers}, {@code details} erscheint als Tooltip. */
  public void show(@NonNull String number, @NonNull String details) {
    value.setText(number);
    tooltip.setText(details);
  }
}
