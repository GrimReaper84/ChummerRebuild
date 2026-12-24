package de.shalorian.chummer.view.tab;

import javafx.scene.Node;
import org.jspecify.annotations.NonNull;

/**
 * Zeile der Zubehörtabelle im Detail einer Waffe: ein gekauftes oder mitgeliefertes Teil.
 *
 * @param name    Name des Teils
 * @param detail  kleine Zeile darunter, z.B. „mitgeliefert“ oder „fest eingebaut“; leer für keine
 * @param tooltip Regelhinweis am Namen, leer für keinen
 * @param mount   belegte Halterung, „–“ ohne
 * @param recoil  Rückstoßkompensation des Teils
 * @param price   Preis an dieser Waffe
 * @param action  Knopf der Zeile (Ausbauen)
 */
record AccessoryLine(@NonNull String name, @NonNull String detail, @NonNull String tooltip, @NonNull String mount,
                     @NonNull String recoil, @NonNull String price, @NonNull Node action) {}
