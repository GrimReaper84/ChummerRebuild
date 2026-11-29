package de.shalorian.chummer.view.dialog;

import de.shalorian.chummer.model.character.contact.GroupModifier;
import de.shalorian.chummer.model.character.contact.NetworkType;
import java.util.Map;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Ergebnis des Modifikatoren-Dialogs: Zuschlag je Modifikator (nur gewählte) und die Netzwerkart einer virtuellen
 * Connection, sonst {@code null}.
 */
public record ContactModifierResult(
    @NonNull Map<GroupModifier, Integer> modifiers,
    @Nullable NetworkType networkType
) {

  public ContactModifierResult {
    modifiers = Map.copyOf(modifiers);
  }
}
