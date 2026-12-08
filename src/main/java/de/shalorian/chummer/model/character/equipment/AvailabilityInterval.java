package de.shalorian.chummer.model.character.equipment;

import org.jspecify.annotations.NonNull;

/**
 * Zeitraum einer Verfügbarkeitsprobe nach dem Preis des Gegenstands (Tabelle Verfügbarkeitsintervalle, GRW S. 358),
 * beim Lebensstil nach seinem Monatspreis (RK S. 167).
 */
public enum AvailabilityInterval {
  HALF_DAY("12 Stunden", 100),
  DAY("1 Tag", 1_000),
  TWO_DAYS("2 Tage", 10_000),
  WEEK("1 Woche", Integer.MAX_VALUE);

  private final @NonNull String displayName;
  /** Höchster Preis in ¥, für den dieses Intervall gilt. */
  private final int maxPrice;

  AvailabilityInterval(@NonNull String displayName, int maxPrice) {
    this.displayName = displayName;
    this.maxPrice = maxPrice;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }

  /** Intervall für einen Preis in ¥. */
  public static @NonNull AvailabilityInterval of(int price) {
    for (AvailabilityInterval interval : values()) {
      if (price <= interval.maxPrice) {
        return interval;
      }
    }
    return WEEK;
  }
}
