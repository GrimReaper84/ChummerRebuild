package de.shalorian.chummer.view.tab;

import java.util.List;
import javafx.scene.Node;
import org.jspecify.annotations.NonNull;

/**
 * Eine Zeile der Implantat-Tabellen auf der Seite Cyber- &amp; Bioware (ADR-095): ein Implantat, ein Glied oder,
 * eingerückt darunter, Zubehör, eingebautes Kommlink und dessen Einbauten. Leere Texte bleiben leer.
 *
 * @param depth         Einrückung: 0 Implantat bzw. Glied, 1 Zubehör und Kommlink, 2 Einbau im Kommlink
 * @param name          Name, bei Gliedern mit Stelle und ggf. „(abgenommen)“
 * @param detail        zweite Zeile unter dem Namen, z.B. „Augen-Cyberware · Standard“
 * @param tooltip       Hinweis aus dem Katalog und Seite, z.B. „GRW S. 388“
 * @param rating        Stufe oder {@code utils.Numbers.NO_VALUE}
 * @param essence       Essenz bzw. „Kap. n“ bei Zubehör
 * @param price         Preis
 * @param effect        Kurzanzeige der Wirkung
 * @param effectTooltip Erklärung zur Wirkung, z.B. waffenloser Schaden eines Glieds
 * @param muted         gedimmt anzeigen (abgenommenes Glied)
 * @param actions       Knöpfe der Zeile, bei Programmen dazu der Schalter „läuft“
 */
record ImplantLine(int depth, @NonNull String name, @NonNull String detail, @NonNull String tooltip,
    @NonNull String rating, @NonNull String essence, @NonNull String price, @NonNull String effect,
    @NonNull String effectTooltip, boolean muted, @NonNull List<Node> actions) {

  ImplantLine {
    actions = List.copyOf(actions);
  }
}
