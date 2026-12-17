package de.shalorian.chummer.view.component;

import javafx.geometry.Pos;
import javafx.scene.paint.Color;
import javafx.stage.Window;
import org.controlsfx.control.Notifications;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/** Kurze Hinweise unten rechts (ControlsFX, ADR-016). Einzige Stelle, an der sie entstehen. */
public final class Notices {

  private static final int ICON_SIZE = 28;

  /** Das Hinweis-Popup lädt {@code style.css} nicht, daher die Akzentfarbe ({@code -ds-primary-container}) direkt. */
  private static final @NonNull Color ICON_COLOR = Color.web("#4fd1c5");

  private Notices() {
  }

  /** Weicher Hinweis mit Warndreieck. */
  public static void warn(@Nullable Window owner, @NonNull String title, @NonNull String text) {
    show(owner, FontAwesomeSolid.EXCLAMATION_TRIANGLE, title, text);
  }

  public static void show(@Nullable Window owner, @NonNull Ikon ikon, @NonNull String title, @NonNull String text) {
    FontIcon icon = new FontIcon(ikon);
    icon.setIconSize(ICON_SIZE);
    icon.setIconColor(ICON_COLOR);
    Notifications.create()
        .title(title)
        .text(text)
        .position(Pos.BOTTOM_RIGHT)
        .owner(owner)
        .graphic(icon)
        .show();
  }
}
