package de.shalorian.chummer.model.character.lifestyle;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.NonNull;

/**
 * Vorlagen für ein Leben im Hotel nach den Beispielen des Runner-Kompendiums (RK S. 166): Stufen für Sicherheit,
 * Komfort, Grundversorgung und Wohngegend. Unterhaltung ist nicht enthalten und wird zusätzlich gewählt. Der Preis je
 * Tag ist ein Dreißigstel der Monatskosten ({@link Lifestyle#dailyCostOf(int)}).
 */
public enum LifestyleHotel {
  CAPSULE("Sarghotel", LifestyleGrade.LOW, LifestyleGrade.SQUATTER, LifestyleGrade.SQUATTER, LifestyleGrade.SQUATTER),
  HOSTEL("Herberge", LifestyleGrade.SQUATTER, LifestyleGrade.SQUATTER, LifestyleGrade.LOW, LifestyleGrade.SQUATTER),
  MOTEL("Motel", LifestyleGrade.MIDDLE, LifestyleGrade.LOW, LifestyleGrade.MIDDLE, LifestyleGrade.MIDDLE),
  HOTEL("Hotel", LifestyleGrade.HIGH, LifestyleGrade.HIGH, LifestyleGrade.HIGH, LifestyleGrade.HIGH),
  LUXURY_SUITE("Luxussuite", LifestyleGrade.LUXURY, LifestyleGrade.LUXURY, LifestyleGrade.LUXURY,
      LifestyleGrade.LUXURY);

  /** Die Kategorien, die eine Vorlage setzt: alle außer Unterhaltung, in fester Reihenfolge. */
  public static final Set<LifestyleCategory> CATEGORIES = Collections.unmodifiableSet(EnumSet.complementOf(
      EnumSet.of(LifestyleCategory.ENTERTAINMENT)));

  private final @NonNull String displayName;
  private final @NonNull LifestyleGrade security;
  private final @NonNull LifestyleGrade comfort;
  private final @NonNull LifestyleGrade necessities;
  private final @NonNull LifestyleGrade neighborhood;

  LifestyleHotel(@NonNull String displayName, @NonNull LifestyleGrade security, @NonNull LifestyleGrade comfort,
      @NonNull LifestyleGrade necessities, @NonNull LifestyleGrade neighborhood) {
    this.displayName = displayName;
    this.security = security;
    this.comfort = comfort;
    this.necessities = necessities;
    this.neighborhood = neighborhood;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }

  /** Die vier Kategorien der Vorlage; Unterhaltung fehlt. */
  public @NonNull Map<LifestyleCategory, LifestyleGrade> grades() {
    return Map.of(LifestyleCategory.SECURITY, security, LifestyleCategory.COMFORT, comfort,
        LifestyleCategory.NECESSITIES, necessities, LifestyleCategory.NEIGHBORHOOD, neighborhood);
  }

  /** LP der vier Kategorien, wie in der Tabelle (RK S. 166). */
  public int getPoints() {
    return grades().values().stream().mapToInt(LifestyleGrade::getPoints).sum();
  }
}
