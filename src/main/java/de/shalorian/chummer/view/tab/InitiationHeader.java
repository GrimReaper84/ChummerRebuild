package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.initiation.Initiation;
import de.shalorian.chummer.model.character.initiation.TechniqueKind;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.PageHeaderBar;
import de.shalorian.chummer.view.component.Tone;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;

/**
 * Kopfleiste der Seite Initiation bzw. Wandlung wie in der Vorlage (ADR-093): rechts Grad, wirksames Maximum von Magie
 * bzw. Resonanz (nach Essenzverlust) und freie Techniken, die freie Zahl in Akzentfarbe, wenn eine offen ist.
 */
final class InitiationHeader extends PageHeaderBar {

  private final @NonNull Character character;
  private final @NonNull AppText grade = AppText.numberSmall("").withTone(Tone.ACCENT);
  private final @NonNull AppText maximum = AppText.numberSmall("");
  private final @NonNull AppText free = AppText.numberSmall("");

  InitiationHeader(@NonNull Character character, @NonNull TechniqueKind kind) {
    this.character = character;
    HBox summary = new HBox(8, AppText.small(kind.getGradeName() + ":"), grade, AppText.small("·"),
        AppText.small(kind.getAttributeName() + "-Maximum:"), maximum, AppText.small("·"),
        AppText.small(kind.getPluralName() + " frei:"), free);
    summary.setAlignment(Pos.CENTER_LEFT);
    setTrailing(summary);
    refresh();
  }

  /** Zieht Grad, Maximum und freie Techniken nach. */
  void refresh() {
    Initiation initiation = character.getInitiation();
    grade.setText(Numbers.integer(initiation.getGrade()));
    maximum.setText(Numbers.integer(character.getEffectiveMagicOrResonanceMax()));
    free.setText(Numbers.integer(initiation.getFreeChoices()));
    if (initiation.getFreeChoices() > 0) {
      free.setTone(Tone.ACCENT);
    } else {
      free.clearTone();
    }
    relayout();
  }
}
