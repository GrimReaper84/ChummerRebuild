package de.shalorian.chummer.view.converter;

import de.shalorian.chummer.model.character.lifestyle.LifestyleGrade;
import javafx.util.StringConverter;
import org.jspecify.annotations.Nullable;

/** Zeigt eine Stufe des erweiterten Lebensstils mit ihren LP, z.B. „Mittelschicht (3 LP)“ (RK S. 161). */
public class LifestyleGradeStringConverter extends StringConverter<LifestyleGrade> {

  @Override
  public String toString(@Nullable LifestyleGrade grade) {
    return grade == null ? "" : "%s (%d LP)".formatted(grade.getDisplayName(), grade.getPoints());
  }

  @Override
  public @Nullable LifestyleGrade fromString(String text) {
    return null;
  }
}
