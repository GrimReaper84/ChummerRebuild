package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.skill.DicePool;
import de.shalorian.chummer.utils.Numbers;
import java.util.Optional;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Gemeinsame Anzeige eines Würfelpools in den Fertigkeitszeilen: "8", mit Spezialisierung "8 (10)" (siehe {@link
 * Character#withSpecialization(DicePool)}), "–" ohne mögliche Probe; Proben ohne Fertigkeitswert gedämpft. Tooltip
 * mit der Aufschlüsselung.
 */
final class DicePoolLabel {

  static final String STYLE_POOL = "pool-value";
  static final String STYLE_POOL_DEFAULT = "pool-default";

  private DicePoolLabel() {
  }

  /** Neues Label mit der Grund-Styleklasse. */
  static @NonNull Label create() {
    Label label = new Label();
    label.getStyleClass().add(STYLE_POOL);
    return label;
  }

  static void show(@NonNull Label label, @NonNull Optional<DicePool> pool, int rating,
      @Nullable String specialization) {
    label.getStyleClass().remove(STYLE_POOL_DEFAULT);
    label.setText(text(pool, specialization));
    label.setTooltip(new Tooltip(tooltip(pool, specialization)));
    if (pool.isPresent() && rating == 0) {
      label.getStyleClass().add(STYLE_POOL_DEFAULT);
    }
  }

  /** "8", mit Spezialisierung "8 (10)", ohne mögliche Probe "–". */
  static @NonNull String text(@NonNull Optional<DicePool> pool, @Nullable String specialization) {
    if (pool.isEmpty()) {
      return Numbers.NO_VALUE;
    }
    int dice = pool.get().dice();
    return specialization == null ? Numbers.integer(dice)
        : "%s (%s)".formatted(Numbers.integer(dice), Numbers.integer(Character.withSpecialization(pool.get())));
  }

  /** Aufschlüsselung, mit Spezialisierung eine Zeile mehr; ohne mögliche Probe „Keine Probe möglich“. */
  static @NonNull String tooltip(@NonNull Optional<DicePool> pool, @Nullable String specialization) {
    if (pool.isEmpty()) {
      return "Keine Probe möglich";
    }
    String breakdown = pool.get().breakdown();
    return specialization == null ? breakdown : "%s\n%s im Spezialgebiet %s".formatted(breakdown,
        Numbers.integer(Character.withSpecialization(pool.get())), specialization);
  }
}
