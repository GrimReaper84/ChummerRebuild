package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Stepper;
import javafx.scene.Node;
import org.jspecify.annotations.NonNull;

/**
 * Fertig verdrahtete Zellen einer Zeile der Attributtabelle. Stepper und Kosten stehen in verschiedenen Spalten, gehören
 * aber zu einer Verdrahtung ({@link IncrementWiring#wire}); deshalb entstehen sie zusammen, bevor die Tabelle sie einbaut.
 */
record AttributeRow(@NonNull Node name, @NonNull Stepper stepper, @NonNull Node augmented, @NonNull AppText range,
    @NonNull AppText cost) {
}
