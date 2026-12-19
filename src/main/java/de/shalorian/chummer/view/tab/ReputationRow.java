package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.reputation.ReputationScore;
import de.shalorian.chummer.view.grid.RowModel;
import java.util.function.Supplier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Eine Zeile der Karte Ruf.
 *
 * @param name  Straßenruf, Schlechter Ruf oder Prominenz
 * @param score Wert mit Herleitung, bei jedem Refresh neu gelesen
 * @param gm    Punkte der Spielleitung, nur in der Karriere; sonst {@code null}
 */
record ReputationRow(@NonNull String name, @NonNull Supplier<ReputationScore> score, @Nullable RowModel gm) {
}
