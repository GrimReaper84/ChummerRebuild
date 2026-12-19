package de.shalorian.chummer.view.dialog;

import de.shalorian.chummer.model.character.contact.ContactKind;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Ergebnis des Dialogs „Kontakt bearbeiten“.
 *
 * @param kind      gewählte Art; {@code null}, wenn der Dialog sie nicht zeigte oder sie gesperrt war
 * @param modifiers gewählte Modifikatoren und Netzwerkart; {@code null} wie bei {@code kind}
 */
public record ContactEditResult(
    @NonNull String name,
    @Nullable String description,
    @Nullable ContactKind kind,
    @Nullable ContactModifierResult modifiers
) {}
