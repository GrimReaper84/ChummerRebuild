package de.shalorian.chummer.view.tab;

import java.util.function.BooleanSupplier;
import javafx.scene.Node;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Fertig verdrahtete Zeile der Tabelle „Aktive Fertigkeiten“: eine Fertigkeit, eine Fertigkeitsgruppe oder die
 * Grundzeile einer Exotischen Fertigkeit (ADR-084).
 *
 * @param name           Name mit Attribut und Kategorie
 * @param value          Stepper oder gesperrter Wert
 * @param pool           Würfelpool
 * @param specialization Spezialisierung bzw. die Aktion an dieser Stelle (Auskoppeln, Entfernen)
 * @param cost           Kosten des nächsten Schritts
 * @param searchText     worin die Suche sucht
 * @param parentGroup    Gruppe, mit der die Zeile zuklappt; {@code null}, wenn sie immer offen ist
 * @param learned        ob die Zeile als gelernt zählt (Wert über 0)
 */
record SkillRow(@NonNull Node name, @NonNull Node value, @NonNull Node pool, @NonNull Node specialization,
                @NonNull Node cost, @NonNull String searchText, @Nullable String parentGroup,
                @NonNull BooleanSupplier learned) {
}
