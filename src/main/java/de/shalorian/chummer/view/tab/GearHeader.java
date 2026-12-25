package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.PageHeaderBar;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;

/**
 * Kopfleiste der Seite Ausrüstung wie in der Vorlage (ADR-099): rechts die Zahl der gekauften Gegenstände (ohne ihre
 * Einbauten) und ihre Kosten samt Einbauten.
 */
final class GearHeader extends PageHeaderBar {

  GearHeader(@NonNull Character character) {
    HBox summary = new HBox(8, AppText.small("Einträge:"),
        AppText.numberSmall(Numbers.integer(character.getEquipment().getGear().size())), AppText.small("·"),
        AppText.small("Kosten:"), AppText.numberSmall(Numbers.nuyen(character.getEquipment().getGearNuyenCost())));
    summary.setAlignment(Pos.CENTER_LEFT);
    setTrailing(summary);
  }
}
