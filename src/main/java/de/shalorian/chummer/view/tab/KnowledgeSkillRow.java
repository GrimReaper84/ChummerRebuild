package de.shalorian.chummer.view.tab;

import javafx.scene.Node;
import org.jspecify.annotations.NonNull;

/**
 * Fertig verdrahtete Zeile der Tabelle „Wissensfertigkeiten“ (ADR-084).
 *
 * @param name           Name mit Kategorie
 * @param value          Stepper
 * @param pool           Würfelpool
 * @param specialization Knopf der Spezialisierung
 * @param cost           Kosten des nächsten Schritts
 * @param remove         Knopf zum Entfernen
 */
record KnowledgeSkillRow(@NonNull Node name, @NonNull Node value, @NonNull Node pool, @NonNull Node specialization,
                         @NonNull Node cost, @NonNull Node remove) {
}
