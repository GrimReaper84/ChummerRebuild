package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.view.component.SearchText;
import java.util.Set;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Welche Zeilen der aktiven Fertigkeiten sichtbar sind (ADR-084).
 *
 * @param query           Eingabe im Suchfeld
 * @param learnedOnly     Schalter „Nur gelernte“
 * @param collapsedGroups zugeklappte Fertigkeitsgruppen
 */
record SkillRowFilter(@NonNull String query, boolean learnedOnly, @NonNull Set<String> collapsedGroups) {

  SkillRowFilter {
    collapsedGroups = Set.copyOf(collapsedGroups);
  }

  /** Solange gesucht wird, zählt das Zuklappen nicht; sonst bliebe ein Treffer in einer Gruppe verborgen. */
  boolean shows(@NonNull String searchText, @Nullable String parentGroup, boolean learned) {
    if (learnedOnly && !learned) {
      return false;
    }
    if (query.isBlank()) {
      return parentGroup == null || !collapsedGroups.contains(parentGroup);
    }
    return SearchText.matches(searchText, query.strip());
  }
}
