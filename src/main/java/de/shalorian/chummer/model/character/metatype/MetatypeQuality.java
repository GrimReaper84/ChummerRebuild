package de.shalorian.chummer.model.character.metatype;

import org.jspecify.annotations.NonNull;

/**
 * Eine angeborene Quality eines Metatyps bzw. einer Metavariante, z.B. Restlichtverstärkung beim Elf oder
 * Metagenetische Verbesserung (Geschicklichkeit) beim Haruman (RK S. 75).
 *
 * @param name   Name des Katalogeintrags in {@code qualities.xml}
 * @param choice Auswahl laut Katalogeintrag (Attribut-Kürzel oder Text), sonst leer
 */
public record MetatypeQuality(@NonNull String name, @NonNull String choice) {
}
