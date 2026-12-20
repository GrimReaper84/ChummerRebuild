package de.shalorian.chummer.model.character.rulebook;

import org.jspecify.annotations.NonNull;

/**
 * Katalogeintrag mit Quellenangabe: das Kürzel des Regelwerks aus {@code books.xml} (z.B. {@code "SR4"}). Ein leeres
 * Kürzel zählt als Grundregelwerk. Darüber filtern die Auswahldialoge nach den aktiven Regelwerken eines Charakters.
 */
public interface Sourced {

  @NonNull String source();

  /**
   * Seitenangabe für die Anzeige, mit den Buchkürzeln der übrigen Texte: „GRW S. 118“ für das Grundregelwerk, „RK S. 110“
   * für das Runner-Kompendium, sonst das Kürzel aus {@code books.xml}.
   *
   * @return leer, wenn {@code page} keine Seite ist (0 oder kleiner)
   */
  default @NonNull String pageReference(int page) {
    if (page <= 0) {
      return "";
    }
    String book = switch (source()) {
      case "", "SR4" -> "GRW";
      case "RC" -> "RK";
      default -> source();
    };
    return book + " S. " + page;
  }

  /** Wie {@link #pageReference(int)} für Kataloge, die die Seite als Text führen; leer, wenn sie keine Zahl ist. */
  default @NonNull String pageReference(@NonNull String page) {
    return page.matches("\\d+") ? pageReference(Integer.parseInt(page)) : "";
  }
}
