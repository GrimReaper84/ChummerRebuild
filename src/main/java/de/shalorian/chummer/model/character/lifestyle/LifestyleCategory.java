package de.shalorian.chummer.model.character.lifestyle;

import org.jspecify.annotations.NonNull;

/** Die fünf Kategorien des erweiterten Lebensstils (RK S. 160–166). */
public enum LifestyleCategory {
  COMFORT("Komfort"),
  ENTERTAINMENT("Unterhaltung"),
  NECESSITIES("Grundversorgung"),
  NEIGHBORHOOD("Wohngegend"),
  SECURITY("Sicherheit");

  private final @NonNull String displayName;

  LifestyleCategory(@NonNull String displayName) {
    this.displayName = displayName;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }
}
