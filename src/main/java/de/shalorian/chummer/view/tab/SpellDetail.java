package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.magic.SpellData;
import de.shalorian.chummer.model.character.skill.DicePool;
import de.shalorian.chummer.model.character.skill.Skill;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.StatTile;
import java.util.Optional;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Einzelheiten eines Zaubers rechts neben der Zauberliste: Kategorie und Deskriptoren, Name, die Würfel für
 * Spruchzauberei + Magie (GRW S. 216), Typ, Reichweite, Schaden, Dauer und Entzug als Kürzel mit Erklärung im Tooltip
 * ({@link SpellCodes}, GRW S. 238), dann Wirkung und Quelle.
 */
final class SpellDetail {

  private static final String SPELLCASTING = "Spruchzauberei";

  private SpellDetail() {
  }

  static @NonNull Node of(@NonNull Character character, @NonNull SpellData spell) {
    String overline = spell.descriptors().isEmpty() ? spell.category() : spell.category() + " · " + spell.descriptors();
    AppText title = AppText.headline(spell.name());
    title.setWrapText(true);
    AdaptiveGrid values = new AdaptiveGrid(96, 5,
        StatTile.of("Typ", spell.type(), meaning("Typ", SpellCodes.type(spell.type()))),
        StatTile.of("Reichweite", spell.range(), meaning("Reichweite", SpellCodes.range(spell.range()))),
        StatTile.of("Schaden", spell.damage(), meaning("Schaden", SpellCodes.damage(spell.damage()))),
        StatTile.of("Dauer", spell.duration(), meaning("Dauer", SpellCodes.duration(spell.duration()))),
        StatTile.of("Entzug", spell.dv(), meaning("Entzug", "K = Kraftstufe")));
    VBox detail = new VBox(16, new VBox(4, AppText.overline(overline), title, pool(character)), values);
    VBox effect = new VBox(4, AppText.overline("Wirkung und Quelle"));
    if (!spell.note().isEmpty()) {
      AppText note = AppText.body(spell.note());
      note.setWrapText(true);
      effect.getChildren().add(note);
    }
    String page = spell.pageReference(spell.page());
    if (!page.isEmpty()) {
      effect.getChildren().add(AppText.small(page));
    }
    detail.getChildren().add(effect);
    return detail;
  }

  /** Würfel zum Wirken: Spruchzauberei + Magie, beim Magieradepten mit seinem Anteil der Magie. */
  private static @NonNull Node pool(@NonNull Character character) {
    Skill skill = character.getSkill(SPELLCASTING);
    Optional<DicePool> pool = skill == null ? Optional.empty() : character.getSkillDicePool(skill);
    if (pool.isEmpty()) {
      return AppText.small("Spruchzauberei + Magie: ohne Fertigkeitswert keine Probe");
    }
    AppText text = AppText.small("Spruchzauberei + Magie: " + Numbers.integer(pool.get().dice()) + " Würfel");
    text.setTooltip(new Tooltip(pool.get().breakdown()));
    return text;
  }

  /** Tooltip einer Kachel: was das Kürzel bedeutet, ohne Erklärung nur die Bezeichnung. */
  private static @NonNull String meaning(@NonNull String label, @NonNull String meaning) {
    return meaning.isEmpty() ? label : label + ": " + meaning;
  }
}
