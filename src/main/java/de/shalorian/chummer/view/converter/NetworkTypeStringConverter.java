package de.shalorian.chummer.view.converter;

import de.shalorian.chummer.model.character.contact.NetworkType;
import javafx.util.StringConverter;
import org.jspecify.annotations.Nullable;

/** Zeigt den Anzeigenamen eines {@link NetworkType} in Auswahlboxen. */
public class NetworkTypeStringConverter extends StringConverter<NetworkType> {

  @Override
  public String toString(@Nullable NetworkType value) {
    return value == null ? "" : value.getDisplayName();
  }

  @Override
  public @Nullable NetworkType fromString(String text) {
    return null;
  }
}
