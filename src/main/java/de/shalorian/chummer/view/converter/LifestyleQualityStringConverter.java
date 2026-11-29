package de.shalorian.chummer.view.converter;

import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityData;
import de.shalorian.chummer.utils.Numbers;
import javafx.util.StringConverter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** Zeigt eine Lebensstilgabe bzw. ein -handicap mit LP, z.B. „Feng Shui (+5 LP)“ (RK S. 169). */
public class LifestyleQualityStringConverter extends StringConverter<LifestyleQualityData> {

  /** Anzeigetext mit Vorzeichen der LP. */
  public static @NonNull String text(@NonNull LifestyleQualityData quality) {
    return "%s (%s LP)".formatted(quality.name(), Numbers.signed(quality.points()));
  }

  @Override
  public String toString(@Nullable LifestyleQualityData quality) {
    return quality == null ? "" : text(quality);
  }

  @Override
  public @Nullable LifestyleQualityData fromString(String text) {
    return null;
  }
}
