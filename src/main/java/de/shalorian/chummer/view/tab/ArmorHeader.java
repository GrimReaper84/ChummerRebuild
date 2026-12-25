package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.PageHeaderBar;
import de.shalorian.chummer.view.component.Tone;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Kopfleiste der Seite Rüstung (ADR-098). Rechts wie in der Vorlage Schutz, Behinderung und Kosten: Je Ballistik und
 * Stoß zählt nur das höchste angelegte Teil, Helme und Schilde addieren ihren Bonus (GRW S. 190, 372); liegt die Summe
 * der getragenen Panzerung über der doppelten Konstitution, gibt es einen Malus auf GES und REA (S. 190), hier im
 * Warnton. Links stehen „Alle anlegen“ und „Alle ablegen“: Die Vorlage kennt sie nicht, das alte Chummer hatte sie, und
 * in der Kopfleiste bleibt der Kartenkopf auch im schmalen Fenster frei (Nutzerentscheidung 2026-12-25).
 */
final class ArmorHeader extends PageHeaderBar {

  ArmorHeader(@NonNull Character character, @NonNull ArmorActions actions) {
    AppButton equipAll = AppButton.tertiary("Alle anlegen", () -> actions.setAllEquipped(true))
        .withIcon(FontAwesomeSolid.CHECK_DOUBLE);
    AppButton unequipAll = AppButton.tertiary("Alle ablegen", () -> actions.setAllEquipped(false))
        .withIcon(FontAwesomeSolid.SQUARE);
    if (character.getEquipment().getArmor().isEmpty()) {
      equipAll.block("Keine Rüstung gekauft");
      unequipAll.block("Keine Rüstung gekauft");
    }
    HBox leading = new HBox(8, equipAll, unequipAll);
    leading.setAlignment(Pos.CENTER_LEFT);
    setLeading(leading);

    AppText protection = AppText.numberSmall(Numbers.integer(character.getArmorBallistic()) + "/"
        + Numbers.integer(character.getArmorImpact()));
    String naturalArmor = character.getNaturalArmorNote();
    if (!naturalArmor.isEmpty()) {
      protection.setTooltip(new Tooltip(naturalArmor));
    }
    HBox summary = new HBox(8, AppText.small("Schutz:"), protection, AppText.small("·"),
        encumbrance(character.getEquipment().getArmorEncumbrancePenalty()), AppText.small("·"),
        AppText.small("Kosten:"), AppText.numberSmall(Numbers.nuyen(character.getEquipment().getArmorNuyenCost())));
    summary.setAlignment(Pos.CENTER_LEFT);
    setTrailing(summary);
  }

  /** „Keine Behinderung“ bzw. „Behinderung −1“ als Etikett im Warnton. */
  private static @NonNull Label encumbrance(int penalty) {
    Label label = penalty == 0 ? AppText.small("Keine Behinderung")
        : new Badge("Behinderung " + Numbers.integer(penalty), Tone.WARNING);
    label.setTooltip(new Tooltip("Malus auf GES und REA, wenn die getragene Panzerung die doppelte KON übersteigt"
        + " (GRW S. 190)"));
    return label;
  }
}
