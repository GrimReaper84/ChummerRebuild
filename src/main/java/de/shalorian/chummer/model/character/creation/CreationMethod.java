package de.shalorian.chummer.model.character.creation;

import org.jspecify.annotations.NonNull;

/**
 * Erschaffungsart eines Charakters: Generierungspunkte nach dem GRW (400 BP, S. 104) oder Karma nach dem
 * Runner-Kompendium (S. 44–47). Wird im Dialog „Neu“ gewählt und steht danach fest (ADR-079).
 */
public enum CreationMethod {
  BP("Generierungspunkte (GRW)", "BP"),
  KARMA("Karma (RK)", "Karma");

  private final @NonNull String displayName;
  private final @NonNull String unit;

  CreationMethod(@NonNull String displayName, @NonNull String unit) {
    this.displayName = displayName;
    this.unit = unit;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }

  /** Einheit der Erschaffungspunkte für Anzeigen, z.B. „15 Karma“ oder „15 BP“. */
  public @NonNull String getUnit() {
    return unit;
  }
}
