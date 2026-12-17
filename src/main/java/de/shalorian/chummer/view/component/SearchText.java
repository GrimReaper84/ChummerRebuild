package de.shalorian.chummer.view.component;

import java.util.Arrays;
import java.util.Locale;
import org.jspecify.annotations.NonNull;

/** Filterregel aller Suchfelder: Jedes eingegebene Wort muss vorkommen, Groß- und Kleinschreibung ist egal. */
public final class SearchText {

  private SearchText() {
  }

  /** Eine leere Suche passt immer. */
  public static boolean matches(@NonNull String text, @NonNull String query) {
    String haystack = text.toLowerCase(Locale.GERMAN);
    return Arrays.stream(query.toLowerCase(Locale.GERMAN).split("\\s+")).allMatch(haystack::contains);
  }
}
