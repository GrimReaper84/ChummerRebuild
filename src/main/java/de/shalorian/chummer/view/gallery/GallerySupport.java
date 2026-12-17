package de.shalorian.chummer.view.gallery;

import de.shalorian.chummer.view.component.AppText;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/** Gemeinsame Anordnung der Muster. */
final class GallerySupport {

  private GallerySupport() {
  }

  static @NonNull Node section(@NonNull String title, @NonNull Node content) {
    return new VBox(12, AppText.section(title), content);
  }

  static @NonNull Node row(@NonNull Node... nodes) {
    FlowPane row = new FlowPane(12, 12, nodes);
    row.setAlignment(Pos.CENTER_LEFT);
    return row;
  }

  /** Aktion der Muster, die nur ihr Aussehen zeigen. */
  static void nothing() {
    // absichtlich leer
  }
}
