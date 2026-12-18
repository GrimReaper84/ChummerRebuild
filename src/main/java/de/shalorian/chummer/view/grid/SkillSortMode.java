package de.shalorian.chummer.view.grid;

import org.jspecify.annotations.NonNull;

/** Sortierung der aktiven Fertigkeiten im Skills-Tab; die Wahl steht in den {@code ViewPreferences}. */
public enum SkillSortMode {
  CATEGORY("Nach Kategorie"),
  ALPHABETICAL("Nach Alphabet");

  private final @NonNull String displayName;

  SkillSortMode(@NonNull String displayName) {
    this.displayName = displayName;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }
}
