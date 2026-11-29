package de.shalorian.chummer.view.converter;

import de.shalorian.chummer.model.character.contact.ContactKind;
import javafx.util.StringConverter;
import org.jspecify.annotations.Nullable;

/** Zeigt den Anzeigenamen eines {@link ContactKind} in Auswahlboxen. */
public class ContactKindStringConverter extends StringConverter<ContactKind> {

  @Override
  public String toString(@Nullable ContactKind value) {
    return value == null ? "" : value.getDisplayName();
  }

  @Override
  public @Nullable ContactKind fromString(String text) {
    return null;
  }
}
