package de.shalorian.chummer.view.shell;

import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.Tone;
import java.util.List;
import org.jspecify.annotations.NonNull;

/**
 * Kurztexte des Status-Panels ohne Controls: die Verletzungsanzeige im Status-Knopf und die Zusammenfassung im Kopf der
 * Karten Fahrzeug- und Drohnenzustand samt ihrem Ton (ADR-101).
 */
public final class StatusLabels {

  private StatusLabels() {
  }

  /**
   * „OK“ ohne Abzug, sonst der Verletzungsmodifikator mit echtem Minuszeichen, z.B. „−1“ (GRW S. 193: −1 je drei
   * Kästchen, beide Spalten zusammen).
   */
  public static @NonNull String woundText(int woundModifier) {
    return woundModifier == 0 ? "OK" : Numbers.integer(woundModifier);
  }

  /**
   * „2 intakt“, wenn kein Fahrzeug Schaden hat, sonst „1 beschädigt“, „1 beschädigt · 1 zerstört“ oder „1 zerstört“.
   * Zerstört heißt voller Zustandsmonitor (GRW S. 197); Fahrzeuge kennen keinen Verletzungsmodifikator.
   */
  public static @NonNull String vehicleSummary(@NonNull List<Vehicle> vehicles) {
    long destroyed = vehicles.stream().filter(Vehicle::isDestroyed).count();
    long damaged = vehicles.stream().filter(v -> v.getDamage() > 0 && !v.isDestroyed()).count();
    if (destroyed == 0 && damaged == 0) {
      return Numbers.integer(vehicles.size()) + " intakt";
    }
    if (destroyed == 0) {
      return Numbers.integer(damaged) + " beschädigt";
    }
    String destroyedText = Numbers.integer(destroyed) + " zerstört";
    return damaged == 0 ? destroyedText : Numbers.integer(damaged) + " beschädigt · " + destroyedText;
  }

  /** Ton der Zusammenfassung: Fehler, sobald eines zerstört ist, Warnung bei Schaden, sonst Akzent. */
  public static @NonNull Tone vehicleTone(@NonNull List<Vehicle> vehicles) {
    if (vehicles.stream().anyMatch(Vehicle::isDestroyed)) {
      return Tone.ERROR;
    }
    return vehicles.stream().anyMatch(v -> v.getDamage() > 0) ? Tone.WARNING : Tone.ACCENT;
  }
}
