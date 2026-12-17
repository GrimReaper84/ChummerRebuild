package de.shalorian.chummer.view.component.dialog;

import de.shalorian.chummer.view.component.SearchText;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Auswahllogik des {@link SelectionDialog} ohne Oberfläche: Einzel- oder Mehrfachauswahl mit Obergrenze, gesperrte
 * Einträge mit Grund und ein eigener Eintrag. Bei der Einzelauswahl ersetzt jede Wahl die vorige, auch die eigene.
 *
 * @param <T> Typ der Einträge
 */
final class SelectionModel<T> {

  private final @NonNull List<T> options;
  private final int limit;
  private final @NonNull Function<T, @Nullable String> problem;
  private final @NonNull Set<T> chosen = new LinkedHashSet<>();
  private @NonNull String custom = "";

  /**
   * Noch nichts gewählt.
   *
   * @param limit   höchstens so viele Einträge, 1 für die Einzelauswahl
   * @param problem Sperrgrund eines Eintrags oder {@code null}, wenn er wählbar ist
   */
  SelectionModel(@NonNull List<T> options, int limit, @NonNull Function<T, @Nullable String> problem) {
    if (limit < 1) {
      throw new IllegalArgumentException("Mindestens ein Eintrag muss wählbar sein: " + limit);
    }
    this.options = List.copyOf(options);
    this.limit = limit;
    this.problem = problem;
  }

  /** Einträge, deren {@code text} zur Suche passt; gesperrte bleiben sichtbar. */
  @NonNull List<T> matching(@NonNull String query, @NonNull Function<T, String> text) {
    return options.stream().filter(option -> SearchText.matches(text.apply(option), query)).toList();
  }

  /** Wählt {@code option} oder wählt sie ab; liefert den Grund, wenn das nicht geht, sonst {@code null}. */
  @Nullable String toggle(@NonNull T option) {
    String reason = problem.apply(option);
    if (reason != null) {
      return reason;
    }
    if (isSingle()) {
      chosen.clear();
      custom = "";
      chosen.add(option);
      return null;
    }
    if (chosen.remove(option)) {
      return null;
    }
    if (count() >= limit) {
      return limitText();
    }
    chosen.add(option);
    return null;
  }

  /** Übernimmt den eigenen Eintrag, leer für keinen; liefert den Grund, wenn kein Platz mehr ist. */
  @Nullable String setCustom(@NonNull String text) {
    String stripped = text.strip();
    if (!stripped.isEmpty()) {
      if (isSingle()) {
        chosen.clear();
      } else if (custom.isEmpty() && count() >= limit) {
        return limitText();
      }
    }
    custom = stripped;
    return null;
  }

  private @NonNull String limitText() {
    return "Höchstens %d wählbar".formatted(limit);
  }

  boolean isSingle() {
    return limit == 1;
  }

  boolean isChosen(@NonNull T option) {
    return chosen.contains(option);
  }

  @Nullable String problem(@NonNull T option) {
    return problem.apply(option);
  }

  int count() {
    return chosen.size() + (custom.isEmpty() ? 0 : 1);
  }

  int limit() {
    return limit;
  }

  @NonNull Selection<T> result() {
    return new Selection<>(List.copyOf(chosen), custom.isEmpty() ? null : custom);
  }
}
