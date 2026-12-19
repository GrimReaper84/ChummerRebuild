package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.quality.CharacterQuality;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Eine Zeile der Karten Gaben bzw. Handicaps: eine gewählte oder angeborene Gabe oder die abgeleitete Zeile Feind.
 *
 * @param name        Anzeigename samt Auswahl
 * @param badge       Etikett neben dem Namen, z.B. „Metatyp“; {@code null} für keines
 * @param description Seite und Kurzbeschreibung, leer wenn beides fehlt
 * @param cost        Kosten als Text
 * @param quality     die Gabe zum Entfernen; {@code null} beim Feind
 * @param blockReason warum sie sich nicht entfernen lässt; {@code null} wenn es geht
 */
record QualityEntry(@NonNull String name, @Nullable String badge, @NonNull String description, @NonNull String cost,
    @Nullable CharacterQuality quality, @Nullable String blockReason) {
}
