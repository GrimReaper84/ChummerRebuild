package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.ButtonKind;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/** Knopf einer Fertigkeitszeile: „Spez.“ zum Anlegen, sonst die Spezialisierung selbst zum Ändern. */
final class SpecializationButton extends AppButton {

  private static final int MAX_WIDTH = 110;
  private static final int MIN_WIDTH = 60;

  SpecializationButton(@NonNull Runnable onEdit) {
    setCompact(true);
    setOnAction(_ -> onEdit.run());
  }

  /** {@code problem} sperrt den Knopf mit Grund; lange Namen sind gekürzt und stehen voll im Tooltip. */
  void show(@Nullable String specialization, @Nullable String problem) {
    if (specialization == null) {
      setKind(ButtonKind.SECONDARY);
      setText("Spez.");
      withIcon(FontAwesomeSolid.PLUS);
      setHint("Spezialisierung hinzufügen");
      setMinWidth(Region.USE_PREF_SIZE);
    } else {
      setKind(ButtonKind.TERTIARY);
      setText(specialization);
      setGraphic(null);
      setHint("Spezialisierung ändern: " + specialization);
      setMinWidth(MIN_WIDTH);
      setMaxWidth(MAX_WIDTH);
    }
    if (problem == null) {
      unblock();
    } else {
      block(specialization == null ? problem : specialization + ": " + problem);
    }
  }
}
