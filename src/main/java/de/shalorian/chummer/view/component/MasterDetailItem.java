package de.shalorian.chummer.view.component;

import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;

/**
 * Eintrag der Liste eines {@link MasterDetail}.
 *
 * @param row  der Eintrag
 * @param node seine Zeile in der Liste
 * @param <T>  Typ der Einträge
 */
record MasterDetailItem<T>(@NonNull T row, @NonNull HBox node) {}
