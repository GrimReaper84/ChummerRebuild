package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleCategory;
import de.shalorian.chummer.model.character.lifestyle.LifestyleGrade;
import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityData;
import de.shalorian.chummer.model.character.lifestyle.LifestyleUpgrade;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Entwurf eines erweiterten Lebensstils in der Karriere (RK S. 160–172): Kategorien und Lebensstilgaben ändern sich
 * erst mit „Lebensstil ändern“, das den ersten Monat bucht. Bis dahin zeigt die Seite Punkte und Kosten des Entwurfs.
 */
final class LifestyleDraft {

  private final @NonNull Lifestyle lifestyle;
  private final @NonNull Map<LifestyleCategory, LifestyleGrade> grades;
  private final @NonNull List<LifestyleQualityData> qualities;

  /** Entwurf mit dem jetzigen Stand von {@code lifestyle}. */
  LifestyleDraft(@NonNull Lifestyle lifestyle) {
    this.lifestyle = lifestyle;
    this.grades = lifestyle.getGrades();
    this.qualities = new ArrayList<>(lifestyle.getQualities());
  }

  @NonNull Map<LifestyleCategory, LifestyleGrade> grades() {
    return Collections.unmodifiableMap(grades);
  }

  @NonNull List<LifestyleQualityData> qualities() {
    return Collections.unmodifiableList(qualities);
  }

  @NonNull LifestyleGrade grade(@NonNull LifestyleCategory category) {
    LifestyleGrade grade = grades.get(category);
    return grade != null ? grade : lifestyle.getGrade(category);
  }

  void setGrade(@NonNull LifestyleCategory category, @NonNull LifestyleGrade grade) {
    grades.put(category, grade);
  }

  /** Warum {@code quality} nicht dazukommen kann, oder {@code null}; die Regeln aus {@link Lifestyle#qualityProblem}. */
  @Nullable String qualityProblem(@NonNull LifestyleQualityData quality) {
    return Lifestyle.qualityProblem(qualities, quality);
  }

  /**
   * Nimmt {@code quality} auf.
   *
   * @throws IllegalArgumentException mit dem Grund aus {@link #qualityProblem}
   */
  void addQuality(@NonNull LifestyleQualityData quality) {
    String problem = qualityProblem(quality);
    if (problem != null) {
      throw new IllegalArgumentException(problem);
    }
    qualities.add(quality);
  }

  void removeQuality(@NonNull LifestyleQualityData quality) {
    qualities.remove(quality);
  }

  int points() {
    return Lifestyle.pointsOf(grades, qualities);
  }

  /** Aufpreis und Kaufpreise gekaufter Teile, wenn der Entwurf übernommen wird (ADR-089). */
  @NonNull LifestyleUpgrade upgrade() {
    return lifestyle.upgradeOfAdvanced(grades, qualities);
  }

  /** Monatskosten des Entwurfs; ganz permanent 0. */
  int monthlyCost() {
    return lifestyle.isPermanent() ? 0 : lifestyle.monthlyCostOf(grades, qualities);
  }

  /** Ob der Entwurf noch dem Lebensstil entspricht; dann gibt es nichts zu buchen. */
  boolean isUnchanged() {
    return grades.equals(lifestyle.getGrades()) && qualities.equals(lifestyle.getQualities());
  }
}
