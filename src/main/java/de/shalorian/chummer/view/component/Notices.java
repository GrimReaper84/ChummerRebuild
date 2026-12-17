package de.shalorian.chummer.view.component;

import javafx.geometry.Pos;
import javafx.stage.Window;
import org.controlsfx.control.Notifications;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Kurze Hinweise unten rechts (ControlsFX, ADR-016). Einzige Stelle, an der sie entstehen. Das Popup übernimmt die
 * Stylesheets seines Besitzerfensters; die Regeln stehen in {@code style.css} unter {@code .app-notice}.
 */
public final class Notices {

  private Notices() {
  }

  /** Meldung über etwas Gelungenes, z.B. einen Export. */
  public static void inform(@Nullable Window owner, @NonNull String title, @NonNull String text) {
    show(owner, Tone.ACCENT, FontAwesomeSolid.CHECK_CIRCLE, title, text);
  }

  /** Weicher Hinweis mit Warndreieck. */
  public static void warn(@Nullable Window owner, @NonNull String title, @NonNull String text) {
    show(owner, Tone.WARNING, FontAwesomeSolid.EXCLAMATION_TRIANGLE, title, text);
  }

  /** Etwas ist fehlgeschlagen. */
  public static void error(@Nullable Window owner, @NonNull String title, @NonNull String text) {
    show(owner, Tone.ERROR, FontAwesomeSolid.EXCLAMATION_CIRCLE, title, text);
  }

  private static void show(@Nullable Window owner, @NonNull Tone tone, @NonNull Ikon ikon, @NonNull String title,
      @NonNull String text) {
    Notifications.create()
        .title(title)
        .text(text)
        .position(Pos.BOTTOM_RIGHT)
        .owner(owner)
        .graphic(new FontIcon(ikon))
        .styleClass("app-notice", tone.styleClass())
        .show();
  }
}
