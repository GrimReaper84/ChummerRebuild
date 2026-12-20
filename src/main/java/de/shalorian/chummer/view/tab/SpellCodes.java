package de.shalorian.chummer.view.tab;

import org.jspecify.annotations.NonNull;

/**
 * Erklärungen der Abkürzungen in den Zauberwerten (GRW S. 238, in eigenen Worten) für die Einzelheiten eines Zaubers.
 * Unbekannte Werte ergeben einen leeren Text.
 */
final class SpellCodes {

  private SpellCodes() {
  }

  /** Art: Manazauber wirken über das Mana, physische Zauber über die materielle Welt. */
  static @NonNull String type(@NonNull String code) {
    return switch (code) {
      case "M" -> "Manazauber";
      case "P" -> "Physischer Zauber";
      default -> "";
    };
  }

  static @NonNull String range(@NonNull String code) {
    return switch (code) {
      case "B" -> "Berührung";
      case "BF" -> "Blickfeld";
      case "BF (F)" -> "Blickfeld, Flächenzauber";
      default -> "";
    };
  }

  /** Schadensart, nur bei Kampfzaubern. */
  static @NonNull String damage(@NonNull String code) {
    return switch (code) {
      case "K" -> "Körperlicher Schaden";
      case "G" -> "Geistiger Schaden";
      case "–" -> "Kein Schaden";
      default -> "";
    };
  }

  static @NonNull String duration(@NonNull String code) {
    return switch (code) {
      case "S" -> "Sofort";
      case "A" -> "Aufrechterhalten";
      case "P" -> "Permanent";
      default -> "";
    };
  }
}
