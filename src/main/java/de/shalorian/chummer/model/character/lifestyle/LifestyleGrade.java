package de.shalorian.chummer.model.character.lifestyle;

import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Stufe einer Kategorie des erweiterten Lebensstils mit ihren Lebensstilpunkten (RK S. 161–166). Die Wohngegend kennt
 * zusätzlich Z-Zone/Barrens (0 LP) und Luxus-AAA (7 LP); die anderen Stufen entsprechen den GRW-Stufen.
 */
public enum LifestyleGrade {
  STREET_ZONE("Z-Zone/Barrens", 0, null),
  STREET("Straße", 0, LifestyleLevel.STREET),
  SQUATTER("Squatter", 1, LifestyleLevel.SQUATTER),
  LOW("Unterschicht", 2, LifestyleLevel.LOW),
  MIDDLE("Mittelschicht", 3, LifestyleLevel.MIDDLE),
  HIGH("Oberschicht", 4, LifestyleLevel.HIGH),
  LUXURY("Luxus", 6, LifestyleLevel.LUXURY),
  LUXURY_AAA("Luxus-AAA", 7, null);

  private final @NonNull String displayName;
  private final int points;
  private final @Nullable LifestyleLevel level;

  LifestyleGrade(@NonNull String displayName, int points, @Nullable LifestyleLevel level) {
    this.displayName = displayName;
    this.points = points;
    this.level = level;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }

  /** Lebensstilpunkte dieser Stufe. */
  public int getPoints() {
    return points;
  }

  /** Ob die Kategorie diese Stufe kennt: die Sonderstufen nur die Wohngegend. */
  public boolean isAllowedFor(@NonNull LifestyleCategory category) {
    return level != null || category == LifestyleCategory.NEIGHBORHOOD;
  }

  /** Stufen der Kategorie, aufsteigend. */
  public static @NonNull List<LifestyleGrade> forCategory(@NonNull LifestyleCategory category) {
    return Arrays.stream(values()).filter(g -> g.isAllowedFor(category)).toList();
  }

  /** Stufe, die einer GRW-Stufe entspricht (alle Kategorien gleich, RK S. 160). */
  public static @NonNull LifestyleGrade of(@NonNull LifestyleLevel level) {
    return Arrays.stream(values()).filter(g -> g.level == level).findFirst().orElseThrow();
  }

  /** Die nächstniedrigere Stufe der Kategorie mit weniger LP (Zahlungsverzug, RK S. 168), oder {@code null}. */
  public @Nullable LifestyleGrade lower(@NonNull LifestyleCategory category) {
    List<LifestyleGrade> grades = forCategory(category);
    for (int i = grades.indexOf(this) - 1; i >= 0; i--) {
      if (grades.get(i).points < points) {
        return grades.get(i);
      }
    }
    return null;
  }
}
