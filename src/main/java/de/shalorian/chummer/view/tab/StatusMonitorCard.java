package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.grid.MonitorBoxRow;
import java.util.function.IntConsumer;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Karte „Zustandsmonitor“ des Status-Panels: körperliche Spalte mit Überzahl (GRW S. 192/193), geistige Spalte, Trenner
 * hinter dem Kästchen, mit dem der Verletzungsmodifikator steigt (S. 193). Im Karrieremodus trägt ein Klick Schaden
 * ein; bei der Erschaffung sind die Kästchen gesperrt, der Grund steht an der Reihe.
 */
final class StatusMonitorCard {

  static final String CREATION_HINT = "Schaden erst im Karrieremodus eintragbar";

  private StatusMonitorCard() {
  }

  static @NonNull Card of(@NonNull Character c, @NonNull Runnable onChanged) {
    int wound = c.getWoundModifier();
    AppText state = wound == 0 ? AppText.small("Unverletzt").withTone(Tone.ACCENT)
        : AppText.small("Verletzung " + Numbers.integer(wound)).withTone(Tone.WARNING);
    return Card.flat("Zustandsmonitor", physical(c, onChanged), stun(c, onChanged)).withTrailing(state);
  }

  /** Körperliche Spalte mit den Überzahl-Kästchen dahinter; belegte Überzahl als rote Zeile darunter. */
  private static @NonNull VBox physical(@NonNull Character c, @NonNull Runnable onChanged) {
    int boxes = c.getPhysicalBoxes();
    int damage = c.getPhysicalDamage();
    int overflowBoxes = c.getPhysicalOverflowBoxes();
    FlowPane row = boxRow(c, MonitorBoxRow.build(boxes, overflowBoxes, damage, "cm-mini-physical", c.isCreated(),
        box -> c.getColumnWoundModifier(box) != c.getColumnWoundModifier(box - 1),
        value -> change(c::setPhysicalDamage, value, onChanged)));
    VBox column = new VBox(4, StatusRows.row("Körperlich", ratio(Math.min(damage, boxes), boxes),
        damage > 0 ? Tone.ERROR : null,
        "Dahinter " + Numbers.integer(overflowBoxes) + " Kästchen Überzahl (GRW S. 193)"), row);
    int overflow = Math.max(0, damage - boxes);
    if (overflow > 0) {
      AppText overflowText = StatusRows.note("Überzahl " + ratio(overflow, overflowBoxes));
      overflowText.setTone(Tone.ERROR);
      column.getChildren().add(1, overflowText);
    }
    return column;
  }

  private static @NonNull VBox stun(@NonNull Character c, @NonNull Runnable onChanged) {
    int damage = c.getStunDamage();
    FlowPane row = boxRow(c, MonitorBoxRow.build(c.getStunBoxes(), damage, "cm-mini-stun", c.isCreated(),
        box -> c.getColumnWoundModifier(box) != c.getColumnWoundModifier(box - 1),
        value -> change(c::setStunDamage, value, onChanged)));
    return new VBox(4, StatusRows.row("Geistig", ratio(damage, c.getStunBoxes()), damage > 0 ? Tone.ERROR : null,
        null), row);
  }

  /**
   * Kästchen n steht für n Schaden; ein Klick setzt den Schaden auf n, ein Klick auf das letzte gefüllte Kästchen nimmt
   * eines zurück ({@link MonitorBoxRow}).
   */
  private static void change(@NonNull IntConsumer setDamage, int value, @NonNull Runnable onChanged) {
    setDamage.accept(value);
    onChanged.run();
  }

  private static @NonNull FlowPane boxRow(@NonNull Character c, @NonNull FlowPane row) {
    lockedHint(row, c.isCreated());
    return row;
  }

  /** „Schaden / Kästchen“, z.B. „4 / 10“. */
  static @NonNull String ratio(int value, int total) {
    return Numbers.integer(value) + " / " + Numbers.integer(total);
  }

  /** Deaktivierte Kästchen zeigen keinen Tooltip, deshalb trägt ihn bei der Erschaffung die Reihe. */
  static void lockedHint(@NonNull Node row, boolean created) {
    if (!created) {
      Tooltip.install(row, new Tooltip(CREATION_HINT));
    }
  }
}
