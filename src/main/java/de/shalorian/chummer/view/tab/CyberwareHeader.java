package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.PageHeaderBar;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;

/**
 * Kopfleiste der Seite Cyber- &amp; Bioware wie in der Vorlage (ADR-095): rechts die Essenz, daneben die getrennten
 * Verluste durch Cyber- und Bioware (GRW S. 111: beide getrennt notieren, der höhere zählt voll, der niedrigere halb)
 * und die Kosten aller Implantate.
 */
final class CyberwareHeader extends PageHeaderBar {

  CyberwareHeader(@NonNull Character character) {
    String split = "(Cyberware %s / Bioware %s)".formatted(Numbers.essence(character.getCyberwareEssenceLoss()),
        Numbers.essence(character.getBiowareEssenceLoss()));
    HBox summary = new HBox(8, AppText.small("Essenz:"), AppText.numberSmall(Numbers.essence(character.getEssence())),
        AppText.small(split), AppText.small("·"), AppText.small("Kosten:"),
        AppText.numberSmall(Numbers.nuyen(character.getEquipment().getCyberwareNuyenCost())));
    summary.setAlignment(Pos.CENTER_LEFT);
    setTrailing(summary);
    relayout();
  }
}
