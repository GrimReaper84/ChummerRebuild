package de.shalorian.chummer.view.component;

import javafx.geometry.Pos;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/** Wert, der hier nicht änderbar ist, mit Schloss; der Grund steht im Tooltip. Änderbare Werte: {@link Stepper}. */
public class LockedValue extends HBox {

  private final @NonNull AppText value = AppText.number("");

  public LockedValue(@NonNull String reason) {
    getStyleClass().add("app-locked-value");
    setAlignment(Pos.CENTER_LEFT);
    setMaxWidth(Region.USE_PREF_SIZE);
    getChildren().addAll(new FontIcon(FontAwesomeSolid.LOCK), value);
    Tooltip.install(this, new Tooltip(reason));
  }

  /** Zeigt den Wert; {@code number} kommt aus {@code utils.Numbers}. */
  public void show(@NonNull String number) {
    value.setText(number);
  }
}
