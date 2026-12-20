package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.view.dialog.AdeptPowerSelectDialogController;
import de.shalorian.chummer.view.dialog.AdeptPowerSelectResult;
import de.shalorian.chummer.view.dialog.DialogHandle;
import java.io.IOException;
import java.util.Optional;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Seite „Adeptenkräfte“ (nur für Adepten und Magieradepten sichtbar, GRW S. 229–232) wie die Vorlage (ADR-091):
 * Kopfleiste mit Kraftpunkten und beim Magieradepten der Aufteilung der Magie, Karte „Aktive Kräfte“ und Karte
 * „Situative Würfelpools“. Kräfte kosten nur Kraftpunkte, daher gibt es keine BP- oder Karma-Abbuchung.
 */
public final class AdeptTabBuilder {

  private static final int CARD_GAP = 16;

  private final @NonNull VBox adeptContainer;
  private final @NonNull CharacterTabHost host;
  private final @NonNull IncrementWiring wiring;
  private @Nullable Character character;
  private @Nullable AdeptHeader header;
  private @Nullable AdeptPowerCard powerCard;
  private @Nullable SituationalPoolCard poolCard;

  public AdeptTabBuilder(@NonNull VBox adeptContainer, @NonNull CharacterTabHost host,
      @NonNull IncrementWiring wiring) {
    this.adeptContainer = adeptContainer;
    this.host = host;
    this.wiring = wiring;
  }

  /** Charakter, den dieser Tab anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  /**
   * Kraftpunkte, Stufen und Kosten neu bewerten (z.B. nach geänderter Magie oder geändertem Attribut) und die
   * situativen Pools neu bauen.
   */
  public void refresh() {
    if (header != null) {
      header.refresh();
    }
    if (powerCard != null) {
      powerCard.refresh();
    }
    if (poolCard != null) {
      poolCard.refresh();
    }
  }

  public void build() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    AdeptHeader newHeader = new AdeptHeader(ch, wiring);
    AdeptPowerCard powers = new AdeptPowerCard(host, ch, this::onAddPower);
    SituationalPoolCard pools = new SituationalPoolCard(ch);
    header = newHeader;
    powerCard = powers;
    poolCard = pools;
    adeptContainer.setSpacing(CARD_GAP);
    adeptContainer.getChildren().setAll(newHeader, powers, pools);
  }

  /** Öffnet die Kraftauswahl; mit „OK &amp; Weiteres“ öffnet sie sich nach dem Kauf erneut. */
  private void onAddPower() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    boolean again = true;
    while (again) {
      Optional<AdeptPowerSelectResult> result = openSelectDialog(ch);
      if (result.isEmpty()) {
        return;
      }
      ch.getAdeptPowers().add(result.get().data(), result.get().choice());
      host.onAdeptPowersChanged();
      again = result.get().addAnother();
    }
  }

  private @NonNull Optional<AdeptPowerSelectResult> openSelectDialog(@NonNull Character ch) {
    try {
      DialogHandle dialog = host.services().openDialog("AdeptPowerSelectDialog.fxml", "Kraft hinzufügen");
      AdeptPowerSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(ch);
      dialog.stage().showAndWait();
      return ctrl.getResult();
    } catch (IOException _) {
      host.services().showDialogLoadError();
      return Optional.empty();
    }
  }
}
