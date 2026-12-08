package de.shalorian.chummer.view.converter;

import de.shalorian.chummer.model.character.lifestyle.LifestyleHotel;
import javafx.util.StringConverter;
import org.jspecify.annotations.Nullable;

/** Zeigt eine Hotel-Vorlage mit den LP ihrer vier Kategorien, z.B. „Motel (11 LP)“ (RK S. 166). */
public class LifestyleHotelStringConverter extends StringConverter<LifestyleHotel> {

  @Override
  public String toString(@Nullable LifestyleHotel hotel) {
    return hotel == null ? "" : "%s (%d LP)".formatted(hotel.getDisplayName(), hotel.getPoints());
  }

  @Override
  public @Nullable LifestyleHotel fromString(String text) {
    return null;
  }
}
