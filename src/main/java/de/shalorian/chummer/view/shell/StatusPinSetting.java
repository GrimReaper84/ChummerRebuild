package de.shalorian.chummer.view.shell;

import de.shalorian.chummer.view.ViewPreferences;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import org.jspecify.annotations.NonNull;

/**
 * Ob das Status-Panel angepinnt ist (ADR-101): gemeinsam für alle offenen Charaktere und gemerkt zwischen den Starts.
 * Fehlt der Wert, gilt die frühere Einstellung „Status statisch anzeigen“, damit wer den Status fest neben der Seite
 * hatte, ihn angepinnt vorfindet.
 */
public final class StatusPinSetting {

  public static final String PINNED_KEY = "character.statusPinned";
  /** Schlüssel der früheren Einstellung „Status statisch anzeigen“ (ADR-049), nur noch als Startwert gelesen. */
  public static final String LEGACY_STATIC_KEY = "character.statusStatic";

  private final @NonNull ViewPreferences preferences;
  private final @NonNull BooleanProperty pinned;

  public StatusPinSetting(@NonNull ViewPreferences preferences) {
    this.preferences = preferences;
    pinned = new SimpleBooleanProperty(preferences.getBoolean(PINNED_KEY,
        preferences.getBoolean(LEGACY_STATIC_KEY, false)));
  }

  /** Der Wert; alle Panels hören (schwach) darauf, damit ein Wechsel sofort überall gilt. */
  public @NonNull BooleanProperty pinned() {
    return pinned;
  }

  /** Ändert den Wert und merkt ihn sich. */
  public void set(boolean value) {
    pinned.set(value);
    preferences.putBoolean(PINNED_KEY, value);
  }
}
