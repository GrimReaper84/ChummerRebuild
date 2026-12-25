package de.shalorian.chummer.view.shell;

import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.Tone;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Knopf „Status“ in der Fußzeile (ADR-101): öffnet und schließt das Status-Panel; daneben zeigt ein Etikett „OK“ oder
 * den Verletzungsmodifikator, damit der Abzug auch bei geschlossenem Panel zu sehen ist.
 */
public final class StatusToggle extends HBox {

  private final @NonNull Badge wound = new Badge("OK", Tone.NEUTRAL);

  public StatusToggle(@NonNull Runnable onToggle) {
    super(8);
    // hervorgehoben (Nutzerwunsch nach der Sichtprüfung): als grauer Knopf ging er in der Fußzeile unter
    AppButton button = AppButton.primary("Status", onToggle).withIcon(FontAwesomeSolid.HEARTBEAT)
        .withHint("Status-Panel ein- oder ausblenden").compact();
    setAlignment(Pos.CENTER_LEFT);
    getChildren().addAll(button, wound);
  }

  /** Zeigt den aktuellen Verletzungsmodifikator (0 = „OK“). */
  public void showWound(int woundModifier) {
    wound.setText(StatusLabels.woundText(woundModifier));
    wound.setTone(woundModifier == 0 ? Tone.NEUTRAL : Tone.WARNING);
  }
}
