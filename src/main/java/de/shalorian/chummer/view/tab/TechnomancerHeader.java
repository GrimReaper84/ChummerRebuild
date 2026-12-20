package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.skill.DicePool;
import de.shalorian.chummer.model.character.spirit.SpiritKind;
import de.shalorian.chummer.model.character.spirit.Spirits;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.PageHeaderBar;
import de.shalorian.chummer.view.component.Tone;
import javafx.geometry.Pos;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;

/**
 * Kopfleiste der Seite Technomancer wie in der Vorlage (ADR-092): links der Schwund-Widerstand mit Würfelzahl
 * (Willenskraft + Resonanz, GRW S. 283) und den Werten im Tooltip, rechts die Zahl der Komplexen Formen und die
 * registrierten Sprites gegen Charisma, darunter eine Linie.
 */
final class TechnomancerHeader extends PageHeaderBar {

  private final @NonNull Character character;
  private final @NonNull AppText fading = AppText.numberSmall("").withTone(Tone.ACCENT);
  private final @NonNull Tooltip fadingDetails = new Tooltip();
  private final @NonNull AppText forms = AppText.numberSmall("");
  private final @NonNull AppText sprites = AppText.numberSmall("");

  TechnomancerHeader(@NonNull Character character) {
    this.character = character;
    fading.setTooltip(fadingDetails);
    setLeading(fading);
    HBox summary = new HBox(8, AppText.small("Komplexe Formen:"), forms, AppText.small("·"), AppText.small("Sprites:"),
        sprites);
    summary.setAlignment(Pos.CENTER_LEFT);
    setTrailing(summary);
    refresh();
  }

  /** Zieht Schwund und Zusammenfassung nach. */
  void refresh() {
    DicePool pool = character.getFadingResistancePool();
    fading.setText("Schwund: WIL + RES (%s)".formatted(Numbers.integer(pool.dice())));
    fadingDetails.setText(pool.breakdown());
    Spirits all = character.getSpirits();
    forms.setText(Numbers.integer(character.getComplexForms().size()));
    sprites.setText(Numbers.integer(all.countBound(SpiritKind.SPRITE)) + " / " + Numbers.integer(all.getBoundLimit()));
    relayout();
  }
}
