package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.PageHeaderBar;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;

/** Kopfleiste der Seite Fahrzeuge &amp; Drohnen wie in der Vorlage (ADR-100): Zahl und Kosten samt Ausstattung. */
final class VehicleHeader extends PageHeaderBar {

  VehicleHeader(@NonNull Character character) {
    HBox summary = new HBox(8, AppText.small("Fahrzeuge:"),
        AppText.numberSmall(Numbers.integer(character.getEquipment().getVehicles().size())), AppText.small("·"),
        AppText.small("Kosten:"), AppText.numberSmall(Numbers.nuyen(character.getEquipment().getVehicleNuyenCost())));
    summary.setAlignment(Pos.CENTER_LEFT);
    setTrailing(summary);
  }
}
