package de.shalorian.chummer.view.component;

import java.util.List;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Welcher Eintrag eines {@link MasterDetail} gewählt ist, nachdem sich Einträge oder Filter geändert haben: der
 * bisherige, solange er noch sichtbar ist, sonst der erste sichtbare, ohne sichtbaren keiner. Verglichen wird mit
 * {@code equals}, damit ein neu aufgebauter Eintrag mit gleichem Inhalt gewählt bleibt.
 */
final class MasterDetailSelection {

  private MasterDetailSelection() {
  }

  static <T> @Nullable T resolve(@Nullable T current, @NonNull List<T> visible) {
    if (current != null && visible.contains(current)) {
      return current;
    }
    return visible.isEmpty() ? null : visible.getFirst();
  }

  /** Nachbar von {@code current} in {@code visible} ({@code step} −1 oder +1); am Rand bleibt es beim Eintrag. */
  static <T> @Nullable T neighbour(@Nullable T current, @NonNull List<T> visible, int step) {
    if (visible.isEmpty()) {
      return null;
    }
    int index = current == null ? -1 : visible.indexOf(current);
    if (index < 0) {
      return visible.getFirst();
    }
    return visible.get(Math.clamp(index + step, 0, visible.size() - 1));
  }
}
