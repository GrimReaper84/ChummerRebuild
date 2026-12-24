package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.PageHeaderBar;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;

/**
 * Kopfleiste der Seite Waffen wie in der Vorlage (ADR-096): rechts die Zahl der gekauften Waffen und ihre Kosten samt
 * Zubehör und Pfeilen. Der waffenlose Angriff und Waffen aus Rüstung, Implantaten oder Gaben zählen nicht mit, weil sie
 * nichts kosten.
 */
final class WeaponHeader extends PageHeaderBar {

  WeaponHeader(@NonNull Character character) {
    HBox summary = new HBox(8, AppText.small("Einträge:"),
        AppText.numberSmall(Numbers.integer(character.getEquipment().getWeapons().size())), AppText.small("·"),
        AppText.small("Kosten:"), AppText.numberSmall(Numbers.nuyen(character.getEquipment().getWeaponNuyenCost())));
    summary.setAlignment(Pos.CENTER_LEFT);
    setTrailing(summary);
    relayout();
  }
}
