package de.shalorian.chummer.model.character.quality;

import de.shalorian.chummer.model.character.attribute.AttributeType;
import java.util.Collection;
import org.jspecify.annotations.NonNull;

/**
 * Phase des Handicaps Manisch-depressiv (RK S. 112). Laut Buch würfelt die Spielleitung täglich mit 1W6, welche Phase
 * gilt; hier stellt der Spieler sie ein. Manisch gibt einen Würfel mehr auf Proben mit Geschicklichkeit oder Reaktion
 * und zwei weniger mit Logik oder Intuition, depressiv zwei weniger auf Proben mit einem dieser vier Attribute.
 */
public enum ManicPhase {
  STABLE("stabil"),
  MANIC("manisch"),
  DEPRESSIVE("depressiv");

  private static final int MANIC_BONUS = 1;
  private static final int PHASE_PENALTY = -2;

  private final @NonNull String displayName;

  ManicPhase(@NonNull String displayName) {
    this.displayName = displayName;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }

  /** Würfel dieser Phase auf eine Probe mit diesen Attributen; jede Wirkung zählt je Probe einmal. */
  public int dice(@NonNull Collection<AttributeType> attributes) {
    boolean body = attributes.contains(AttributeType.AGI) || attributes.contains(AttributeType.REA);
    boolean mind = attributes.contains(AttributeType.LOG) || attributes.contains(AttributeType.INT);
    return switch (this) {
      case STABLE -> 0;
      case MANIC -> (body ? MANIC_BONUS : 0) + (mind ? PHASE_PENALTY : 0);
      case DEPRESSIVE -> body || mind ? PHASE_PENALTY : 0;
    };
  }
}
