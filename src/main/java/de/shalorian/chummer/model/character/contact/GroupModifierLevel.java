package de.shalorian.chummer.model.character.contact;

import org.jspecify.annotations.NonNull;

/**
 * Eine Stufe eines Gruppenmodifikators (RK S. 132), z.B. „Sprawl“ mit +2.
 *
 * @param label Kurzbezeichnung der Stufe
 * @param value Zuschlag auf die Connectionstufe
 */
public record GroupModifierLevel(@NonNull String label, int value) {
}
