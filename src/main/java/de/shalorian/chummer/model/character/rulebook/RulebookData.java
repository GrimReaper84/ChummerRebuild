package de.shalorian.chummer.model.character.rulebook;

import de.shalorian.chummer.model.character.CatalogEntry;
import org.jspecify.annotations.NonNull;

/**
 * Ein Regelwerk aus {@code books.xml}.
 *
 * @param code Kürzel, auf das die Kataloge mit {@code <source>} verweisen
 * @param name Anzeigename, z.B. „Grundregelwerk“
 * @param core        das Grundregelwerk: immer aktiv, nicht abschaltbar
 * @param description Kurzbeschreibung in eigenen Worten für die Frage im Dialog „Neu“, beim Grundregelwerk leer
 */
public record RulebookData(@NonNull String code, @NonNull String name, boolean core, @NonNull String description)
    implements CatalogEntry {
}
