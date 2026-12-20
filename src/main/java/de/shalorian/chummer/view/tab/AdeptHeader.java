package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.adept.AdeptPowers;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.PageHeaderBar;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.component.Tone;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;

/**
 * Kopfleiste der Seite Adeptenkräfte wie in der Vorlage (ADR-091): links nur beim Magieradepten die Magie für Kräfte
 * als Stepper und die übrige Magie für Zauberei (GRW S. 229), rechts Kraftpunkte gesamt und übrig, darunter eine
 * Linie.
 */
final class AdeptHeader extends PageHeaderBar {

  private final @NonNull Character character;
  private final @NonNull List<Runnable> refreshers = new ArrayList<>();
  private final @NonNull AppText points = AppText.numberSmall("");
  private final @NonNull AppText remaining = AppText.numberSmall("");

  AdeptHeader(@NonNull Character character, @NonNull IncrementWiring wiring) {
    this.character = character;
    if (character.isMysticAdept()) {
      setLeading(magicSplit(wiring));
    }
    HBox summary = new HBox(8, AppText.small("Kraftpunkte:"), points, AppText.small("·"), AppText.small("Übrig:"),
        remaining);
    summary.setAlignment(Pos.CENTER_LEFT);
    setTrailing(summary);
    refresh();
  }

  /** Zieht Aufteilung und Kraftpunkte nach (z.B. nach geänderter Magie oder gekaufter Kraft). */
  void refresh() {
    refreshers.forEach(Runnable::run);
    AdeptPowers powers = character.getAdeptPowers();
    points.setText(Numbers.decimal(powers.getSpentPowerPoints()) + " / " + Numbers.decimal(powers.getPowerPoints()));
    remaining.setText(Numbers.decimal(powers.getRemainingPowerPoints()));
    if (powers.getRemainingPowerPoints().signum() < 0) {
      remaining.setTone(Tone.WARNING);
    } else {
      remaining.clearTone();
    }
    relayout();
  }

  /**
   * Magiepunkte für Kräfte (ohne Kosten) und die übrige Magie für Zauberei. Senken geht nur bei der Erschaffung und
   * nicht unter die ausgegebenen Kraftpunkte ({@link AdeptPowers#getMinAdeptMagic()}).
   */
  private @NonNull HBox magicSplit(@NonNull IncrementWiring wiring) {
    Stepper stepper = wiring.freeStepper(refreshers, new AdeptMagicRowModel(character));
    AppText label = AppText.overline("Magie für Kräfte");
    label.setLabelFor(stepper);
    AppText spellcasting = AppText.numberSmall("");
    refreshers.add(() -> spellcasting.setText(Numbers.integer(character.getSpellcastingMagic())));
    HBox split = new HBox(12, label, stepper, AppText.small("Zauberei:"), spellcasting);
    split.setAlignment(Pos.CENTER_LEFT);
    return split;
  }
}
