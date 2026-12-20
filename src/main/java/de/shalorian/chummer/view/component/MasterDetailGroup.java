package de.shalorian.chummer.view.component;

import java.util.List;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Abschnitt der Liste eines {@link MasterDetail}.
 *
 * @param title  Titel, leer für keinen
 * @param header Kopfzeile zum Auf- und Zuklappen, {@code null} ohne Titel
 * @param items  Einträge des Abschnitts
 * @param <T>    Typ der Einträge
 */
record MasterDetailGroup<T>(@NonNull String title, @Nullable HBox header, @NonNull List<MasterDetailItem<T>> items) {

  MasterDetailGroup {
    items = List.copyOf(items);
  }
}
